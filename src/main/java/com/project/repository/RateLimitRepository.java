package com.project.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.project.entity.RateLimitRule;

@Repository
public interface RateLimitRepository extends JpaRepository<RateLimitRule, String> {

    List<RateLimitRule> findByUserId(String userId);
}
