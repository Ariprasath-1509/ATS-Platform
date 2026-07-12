package com.meridian.offer.repository;

import com.meridian.offer.domain.OnboardingTask;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OnboardingTaskRepository extends JpaRepository<OnboardingTask, UUID> {
    List<OnboardingTask> findByOfferId(UUID offerId);
}
