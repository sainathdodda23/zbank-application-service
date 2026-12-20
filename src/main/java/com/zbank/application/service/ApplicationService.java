package com.zbank.application.service;

import com.zbank.application.dto.request.CustomerApplicationRequest;
import com.zbank.application.dto.response.CustomerApplicationResponse;

public interface ApplicationService {

    CustomerApplicationResponse submitCustomerApplication(CustomerApplicationRequest customerApplicationRequest);
}
