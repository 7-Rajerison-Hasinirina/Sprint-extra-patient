package com.patient.service;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class PatientQrCodePublisher {

    private final RabbitTemplate rabbitTemplate;
    private final String queueName;

    public PatientQrCodePublisher(
            RabbitTemplate rabbitTemplate,
            @Value("${patient.qr-code.queue}") String queueName) {
        this.rabbitTemplate = rabbitTemplate;
        this.queueName = queueName;
    }

    public void publishPatientCreated(Integer patientId) {
        rabbitTemplate.convertAndSend(queueName, patientId.toString());
    }
}
