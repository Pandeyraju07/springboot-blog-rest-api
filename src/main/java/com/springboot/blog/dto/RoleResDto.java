package com.springboot.blog.dto;

import lombok.*;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoleResDto {

    private Long id;

    private String name;

    private String description;

    private boolean isActive;

    private boolean status;

    private Date createdOn;

    private Long createdBy;

    private Long updatedBy;
}
