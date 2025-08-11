// com.fahad.blog.repository.PostRepository
package com.fahad.blog.repository;

import com.fahad.blog.model.Post;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostRepository extends JpaRepository<Post, Long> {
}
