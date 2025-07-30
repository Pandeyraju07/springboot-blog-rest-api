package com.springboot.blog.service.impl;

import com.springboot.blog.dto.ApiResponse;
import com.springboot.blog.dto.RoleReqDto;
import com.springboot.blog.dto.RoleResDto;
import com.springboot.blog.entity.Role;
import com.springboot.blog.exception.ResourceNotFoundException;
import com.springboot.blog.repository.RoleRepository;
import com.springboot.blog.service.GenericService;
import com.springboot.blog.service.RoleService;
import com.springboot.blog.util.*;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;
    private final GenericService genericService;

    private static final Logger logger = LogManager.getLogger(RoleServiceImpl.class);

    @Override
    public ApiResponse createRole(RoleReqDto dto) {
        try {
            Optional<Role> existing = roleRepository.findByName(dto.getName());
            if (existing.isPresent()) {
                return ApiResponseUtil.conflict("Role already exists with name: " + dto.getName());
            }

            Role role = genericService.mapToRoleEntity(dto);
            roleRepository.save(role);
            return ApiResponseUtil.success("Role created successfully", null);
        } catch (Exception e) {
            UtilServices.programLog(logger, LogTypes.ERROR, "createRole()", PrintTypes.REQUEST, e.toString());
            return ApiResponseUtil.error("Failed to create role: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse getRoleById(Long id) {
        try {
            Role role = roleRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Role", "id", id));
            return ApiResponseUtil.success("Role fetched successfully", genericService.mapToRoleDto(role));
        } catch (Exception e) {
            UtilServices.programLog(logger, LogTypes.ERROR, "getRoleById(" + id + ")", PrintTypes.REQUEST, e.toString());
            return ApiResponseUtil.error("Failed to fetch role: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse getAllRoles() {
        try {
            List<Role> roles = roleRepository.findAll();
            List<RoleResDto> dtos = roles.stream()
                    .map(genericService::mapToRoleDto)
                    .collect(Collectors.toList());
            return ApiResponseUtil.success("Roles fetched successfully", dtos);
        } catch (Exception e) {
            UtilServices.programLog(logger, LogTypes.ERROR, "getAllRoles()", PrintTypes.REQUEST, e.toString());
            return ApiResponseUtil.error("Failed to fetch roles: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse updateRole(Long id, RoleReqDto dto) {
        try {
            Role role = roleRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Role", "id", id));

            role.setName(dto.getName());
            role.setDescription(dto.getDescription());
            roleRepository.save(role);

            return ApiResponseUtil.success("Role updated successfully", null);
        } catch (Exception e) {
            UtilServices.programLog(logger, LogTypes.ERROR, "updateRole(" + id + ")", PrintTypes.REQUEST, e.toString());
            return ApiResponseUtil.error("Failed to update role: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse deleteRole(Long id) {
        try {
            Role role = roleRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Role", "id", id));
            roleRepository.delete(role);
            return ApiResponseUtil.success("Role deleted successfully", null);
        } catch (Exception e) {
            UtilServices.programLog(logger, LogTypes.ERROR, "deleteRole(" + id + ")", PrintTypes.REQUEST, e.toString());
            return ApiResponseUtil.error("Failed to delete role: " + e.getMessage());
        }
    }
}
