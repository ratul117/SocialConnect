
package com.socialconnect.socialconnect_api.repository;

import com.socialconnect.socialconnect_api.entity.PostComment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PostCommentRepository extends JpaRepository<PostComment, Long> {

    List<PostComment> findByPostIdOrderByCreatedAtDesc(Long postId);

    List<PostComment> findByUserEmail(String userEmail);
}
