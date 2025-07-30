package com.springboot.blog.service.impl;

import com.springboot.blog.dto.*;
import com.springboot.blog.entity.*;
import com.springboot.blog.repository.*;
import com.springboot.blog.security.JwtTokenProvider;
import com.springboot.blog.service.AuthService;
import com.springboot.blog.util.ApiResponseUtil;
import com.springboot.blog.util.CustomResponseStatusCode;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final RoleRepository roleRepository;
    private final OtpRepository otpRepository;
    private final LoginHistoryRepository loginHistoryRepository;
    private final OtpAuditLogRepository otpAuditLogRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;
    private final HttpServletRequest request;

    private static final int OTP_EXPIRATION_MINUTES = 5;
    private static final int OTP_RATE_LIMIT = 3;
    private static final int OTP_WINDOW_MINUTES = 10;
    private static final String USER_NOT_FOUND = "User not found";

    @Override
    public ApiResponse register(RegisterReqDto dto) {
        if (userRepository.existsByLoginId(dto.getLoginId())) {
            return ApiResponseUtil.failure(CustomResponseStatusCode.ALREADY_EXISTS, "Login ID already exists");
        }
        if (userRepository.existsByEmail(dto.getEmail())) {
            return ApiResponseUtil.failure(CustomResponseStatusCode.ALREADY_EXISTS, "Email already registered");
        }
        if (userRepository.existsByMobile(dto.getMobile())) {
            return ApiResponseUtil.failure(CustomResponseStatusCode.ALREADY_EXISTS, "Mobile number already registered");
        }

        Role role = roleRepository.findById(dto.getRoleId())
                .orElseThrow(() -> new RuntimeException("Role not found"));

        User user = User.builder().loginId(dto.getLoginId())
                .password(passwordEncoder.encode(dto.getPassword()))
                .email(dto.getEmail()).mobile(dto.getMobile()).role(role).isActive(true).build();

        userRepository.save(user);
        return ApiResponseUtil.success("User registered successfully", null);
    }

    @Override
    public ApiResponse login(LoginReqDto dto, String ipAddress) {
        Optional<User> userOpt = userRepository.findByLoginId(dto.getLoginId());
        if (userOpt.isEmpty()) {
            return ApiResponseUtil.failure(CustomResponseStatusCode.NOT_FOUND, "User not found");
        }

        User user = userOpt.get();

        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            return ApiResponseUtil.failure(401, "Invalid credentials");
        }

        long recentOtpCount = otpRepository.countRecentRequests(
                dto.getLoginId(),
                new Date(System.currentTimeMillis() - OTP_WINDOW_MINUTES * 60 * 1000)
        );

        if (recentOtpCount >= OTP_RATE_LIMIT) {
            return ApiResponseUtil.failure(CustomResponseStatusCode.TOO_MANY_REQUESTS, "Too many OTP requests. Please try again later.");
        }

        String otp = generateNumericOtp(6);
        Date expiresAt = new Date(System.currentTimeMillis() + OTP_EXPIRATION_MINUTES * 60 * 1000);

        OtpRequest otpRequest = OtpRequest.builder().loginId(dto.getLoginId())
                .otp(otp).expiresAt(expiresAt).isVerified(false).build();

        otpRepository.save(otpRequest);

        otpAuditLogRepository.save(OtpAuditLog.builder()
                .reqId(otpRequest.getId()).loginId(dto.getLoginId()).ipAddress(ipAddress)
                .action("OTP_REQUESTED_LOGIN").success(true).timestamp(new Date()).build());

        Map<String, Object> responseData = new HashMap<>();
        responseData.put("reqId", otpRequest.getId());
        responseData.put("otp", otp);

        return ApiResponseUtil.success("OTP generated and sent successfully", responseData);
    }


    @Override
    public ApiResponse generateOtp(OtpReqDto dto, String ipAddress) {
        Optional<User> userOptional = userRepository.findByLoginId(dto.getLoginId());
        if (userOptional.isEmpty()) {
            return ApiResponseUtil.failure(CustomResponseStatusCode.NOT_FOUND, USER_NOT_FOUND);
        }

        long recentOtpRequests = otpRepository.countRecentRequests(
                dto.getLoginId(), new Date(System.currentTimeMillis() - OTP_WINDOW_MINUTES * 60 * 1000));

        if (recentOtpRequests >= OTP_RATE_LIMIT) {
            return ApiResponseUtil.failure(CustomResponseStatusCode.TOO_MANY_REQUESTS,
                    "Too many OTP requests. Try again later.");
        }

        String otp = generateNumericOtp(6);
        Date expiresAt = new Date(System.currentTimeMillis() + OTP_EXPIRATION_MINUTES * 60 * 1000);

        OtpRequest otpRequest = OtpRequest.builder().loginId(dto.getLoginId())
                .otp(otp).expiresAt(expiresAt).isVerified(false).build();

        otpRepository.save(otpRequest);

        otpAuditLogRepository.save(OtpAuditLog.builder().reqId(otpRequest.getId())
                .loginId(dto.getLoginId()).ipAddress(ipAddress).action("OTP_REQUEST")
                .success(true).timestamp(new Date()).build());

        Map<String, Object> data = new HashMap<>();
        data.put("reqId", otpRequest.getId());
        data.put("otp", otp);

        return ApiResponseUtil.success("OTP generated and sent successfully", data);
    }

    @Override
    public ApiResponse resendOtp(OtpReqDto dto, String ipAddress) {
        return generateOtp(dto, ipAddress);
    }

    @Override
    public ApiResponse verifyOtp(OtpVerifyReqDto dto, String ipAddress) {
        Optional<OtpRequest> optional = otpRepository.findById(dto.getReqId());
        if (optional.isEmpty()) {
            return ApiResponseUtil.failure(CustomResponseStatusCode.NOT_FOUND, "OTP request not found");
        }

        OtpRequest otpRequest = optional.get();

        if (otpRequest.isVerified()) {
            return ApiResponseUtil.failure(CustomResponseStatusCode.BAD_REQUEST, "OTP already used");
        }

        if (otpRequest.getExpiresAt().before(new Date())) {
            return ApiResponseUtil.failure(CustomResponseStatusCode.UNAUTHORIZED, "OTP expired");
        }

        if (!otpRequest.getOtp().equals(dto.getOtp())) {
            return ApiResponseUtil.failure(CustomResponseStatusCode.UNAUTHORIZED, "Invalid OTP");
        }

        otpRequest.setVerified(true);
        otpRepository.save(otpRequest);

        User user = userRepository.findByLoginId(otpRequest.getLoginId())
                .orElseThrow(() -> new RuntimeException(USER_NOT_FOUND));

        loginHistoryRepository.save(LoginHistory.builder()
                .user(user)
                .ipAddress(ipAddress)
                .isLoggedIn(true)
                .build());

        String accessToken = jwtTokenProvider.generateToken(user.getLoginId());
        String refreshToken = jwtTokenProvider.generateRefreshToken(user.getLoginId());
        Date refreshTokenExpiry = new Date(System.currentTimeMillis() + jwtTokenProvider.getRefreshTokenExpirationMs());

        refreshTokenRepository.findByUser(user).ifPresentOrElse(existing -> {
            existing.setToken(refreshToken);
            existing.setExpiryDate(refreshTokenExpiry);
            refreshTokenRepository.save(existing);
        }, () -> {
            refreshTokenRepository.save(RefreshToken.builder()
                    .user(user).token(refreshToken).expiryDate(refreshTokenExpiry).build());
        });

        return ApiResponseUtil.success("OTP verified successfully", AuthResDto.builder()
                .accessToken(accessToken).refreshToken(refreshToken).tokenType("Bearer")
                .expiresAt(new Date(System.currentTimeMillis() + jwtTokenProvider.getAccessTokenExpirationMs()))
                .build());
    }

    @Override
    public ApiResponse refreshToken(String refreshToken) {
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            return ApiResponseUtil.failure(401, "Invalid refresh token");
        }

        RefreshToken token = refreshTokenRepository.findByToken(refreshToken)
                .orElseThrow(() -> new RuntimeException("Refresh token not found"));

        if (token.getExpiryDate().before(new Date())) {
            refreshTokenRepository.delete(token);
            return ApiResponseUtil.failure(401, "Refresh token expired");
        }

        String loginId = jwtTokenProvider.extractLoginId(refreshToken);
        String newAccessToken = jwtTokenProvider.generateToken(loginId);

        return ApiResponseUtil.success("Token refreshed", AuthResDto.builder()
                .accessToken(newAccessToken).refreshToken(refreshToken).tokenType("Bearer")
                .expiresAt(new Date(System.currentTimeMillis() + jwtTokenProvider.getAccessTokenExpirationMs()))
                .build());
    }

    @Override
    public ApiResponse logout(String token) {
        refreshTokenRepository.findByToken(token).ifPresent(refreshTokenRepository::delete);
        return ApiResponseUtil.success("Logout successful", null);
    }

    @Override
    public ApiResponse logoutAllSessions(String loginId) {
        Optional<User> optionalUser = userRepository.findByLoginId(loginId);
        if (optionalUser.isEmpty()) {
            return ApiResponseUtil.failure(404, USER_NOT_FOUND);
        }

        refreshTokenRepository.deleteByUser(optionalUser.get());
        return ApiResponseUtil.success("All sessions revoked for user: " + loginId, null);
    }

    private String generateNumericOtp(int length) {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }
}
