package com.springboot.blog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategoryReqDto {

    private Long id;

    @NotBlank(message = "Category name is required")
    private String name;

    @NotBlank(message = "Category description is required")
    private String description;

    @NotNull(message = "CreatedBy is required")
    private Long createdBy;

    @NotNull(message = "UpdatedBy is required")
    private Long updatedBy;
}
