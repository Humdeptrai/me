package com.antidev.be.repository;

import com.antidev.be.constant.PostStatus;
import com.antidev.be.entity.Category;
import com.antidev.be.entity.Post;
import com.antidev.be.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface PostRepository extends JpaRepository<Post, UUID> {
    Page<Post> findByStatus(PostStatus status, Pageable pageable);

    Page<Post> findByAuthor(User author, Pageable pageable);

    Page<Post> findByCategory(Category category, Pageable pageable);

    @Query("""
            SELECT p FROM Post p
            WHERE p.status NOT IN (com.antidev.be.constant.PostStatus.HIDDEN, com.antidev.be.constant.PostStatus.DELETED)
            AND (
                LOWER(COALESCE(p.title, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(p.content) LIKE LOWER(CONCAT('%', :keyword, '%'))
            )
            """)
    Page<Post> searchPublicPosts(@Param("keyword") String keyword, Pageable pageable);

    @Query("""
            SELECT p FROM Post p
            WHERE p.status = com.antidev.be.constant.PostStatus.PUBLISHED
            """)
    Page<Post> findPublishedPosts(Pageable pageable);

    @Query("""
            SELECT p FROM Post p
            WHERE p.status = com.antidev.be.constant.PostStatus.PUBLISHED
            AND p.author = :author
            """)
    Page<Post> findPublishedPostsByAuthor(@Param("author") User author, Pageable pageable);

    @Query("""
            SELECT p FROM Post p
            WHERE p.status = com.antidev.be.constant.PostStatus.PUBLISHED
            AND p.category.categoryId = :categoryId
            """)
    Page<Post> findPublishedPostsByCategoryId(@Param("categoryId") UUID categoryId, Pageable pageable);
}


