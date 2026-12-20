package com.zbank.application.producer;

import com.zbank.application.event.ApplicationSubmittedEvent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component
public class ApplicationEventProducer {

    private final KafkaTemplate<String, ApplicationSubmittedEvent> kafkaTemplate;

    @Value("${app.kafka.topics.application-submitted}")
    private String applicationSubmittedTopic;

    public ApplicationEventProducer(KafkaTemplate<String, ApplicationSubmittedEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public CompletableFuture<SendResult<String, ApplicationSubmittedEvent>> publishApplicationSubmittedEvent(ApplicationSubmittedEvent event) {
        return kafkaTemplate.send(applicationSubmittedTopic, String.valueOf(event.applicationId()),
                    event);
    }
}
