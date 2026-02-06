package com.bookmyservice.bookmyservice_backend.auth.controller;

import com.bookmyservice.bookmyservice_backend.auth.dto.*;
import com.bookmyservice.bookmyservice_backend.auth.entity.Role;
import com.bookmyservice.bookmyservice_backend.auth.entity.ServiceType;
import com.bookmyservice.bookmyservice_backend.auth.entity.User;
import com.bookmyservice.bookmyservice_backend.auth.jwt.JwtUtil;
import com.bookmyservice.bookmyservice_backend.auth.repository.ServiceTypeRepository;
import com.bookmyservice.bookmyservice_backend.auth.service.AuthService;
import com.bookmyservice.bookmyservice_backend.auth.service.OtpService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final OtpService otpService;

    @Autowired
    public AuthController(AuthService authService, OtpService otpService) {
        this.authService = authService;
        this.otpService = otpService;
    }

    @Autowired
    private ServiceTypeRepository serviceTypeRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @GetMapping("/test")
    public ResponseEntity<String> test() {
        System.out.println("Test endpoint hit!"); // logs in IntelliJ
        return ResponseEntity.ok("Backend is working!");
    }

    @GetMapping("/service-types")
    public List<ServiceType> getServiceTypes() {
        return serviceTypeRepository.findByActiveTrue();
    }

    // Check if email exists
    @PostMapping("/check-email")
    public ApiResponse checkEmail(@RequestBody EmailRequest request) {
        try {
            boolean exists = authService.emailExists(request.getEmail());
            if (exists) {
                return new ApiResponse(false, "User already registered");
            }
            return new ApiResponse(true, "Email available");
        } catch (Exception e) {
            return new ApiResponse(false, "Error: " + e.getMessage());
        }
    }

    // Send OTP
    @PostMapping("/send-otp")
    public ApiResponse sendOtp(@RequestBody EmailRequest request) {
        try {
            otpService.sendOtp(request.getEmail());
            return new ApiResponse(true, "OTP sent successfully");
        } catch (Exception e) {
            return new ApiResponse(false, e.getMessage());
        }
    }

    // Signup (with OTP verification)
    @PostMapping("/signup")
    public ApiResponse signup(@RequestBody SignupRequest request) {
        try {
            Role role = Role.valueOf(request.getRole());
            String result = authService.signup(
                    request.getName(),
                    request.getEmail(),
                    request.getContactNumber(),
                    request.getPassword(),
                    role,
                    request.getState(),
                    request.getCity(),
                    request.getServiceType(),
                    request.getOtp()
            );

            boolean success = result.equals("Signup successful");
            return new ApiResponse(success, result);

        } catch (IllegalArgumentException e) {
            return new ApiResponse(false, "Invalid role");
        } catch (Exception e) {
            return new ApiResponse(false, e.getMessage());
        }
    }


    // Login
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            Role role = Role.valueOf(request.getRole());

            User user = authService.login(
                    request.getEmail(),
                    request.getPassword(),
                    role
            );

            // Generate JWT
            String token = jwtUtil.generateToken(user);

            AuthResponse response = new AuthResponse(
                    user.getId(),
                    user.getName(),
                    user.getEmail(),
                    user.getRole().name(),
                    user.getContactNumber(),
                    user.getState(),
                    user.getCity()
            );

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Login successful",
                    "token", token,
                    "user", response
            ));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Invalid role"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }

    // Send OTP for Forgot Password
    @PostMapping("/send-forgot-password-otp")
    public ResponseEntity<?> sendForgotPasswordOtp(@RequestBody Map<String, String> req) {
        String email = req.get("email");

        try {
            otpService.sendForgotPasswordOtp(email); // Service handles OTP creation & email sending
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "OTP sent successfully to " + email
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }

    // Reset Password
    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> req) throws Exception {
        String email = req.get("email");
        String otp = req.get("otp");
        String newPassword = req.get("newPassword");

        if (!otpService.verifyForgotPasswordOtp(email, otp)) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Invalid or expired OTP."
            ));
        }

        // Call your AuthService instance (non-static)
        authService.updatePassword(email, newPassword); // internally hashes password

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Password reset successfully."
        ));
    }

}
