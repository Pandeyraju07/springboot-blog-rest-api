package com.springboot.blog.repository;

import com.springboot.blog.entity.OtpRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Date;
import java.util.Optional;

public interface OtpRepository extends JpaRepository<OtpRequest, Long> {

    Optional<OtpRequest> findTopByLoginIdOrderByCreatedOnDesc(String loginId);

    @Query("SELECT COUNT(o) FROM OtpRequest o WHERE o.loginId = :loginId AND o.createdOn >= :cutoff")
    long countRecentRequests(@Param("loginId") String loginId, @Param("cutoff") Date cutoff);
}
