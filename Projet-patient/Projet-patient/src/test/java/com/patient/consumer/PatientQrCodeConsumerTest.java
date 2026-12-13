package com.patient.consumer;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.google.zxing.BinaryBitmap;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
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
    void generatedQrCodePointsToThePhpPatientPage() throws Exception {
        Path generatedRoot = temporaryDirectory.resolve("generated-cdn");
        Path cdnRoot = temporaryDirectory.resolve("cdn");
        String patientPageUrl = "http://localhost/patient/fiche-patient.php";

        PatientQrCodeConsumer.generateQrCode(42, generatedRoot, cdnRoot, patientPageUrl);

        assertEquals(patientPageUrl + "?id=42", decode(qrCodePath(generatedRoot, 42)));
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

    private String decode(Path qrCode) throws Exception {
        BufferedImage image = ImageIO.read(qrCode.toFile());
        BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(new BufferedImageLuminanceSource(image)));
        return new MultiFormatReader().decode(bitmap).getText();
    }
}
