package com.bookmyservice.bookmyservice_backend.services.service;

import com.bookmyservice.bookmyservice_backend.auth.entity.Role;
import com.bookmyservice.bookmyservice_backend.auth.entity.User;
import com.bookmyservice.bookmyservice_backend.auth.repository.UserRepository;
import com.bookmyservice.bookmyservice_backend.services.dto.ProviderResponse;
import com.bookmyservice.bookmyservice_backend.services.entity.Booking;
import com.bookmyservice.bookmyservice_backend.services.repository.BookingRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ServiceService {

    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;

    public ServiceService(UserRepository userRepository,
                          BookingRepository bookingRepository) {
        this.userRepository = userRepository;
        this.bookingRepository = bookingRepository;
    }

    // Get providers by city + service type
    public List<ProviderResponse> getProviders(String city, String serviceType) {
        List<User> providers =
                userRepository.findByRoleAndCityAndServiceType(
                        Role.PROVIDER, city, serviceType
                );

        return providers.stream()
                .map(p -> new ProviderResponse(
                        p.getId(),
                        p.getName(),
                        p.getServiceType(),
                        p.getContactNumber()
                ))
                .collect(Collectors.toList());
    }

    // Create booking
    public void createBooking(Long userId, Long providerId,
                              String serviceType, String message) {

        Booking booking = new Booking();
        booking.setUserId(userId);
        booking.setProviderId(providerId);
        booking.setServiceType(serviceType);
        booking.setMessage(message);

        bookingRepository.save(booking);
    }
}
