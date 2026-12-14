
package com.socialconnect.socialconnect_api.service;

import com.socialconnect.socialconnect_api.entity.Post;
import com.socialconnect.socialconnect_api.entity.PostComment;
import com.socialconnect.socialconnect_api.repository.PostCommentRepository;
import com.socialconnect.socialconnect_api.repository.PostRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PostCommentService {

    private final PostCommentRepository commentRepository;
    private final PostRepository postRepository;
    private final NotificationService notificationService;

    public PostCommentService(
            PostCommentRepository commentRepository,
            PostRepository postRepository,
            NotificationService notificationService) {

        this.commentRepository = commentRepository;
        this.postRepository = postRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public PostComment addComment(
            Long postId, String userEmail, String content) {

        Post post = postRepository.findById(postId)
                .orElseThrow(() ->
                        new RuntimeException("Post not found!"));

        if (content == null || content.isBlank()) {
            throw new RuntimeException("Comment cannot be empty!");
        }

        PostComment comment = new PostComment();
        comment.setPostId(postId);
        comment.setUserEmail(userEmail);
        comment.setContent(content.trim());

        PostComment savedComment = commentRepository.save(comment);

        notificationService.createNotification(
                post.getAuthorEmail(),
                userEmail,
                "commented on your post.",
                postId
        );

        return savedComment;
    }

    public List<PostComment> getComments(Long postId) {

        if (!postRepository.existsById(postId)) {
            throw new RuntimeException("Post not found!");
        }

        return commentRepository.findByPostIdOrderByCreatedAtDesc(postId);
    }

    @Transactional
    public void deleteComment(Long commentId, String userEmail) {

        PostComment comment = commentRepository.findById(commentId)
                .orElseThrow(() ->
                        new RuntimeException("Comment not found!"));

        if (!comment.getUserEmail().equals(userEmail)) {
            throw new RuntimeException(
                    "You cannot delete another user's comment!");
        }

        commentRepository.delete(comment);
    }
}
