package com.springboot.blog.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoleReqDto {

    private Long id;

    @NotBlank(message = "Role name is required")
    private String name;

    private String description;

    private Long createdBy;

    private Long updatedBy;
}
