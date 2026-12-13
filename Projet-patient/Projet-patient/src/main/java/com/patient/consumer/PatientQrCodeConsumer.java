package com.patient.consumer;

import com.rabbitmq.client.CancelCallback;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.DeliverCallback;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.CountDownLatch;

public final class PatientQrCodeConsumer {

    private static final String DEFAULT_QUEUE = "patient.qr-code";
    private static final String DEFAULT_PATIENT_URL = "http://localhost/patient/fiche-patient.php";
    private static final int QR_CODE_SIZE = 300;

    private PatientQrCodeConsumer() {
    }

    public static void main(String[] args) throws Exception {
        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost(environment("RABBITMQ_HOST", "localhost"));
        factory.setPort(Integer.parseInt(environment("RABBITMQ_PORT", "5672")));
        factory.setUsername(environment("RABBITMQ_USER", "patient"));
        factory.setPassword(environment("RABBITMQ_PASS", "patient"));
        factory.setAutomaticRecoveryEnabled(true);

        String queueName = environment("PATIENT_QR_QUEUE", DEFAULT_QUEUE);
        String deadLetterQueueName = environment("PATIENT_QR_DLQ", queueName + ".dead-letter");
        Path outputRoot = Path.of(environment(
                "PATIENT_CDN_ROOT",
                Path.of(System.getProperty("user.dir"), "generated-cdn", "patient").toString()));
        Path cdnRoot = Path.of(environment("PATIENT_CDN_PUBLISH_ROOT", "/usr/local/cdn/patient"));

        Connection connection = factory.newConnection("patient-qr-code-consumer");
        Channel channel = connection.createChannel();
        channel.queueDeclare(deadLetterQueueName, true, false, false, null);
        channel.queueDeclare(
                queueName,
                true,
                false,
                false,
                Map.of(
                        "x-dead-letter-exchange", "",
                        "x-dead-letter-routing-key", deadLetterQueueName));
        channel.basicQos(1);

        DeliverCallback deliverCallback = (consumerTag, delivery) -> {
            long deliveryTag = delivery.getEnvelope().getDeliveryTag();
            String message = new String(delivery.getBody(), StandardCharsets.UTF_8).trim();
            int patientId;
            try {
                patientId = Integer.parseInt(message);
                if (patientId <= 0) {
                    throw new NumberFormatException("L'identifiant doit être positif.");
                }
            } catch (NumberFormatException exception) {
                System.err.printf("Identifiant patient invalide (%s), message rejeté.%n", message);
                channel.basicReject(deliveryTag, false);
                return;
            }

            try {
                generateQrCode(patientId, outputRoot, cdnRoot);
                channel.basicAck(deliveryTag, false);
                System.out.printf("QR code disponible dans generated-cdn et le CDN pour le patient %d.%n",
                        patientId);
            } catch (IOException | WriterException exception) {
                System.err.printf(
                        "Échec de génération du QR code pour le patient %d : %s%n",
                        patientId,
                        exception.getMessage());
                channel.basicNack(deliveryTag, false, false);
            }
        };
        CancelCallback cancelCallback = consumerTag -> System.out.printf(
                "Consommation arrêtée pour la queue %s.%n", queueName);
        channel.basicConsume(queueName, false, deliverCallback, cancelCallback);
        System.out.printf(
                "En attente de messages dans la queue %s (messages en échec vers %s).%n",
                queueName,
                deadLetterQueueName);
        new CountDownLatch(1).await();
    }

    static void generateQrCode(int patientId, Path outputRoot, Path cdnRoot)
            throws IOException, WriterException {
        generateQrCode(
                patientId,
                outputRoot,
                cdnRoot,
                environment("PATIENT_URL", DEFAULT_PATIENT_URL));
    }

    static void generateQrCode(int patientId, Path outputRoot, Path cdnRoot, String patientUrl)
            throws IOException, WriterException {
        Path patientDirectory = outputRoot.resolve(Integer.toString(patientId)).resolve("QR-code");
        Files.createDirectories(patientDirectory);
        Path outputFile = patientDirectory.resolve(patientId + "-qr-code.jpeg");
        if (!Files.exists(outputFile)) {
            var matrix = new MultiFormatWriter().encode(
                    patientUrl + "?id=" + patientId,
                    BarcodeFormat.QR_CODE,
                    QR_CODE_SIZE,
                    QR_CODE_SIZE);
            MatrixToImageWriter.writeToPath(matrix, "JPEG", outputFile);
        }

        Path cdnFile = cdnRoot.resolve(Integer.toString(patientId))
                .resolve("QR-code")
                .resolve(patientId + "-qr-code.jpeg");
        if (!cdnFile.equals(outputFile) && !Files.exists(cdnFile)) {
            Files.createDirectories(cdnFile.getParent());
            try {
                Files.copy(outputFile, cdnFile);
            } catch (FileAlreadyExistsException exception) {
                System.out.printf("QR code déjà présent dans le CDN pour le patient %d.%n", patientId);
            }
        }
    }

    private static String environment(String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
