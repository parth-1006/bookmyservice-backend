package com.bookmyservice.bookmyservice_backend.contact.service;

import com.bookmyservice.bookmyservice_backend.contact.dto.ContactRequest;
import com.bookmyservice.bookmyservice_backend.contact.entity.ContactMessage;
import com.bookmyservice.bookmyservice_backend.contact.repository.ContactRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ContactService {

    private final ContactRepository contactRepository;

    public ContactService(ContactRepository contactRepository) {
        this.contactRepository = contactRepository;
    }

    public void saveMessage(ContactRequest request) {

        ContactMessage message = new ContactMessage();
        message.setName(request.getName());
        message.setEmail(request.getEmail());
        message.setRole(request.getRole());
        message.setState(request.getState());
        message.setCity(request.getCity());
        message.setMessage(request.getMessage());

        contactRepository.save(message);
    }

    public List<ContactMessage> getAllMessages() {
        return contactRepository.findAll();
    }
}
