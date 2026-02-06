package com.bookmyservice.bookmyservice_backend.services.controller;

import com.bookmyservice.bookmyservice_backend.auth.dto.ApiResponse;
import com.bookmyservice.bookmyservice_backend.services.dto.BookingRequest;
import com.bookmyservice.bookmyservice_backend.services.dto.ProviderResponse;
import com.bookmyservice.bookmyservice_backend.services.service.ServiceService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/services")
@CrossOrigin
public class ServiceController {

    private final ServiceService serviceService;

    public ServiceController(ServiceService serviceService) {
        this.serviceService = serviceService;
    }

    // Providers list
    @GetMapping("/providers")
    public List<ProviderResponse> getProviders(
            @RequestParam String city,
            @RequestParam String serviceType
    ) {
        return serviceService.getProviders(city, serviceType);
    }

    // Book service
    @PostMapping("/book")
    public ApiResponse bookService(
            @RequestParam Long userId,
            @RequestBody BookingRequest request
    ) {
        serviceService.createBooking(
                userId,
                request.getProviderId(),
                request.getServiceType(),
                request.getMessage()
        );

        return new ApiResponse(true, "Service request sent");
    }
}
