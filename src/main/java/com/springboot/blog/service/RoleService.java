package com.springboot.blog.service;

import com.springboot.blog.dto.ApiResponse;
import com.springboot.blog.dto.RoleReqDto;

public interface RoleService {

    ApiResponse createRole(RoleReqDto dto);

    ApiResponse getRoleById(Long id);

    ApiResponse getAllRoles();

    ApiResponse updateRole(Long id, RoleReqDto dto);

    ApiResponse deleteRole(Long id);
}
