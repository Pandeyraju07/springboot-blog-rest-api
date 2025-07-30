package com.springboot.blog.service;

import com.springboot.blog.dto.*;

public interface AuthService {

    ApiResponse register(RegisterReqDto dto);

    ApiResponse login(LoginReqDto dto, String ipAddress);

    ApiResponse generateOtp(OtpReqDto dto, String ipAddress);

    ApiResponse resendOtp(OtpReqDto dto, String ipAddress);

    ApiResponse verifyOtp(OtpVerifyReqDto dto, String ipAddress);

    ApiResponse refreshToken(String refreshToken);

    ApiResponse logout(String token);

    ApiResponse logoutAllSessions(String loginId);
}
