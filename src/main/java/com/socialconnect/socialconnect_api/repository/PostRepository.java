
package com.socialconnect.socialconnect_api.repository;

import com.socialconnect.socialconnect_api.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostRepository extends JpaRepository<Post, Long> {
}
