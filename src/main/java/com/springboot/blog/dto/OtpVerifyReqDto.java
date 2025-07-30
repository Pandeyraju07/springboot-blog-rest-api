package com.springboot.blog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OtpVerifyReqDto {

    @NotNull(message = "Request ID cannot be null")
    private Long reqId;

    @NotBlank(message = "OTP is required")
    private String otp;
}
