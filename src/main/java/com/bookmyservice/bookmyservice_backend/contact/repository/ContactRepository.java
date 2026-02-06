package com.bookmyservice.bookmyservice_backend.contact.repository;

import com.bookmyservice.bookmyservice_backend.contact.entity.ContactMessage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContactRepository extends JpaRepository<ContactMessage, Long> {
}

