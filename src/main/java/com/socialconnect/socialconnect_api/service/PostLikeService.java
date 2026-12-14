
package com.socialconnect.socialconnect_api.service;

import com.socialconnect.socialconnect_api.entity.Post;
import com.socialconnect.socialconnect_api.entity.PostLike;
import com.socialconnect.socialconnect_api.repository.PostLikeRepository;
import com.socialconnect.socialconnect_api.repository.PostRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PostLikeService {

    private final PostLikeRepository postLikeRepository;
    private final PostRepository postRepository;
    private final NotificationService notificationService;

    public PostLikeService(
            PostLikeRepository postLikeRepository,
            PostRepository postRepository,
            NotificationService notificationService) {

        this.postLikeRepository = postLikeRepository;
        this.postRepository = postRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public String likePost(Long postId, String userEmail) {

        Post post = postRepository.findById(postId)
                .orElseThrow(() ->
                        new RuntimeException("Post not found!"));

        if (postLikeRepository.existsByPostIdAndUserEmail(postId, userEmail)) {
            return "You already liked this post!";
        }

        PostLike postLike = new PostLike();
        postLike.setPostId(postId);
        postLike.setUserEmail(userEmail);

        postLikeRepository.save(postLike);

        notificationService.createNotification(
                post.getAuthorEmail(),
                userEmail,
                "liked your post.",
                postId
        );

        return "Post liked successfully!";
    }

    @Transactional
    public String unlikePost(Long postId, String userEmail) {

        PostLike postLike = postLikeRepository
                .findByPostIdAndUserEmail(postId, userEmail)
                .orElseThrow(() ->
                        new RuntimeException("Like not found!"));

        postLikeRepository.delete(postLike);

        return "Post unliked successfully!";
    }

    public long getLikeCount(Long postId) {

        if (!postRepository.existsById(postId)) {
            throw new RuntimeException("Post not found!");
        }

        return postLikeRepository.countByPostId(postId);
    }
}
