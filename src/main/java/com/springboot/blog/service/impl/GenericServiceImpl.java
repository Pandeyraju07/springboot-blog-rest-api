package com.springboot.blog.service.impl;

import com.springboot.blog.dto.*;
import com.springboot.blog.entity.*;
import com.springboot.blog.exception.BadRequestException;
import com.springboot.blog.exception.ResourceNotFoundException;
import com.springboot.blog.repository.CategoryRepository;
import com.springboot.blog.service.GenericService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GenericServiceImpl implements GenericService {

    private final CategoryRepository categoryRepository;

    @Override
    public Post mapToEntity(PostReqDto dto) {
        if (dto.getCategoryId() == null) {
            throw new BadRequestException("Category ID must not be null");
        }
        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", dto.getCategoryId()));

        return Post.builder().id(dto.getId()).title(dto.getTitle())
                .description(dto.getDescription()).content(dto.getContent()).createdBy(dto.getCreatedBy())
                .updatedBy(dto.getUpdatedBy()).isActive(true).category(category).build();
    }

    @Override
    public PostResDto mapToResponse(Post post) {
        return PostResDto.builder().id(post.getId()).title(post.getTitle()).description(post.getDescription())
                .content(post.getContent()).isActive(post.isActive()).status(post.isActive())
                .createdBy(post.getCreatedBy()).updatedBy(post.getUpdatedBy())
                .createdOn(post.getCreatedOn()).updatedOn(post.getUpdatedOn())
                .categoryId(post.getCategory() != null ? post.getCategory().getId() : null)
                .categoryName(post.getCategory() != null ? post.getCategory().getName() : null)
                .build();
    }

    @Override
    public Comment mapToCommentEntity(CommentReqDto dto, Post post) {
        return Comment.builder().name(dto.getName()).email(dto.getEmail())
                .body(dto.getBody()).post(post).isActive(true).createdBy(dto.getCreatedBy())
                .updatedBy(dto.getUpdatedBy()).build();
    }

    @Override
    public CommentResDto mapToCommentDto(Comment comment) {
        return CommentResDto.builder().id(comment.getId()).name(comment.getName())
                .email(comment.getEmail()).body(comment.getBody())
                .postId(comment.getPost().getId()).createdBy(comment.getCreatedBy())
                .updatedBy(comment.getUpdatedBy()).createdOn(comment.getCreatedOn())
                .updatedOn(comment.getUpdatedOn()).isActive(comment.isActive()).build();
    }

    @Override
    public Category toCategoryEntity(CategoryReqDto dto) {
        return Category.builder().id(dto.getId())
                .name(dto.getName()).description(dto.getDescription())
                .createdBy(dto.getCreatedBy()).updatedBy(dto.getUpdatedBy())
                .isActive(true).build();
    }

    @Override
    public CategoryResDto toCategoryDto(Category category) {
        return CategoryResDto.builder().id(category.getId()).name(category.getName())
                .description(category.getDescription()).createdBy(category.getCreatedBy())
                .updatedBy(category.getUpdatedBy()).createdOn(category.getCreatedOn())
                .updatedOn(category.getUpdatedOn()).isActive(category.isActive()).build();
    }

    @Override
    public User mapUserFromDto(UserReqDto dto, Role role) {
        return User.builder().id(dto.getId()).loginId(dto.getLoginId()).email(dto.getEmail())
                .mobile(dto.getMobile()).password(dto.getPassword()).role(role).isActive(true).build();
    }

    @Override
    public UserResDto mapUserToDto(User user) {
        return UserResDto.builder().id(user.getId()).loginId(user.getLoginId())
                .email(user.getEmail()).mobile(user.getMobile()).isActive(user.isActive())
                .createdOn(user.getCreatedOn()).updatedOn(user.getUpdatedOn())
                .roleName(user.getRole() != null ? user.getRole().getName() : null).build();
    }

    @Override
    public Role mapToRoleEntity(RoleReqDto dto) {
        return Role.builder()
                .name(dto.getName()).description(dto.getDescription()).build();
    }

    @Override
    public RoleResDto mapToRoleDto(Role role) {
        return RoleResDto.builder().id(role.getId())
                .name(role.getName()).description(role.getDescription()).build();
    }
}