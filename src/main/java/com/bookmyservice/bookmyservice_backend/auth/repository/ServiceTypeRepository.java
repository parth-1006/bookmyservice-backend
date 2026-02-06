package com.bookmyservice.bookmyservice_backend.auth.repository;

import com.bookmyservice.bookmyservice_backend.auth.entity.ServiceType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServiceTypeRepository extends JpaRepository<ServiceType, Long> {

    List<ServiceType> findByActiveTrue();
}

