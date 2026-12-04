package com.patient.tool;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;

public class PatientQrCodeGenerator {

        public static void main(String[] args) throws Exception {
                String apiUrl = getArgument(args, 0, "PATIENT_API_URL", "http://localhost:8080/api/patients");
                String patientBaseUrl = getArgument(args, 1, "PATIENT_URL", "http://localhost:8080/patients");
                Path outputRoot = Path.of(getArgument(args, 2, "PATIENT_CDN_ROOT", "/usr/local/cdn/patient"))
                                .toAbsolutePath();

                HttpClient client = HttpClient.newBuilder()
                                .followRedirects(HttpClient.Redirect.NORMAL)
                                .build();

                HttpRequest request = HttpRequest.newBuilder()
                                .uri(URI.create(apiUrl))
                                .header("Accept", "application/json")
                                .GET()
                                .build();

                HttpResponse<String> response = client.send(
                                request,
                                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

                if (response.statusCode() != 200) {
                        throw new IllegalStateException(
                                        "Impossible de lire les patients. HTTP " + response.statusCode()
                                                        + " depuis " + apiUrl);
                }

                JsonElement root = JsonParser.parseString(response.body());
                if (!root.isJsonArray()) {
                        throw new IllegalStateException("La réponse API doit être une liste JSON.");
                }

                JsonArray patients = root.getAsJsonArray();
                if (patients.isEmpty()) {
                        System.out.println("Aucun patient trouvé : aucun QR code généré.");
                        return;
                }

                Files.createDirectories(outputRoot);

                QRCodeWriter qrCodeWriter = new QRCodeWriter();
                int generated = 0;

                for (JsonElement element : patients) {
                        JsonObject patient = element.getAsJsonObject();
                        if (!patient.has("id") || patient.get("id").isJsonNull()) {
                                throw new IllegalStateException(
                                                "Un patient de la réponse API ne possède pas d'identifiant.");
                        }

                        int patientId = patient.get("id").getAsInt();
                        if (patientId <= 0) {
                                throw new IllegalStateException("Identifiant patient invalide : " + patientId);
                        }

                        String qrContent = patientBaseUrl.replaceAll("/$", "") + "/" + patientId;
                        Path patientDirectory = outputRoot.resolve(String.valueOf(patientId)).resolve("QR-code");
                        Files.createDirectories(patientDirectory);

                        Path finalFile = patientDirectory.resolve(patientId + "-qr-code.jpeg");
                        Path temporaryFile = patientDirectory.resolve(patientId + "-qr-code.tmp.jpeg");

                        BitMatrix matrix = qrCodeWriter.encode(
                                        qrContent,
                                        BarcodeFormat.QR_CODE,
                                        512,
                                        512);

                        MatrixToImageWriter.writeToPath(matrix, "jpeg", temporaryFile);
                        Files.move(temporaryFile, finalFile,
                                        StandardCopyOption.REPLACE_EXISTING,
                                        StandardCopyOption.ATOMIC_MOVE);

                        if (Files.size(finalFile) == 0) {
                                throw new IllegalStateException("Le fichier QR est vide : " + finalFile);
                        }

                        generated++;
                        System.out.printf(Locale.ROOT,
                                        "Patient %d : %s -> %s (%d octets)%n",
                                        patientId,
                                        qrContent,
                                        finalFile,
                                        Files.size(finalFile));
                }

                System.out.printf(Locale.ROOT,
                                "Génération terminée : %d QR code(s) dans %s%n",
                                generated,
                                outputRoot);
        }

        private static String getArgument(String[] args, int index, String environmentName, String defaultValue) {
                if (args.length > index && args[index] != null && !args[index].isBlank()) {
                        return args[index].trim();
                }

                String environmentValue = System.getenv(environmentName);
                if (environmentValue != null && !environmentValue.isBlank()) {
                        return environmentValue.trim();
                }

                return defaultValue;
        }
}
