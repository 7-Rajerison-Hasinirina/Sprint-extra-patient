package com.patient.service;

import com.patient.entity.User;
import org.springframework.amqp.AmqpException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;

@Component
public class PatientQrCodeReconciliationRunner implements ApplicationRunner {

    private final PatientService patientService;
    private final PatientQrCodePublisher patientQrCodePublisher;
    private final Path qrCodeDirectory;
    private final Path cdnDirectory;

    public PatientQrCodeReconciliationRunner(
            PatientService patientService,
            PatientQrCodePublisher patientQrCodePublisher,
            @Value("${patient.qr-code.directory}") String qrCodeDirectory,
            @Value("${patient.qr-code.cdn-directory}") String cdnDirectory) {
        this.patientService = patientService;
        this.patientQrCodePublisher = patientQrCodePublisher;
        this.qrCodeDirectory = Path.of(qrCodeDirectory).toAbsolutePath().normalize();
        this.cdnDirectory = Path.of(cdnDirectory).toAbsolutePath().normalize();
    }

    @Override
    public void run(ApplicationArguments args) {
        int published = 0;
        int skipped = 0;

        for (User patient : patientService.findAll()) {
            Path relativeQrCodePath = Path.of(Integer.toString(patient.getId()))
                    .resolve("QR-code")
                    .resolve(patient.getId() + "-qr-code.jpeg");
            Path outputFile = qrCodeDirectory
                    .resolve(relativeQrCodePath);
            Path cdnFile = cdnDirectory.resolve(relativeQrCodePath);

            if (Files.exists(outputFile) && Files.exists(cdnFile)) {
                skipped++;
                continue;
            }

            try {
                patientQrCodePublisher.publishPatientCreated(patient.getId());
                published++;
            } catch (AmqpException exception) {
                System.err.printf(
                        "Impossible de programmer la génération du QR code du patient %d : %s%n",
                        patient.getId(),
                        exception.getMessage());
                break;
            }
        }

        System.out.printf(
                "Réconciliation des QR codes patients : %d message(s) publié(s), %d déjà existant(s).%n",
                published,
                skipped);
    }
}
