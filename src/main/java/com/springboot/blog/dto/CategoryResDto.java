package com.springboot.blog.dto;

import lombok.*;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategoryResDto {

    private Long id;

    private String name;

    private String description;

    private boolean isActive;

    private Date createdOn;

    private Date updatedOn;

    private Long createdBy;

    private Long updatedBy;
}
