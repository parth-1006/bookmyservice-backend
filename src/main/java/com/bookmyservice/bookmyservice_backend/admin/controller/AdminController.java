package com.bookmyservice.bookmyservice_backend.admin.controller;

import com.bookmyservice.bookmyservice_backend.auth.entity.User;
import com.bookmyservice.bookmyservice_backend.auth.repository.UserRepository;
import com.bookmyservice.bookmyservice_backend.services.entity.Booking;
import com.bookmyservice.bookmyservice_backend.services.repository.BookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin
public class AdminController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BookingRepository bookingRepository;

    // Fetch all users
    @GetMapping("/users")
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // Fetch all bookings
    @GetMapping("/bookings")
    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }
}
