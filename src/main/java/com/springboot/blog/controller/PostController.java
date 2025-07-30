package com.springboot.blog.controller;

import com.springboot.blog.dto.ApiResponse;
import com.springboot.blog.dto.PostReqDto;
import com.springboot.blog.service.PostService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    @PreAuthorize("hasAnyRole('ADMIN', 'AUTHOR')")
    @PostMapping
    public ApiResponse create(@Valid @RequestBody PostReqDto dto) {
        return postService.createPost(dto);
    }

    @GetMapping("/all")
    public ApiResponse getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(defaultValue = "") String keyword
    ) {
        return postService.getAllPosts(page, size, sortBy, sortDir, keyword);
    }

    @GetMapping("/{id}")
    public ApiResponse getById(@PathVariable Long id) {
        return postService.getPostById(id);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'AUTHOR')")
    @PutMapping("/update/{id}")
    public ApiResponse update(@PathVariable Long id, @Valid @RequestBody PostReqDto dto) {
        return postService.updatePost(dto, id);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("delete/{id}")
    public ApiResponse delete(@PathVariable Long id) {
        return postService.deletePostById(id);
    }
}
