
package com.socialconnect.socialconnect_api.controller;

import com.socialconnect.socialconnect_api.entity.User;
import com.socialconnect.socialconnect_api.service.UserService;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
public class ProfilePictureController {

    private final UserService userService;

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    private static final Path UPLOAD_DIR =
            Paths.get("uploads", "profile-pictures")
                    .toAbsolutePath()
                    .normalize();

    public ProfilePictureController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping(
            value = "/profile/upload-picture",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<?> uploadProfilePicture(
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {

        try {

            if (file == null || file.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Please select an image."));
            }

            if (file.getSize() > MAX_FILE_SIZE) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Image size cannot exceed 5 MB."));
            }

            String contentType = file.getContentType();

            String extension;

            if ("image/jpeg".equalsIgnoreCase(contentType)) {
                extension = ".jpg";
            } else if ("image/png".equalsIgnoreCase(contentType)) {
                extension = ".png";
            } else if ("image/webp".equalsIgnoreCase(contentType)) {
                extension = ".webp";
            } else {
                return ResponseEntity.badRequest()
                        .body(Map.of(
                                "message",
                                "Only JPG, PNG and WebP images are allowed."
                        ));
            }

            Files.createDirectories(UPLOAD_DIR);

            String filename = UUID.randomUUID() + extension;

            Path targetPath = UPLOAD_DIR.resolve(filename).normalize();

            if (!targetPath.startsWith(UPLOAD_DIR)) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Invalid file path."));
            }

            // Verify actual image format before saving
            byte[] fileBytes = file.getBytes();

            String detectedType = detectImageType(fileBytes);

            if (!contentType.equalsIgnoreCase(detectedType)) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Invalid image file."));
            }

            Files.write(targetPath, fileBytes);

            String imageUrl = "/uploads/profile-pictures/" + filename;

            User updatedUser = userService.updateProfilePicture(
                    authentication.getName(),
                    imageUrl
            );

            return ResponseEntity.ok(
                    Map.of(
                            "message", "Profile picture uploaded successfully!",
                            "profilePictureUrl", updatedUser.getProfilePictureUrl()
                    )
            );

        } catch (IOException e) {

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Unable to upload image."));

        } catch (RuntimeException e) {

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Profile picture update failed."));
        }
    }

    private String detectImageType(byte[] data) {

        if (data.length >= 3
                && (data[0] & 0xFF) == 0xFF
                && (data[1] & 0xFF) == 0xD8
                && (data[2] & 0xFF) == 0xFF) {
            return "image/jpeg";
        }

        if (data.length >= 8
                && (data[0] & 0xFF) == 0x89
                && data[1] == 0x50
                && data[2] == 0x4E
                && data[3] == 0x47
                && data[4] == 0x0D
                && data[5] == 0x0A
                && data[6] == 0x1A
                && data[7] == 0x0A) {
            return "image/png";
        }

        if (data.length >= 12
                && data[0] == 0x52
                && data[1] == 0x49
                && data[2] == 0x46
                && data[3] == 0x46
                && data[8] == 0x57
                && data[9] == 0x45
                && data[10] == 0x42
                && data[11] == 0x50) {
            return "image/webp";
        }

        return "unknown";
    }
}
