package com.socialconnect.socialconnect_api.repository;

import com.socialconnect.socialconnect_api.entity.Follow;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FollowRepository extends JpaRepository<Follow, Long> {

    Optional<Follow> findByFollowerEmailAndFollowingEmail(
            String followerEmail, String followingEmail);

    boolean existsByFollowerEmailAndFollowingEmail(
            String followerEmail, String followingEmail);

    List<Follow> findByFollowingEmail(String followingEmail);

    List<Follow> findByFollowerEmail(String followerEmail);

    long countByFollowingEmail(String followingEmail);

    long countByFollowerEmail(String followerEmail);
}