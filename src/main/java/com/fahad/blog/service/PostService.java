package com.fahad.blog.service;

import com.fahad.blog.model.Post;

import java.util.List;

public interface PostService {

    Post create(Post post);

    List<Post> getAll();
}
