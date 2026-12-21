package com.utkalcampus.backend.repository;

import com.utkalcampus.backend.entity.Post;
import com.utkalcampus.backend.entity.PostCategory;
import com.utkalcampus.backend.entity.PostVisibility;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PostRepository extends JpaRepository<Post, Long> {

    @Query("""
        SELECT p FROM Post p
        WHERE p.visibility = :visibility
          AND (:department IS NULL OR p.department = :department)
          AND (:category IS NULL OR p.category = :category)
        ORDER BY p.createdAt DESC
    """)
    List<Post> findFeedPosts(
            @Param("visibility") PostVisibility visibility,
            @Param("department") String department,
            @Param("category") PostCategory category
    );
    List<Post> findByAuthorIdOrderByCreatedAtDesc(Long authorId);
}
