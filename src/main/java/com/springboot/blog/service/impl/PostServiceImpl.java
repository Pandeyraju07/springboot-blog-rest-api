package com.springboot.blog.service.impl;

import com.springboot.blog.dto.*;
import com.springboot.blog.entity.*;
import com.springboot.blog.exception.ResourceNotFoundException;
import com.springboot.blog.repository.*;
import com.springboot.blog.service.*;
import com.springboot.blog.util.*;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {
    private final PostRepository postRepository;
    private final GenericService genericService;
    private static final Logger logger = LogManager.getLogger(PostServiceImpl.class);

    @Override
    public ApiResponse createPost(PostReqDto dto) {
        try {
            Post post = genericService.mapToEntity(dto);
            postRepository.save(post);
            return ApiResponseUtil.success("Post created successfully", null);
        } catch (Exception e) {
            UtilServices.programLog(logger, LogTypes.ERROR, "createPost()", PrintTypes.REQUEST, e.toString());
            return ApiResponseUtil.failure(CustomResponseStatusCode.INTERNAL_SERVER_ERROR, "Failed to create post: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse getAllPosts(int page, int size, String sortBy, String sortDir, String keyword) {
        try {
            Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
            Pageable pageable = PageRequest.of(page, size, sort);
            Page<Post> postPage = (keyword != null && !keyword.isBlank()) ?
                    postRepository.findByTitleContainingIgnoreCaseAndIsActiveTrue(keyword, pageable) :
                    postRepository.findByIsActiveTrue(pageable);
            List<PostResDto> dtos = postPage.getContent().stream().map(genericService::mapToResponse).collect(Collectors.toList());
            PaginationResponse pagination = new PaginationResponse(dtos, postPage.getNumber(), postPage.getSize(), postPage.getTotalElements(), postPage.getTotalPages(), postPage.isLast());
            return ApiResponseUtil.success("Posts fetched", pagination);
        } catch (Exception e) {
            UtilServices.programLog(logger, LogTypes.ERROR, "getAllPosts()", PrintTypes.REQUEST, e.toString());
            return ApiResponseUtil.failure(CustomResponseStatusCode.INTERNAL_SERVER_ERROR, "Failed to fetch posts: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse getPostById(Long id) {
        try {
            Post post = postRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Post", "id", id));
            return ApiResponseUtil.success("Post fetched successfully", genericService.mapToResponse(post));
        } catch (Exception e) {
            UtilServices.programLog(logger, LogTypes.ERROR, "getPostById(" + id + ")", PrintTypes.REQUEST, e.toString());
            return ApiResponseUtil.failure(CustomResponseStatusCode.INTERNAL_SERVER_ERROR, "Failed to fetch post: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse updatePost(PostReqDto dto, Long id) {
        try {
            Post post = postRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Post", "id", id));
            post.setTitle(dto.getTitle());
            post.setDescription(dto.getDescription());
            post.setContent(dto.getContent());
            post.setUpdatedBy(dto.getUpdatedBy());
            postRepository.save(post);
            return ApiResponseUtil.success("Post updated successfully", null);
        } catch (Exception e) {
            UtilServices.programLog(logger, LogTypes.ERROR, "updatePost(" + id + ")", PrintTypes.REQUEST, e.toString());
            return ApiResponseUtil.failure(CustomResponseStatusCode.INTERNAL_SERVER_ERROR, "Failed to update post: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse deletePostById(Long id) {
        try {
            Post post = postRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Post", "id", id));
            post.setActive(false);
            postRepository.save(post);
            return ApiResponseUtil.success("Post deleted successfully", null);
        } catch (Exception e) {
            UtilServices.programLog(logger, LogTypes.ERROR, "deletePostById(" + id + ")", PrintTypes.REQUEST, e.toString());
            return ApiResponseUtil.failure(CustomResponseStatusCode.INTERNAL_SERVER_ERROR, "Failed to delete post: " + e.getMessage());
        }
    }
}