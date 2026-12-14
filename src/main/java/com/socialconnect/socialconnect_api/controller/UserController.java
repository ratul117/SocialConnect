package com.socialconnect.socialconnect_api.controller;

import com.socialconnect.socialconnect_api.entity.User;
import com.socialconnect.socialconnect_api.service.UserService;
import com.socialconnect.socialconnect_api.service.JwtService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final JwtService jwtService;

    public UserController(
            UserService userService,
            JwtService jwtService) {

        this.userService = userService;
        this.jwtService = jwtService;
    }

    public record RegisterRequest(
            String username,
            String email,
            String password
    ) {}

    public record LoginRequest(
            String email,
            String password
    ) {}

    public record UpdateProfileRequest(
            String username
    ) {}

    public record UpdateBioRequest(
            String bio
    ) {}

    public record ChangePasswordRequest(
            String oldPassword,
            String newPassword
    ) {}

    public record ForgotPasswordRequest(
            String email
    ) {}

    public record ResetPasswordRequest(
            String email,
            String otp,
            String newPassword
    ) {}

    // Register
    @PostMapping("/register")
    public ResponseEntity<String> register(
            @RequestBody RegisterRequest request) {

        User user = new User();

        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setPasswordHash(request.password());

        try {

            userService.registerUser(user);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body("Registration successful!");

        } catch (RuntimeException e) {

            if ("Email already exists!".equals(e.getMessage())) {
                return ResponseEntity
                        .status(HttpStatus.CONFLICT)
                        .body("Email already exists!");
            }

            throw e;
        }
    }

    // Login
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody LoginRequest request) {

        try {

            User user = userService.loginUser(
                    request.email(),
                    request.password()
            );

            String token = jwtService.generateToken(
                    user.getEmail()
            );

            return ResponseEntity.ok(
                    Map.of(
                            "message", "Login successful!",
                            "token", token,
                            "email", user.getEmail()
                    )
            );

        } catch (RuntimeException e) {

            if ("Invalid email or password!".equals(e.getMessage())) {
                return ResponseEntity
                        .status(HttpStatus.UNAUTHORIZED)
                        .body("Invalid email or password!");
            }

            throw e;
        }
    }

    // Current Authenticated User
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(
            Authentication authentication) {

        return ResponseEntity.ok(
                Map.of(
                        "message", "Authenticated successfully!",
                        "email", authentication.getName()
                )
        );
    }

    // Get Current User Profile
    @GetMapping("/profile")
    public ResponseEntity<?> getUserProfile(
            Authentication authentication) {

        User user = userService.getUserProfile(
                authentication.getName()
        );

        return ResponseEntity.ok(
                Map.of(
                        "id", user.getId(),
                        "username", user.getUsername(),
                        "email", user.getEmail(),
                        "bio", user.getBio() == null ? "" : user.getBio(),
                        "profilePictureUrl",
                        user.getProfilePictureUrl() == null
                                ? ""
                                : user.getProfilePictureUrl()
                )
        );
    }

    // Search User by Email
    @GetMapping("/search")
    public ResponseEntity<?> searchUser(
            @RequestParam String email) {

        try {

            User user = userService.getUserProfile(email.trim());

            return ResponseEntity.ok(
                    Map.of(
                            "id", user.getId(),
                            "username", user.getUsername(),
                            "email", user.getEmail(),
                            "bio", user.getBio() == null
                                    ? "" : user.getBio(),
                            "profilePictureUrl",
                            user.getProfilePictureUrl() == null
                                    ? "" : user.getProfilePictureUrl()
                    )
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "User not found!"));
        }
    }

    // Update Username
    @PutMapping("/profile")
    public ResponseEntity<?> updateUserProfile(
            @RequestBody UpdateProfileRequest request,
            Authentication authentication) {

        try {

            User updatedUser = userService.updateUserProfile(
                    authentication.getName(),
                    request.username()
            );

            return ResponseEntity.ok(
                    Map.of(
                            "message", "Profile updated successfully!",
                            "id", updatedUser.getId(),
                            "username", updatedUser.getUsername(),
                            "email", updatedUser.getEmail(),
                            "bio", updatedUser.getBio() == null
                                    ? "" : updatedUser.getBio(),
                            "profilePictureUrl",
                            updatedUser.getProfilePictureUrl() == null
                                    ? "" : updatedUser.getProfilePictureUrl()
                    )
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(Map.of("message", e.getMessage()));
        }
    }

    // Update Bio
    @PutMapping("/profile/bio")
    public ResponseEntity<?> updateBio(
            @RequestBody UpdateBioRequest request,
            Authentication authentication) {

        try {

            User updatedUser = userService.updateBio(
                    authentication.getName(),
                    request.bio()
            );

            return ResponseEntity.ok(
                    Map.of(
                            "message", "Bio updated successfully!",
                            "bio", updatedUser.getBio() == null
                                    ? "" : updatedUser.getBio()
                    )
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(Map.of("message", e.getMessage()));
        }
    }

    // Change Password
    @PutMapping("/change-password")
    public ResponseEntity<?> changePassword(
            @RequestBody ChangePasswordRequest request,
            Authentication authentication) {

        try {

            userService.changePassword(
                    authentication.getName(),
                    request.oldPassword(),
                    request.newPassword()
            );

            return ResponseEntity.ok(
                    Map.of(
                            "message",
                            "Password changed successfully!"
                    )
            );

        } catch (RuntimeException e) {

            if ("Old password is incorrect!".equals(e.getMessage())
                    || e instanceof IllegalArgumentException) {

                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("message", e.getMessage()));
            }

            throw e;
        }
    }

    // Forgot Password - Send OTP
    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(
            @RequestBody ForgotPasswordRequest request) {

        try {

            userService.sendPasswordResetOtp(request.email());

            return ResponseEntity.ok(
                    Map.of(
                            "message",
                            "If the account exists, a password reset OTP has been sent."
                    )
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", e.getMessage()));
        }
    }

    // Reset Password
    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(
            @RequestBody ResetPasswordRequest request) {

        try {

            userService.resetPassword(
                    request.email(),
                    request.otp(),
                    request.newPassword()
            );

            return ResponseEntity.ok(
                    Map.of(
                            "message",
                            "Password reset successful! You can now login."
                    )
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", e.getMessage()));
        }
    }
}
