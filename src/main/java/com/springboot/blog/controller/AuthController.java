package com.springboot.blog.controller;

import com.springboot.blog.dto.*;
import com.springboot.blog.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ApiResponse register(@Valid @RequestBody RegisterReqDto dto) {
        return authService.register(dto);
    }

    @PostMapping("/login")
    public ApiResponse login(@Valid @RequestBody LoginReqDto dto, HttpServletRequest request) {
        String ipAddress = request.getRemoteAddr();
        return authService.login(dto, ipAddress);
    }

    @PostMapping("/otp/request")
    public ApiResponse requestOtp(@Valid @RequestBody OtpReqDto dto, HttpServletRequest request) {
        return authService.generateOtp(dto, request.getRemoteAddr());
    }

    @PostMapping("/otp/resend")
    public ApiResponse resendOtp(@Valid @RequestBody OtpReqDto dto, HttpServletRequest request) {
        return authService.resendOtp(dto, request.getRemoteAddr());
    }

    @PostMapping("/otp/verify")
    public ApiResponse verifyOtp(@Valid @RequestBody OtpVerifyReqDto dto, HttpServletRequest request) {
        return authService.verifyOtp(dto, request.getRemoteAddr());
    }

    @PostMapping("/refresh")
    public ApiResponse refresh(@RequestParam String refreshToken) {
        return authService.refreshToken(refreshToken);
    }

    @PostMapping("/logout")
    public ApiResponse logout(@RequestParam String token) {
        return authService.logout(token);
    }

    @PostMapping("/logout-all")
    public ApiResponse logoutAll(@RequestParam String loginId) {
        return authService.logoutAllSessions(loginId);
    }
}
