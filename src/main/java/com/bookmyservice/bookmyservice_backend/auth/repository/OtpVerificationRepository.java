package com.bookmyservice.bookmyservice_backend.auth.repository;

import com.bookmyservice.bookmyservice_backend.auth.entity.OtpType;
import com.bookmyservice.bookmyservice_backend.auth.entity.OtpVerification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OtpVerificationRepository extends JpaRepository<OtpVerification, Long> {

    Optional<OtpVerification> findByEmail(String email);
    Optional<OtpVerification> findByEmailAndType(String email, OtpType type);

    void deleteByEmail(String email);
}
