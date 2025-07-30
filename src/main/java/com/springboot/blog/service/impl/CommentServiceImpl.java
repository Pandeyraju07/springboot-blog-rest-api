package com.springboot.blog.service.impl;

import com.springboot.blog.dto.ApiResponse;
import com.springboot.blog.dto.CommentReqDto;
import com.springboot.blog.dto.CommentResDto;
import com.springboot.blog.entity.Comment;
import com.springboot.blog.entity.Post;
import com.springboot.blog.exception.ResourceNotFoundException;
import com.springboot.blog.repository.CommentRepository;
import com.springboot.blog.repository.PostRepository;
import com.springboot.blog.service.CommentService;
import com.springboot.blog.service.GenericService;
import com.springboot.blog.util.ApiResponseUtil;
import com.springboot.blog.util.LogTypes;
import com.springboot.blog.util.PrintTypes;
import com.springboot.blog.util.UtilServices;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final GenericService genericService;

    private static final Logger logger = LogManager.getLogger(CommentServiceImpl.class);

    @Override
    public ApiResponse createComment(CommentReqDto dto) {
        try {
            Post post = postRepository.findById(dto.getPostId())
                    .orElseThrow(() -> new ResourceNotFoundException("Post", "id", dto.getPostId()));
            Comment comment = genericService.mapToCommentEntity(dto, post);
            commentRepository.save(comment);

            return ApiResponseUtil.success("Comment created successfully", null);
        } catch (Exception e) {
            UtilServices.programLog(logger, LogTypes.ERROR, "createComment()", PrintTypes.REQUEST, e.toString());
            return ApiResponseUtil.error("Error creating comment: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse getCommentById(Long id) {
        try {
            Comment comment = commentRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Comment", "id", id));
            return ApiResponseUtil.success("Comment found", genericService.mapToCommentDto(comment));
        } catch (Exception e) {
            UtilServices.programLog(logger, LogTypes.ERROR, "getCommentById()", PrintTypes.REQUEST, e.toString());
            return ApiResponseUtil.error("Error retrieving comment: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse getCommentsByPostId(Long postId) {
        try {
            List<Comment> comments = commentRepository.findByPostIdAndIsActiveTrue(postId);
            List<CommentResDto> dtos = comments.stream()
                    .map(genericService::mapToCommentDto).collect(Collectors.toList());
            return ApiResponseUtil.success("Comments retrieved", dtos);
        } catch (Exception e) {
            UtilServices.programLog(logger, LogTypes.ERROR, "getCommentsByPostId()", PrintTypes.REQUEST, e.toString());
            return ApiResponseUtil.error("Error retrieving comments: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse updateComment(Long id, CommentReqDto dto) {
        try {
            Comment comment = commentRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Comment", "id", id));

            comment.setName(dto.getName());
            comment.setEmail(dto.getEmail());
            comment.setBody(dto.getBody());
            comment.setUpdatedBy(dto.getUpdatedBy());
            commentRepository.save(comment);

            return ApiResponseUtil.success("Comment updated", null);
        } catch (Exception e) {
            UtilServices.programLog(logger, LogTypes.ERROR, "updateComment()", PrintTypes.REQUEST, e.toString());
            return ApiResponseUtil.error("Error updating comment: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse deleteComment(Long id) {
        try {
            Comment comment = commentRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Comment", "id", id));
            comment.setActive(false);
            commentRepository.save(comment);

            return ApiResponseUtil.success("Comment deleted successfully", null);
        } catch (Exception e) {
            UtilServices.programLog(logger, LogTypes.ERROR, "deleteComment()", PrintTypes.REQUEST, e.toString());
            return ApiResponseUtil.error("Error deleting comment: " + e.getMessage());
        }
    }
}
