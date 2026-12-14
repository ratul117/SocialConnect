
package com.socialconnect.socialconnect_api.controller;

import com.socialconnect.socialconnect_api.entity.Post;
import com.socialconnect.socialconnect_api.service.PostService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    // Create Post
    @PostMapping
    public ResponseEntity<Post> createPost(
            @RequestBody Map<String, String> request,
            Authentication authentication) {

        String content = request.get("content");

        if (content == null || content.isBlank()) {
            throw new RuntimeException("Post content cannot be empty!");
        }

        Post post = postService.createPost(
            content,
            authentication.getName()
        );

        return ResponseEntity.ok(post);
    }

    // Get All Posts
    @GetMapping
    public List<Post> getAllPosts() {
        return postService.getAllPosts();
    }

    // Get Post By ID
    @GetMapping("/{id}")
    public Post getPostById(@PathVariable Long id) {
        return postService.getPostById(id);
    }

    // Update Post
    @PutMapping("/{id}")
    public Post updatePost(
            @PathVariable Long id,
            @RequestBody Map<String, String> request,
            Authentication authentication) {

        String content = request.get("content");

        if (content == null || content.isBlank()) {
            throw new RuntimeException("Post content cannot be empty!");
        }

        return postService.updatePost(
            id,
            content,
            authentication.getName()
        );
    }

    // Delete Post
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deletePost(
            @PathVariable Long id,
            Authentication authentication) {

        postService.deletePost(
            id,
            authentication.getName()
        );

        return ResponseEntity.ok(
            Map.of("message", "Post deleted successfully!")
        );
    }
}
