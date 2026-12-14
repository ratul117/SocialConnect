
package com.socialconnect.socialconnect_api.service;

import com.socialconnect.socialconnect_api.entity.Post;
import com.socialconnect.socialconnect_api.repository.PostRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PostService {

    private final PostRepository postRepository;

    public PostService(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    // Create Post
    public Post createPost(String content, String authorEmail) {

        Post post = new Post();
        post.setContent(content);
        post.setAuthorEmail(authorEmail);

        return postRepository.save(post);
    }

    // Get All Posts
    public List<Post> getAllPosts() {
        return postRepository.findAll();
    }

    // Get Post By ID
    public Post getPostById(Long id) {
        return postRepository.findById(id)
            .orElseThrow(() ->
                new RuntimeException("Post not found!")
            );
    }

    // Update Post
    public Post updatePost(Long id, String content, String authorEmail) {

        Post post = getPostById(id);

        if (!post.getAuthorEmail().equals(authorEmail)) {
            throw new RuntimeException("You cannot update another user's post!");
        }

        post.setContent(content);

        return postRepository.save(post);
    }

    // Delete Post
    public void deletePost(Long id, String authorEmail) {

        Post post = getPostById(id);

        if (!post.getAuthorEmail().equals(authorEmail)) {
            throw new RuntimeException("You cannot delete another user's post!");
        }

        postRepository.delete(post);
    }
}

