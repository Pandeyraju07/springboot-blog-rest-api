package com.springboot.blog.dto;

import lombok.*;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResDto {

    private Long id;

    private String loginId;

    private String email;

    private String mobile;

    private String roleName;

    private boolean isActive;

    private Date createdOn;

    private Date updatedOn;
}

