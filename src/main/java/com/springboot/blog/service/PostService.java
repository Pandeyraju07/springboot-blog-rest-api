package com.springboot.blog.service;

import com.springboot.blog.dto.ApiResponse;
import com.springboot.blog.dto.PostReqDto;

public interface PostService {

    ApiResponse createPost(PostReqDto dto);

    ApiResponse getAllPosts(int page, int size, String sortBy, String sortDir, String keyword);

    ApiResponse getPostById(Long id);

    ApiResponse updatePost(PostReqDto dto, Long id);

    ApiResponse deletePostById(Long id);
}
