package com.socialconnect.socialconnect_api.controller;

import com.socialconnect.socialconnect_api.entity.Follow;
import com.socialconnect.socialconnect_api.service.FollowService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class FollowController {

    private final FollowService followService;

    public FollowController(FollowService followService) {
        this.followService = followService;
    }

    @PostMapping("/{email}/follow")
    public ResponseEntity<?> followUser(
            @PathVariable String email,
            Authentication authentication) {

        String currentUser = authentication.getName();

        try {
            String result = followService.followUser(currentUser, email);

            return ResponseEntity.ok(
                    Map.of("message", result, "following", true)
            );
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", e.getMessage())
            );
        }
    }

    @DeleteMapping("/{email}/follow")
    public ResponseEntity<?> unfollowUser(
            @PathVariable String email,
            Authentication authentication) {

        String currentUser = authentication.getName();

        try {
            String result = followService.unfollowUser(currentUser, email);

            return ResponseEntity.ok(
                    Map.of("message", result, "following", false)
            );
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", e.getMessage())
            );
        }
    }

    @GetMapping("/{email}/follow/status")
    public ResponseEntity<?> getFollowStatus(
            @PathVariable String email,
            Authentication authentication) {

        String currentUser = authentication.getName();

        boolean following = followService.isFollowing(
                currentUser,
                email
        );

        return ResponseEntity.ok(
                Map.of("following", following)
        );
    }

    @GetMapping("/{email}/followers")
    public ResponseEntity<List<Follow>> getFollowers(
            @PathVariable String email) {

        return ResponseEntity.ok(followService.getFollowers(email));
    }

    @GetMapping("/{email}/following")
    public ResponseEntity<List<Follow>> getFollowing(
            @PathVariable String email) {

        return ResponseEntity.ok(followService.getFollowing(email));
    }

    @GetMapping("/{email}/followers/count")
    public ResponseEntity<?> getFollowersCount(
            @PathVariable String email) {

        return ResponseEntity.ok(
                Map.of("followersCount",
                        followService.getFollowersCount(email))
        );
    }

    @GetMapping("/{email}/following/count")
    public ResponseEntity<?> getFollowingCount(
            @PathVariable String email) {

        return ResponseEntity.ok(
                Map.of("followingCount",
                        followService.getFollowingCount(email))
        );
    }
}