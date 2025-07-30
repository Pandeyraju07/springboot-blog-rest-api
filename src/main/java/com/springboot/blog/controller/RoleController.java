package com.springboot.blog.controller;

import com.springboot.blog.dto.ApiResponse;
import com.springboot.blog.dto.RoleReqDto;
import com.springboot.blog.service.RoleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/roles")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/all")
    public ApiResponse create(@Valid @RequestBody RoleReqDto dto) {
        return roleService.createRole(dto);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ApiResponse getAll() {
        return roleService.getAllRoles();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    public ApiResponse getById(@PathVariable Long id) {
        return roleService.getRoleById(id);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/update/{id}")
    public ApiResponse update(@PathVariable Long id, @Valid @RequestBody RoleReqDto dto) {
        return roleService.updateRole(id, dto);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/delete/{id}")
    public ApiResponse delete(@PathVariable Long id) {
        return roleService.deleteRole(id);
    }
}
