package com.patient.tool;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.MultiFormatWriter;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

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
            Path patientDirectory = outputRoot.resolve(Integer.toString(patientId)).resolve("QR-code");
            Path outputFile = patientDirectory.resolve(patientId + "-qr-code.jpeg");

            if (Files.exists(outputFile)) {
                skipped++;
                continue;
            }

            Files.createDirectories(patientDirectory);
            String qrContent = patientUrl + "?id=" + patientId;
            BitMatrix matrix = new MultiFormatWriter().encode(
                    qrContent,
                    BarcodeFormat.QR_CODE,
                    300,
                    300);
            MatrixToImageWriter.writeToPath(matrix, "JPEG", outputFile);
            generated++;
        }

        System.out.printf(
                "Synchronisation terminée : %d QR code(s) généré(s), %d déjà existant(s).%n",
                generated,
                skipped);
    }
}
