package com.patient.service;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class PatientQrCodePublisherTest {

    @Test
    void publishesPatientIdAsStringToConfiguredQueue() {
        RabbitTemplate rabbitTemplate = mock(RabbitTemplate.class);
        PatientQrCodePublisher publisher = new PatientQrCodePublisher(rabbitTemplate, "patient.qr-code");

        publisher.publishPatientCreated(42);

        verify(rabbitTemplate).convertAndSend("patient.qr-code", "42");
    }
}
