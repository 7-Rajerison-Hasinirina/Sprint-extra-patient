package com.patient.tool;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.MultiFormatWriter;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class PatientQrCodeGenerator {

    private PatientQrCodeGenerator() {
    }

    public static void main(String[] args) throws Exception {
        if (args.length < 3) {
            throw new IllegalArgumentException(
                    "Arguments requis : URL_API URL_PATIENT REPERTOIRE_CDN");
        }

        String apiUrl = args[0];
        String patientUrl = args[1];
        Path outputRoot = Path.of(args[2]).toAbsolutePath().normalize();
        Path cdnRoot = Path.of(environment("PATIENT_CDN_PUBLISH_ROOT", "/usr/local/cdn/patient"))
                .toAbsolutePath()
                .normalize();
        boolean forceRegenerate = Boolean.parseBoolean(environment("PATIENT_QR_FORCE_REGENERATE", "false"));

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder(URI.create(apiUrl))
                .GET()
                .build();
        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IllegalStateException(
                    "API patients inaccessible, statut HTTP " + response.statusCode());
        }

        int generated = 0;
        int skipped = 0;
        for (JsonElement patientElement : JsonParser.parseString(response.body()).getAsJsonArray()) {
            int patientId = patientElement.getAsJsonObject().get("id").getAsInt();
            if (generateQrCode(patientId, patientUrl, outputRoot, cdnRoot, forceRegenerate)) {
                generated++;
            } else {
                skipped++;
            }
        }

        System.out.printf(
                "Synchronisation terminée : %d QR code(s) généré(s), %d déjà existant(s).%n",
                generated,
                skipped);
    }

    static boolean generateQrCode(
            int patientId,
            String patientUrl,
            Path outputRoot,
            Path cdnRoot,
            boolean forceRegenerate) throws IOException, WriterException {
        Path patientDirectory = outputRoot.resolve(Integer.toString(patientId)).resolve("QR-code");
        Path outputFile = patientDirectory.resolve(patientId + "-qr-code.jpeg");

        boolean generated = forceRegenerate || !Files.exists(outputFile);
        if (generated) {
            Files.createDirectories(patientDirectory);
            BitMatrix matrix = new MultiFormatWriter().encode(
                    patientUrl + "?id=" + patientId,
                    BarcodeFormat.QR_CODE,
                    300,
                    300);
            MatrixToImageWriter.writeToPath(matrix, "JPEG", outputFile);
        }

        Path cdnFile = cdnRoot.resolve(Integer.toString(patientId))
                .resolve("QR-code")
                .resolve(patientId + "-qr-code.jpeg");
        if (!cdnFile.equals(outputFile) && (forceRegenerate || !Files.exists(cdnFile))) {
            Files.createDirectories(cdnFile.getParent());
            try {
                if (forceRegenerate) {
                    Files.copy(outputFile, cdnFile, StandardCopyOption.REPLACE_EXISTING);
                } else {
                    Files.copy(outputFile, cdnFile);
                }
            } catch (FileAlreadyExistsException exception) {
                if (forceRegenerate) {
                    throw exception;
                }
            }
        }
        return generated;
    }

    private static String environment(String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
