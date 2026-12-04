package com.patient.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;

@Configuration
public class QrCodeResourceConfig implements WebMvcConfigurer {

    private final String qrCodeDirectory;

    public QrCodeResourceConfig(@Value("${patient.qr-code.directory}") String qrCodeDirectory) {
        this.qrCodeDirectory = qrCodeDirectory;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = Path.of(qrCodeDirectory).toAbsolutePath().normalize().toUri().toString();
        if (!location.endsWith("/")) {
            location += "/";
        }
        registry.addResourceHandler("/cdn/patient/**")
                .addResourceLocations(location);
    }
}
