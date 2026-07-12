package com.meridian.htd.repository;

import com.meridian.htd.domain.HtdInterviewSchedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface HtdInterviewScheduleRepository extends JpaRepository<HtdInterviewSchedule, UUID> {
    List<HtdInterviewSchedule> findByProfileShareId(UUID profileShareId);
}
