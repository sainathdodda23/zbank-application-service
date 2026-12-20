package com.zbank.application.repository;

import com.zbank.application.dto.request.CustomerApplicationRequest;
import com.zbank.application.entity.CustomerApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerApplicationRepository extends JpaRepository<CustomerApplication, Long> {

}
