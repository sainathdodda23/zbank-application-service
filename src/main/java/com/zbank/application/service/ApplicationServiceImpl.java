package com.zbank.application.service;

import com.zbank.application.dto.request.CustomerApplicationRequest;
import com.zbank.application.dto.response.CustomerApplicationResponse;
import com.zbank.application.entity.CustomerApplication;
import com.zbank.application.event.ApplicationSubmittedEvent;
import com.zbank.application.outbox.entity.OutboxEvent;
import com.zbank.application.outbox.repository.OutboxEventRepository;
import com.zbank.application.producer.ApplicationEventProducer;
import com.zbank.application.repository.CustomerApplicationRepository;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
public class ApplicationServiceImpl implements ApplicationService {
    private final CustomerApplicationRepository repository;
    private final ApplicationEventProducer eventProducer;
    private final ObjectMapper objectMapper;
    private final OutboxEventRepository outboxEventRepository;

    public ApplicationServiceImpl(CustomerApplicationRepository repository, ApplicationEventProducer eventProducer, ObjectMapper objectMapper, OutboxEventRepository outboxEventRepository) {
        this.repository = repository;
        this.eventProducer = eventProducer;
        this.objectMapper = objectMapper;
        this.outboxEventRepository = outboxEventRepository;
    }

    @Override
    public CustomerApplicationResponse submitCustomerApplication(CustomerApplicationRequest request) {
        CustomerApplication application = new CustomerApplication();
        application.setFirstName(request.firstName());
        application.setLastName(request.lastName());
        application.setEmail(request.email());
        application.setEmployerName(request.employerName());
        application.setAnnualSalary(request.annualSalary());
        application.setExistingCreditCards(request.existingCreditCards());
        application.setIdentityDocumentName(request.identityDocumentName());
        application.setIdentityDocumentNumber(request.identityDocumentNumber());

        // saving application in db
        CustomerApplication savedApplication = repository.save(application);

        OutboxEvent outboxEvent = new OutboxEvent();
        outboxEvent.setAggregateType("CUSTOMER_APPLICATION");
        outboxEvent.setAggregateId(savedApplication.getId());
        outboxEvent.setEventType("APPLICATION_SUBMITTED");
        outboxEvent.setPayload("");
        outboxEvent.setStatus("PENDING");
        OutboxEvent savedOutboxEvent = outboxEventRepository.save(outboxEvent);

        // creating kafka event
        ApplicationSubmittedEvent event = new ApplicationSubmittedEvent(savedOutboxEvent.getId(), savedApplication.getId(), savedApplication.getAnnualSalary(), savedApplication.getExistingCreditCards());
        // convert event into json
        String eventPayload = objectMapper.writeValueAsString(event);
        //outbox record
        savedOutboxEvent.setPayload(eventPayload);
        outboxEventRepository.save(savedOutboxEvent);

        return new CustomerApplicationResponse(savedApplication.getId(), savedApplication.getStatus().name(), "Credit card application submitted successfully");
    }
}
