package com.project.repository;

import java.time.Instant;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.project.entity.RequestLog;

@Repository
public interface RequestLogRepository extends JpaRepository<RequestLog, String> {

    List<RequestLog> findByUserId(String userId);

    List<RequestLog> findByTimestampAfter(Instant since);
}
