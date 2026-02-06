package com.bookmyservice.bookmyservice_backend.auth.service;

import com.bookmyservice.bookmyservice_backend.auth.entity.OtpType;
import com.bookmyservice.bookmyservice_backend.auth.entity.OtpVerification;
import com.bookmyservice.bookmyservice_backend.auth.repository.OtpVerificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

@Service
public class OtpService {

    private final OtpVerificationRepository otpRepository;

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    public OtpService(OtpVerificationRepository otpRepository) {
        this.otpRepository = otpRepository;
    }

    // Generate 6-digit OTP
    private String generateOtp() {
        Random random = new Random();
        int otp = 100000 + random.nextInt(900000);
        return String.valueOf(otp);
    }

    public OtpVerification sendOtp(String email) throws Exception {

        // Check existing OTP
        Optional<OtpVerification> existingOtpOpt = otpRepository.findByEmail(email);
        if (existingOtpOpt.isPresent()) {
            OtpVerification existingOtp = existingOtpOpt.get();
            if (existingOtp.getExpiresAt().isAfter(LocalDateTime.now())) {
                throw new Exception("OTP already sent. Please wait 1 minute.");
            } else {
                otpRepository.delete(existingOtp);
            }
        }

        // Generate OTP
        String otp = generateOtp();
        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(2);

        OtpVerification otpVerification = new OtpVerification();
        otpVerification.setEmail(email);
        otpVerification.setOtp(otp);
        otpVerification.setExpiresAt(expiresAt);

        otpRepository.save(otpVerification);

        // SEND EMAIL (REAL SMTP)
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setSubject("Your OTP Code");
        message.setText(
                "Your OTP is: " + otp + "\n\n" +
                        "This OTP is valid for 1 minute.\n\n" +
                        "If you did not request this, please ignore."
        );

        mailSender.send(message);

        System.out.println("OTP email sent to: " + email);

        return otpVerification;
    }


    // Verify OTP
    public boolean verifyOtp(String email, String otp) {

        Optional<OtpVerification> otpOpt = otpRepository.findByEmail(email);

        if (otpOpt.isEmpty()) {
            return false; // No OTP found
        }

        OtpVerification otpVerification = otpOpt.get();

        // Check expiry
        if (otpVerification.getExpiresAt().isBefore(LocalDateTime.now())) {
            otpRepository.delete(otpVerification); // cleanup
            return false;
        }

        // Check OTP match
        if (!otpVerification.getOtp().equals(otp)) {
            return false;
        }

        // OTP is correct → delete OTP
        otpRepository.delete(otpVerification);
        return true;
    }

    // Forget Password
    public OtpVerification sendForgotPasswordOtp(String email) throws Exception {

        // Check if an existing OTP of type FORGOT_PASSWORD exists
        Optional<OtpVerification> existingOtpOpt = otpRepository.findByEmailAndType(email, OtpType.FORGOT_PASSWORD);
        if (existingOtpOpt.isPresent()) {
            OtpVerification existingOtp = existingOtpOpt.get();
            if (existingOtp.getExpiresAt().isAfter(LocalDateTime.now())) {
                throw new Exception("OTP already sent. Please wait 1 minute.");
            } else {
                otpRepository.delete(existingOtp);
            }
        }

        // Generate OTP
        String otp = generateOtp();
        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(1);

        OtpVerification otpVerification = new OtpVerification();
        otpVerification.setEmail(email);
        otpVerification.setOtp(otp);
        otpVerification.setExpiresAt(expiresAt);
        otpVerification.setType(OtpType.FORGOT_PASSWORD); // distinguish from signup OTP

        otpRepository.save(otpVerification);

        // Send OTP email
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setSubject("Your OTP for Password Reset");
        message.setText("Your OTP is: " + otp + "\nThis OTP is valid for 1 minute.");
        mailSender.send(message);

        return otpVerification;
    }
    public boolean verifyForgotPasswordOtp(String email, String otp) {
        Optional<OtpVerification> otpOpt = otpRepository.findByEmailAndType(email, OtpType.FORGOT_PASSWORD);

        if (otpOpt.isEmpty()) return false;

        OtpVerification otpVerification = otpOpt.get();

        if (otpVerification.getExpiresAt().isBefore(LocalDateTime.now())) {
            otpRepository.delete(otpVerification);
            return false;
        }

        if (!otpVerification.getOtp().equals(otp)) return false;

        otpRepository.delete(otpVerification);
        return true;
    }

}
