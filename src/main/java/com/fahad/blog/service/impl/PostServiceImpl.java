package com.fahad.blog.service.impl;

import com.fahad.blog.model.Post;
import com.fahad.blog.repository.PostRepository;
import com.fahad.blog.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class PostServiceImpl implements PostService {

    @NonNull private final PostRepository repository;

    public Post create(Post post) {
        return repository.save(post);
    }

    public List<Post> getAll() {
        return repository.findAll();
    }
}
