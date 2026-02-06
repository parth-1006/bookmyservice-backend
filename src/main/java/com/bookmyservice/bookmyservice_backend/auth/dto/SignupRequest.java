package com.bookmyservice.bookmyservice_backend.auth.dto;

public class SignupRequest {

    private String name;
    private String email;
    private String contactNumber;
    private String password;
    private String role;
    private String state;
    private String city;
    private String otp;
    private String serviceType;

    // Getters & Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getOtp() { return otp; }
    public void setOtp(String otp) { this.otp = otp; }

    public String getServiceType() {return serviceType;}
    public void setServiceType(String serviceType) {this.serviceType = serviceType;}
}
