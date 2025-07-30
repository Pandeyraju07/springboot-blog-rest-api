package com.springboot.blog.service;

import com.springboot.blog.dto.*;
import com.springboot.blog.entity.*;

public interface GenericService {

    Post mapToEntity(PostReqDto dto);

    PostResDto mapToResponse(Post post);

    Comment mapToCommentEntity(CommentReqDto dto, Post post);

    CommentResDto mapToCommentDto(Comment comment);

    Category toCategoryEntity(CategoryReqDto dto);

    CategoryResDto toCategoryDto(Category category);

    User mapUserFromDto(UserReqDto dto, Role role);

    UserResDto mapUserToDto(User user);

    Role mapToRoleEntity(RoleReqDto dto);

    RoleResDto mapToRoleDto(Role role);
}