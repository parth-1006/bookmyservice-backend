package com.bookmyservice.bookmyservice_backend.services.dto;

public class ProviderResponse {

    private Long id;
    private String name;
    private String serviceType;
    private String contactNumber;

    public ProviderResponse(Long id, String name, String serviceType, String contactNumber) {
        this.id = id;
        this.name = name;
        this.serviceType = serviceType;
        this.contactNumber = contactNumber;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getServiceType() {
        return serviceType;
    }

    public String getContactNumber() {
        return contactNumber;
    }
}
