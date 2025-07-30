package com.springboot.blog.dto;

import lombok.*;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PostResDto {

    private Long id;

    private String title;

    private String description;

    private String content;

    private String categoryName;

    private boolean isActive;

    private boolean status;

    private Long createdBy;

    private Long updatedBy;

    private Date createdOn;

    private Date updatedOn;

    private Long categoryId;
}
