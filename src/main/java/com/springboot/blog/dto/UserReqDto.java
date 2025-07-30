package com.springboot.blog.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserReqDto {

    private Long id;

    @NotBlank(message = "Login ID is required")
    private String loginId;

    private String password;

    @Email
    @NotBlank
    private String email;

    @NotBlank
    private String mobile;

    @NotBlank(message = "Role name is required")
    private String roleName;
}
