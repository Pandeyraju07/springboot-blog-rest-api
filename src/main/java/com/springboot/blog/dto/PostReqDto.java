package com.springboot.blog.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PostReqDto {

    private Long id;

    @NotEmpty(message = "Title is mandatory")
    @Size(min = 2, message = "Post title should have at least 2 characters")
    private String title;

    @NotEmpty(message = "Description is mandatory")
    @Size(min = 10, message = "Post description should have at least 10 characters")
    private String description;

    @NotEmpty(message = "Content is mandatory")
    private String content;

    private Long createdBy;

    private Long updatedBy;

    @NotNull(message = "Category is required")
    private Long categoryId;
}
