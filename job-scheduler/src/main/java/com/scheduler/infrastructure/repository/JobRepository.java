package com.scheduler.infrastructure.repository;

import com.scheduler.core.domain.Job;
import com.scheduler.common.enums.JobStatus;
import com.scheduler.common.enums.Priority;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {
    List<Job> findByUserId(Long userId);
    List<Job> findByUserIdAndStatus(Long userId, JobStatus status);
    List<Job> findByStatus(JobStatus status);

    @Query(value = "EXEC ClaimNextJob", nativeQuery = true)
    Optional<Job> claimNextJob();

    @Query("""
            SELECT j FROM Job j
            WHERE j.status = 'RUNNING'
            AND j.updatedAt <= :cutoff
            """)
    List<Job> findStuckJobs(LocalDateTime cutoff);
}