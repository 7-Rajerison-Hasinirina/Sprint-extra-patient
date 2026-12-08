package com.patient.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {

    @Bean
    public Queue patientQrCodeQueue(
            @Value("${patient.qr-code.queue}") String queueName,
            @Value("${patient.qr-code.dead-letter-queue}") String deadLetterQueueName) {
        return QueueBuilder.durable(queueName)
                .deadLetterExchange("")
                .deadLetterRoutingKey(deadLetterQueueName)
                .build();
    }

    @Bean
    public Queue patientQrCodeDeadLetterQueue(
            @Value("${patient.qr-code.dead-letter-queue}") String queueName) {
        return QueueBuilder.durable(queueName).build();
    }
}
