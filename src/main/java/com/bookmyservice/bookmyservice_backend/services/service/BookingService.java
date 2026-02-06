package com.bookmyservice.bookmyservice_backend.services.service;

import com.bookmyservice.bookmyservice_backend.auth.entity.User;
import com.bookmyservice.bookmyservice_backend.auth.repository.UserRepository;
import com.bookmyservice.bookmyservice_backend.common.service.EmailService;
import com.bookmyservice.bookmyservice_backend.services.dto.BookingRequest;
import com.bookmyservice.bookmyservice_backend.services.entity.Booking;
import com.bookmyservice.bookmyservice_backend.services.repository.BookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    public void createBooking(BookingRequest request) {

        // 1-minute rate limit (anti double-click)
        LocalDateTime oneMinuteAgo = LocalDateTime.now().minusMinutes(1);

        boolean alreadyRequested =
                bookingRepository.existsByUserIdAndProviderIdAndCreatedAtAfter(
                        request.getUserId(),
                        request.getProviderId(),
                        oneMinuteAgo
                );

        if (alreadyRequested) {
            throw new RuntimeException("Please wait 1 minute before sending another request");
        }

        // Save booking
        Booking booking = new Booking();
        booking.setUserId(request.getUserId());
        booking.setProviderId(request.getProviderId());
        booking.setServiceType(request.getServiceType());
        booking.setMessage(request.getMessage());
        booking.setStatus("REQUEST_SENT");

        bookingRepository.save(booking);

        // Fetch user & provider
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        User provider = userRepository.findById(request.getProviderId())
                .orElseThrow(() -> new RuntimeException("Provider not found"));

        // Email content
        String subject = "New Service Request - BookMyService";

        String body =
                "Hello " + provider.getName() + ",\n\n" +
                        "You have received a new service request.\n\n" +
                        "Service Type: " + request.getServiceType() + "\n\n" +
                        "Customer Details:\n" +
                        "Name: " + user.getName() + "\n" +
                        "Email: " + user.getEmail() + "\n" +
                        "Contact Number: " + user.getContactNumber() + "\n\n" +
                        "Message:\n" +
                        request.getMessage() + "\n\n" +
                        "Please contact the customer directly.\n\n" +
                        "Regards,\nBookMyService Team";

        // Send email (DO NOT break booking if mail fails)
        try {
            emailService.sendMail(provider.getEmail(), subject, body);
        } catch (Exception e) {
            System.out.println("Email failed but booking saved: " + e.getMessage());
        }

    }
    public List<Booking> getBookingsForUser(Long userId) {
        return bookingRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public List<Booking> getBookingsForProvider(Long providerId) {
        return bookingRepository.findByProviderIdOrderByCreatedAtDesc(providerId);
    }
}
