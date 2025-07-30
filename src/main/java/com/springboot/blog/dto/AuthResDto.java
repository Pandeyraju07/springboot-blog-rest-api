package com.springboot.blog.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AuthResDto {

    private String accessToken;

    private String refreshToken;

    private String tokenType = "Bearer";

    private Date expiresAt;
}

