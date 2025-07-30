package com.springboot.blog.service;

import com.springboot.blog.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
@RequiredArgsConstructor
public class TokenCleanupService {

    private final RefreshTokenRepository refreshTokenRepository;

    // Every day at midnight
    @Scheduled(cron = "0 0 0 * * *")
    public void cleanExpiredTokens() {
        refreshTokenRepository.deleteAll(
                refreshTokenRepository.findAll().stream()
                        .filter(token -> token.getExpiryDate().before(new Date()))
                        .toList()
        );
    }
}
