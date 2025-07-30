package com.springboot.blog.service.impl;

import com.springboot.blog.dto.*;
import com.springboot.blog.entity.*;
import com.springboot.blog.exception.ResourceNotFoundException;
import com.springboot.blog.repository.*;
import com.springboot.blog.service.*;
import com.springboot.blog.util.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final GenericService genericService;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenRepository refreshTokenRepository;

    private static final Logger logger = LogManager.getLogger(UserServiceImpl.class);

    @Override
    public ApiResponse registerUser(UserReqDto dto) {
        try {
            if (userRepository.existsByEmail(dto.getEmail())) {
                return ApiResponseUtil.conflict("Email already exists");
            }
            if (userRepository.existsByMobile(dto.getMobile())) {
                return ApiResponseUtil.conflict("Mobile number already exists");
            }

            Role role = roleRepository.findByName(dto.getRoleName())
                    .orElseThrow(() -> new ResourceNotFoundException("Role", "name", dto.getRoleName()));

            User user = genericService.mapUserFromDto(dto, role);
            user.setPassword(passwordEncoder.encode(dto.getPassword()));

            User savedUser = userRepository.save(user);
            return ApiResponseUtil.success("User registered successfully", genericService.mapUserToDto(savedUser));
        } catch (Exception e) {
            UtilServices.programLog(logger, LogTypes.ERROR, "registerUser()", PrintTypes.REQUEST, e.toString());
            return ApiResponseUtil.error("Failed to register user: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse getUserById(Long id) {
        try {
            User user = userRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
            return ApiResponseUtil.success("User found", genericService.mapUserToDto(user));
        } catch (Exception e) {
            UtilServices.programLog(logger, LogTypes.ERROR, "getUserById(" + id + ")", PrintTypes.REQUEST, e.toString());
            return ApiResponseUtil.error("Failed to fetch user: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse getAllUsers() {
        try {
            List<User> users = userRepository.findAll();
            List<UserResDto> dtos = users.stream().map(genericService::mapUserToDto).toList();
            return ApiResponseUtil.success("All users retrieved", dtos);
        } catch (Exception e) {
            UtilServices.programLog(logger, LogTypes.ERROR, "getAllUsers()", PrintTypes.REQUEST, e.toString());
            return ApiResponseUtil.error("Failed to fetch users: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse updateUser(Long id, UserReqDto dto) {
        try {
            User user = userRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

            Role role = roleRepository.findByName(dto.getRoleName())
                    .orElseThrow(() -> new ResourceNotFoundException("Role", "name", dto.getRoleName()));

            user.setLoginId(dto.getLoginId());
            user.setEmail(dto.getEmail());
            user.setMobile(dto.getMobile());
            user.setRole(role);

            if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
                user.setPassword(passwordEncoder.encode(dto.getPassword()));
            }

            User updatedUser = userRepository.save(user);
            return ApiResponseUtil.success("User updated successfully", genericService.mapUserToDto(updatedUser));
        } catch (Exception e) {
            UtilServices.programLog(logger, LogTypes.ERROR, "updateUser(" + id + ")", PrintTypes.REQUEST, e.toString());
            return ApiResponseUtil.error("Failed to update user: " + e.getMessage());
        }
    }

    @Transactional
    @Override
    public ApiResponse deleteUser(Long id) {
        try {
            User user = userRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

            user.setActive(false);
            user.setDeletedAt(new Date());
            user.setDeletedBy(SecurityUtils.getCurrentUsername());

            userRepository.save(user);

            refreshTokenRepository.deleteByUserId(id);

            return ApiResponseUtil.success("User soft-deleted and tokens revoked successfully", null);
        } catch (Exception e) {
            UtilServices.programLog(logger, LogTypes.ERROR, "deleteUser(" + id + ")", PrintTypes.REQUEST, e.toString());
            return ApiResponseUtil.error("Failed to delete user: " + e.getMessage());
        }
    }

}
