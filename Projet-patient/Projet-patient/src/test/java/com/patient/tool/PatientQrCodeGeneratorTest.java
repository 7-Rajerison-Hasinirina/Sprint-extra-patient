package com.patient.tool;

import com.google.zxing.BinaryBitmap;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PatientQrCodeGeneratorTest {

    @TempDir
    Path temporaryDirectory;

    @Test
    void forceRegenerateUpdatesExistingQrInBothDirectories() throws Exception {
        Path outputRoot = temporaryDirectory.resolve("generated-cdn");
        Path cdnRoot = temporaryDirectory.resolve("cdn");
        String patientUrl = "http://192.168.1.20/patient/fiche-patient.php";
        Path outputFile = qrCodePath(outputRoot, 42);
        Path cdnFile = qrCodePath(cdnRoot, 42);

        PatientQrCodeGenerator.generateQrCode(
                42,
                "http://localhost:8080/patients/fiche",
                outputRoot,
                cdnRoot,
                false);
        assertEquals("http://localhost:8080/patients/fiche?id=42", decode(outputFile));

        PatientQrCodeGenerator.generateQrCode(42, patientUrl, outputRoot, cdnRoot, true);

        assertEquals(patientUrl + "?id=42", decode(outputFile));
        assertEquals(patientUrl + "?id=42", decode(cdnFile));
    }

    @Test
    void normalGenerationPreservesExistingQrCode() throws Exception {
        Path outputRoot = temporaryDirectory.resolve("generated-cdn");
        Path cdnRoot = temporaryDirectory.resolve("cdn");
        Path outputFile = qrCodePath(outputRoot, 42);
        Path cdnFile = qrCodePath(cdnRoot, 42);

        PatientQrCodeGenerator.generateQrCode(
                42,
                "http://localhost:8080/patients/fiche",
                outputRoot,
                cdnRoot,
                false);
        PatientQrCodeGenerator.generateQrCode(
                42,
                "http://localhost/patient/fiche-patient.php",
                outputRoot,
                cdnRoot,
                false);

        assertEquals("http://localhost:8080/patients/fiche?id=42", decode(outputFile));
        assertEquals("http://localhost:8080/patients/fiche?id=42", decode(cdnFile));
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
