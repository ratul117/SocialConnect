package com.socialconnect.socialconnect_api.service;

import com.socialconnect.socialconnect_api.entity.Follow;
import com.socialconnect.socialconnect_api.repository.FollowRepository;
import com.socialconnect.socialconnect_api.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class FollowService {

    private final FollowRepository followRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public FollowService(
            FollowRepository followRepository,
            UserRepository userRepository,
            NotificationService notificationService) {

        this.followRepository = followRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    private String normalizeEmail(String email) {

        if (email == null || email.isBlank()) {
            throw new RuntimeException("Email cannot be empty!");
        }

        return email.trim().toLowerCase(Locale.ROOT);
    }

    @Transactional
    public String followUser(
            String followerEmail,
            String followingEmail) {

        followerEmail = normalizeEmail(followerEmail);
        followingEmail = normalizeEmail(followingEmail);

        if (followerEmail.equals(followingEmail)) {
            throw new RuntimeException("You cannot follow yourself!");
        }

        if (!userRepository.existsByEmail(followerEmail)) {
            throw new RuntimeException("Your account was not found!");
        }

        if (!userRepository.existsByEmail(followingEmail)) {
            throw new RuntimeException("User not found! Please check the email address.");
        }

        if (followRepository.existsByFollowerEmailAndFollowingEmail(
                followerEmail, followingEmail)) {

            return "You are already following this user!";
        }

        Follow follow = new Follow();

        follow.setFollowerEmail(followerEmail);
        follow.setFollowingEmail(followingEmail);

        followRepository.save(follow);

        notificationService.createNotification(
                followingEmail,
                followerEmail,
                "started following you.",
                null
        );

        return "User followed successfully!";
    }

    @Transactional
    public String unfollowUser(
            String followerEmail,
            String followingEmail) {

        followerEmail = normalizeEmail(followerEmail);
        followingEmail = normalizeEmail(followingEmail);

        Follow follow = followRepository
                .findByFollowerEmailAndFollowingEmail(
                        followerEmail,
                        followingEmail
                )
                .orElseThrow(() ->
                        new RuntimeException(
                                "You are not following this user!"
                        )
                );

        followRepository.delete(follow);

        return "User unfollowed successfully!";
    }

    public List<Follow> getFollowers(String email) {

        return followRepository.findByFollowingEmail(
                normalizeEmail(email)
        );
    }

    public List<Follow> getFollowing(String email) {

        return followRepository.findByFollowerEmail(
                normalizeEmail(email)
        );
    }

    public long getFollowersCount(String email) {

        return followRepository.countByFollowingEmail(
                normalizeEmail(email)
        );
    }

    public long getFollowingCount(String email) {

        return followRepository.countByFollowerEmail(
                normalizeEmail(email)
        );
    }

    public boolean isFollowing(
            String followerEmail,
            String followingEmail) {

        followerEmail = normalizeEmail(followerEmail);
        followingEmail = normalizeEmail(followingEmail);

        return followRepository.existsByFollowerEmailAndFollowingEmail(
                followerEmail,
                followingEmail
        );
    }
}