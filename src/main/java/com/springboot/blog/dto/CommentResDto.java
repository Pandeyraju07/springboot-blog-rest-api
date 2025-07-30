package com.springboot.blog.dto;

import lombok.*;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommentResDto {

    private Long id;

    private String name;

    private String email;

    private String body;

    private Long postId;

    private boolean isActive;

    private Long createdBy;

    private Long updatedBy;

    private Date createdOn;

    private Date updatedOn;
}
