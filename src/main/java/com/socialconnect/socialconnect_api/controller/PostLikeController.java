
package com.socialconnect.socialconnect_api.controller;

import com.socialconnect.socialconnect_api.service.PostLikeService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/posts")
public class PostLikeController {

    private final PostLikeService postLikeService;

    public PostLikeController(PostLikeService postLikeService) {
        this.postLikeService = postLikeService;
    }

    @PostMapping("/{postId}/like")
    public ResponseEntity<Map<String, String>> likePost(
            @PathVariable Long postId,
            Authentication authentication) {

        String message = postLikeService.likePost(
                postId, authentication.getName());

        return ResponseEntity.ok(Map.of("message", message));
    }

    @DeleteMapping("/{postId}/like")
    public ResponseEntity<Map<String, String>> unlikePost(
            @PathVariable Long postId,
            Authentication authentication) {

        String message = postLikeService.unlikePost(
                postId, authentication.getName());

        return ResponseEntity.ok(Map.of("message", message));
    }

    @GetMapping("/{postId}/likes/count")
    public ResponseEntity<Map<String, Long>> getLikeCount(
            @PathVariable Long postId) {

        long count = postLikeService.getLikeCount(postId);

        return ResponseEntity.ok(Map.of("likeCount", count));
    }
}
