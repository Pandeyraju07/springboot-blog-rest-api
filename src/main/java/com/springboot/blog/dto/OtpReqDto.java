package com.springboot.blog.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OtpReqDto {

    @NotBlank(message = "Login ID is required")
    private String loginId;
}
