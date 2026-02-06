package com.bookmyservice.bookmyservice_backend.contact.controller;

import com.bookmyservice.bookmyservice_backend.auth.dto.ApiResponse;
import com.bookmyservice.bookmyservice_backend.contact.dto.ContactRequest;
import com.bookmyservice.bookmyservice_backend.contact.entity.ContactMessage;
import com.bookmyservice.bookmyservice_backend.contact.service.ContactService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/contact")
@CrossOrigin
public class ContactController {

    private final ContactService contactService;

    public ContactController(ContactService contactService) {
        this.contactService = contactService;
    }

    // POST Contact Message
    @PostMapping
    public ApiResponse submitContact(@RequestBody ContactRequest request) {
        contactService.saveMessage(request);
        return new ApiResponse(true, "Message sent successfully");
    }

    // GET All Messages
    @GetMapping
    public List<ContactMessage> getAllContacts() {
        return contactService.getAllMessages();
    }
}
