package com.bookmyservice.bookmyservice_backend.services.controller;

import com.bookmyservice.bookmyservice_backend.auth.dto.ApiResponse;
import com.bookmyservice.bookmyservice_backend.services.dto.BookingRequest;
import com.bookmyservice.bookmyservice_backend.services.entity.Booking;
import com.bookmyservice.bookmyservice_backend.services.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@CrossOrigin
public class BookingController {

    @Autowired
    private BookingService bookingService;

    @PostMapping
    public ResponseEntity<?> createBooking(@RequestBody BookingRequest request) {

        bookingService.createBooking(request);
        return ResponseEntity.ok(new ApiResponse(true, "Booking request sent"));
    }

    @GetMapping("/user/{userId}")
    public List<Booking> getUserBookings(@PathVariable Long userId) {
        return bookingService.getBookingsForUser(userId);
    }

    @GetMapping("/provider/{providerId}")
    public List<Booking> getProviderBookings(@PathVariable Long providerId) {
        return bookingService.getBookingsForProvider(providerId);
    }

}

