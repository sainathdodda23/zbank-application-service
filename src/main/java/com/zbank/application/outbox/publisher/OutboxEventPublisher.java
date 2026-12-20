package com.zbank.application.outbox.publisher;

import com.zbank.application.event.ApplicationSubmittedEvent;
import com.zbank.application.outbox.entity.OutboxEvent;
import com.zbank.application.outbox.repository.OutboxEventRepository;
import com.zbank.application.producer.ApplicationEventProducer;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class OutboxEventPublisher {
    private final OutboxEventRepository outboxEventRepository;
    private final ApplicationEventProducer eventProducer;
    private final ObjectMapper objectMapper;

    public OutboxEventPublisher(OutboxEventRepository outboxEventRepository, ApplicationEventProducer eventProducer, ObjectMapper objectMapper) {
        this.outboxEventRepository = outboxEventRepository;
        this.eventProducer = eventProducer;
        this.objectMapper = objectMapper;
    }

    @Scheduled(fixedDelayString = "${outbox.publisher.fixed-delay}")
    public void publishPendingEvents() {
        List<OutboxEvent> pendingEvents = outboxEventRepository.findByStatusOrderByCreatedAtAsc("PENDING");
        for (OutboxEvent outboxEvent : pendingEvents) {
            try {
                System.out.println("Processing Outbox Event ID: " + outboxEvent.getId());
                ApplicationSubmittedEvent event = objectMapper.readValue(outboxEvent.getPayload(), ApplicationSubmittedEvent.class);

                eventProducer.publishApplicationSubmittedEvent(event).get();
                outboxEvent.setStatus("PUBLISHED");
                outboxEvent.setPublishedAt(LocalDateTime.now());
                outboxEventRepository.save(outboxEvent);
                System.out.println("Outbox Event " + outboxEvent.getId()+ " published successfully");
                System.out.println("Event Type: " + outboxEvent.getEventType());
                System.out.println("Payload: " + outboxEvent.getPayload());
            } catch (Exception exception) {
                System.err.println("Failed to process Outbox Event ID: " + outboxEvent.getId());
                exception.printStackTrace();
            }
        }
    }
}
