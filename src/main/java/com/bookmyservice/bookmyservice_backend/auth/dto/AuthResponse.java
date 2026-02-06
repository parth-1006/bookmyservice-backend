package com.bookmyservice.bookmyservice_backend.auth.dto;

public class AuthResponse {

    private Long id;
    private String name;
    private String email;
    private String role;
    private String contactNumber;
    private String state;
    private String city;

    public AuthResponse(Long id, String name, String email, String role,
                        String contactNumber, String state, String city) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
        this.contactNumber = contactNumber;
        this.state = state;
        this.city = city;
    }

    // getters only (no setters needed)
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public String getContactNumber() { return contactNumber; }
    public String getState() { return state; }
    public String getCity() { return city; }
}
