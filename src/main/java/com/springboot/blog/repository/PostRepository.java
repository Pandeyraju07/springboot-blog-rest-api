package com.springboot.blog.repository;

import com.springboot.blog.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostRepository extends JpaRepository<Post, Long> {
    Page<Post> findByIsActiveTrue(Pageable pageable);

    Page<Post> findByTitleContainingIgnoreCaseAndIsActiveTrue(String title, Pageable pageable);
}
