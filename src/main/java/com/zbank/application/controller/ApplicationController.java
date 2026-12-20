package com.zbank.application.controller;

import com.zbank.application.dto.request.CustomerApplicationRequest;
import com.zbank.application.dto.response.CustomerApplicationResponse;
import com.zbank.application.service.ApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/applications")
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @PostMapping
    public ResponseEntity<CustomerApplicationResponse> apply(
            @Valid @RequestBody CustomerApplicationRequest customerApplicationRequest)
    {
        CustomerApplicationResponse  response= applicationService.submitCustomerApplication(customerApplicationRequest);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
}
