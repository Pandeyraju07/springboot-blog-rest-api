package com.springboot.blog.service;

import com.springboot.blog.dto.ApiResponse;
import com.springboot.blog.dto.CommentReqDto;

public interface CommentService {
    ApiResponse createComment(CommentReqDto dto);

    ApiResponse getCommentById(Long id);

    ApiResponse getCommentsByPostId(Long postId);

    ApiResponse updateComment(Long id, CommentReqDto dto);

    ApiResponse deleteComment(Long id);
}

