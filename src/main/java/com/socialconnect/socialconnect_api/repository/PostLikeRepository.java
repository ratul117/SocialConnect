
package com.socialconnect.socialconnect_api.repository;

import com.socialconnect.socialconnect_api.entity.PostLike;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PostLikeRepository extends JpaRepository<PostLike, Long> {

    Optional<PostLike> findByPostIdAndUserEmail(Long postId, String userEmail);

    long countByPostId(Long postId);

    boolean existsByPostIdAndUserEmail(Long postId, String userEmail);
}
