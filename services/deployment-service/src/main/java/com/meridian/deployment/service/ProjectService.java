package com.meridian.deployment.service;

import com.meridian.deployment.domain.Project;
import com.meridian.deployment.repository.ProjectRepository;
import com.meridian.deployment.security.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final TenantContext tenantContext;

    public ProjectService(ProjectRepository projectRepository, TenantContext tenantContext) {
        this.projectRepository = projectRepository;
        this.tenantContext = tenantContext;
    }

    @Transactional
    public Project createProject(UUID organizationId, String code, String name, UUID clientId,
                                  LocalDate startDate, LocalDate endDate, String skillsNeeded) {
        tenantContext.applyCurrentOrg(organizationId);
        projectRepository.findByCode(code).ifPresent(existing -> {
            throw new IllegalArgumentException("A project with code '" + code + "' already exists");
        });
        return projectRepository.save(new Project(organizationId, code, name, clientId, startDate, endDate, skillsNeeded));
    }

    @Transactional(readOnly = true)
    public List<Project> listProjects(UUID organizationId) {
        tenantContext.applyCurrentOrg(organizationId);
        return projectRepository.findAll();
    }
}
