// com.fahad.blog.controller.PostController
package com.fahad.blog.controller;

import com.fahad.blog.model.Post;
import com.fahad.blog.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class PostController {

    @NonNull private final PostService postService;

    @PostMapping
    public Post create(@RequestBody Post post) {
        return postService.create(post);
    }

    @GetMapping
    public List<Post> getAll() {
        return postService.getAll();
    }

    @GetMapping("/health")
    public String health() {
        return "OK";
    }
}
