package com.hiresignal.recruiter.repository;

import com.hiresignal.common.entity.SoftDeleteRepository;
import com.hiresignal.recruiter.domain.InterviewSchedule;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface InterviewScheduleRepository extends SoftDeleteRepository<InterviewSchedule> {

    @Query("SELECT i FROM InterviewSchedule i WHERE i.application.id = :appId AND i.deletedAt IS NULL ORDER BY i.startTime DESC")
    List<InterviewSchedule> findByApplicationId(@Param("appId") UUID appId);

    @Query("SELECT i FROM InterviewSchedule i WHERE i.recruiter.id = :recruiterId AND i.status = 'SCHEDULED' AND i.deletedAt IS NULL")
    List<InterviewSchedule> findUpcomingByRecruiterId(@Param("recruiterId") UUID recruiterId);
}
