package com.meridian.performance.service;

import com.meridian.performance.domain.Goal;
import com.meridian.performance.domain.GoalStatus;
import com.meridian.performance.repository.GoalRepository;
import com.meridian.performance.security.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class GoalService {

    private final GoalRepository goalRepository;
    private final TenantContext tenantContext;

    public GoalService(GoalRepository goalRepository, TenantContext tenantContext) {
        this.goalRepository = goalRepository;
        this.tenantContext = tenantContext;
    }

    @Transactional
    public Goal createGoal(UUID organizationId, UUID associateId, UUID clientId, UUID ownerId, String title,
                            String description, String quarter, String kpiType, BigDecimal weight) {
        tenantContext.applyCurrentOrg(organizationId);
        return goalRepository.save(new Goal(organizationId, associateId, clientId, ownerId, title, description, quarter, kpiType, weight));
    }

    @Transactional
    public Goal updateGoal(UUID organizationId, UUID id, Integer progress, GoalStatus status) {
        tenantContext.applyCurrentOrg(organizationId);
        Goal goal = goalRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Goal not found: " + id));
        if (progress != null) {
            goal.setProgress(progress);
        }
        if (status != null) {
            goal.setStatus(status);
        }
        return goal;
    }

    @Transactional(readOnly = true)
    public List<Goal> listGoals(UUID organizationId) {
        tenantContext.applyCurrentOrg(organizationId);
        return goalRepository.findAll();
    }
}
