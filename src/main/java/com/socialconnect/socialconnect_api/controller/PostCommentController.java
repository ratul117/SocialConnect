
package com.socialconnect.socialconnect_api.controller;

import com.socialconnect.socialconnect_api.entity.PostComment;
import com.socialconnect.socialconnect_api.service.PostCommentService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/posts")
public class PostCommentController {

    private final PostCommentService commentService;

    public PostCommentController(PostCommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping("/{postId}/comments")
    public ResponseEntity<PostComment> addComment(
            @PathVariable Long postId,
            @RequestBody Map<String, String> request,
            Authentication authentication) {

        PostComment comment = commentService.addComment(
                postId,
                authentication.getName(),
                request.get("content")
        );

        return ResponseEntity.ok(comment);
    }

    @GetMapping("/{postId}/comments")
    public List<PostComment> getComments(
            @PathVariable Long postId) {

        return commentService.getComments(postId);
    }

    @DeleteMapping("/comments/{commentId}")
    public ResponseEntity<Map<String, String>> deleteComment(
            @PathVariable Long commentId,
            Authentication authentication) {

        commentService.deleteComment(
                commentId,
                authentication.getName()
        );

        return ResponseEntity.ok(
                Map.of("message", "Comment deleted successfully!")
        );
    }
}
