package com.springboot.blog.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommentReqDto {

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Email format is invalid")
    private String email;

    @NotBlank(message = "Comment body is required")
    private String body;

    @NotNull(message = "Post ID is required")
    private Long postId;

    @NotNull(message = "CreatedBy is required")
    private Long createdBy;

    @NotNull(message = "UpdatedBy is required")
    private Long updatedBy;
}

