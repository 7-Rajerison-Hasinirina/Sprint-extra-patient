package com.patient.consumer;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatientQrCodeConsumerTest {

    @TempDir
    Path temporaryDirectory;

    @Test
    void generatesQrCodeInOutputAndCdnDirectories() throws Exception {
        Path generatedRoot = temporaryDirectory.resolve("generated-cdn");
        Path cdnRoot = temporaryDirectory.resolve("cdn");

        PatientQrCodeConsumer.generateQrCode(42, generatedRoot, cdnRoot);

        Path generatedFile = qrCodePath(generatedRoot, 42);
        Path cdnFile = qrCodePath(cdnRoot, 42);
        assertTrue(Files.size(generatedFile) > 0);
        assertArrayEquals(Files.readAllBytes(generatedFile), Files.readAllBytes(cdnFile));
    }

    @Test
    void copiesExistingQrCodeToCdnWithoutRegeneratingIt() throws Exception {
        Path generatedRoot = temporaryDirectory.resolve("generated-cdn");
        Path cdnRoot = temporaryDirectory.resolve("cdn");
        Path generatedFile = qrCodePath(generatedRoot, 42);
        byte[] existingQrCode = { 1, 2, 3 };
        Files.createDirectories(generatedFile.getParent());
        Files.write(generatedFile, existingQrCode);

        PatientQrCodeConsumer.generateQrCode(42, generatedRoot, cdnRoot);

        assertArrayEquals(existingQrCode, Files.readAllBytes(generatedFile));
        assertArrayEquals(existingQrCode, Files.readAllBytes(qrCodePath(cdnRoot, 42)));
    }

    @Test
    void doesNotOverwriteExistingCdnQrCode() throws Exception {
        Path generatedRoot = temporaryDirectory.resolve("generated-cdn");
        Path cdnRoot = temporaryDirectory.resolve("cdn");
        Path generatedFile = qrCodePath(generatedRoot, 42);
        Path cdnFile = qrCodePath(cdnRoot, 42);
        byte[] generatedQrCode = { 1, 2, 3 };
        byte[] existingCdnQrCode = { 4, 5, 6 };
        Files.createDirectories(generatedFile.getParent());
        Files.createDirectories(cdnFile.getParent());
        Files.write(generatedFile, generatedQrCode);
        Files.write(cdnFile, existingCdnQrCode);

        PatientQrCodeConsumer.generateQrCode(42, generatedRoot, cdnRoot);

        assertArrayEquals(generatedQrCode, Files.readAllBytes(generatedFile));
        assertArrayEquals(existingCdnQrCode, Files.readAllBytes(cdnFile));
    }

    private Path qrCodePath(Path root, int patientId) {
        return root.resolve(Integer.toString(patientId))
                .resolve("QR-code")
                .resolve(patientId + "-qr-code.jpeg");
    }
}
