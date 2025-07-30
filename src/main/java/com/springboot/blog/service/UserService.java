package com.springboot.blog.service;

import com.springboot.blog.dto.ApiResponse;
import com.springboot.blog.dto.UserReqDto;

public interface UserService {

    ApiResponse registerUser(UserReqDto dto);

    ApiResponse getUserById(Long id);

    ApiResponse getAllUsers();

    ApiResponse updateUser(Long id, UserReqDto dto);

    ApiResponse deleteUser(Long id);
}
