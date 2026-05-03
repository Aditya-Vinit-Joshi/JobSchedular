package com.scheduler.infrastructure.repository;

import com.scheduler.core.domain.ExecutionLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExecutionLogRepository extends JpaRepository<ExecutionLog, Long> {

    List<ExecutionLog> findByJobIdOrderByAttemptAsc(Long jobId);

    ExecutionLog findTopByJobIdOrderByAttemptDesc(Long jobId);
}