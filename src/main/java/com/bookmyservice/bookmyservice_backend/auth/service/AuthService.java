package com.bookmyservice.bookmyservice_backend.auth.service;

import com.bookmyservice.bookmyservice_backend.auth.entity.Role;
import com.bookmyservice.bookmyservice_backend.auth.entity.User;
import com.bookmyservice.bookmyservice_backend.auth.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final OtpService otpService;
    private final BCryptPasswordEncoder passwordEncoder;

    @Autowired
    public AuthService(UserRepository userRepository, OtpService otpService) {
        this.userRepository = userRepository;
        this.otpService = otpService;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    // Forget Password
    public void updatePassword(String email, String newPassword) throws Exception {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new Exception("User not found"));

        user.setPassword(passwordEncoder.encode(newPassword)); // hash new password
        userRepository.save(user);
    }

    // Signup with OTP verification
    public String signup(String name, String email, String contactNumber, String password, Role role,
                         String state, String city, String serviceType, String otp) throws Exception {

        // ADMIN signup is blocked
        if (role == Role.ADMIN) {
            return "Signup as ADMIN is not allowed";
        }

        // Email already registered
        if (userRepository.existsByEmail(email)) {
            return "User already registered";
        }

        // Verify OTP
        boolean isOtpValid = otpService.verifyOtp(email, otp);
        if (!isOtpValid) {
            return "Invalid or expired OTP";
        }

        // Validate service type
        if (role == Role.PROVIDER) {
            if (serviceType == null || serviceType.trim().isEmpty()) {
                return "Service type is required for provider";
            }
        } else {
            serviceType = null;
        }

        // Hash password
        String hashedPassword = passwordEncoder.encode(password);

        // Create new user
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setContactNumber(contactNumber);
        user.setPassword(hashedPassword);
        user.setRole(role);
        user.setState(state);
        user.setCity(city);
        user.setServiceType(serviceType);
        user.setIsVerified(true);

        userRepository.save(user);

        return "Signup successful";
    }


    // Login
    public User login(String email, String password, Role role) {

        Optional<User> userOpt = userRepository.findByEmail(email);

        if (userOpt.isEmpty()) {
            throw new RuntimeException("No user found with this email");
        }

        User user = userOpt.get();

        // Check role
        if (user.getRole() != role) {
            throw new RuntimeException("Unauthorized role access");
        }

        // Check password
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Wrong password");
        }

        return user;
    }

    // Check if email exists (for frontend / signup)
    public boolean emailExists(String email) {
        return userRepository.existsByEmail(email);
    }

}
