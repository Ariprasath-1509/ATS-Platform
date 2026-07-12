package com.meridian.offer.service;

import com.meridian.offer.domain.OnboardingTask;
import com.meridian.offer.domain.OnboardingTaskStatus;
import com.meridian.offer.repository.OnboardingTaskRepository;
import com.meridian.offer.security.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class OnboardingService {

    private final OnboardingTaskRepository onboardingTaskRepository;
    private final TenantContext tenantContext;

    public OnboardingService(OnboardingTaskRepository onboardingTaskRepository, TenantContext tenantContext) {
        this.onboardingTaskRepository = onboardingTaskRepository;
        this.tenantContext = tenantContext;
    }

    @Transactional
    public OnboardingTask createTask(UUID organizationId, UUID offerId, String taskType, UUID ownerId, UUID approverId) {
        tenantContext.applyCurrentOrg(organizationId);
        return onboardingTaskRepository.save(new OnboardingTask(organizationId, offerId, taskType, ownerId, approverId));
    }

    @Transactional
    public OnboardingTask updateStatus(UUID organizationId, UUID taskId, OnboardingTaskStatus status) {
        tenantContext.applyCurrentOrg(organizationId);
        OnboardingTask task = onboardingTaskRepository.findById(taskId)
                .orElseThrow(() -> new NoSuchElementException("Onboarding task not found: " + taskId));
        task.setStatus(status);
        return task;
    }

    @Transactional(readOnly = true)
    public List<OnboardingTask> listTasks(UUID organizationId, UUID offerId) {
        tenantContext.applyCurrentOrg(organizationId);
        return offerId != null ? onboardingTaskRepository.findByOfferId(offerId) : onboardingTaskRepository.findAll();
    }

    @Transactional(readOnly = true)
    public OnboardingTask getTask(UUID organizationId, UUID taskId) {
        tenantContext.applyCurrentOrg(organizationId);
        return onboardingTaskRepository.findById(taskId)
                .orElseThrow(() -> new NoSuchElementException("Onboarding task not found: " + taskId));
    }

    @Transactional
    public OnboardingTask updateTask(UUID organizationId, UUID taskId, String taskType, UUID ownerId, UUID approverId) {
        tenantContext.applyCurrentOrg(organizationId);
        OnboardingTask task = onboardingTaskRepository.findById(taskId)
                .orElseThrow(() -> new NoSuchElementException("Onboarding task not found: " + taskId));
        if (taskType != null) {
            task.setTaskType(taskType);
        }
        if (ownerId != null) {
            task.setOwnerId(ownerId);
        }
        if (approverId != null) {
            task.setApproverId(approverId);
        }
        return task;
    }

    @Transactional
    public void deleteTask(UUID organizationId, UUID taskId) {
        tenantContext.applyCurrentOrg(organizationId);
        OnboardingTask task = onboardingTaskRepository.findById(taskId)
                .orElseThrow(() -> new NoSuchElementException("Onboarding task not found: " + taskId));
        onboardingTaskRepository.delete(task);
    }
}
