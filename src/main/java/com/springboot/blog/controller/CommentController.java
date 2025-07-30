package com.springboot.blog.controller;

import com.springboot.blog.dto.ApiResponse;
import com.springboot.blog.dto.CommentReqDto;
import com.springboot.blog.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @PostMapping("/create")
    public ApiResponse create(@Valid @RequestBody CommentReqDto dto) {
        return commentService.createComment(dto);
    }

    @GetMapping("/{id}")
    public ApiResponse getById(@PathVariable Long id) {
        return commentService.getCommentById(id);
    }

    @GetMapping("/post/{postId}")
    public ApiResponse getByPostId(@PathVariable Long postId) {
        return commentService.getCommentsByPostId(postId);
    }

    @PutMapping("/update/{id}")
    public ApiResponse update(@PathVariable Long id, @Valid @RequestBody CommentReqDto dto) {
        return commentService.updateComment(id, dto);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/delete/{id}")
    public ApiResponse delete(@PathVariable Long id) {
        return commentService.deleteComment(id);
    }
}
