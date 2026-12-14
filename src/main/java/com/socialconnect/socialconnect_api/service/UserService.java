package com.socialconnect.socialconnect_api.service;

import com.socialconnect.socialconnect_api.entity.User;
import com.socialconnect.socialconnect_api.repository.UserRepository;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;

    private final SecureRandom secureRandom = new SecureRandom();

    private final ConcurrentMap<String, OtpData> otpStorage =
            new ConcurrentHashMap<>();

    private record OtpData(
            String otpHash,
            Instant expiryTime,
            int attempts
    ) {}

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JavaMailSender mailSender) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.mailSender = mailSender;
    }

    // Register User
    public User registerUser(User user) {

        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already exists!");
        }

        user.setPasswordHash(
                passwordEncoder.encode(user.getPasswordHash())
        );

        return userRepository.save(user);
    }

    // Login User
    public User loginUser(String email, String password) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Invalid email or password!")
                );

        if (!passwordEncoder.matches(
                password, user.getPasswordHash())) {

            throw new RuntimeException("Invalid email or password!");
        }

        if (user.isBlocked()) {
            throw new RuntimeException(
                    "Your account has been blocked by Admin!"
            );
        }

        return user;
    }

    // Get User Profile or Search by Email/Username
    public User getUserProfile(String emailOrUsername) {

        if (emailOrUsername == null || emailOrUsername.isBlank()) {
            throw new RuntimeException("User not found!");
        }

        String searchValue = emailOrUsername.trim();

        return userRepository.findByEmail(searchValue)
                .or(() -> userRepository.findByUsernameIgnoreCase(searchValue))
                .orElseThrow(() ->
                        new RuntimeException("User not found!")
                );
    }

    // Update Username
    public User updateUserProfile(String email, String username) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found!")
                );

        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException(
                    "Username cannot be empty!"
            );
        }

        user.setUsername(username.trim());

        return userRepository.save(user);
    }

    // Update Bio
    public User updateBio(String email, String bio) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found!")
                );

        if (bio != null && bio.length() > 500) {
            throw new IllegalArgumentException(
                    "Bio cannot exceed 500 characters!"
            );
        }

        user.setBio(
                bio == null || bio.isBlank() ? null : bio.trim()
        );

        return userRepository.save(user);
    }

    // Update Profile Picture URL
    public User updateProfilePicture(
            String email,
            String profilePictureUrl) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found!")
                );

        user.setProfilePictureUrl(profilePictureUrl);

        return userRepository.save(user);
    }

    // Change Password
    public void changePassword(
            String email,
            String oldPassword,
            String newPassword) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found!")
                );

        if (!passwordEncoder.matches(
                oldPassword, user.getPasswordHash())) {

            throw new RuntimeException("Old password is incorrect!");
        }

        validateNewPassword(newPassword);

        user.setPasswordHash(
                passwordEncoder.encode(newPassword)
        );

        userRepository.save(user);
    }

    // Forgot Password - Send OTP
    public void sendPasswordResetOtp(String email) {

        var optionalUser = userRepository.findByEmail(email);

        if (optionalUser.isEmpty()) {
            return;
        }

        String otp = String.format(
                "%06d",
                secureRandom.nextInt(1_000_000)
        );

        String otpHash = passwordEncoder.encode(otp);

        otpStorage.put(
                email,
                new OtpData(
                        otpHash,
                        Instant.now().plusSeconds(300),
                        0
                )
        );

        try {

            SimpleMailMessage message = new SimpleMailMessage();

            message.setTo(email);
            message.setSubject("SocialConnect - Password Reset OTP");

            message.setText(
                    "Hello,\n\n" +
                    "Your SocialConnect password reset OTP is: " + otp +
                    "\n\nThis OTP will expire in 5 minutes." +
                    "\nDo not share this OTP with anyone." +
                    "\n\nIf you did not request this, please ignore this email."
            );

            mailSender.send(message);

        } catch (Exception e) {

            System.err.println("========== EMAIL SENDING ERROR ==========");
            e.printStackTrace();
            System.err.println("=========================================");

            otpStorage.remove(email);

            throw new RuntimeException(
                    "Unable to send OTP email. Please try again.", e
            );
        }
    }

    // Reset Password Using OTP
    public void resetPassword(
            String email,
            String otp,
            String newPassword) {

        validateNewPassword(newPassword);

        OtpData otpData = otpStorage.get(email);

        if (otpData == null) {
            throw new IllegalArgumentException(
                    "OTP not found. Request a new OTP."
            );
        }

        if (Instant.now().isAfter(otpData.expiryTime())) {

            otpStorage.remove(email);

            throw new IllegalArgumentException(
                    "OTP expired. Request a new OTP."
            );
        }

        if (otpData.attempts() >= 5) {

            otpStorage.remove(email);

            throw new IllegalArgumentException(
                    "Too many incorrect attempts. Request a new OTP."
            );
        }

        if (!passwordEncoder.matches(otp, otpData.otpHash())) {

            otpStorage.put(
                    email,
                    new OtpData(
                            otpData.otpHash(),
                            otpData.expiryTime(),
                            otpData.attempts() + 1
                    )
            );

            throw new IllegalArgumentException("Invalid OTP.");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found.")
                );

        user.setPasswordHash(
                passwordEncoder.encode(newPassword)
        );

        userRepository.save(user);

        otpStorage.remove(email);
    }

    // Password Validation
    private void validateNewPassword(String password) {

        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters."
            );
        }
    }
}