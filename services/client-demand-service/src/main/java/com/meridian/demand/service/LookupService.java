package com.meridian.demand.service;

import com.meridian.demand.domain.CostCenter;
import com.meridian.demand.domain.Project;
import com.meridian.demand.domain.RoleTaxonomy;
import com.meridian.demand.repository.ClientDemandRepository;
import com.meridian.demand.repository.CostCenterRepository;
import com.meridian.demand.repository.ProjectRepository;
import com.meridian.demand.repository.RequisitionRepository;
import com.meridian.demand.repository.RoleTaxonomyRepository;
import com.meridian.demand.security.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

/** Supporting lookups requisitions reference — deliberately thin, no dedicated workflow of their own yet. */
@Service
public class LookupService {

    private final CostCenterRepository costCenterRepository;
    private final ProjectRepository projectRepository;
    private final RoleTaxonomyRepository roleTaxonomyRepository;
    private final RequisitionRepository requisitionRepository;
    private final ClientDemandRepository clientDemandRepository;
    private final TenantContext tenantContext;

    public LookupService(CostCenterRepository costCenterRepository, ProjectRepository projectRepository,
                          RoleTaxonomyRepository roleTaxonomyRepository, RequisitionRepository requisitionRepository,
                          ClientDemandRepository clientDemandRepository, TenantContext tenantContext) {
        this.costCenterRepository = costCenterRepository;
        this.projectRepository = projectRepository;
        this.roleTaxonomyRepository = roleTaxonomyRepository;
        this.requisitionRepository = requisitionRepository;
        this.clientDemandRepository = clientDemandRepository;
        this.tenantContext = tenantContext;
    }

    @Transactional
    public CostCenter createCostCenter(UUID organizationId, String name, String code) {
        tenantContext.applyCurrentOrg(organizationId);
        return costCenterRepository.save(new CostCenter(organizationId, name, code));
    }

    @Transactional(readOnly = true)
    public List<CostCenter> listCostCenters(UUID organizationId) {
        tenantContext.applyCurrentOrg(organizationId);
        return costCenterRepository.findAll();
    }

    @Transactional(readOnly = true)
    public CostCenter getCostCenter(UUID organizationId, UUID id) {
        tenantContext.applyCurrentOrg(organizationId);
        return costCenterRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Cost center not found: " + id));
    }

    @Transactional
    public CostCenter updateCostCenter(UUID organizationId, UUID id, String name, String code) {
        tenantContext.applyCurrentOrg(organizationId);
        CostCenter costCenter = costCenterRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Cost center not found: " + id));
        if (name != null) {
            costCenter.setName(name);
        }
        if (code != null) {
            costCenter.setCode(code);
        }
        return costCenter;
    }

    @Transactional
    public void deleteCostCenter(UUID organizationId, UUID id) {
        tenantContext.applyCurrentOrg(organizationId);
        CostCenter costCenter = costCenterRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Cost center not found: " + id));
        if (requisitionRepository.existsByCostCenterId(id)) {
            throw new IllegalArgumentException("Cannot delete cost center '" + costCenter.getName() + "' — it is referenced by an existing requisition.");
        }
        costCenterRepository.delete(costCenter);
    }

    @Transactional
    public Project createProject(UUID organizationId, UUID clientId, String name) {
        tenantContext.applyCurrentOrg(organizationId);
        return projectRepository.save(new Project(organizationId, clientId, name));
    }

    @Transactional(readOnly = true)
    public List<Project> listProjects(UUID organizationId) {
        tenantContext.applyCurrentOrg(organizationId);
        return projectRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Project getProject(UUID organizationId, UUID id) {
        tenantContext.applyCurrentOrg(organizationId);
        return projectRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Project not found: " + id));
    }

    @Transactional
    public Project updateProject(UUID organizationId, UUID id, String name) {
        tenantContext.applyCurrentOrg(organizationId);
        Project project = projectRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Project not found: " + id));
        if (name != null) {
            project.setName(name);
        }
        return project;
    }

    @Transactional
    public void deleteProject(UUID organizationId, UUID id) {
        tenantContext.applyCurrentOrg(organizationId);
        Project project = projectRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Project not found: " + id));
        if (clientDemandRepository.existsByProjectId(id)) {
            throw new IllegalArgumentException("Cannot delete project '" + project.getName() + "' — it is referenced by an existing demand.");
        }
        projectRepository.delete(project);
    }

    @Transactional
    public RoleTaxonomy createRoleTaxonomy(UUID organizationId, String title) {
        tenantContext.applyCurrentOrg(organizationId);
        return roleTaxonomyRepository.save(new RoleTaxonomy(organizationId, title));
    }

    @Transactional(readOnly = true)
    public List<RoleTaxonomy> listRoleTaxonomies(UUID organizationId) {
        tenantContext.applyCurrentOrg(organizationId);
        return roleTaxonomyRepository.findAll();
    }

    @Transactional(readOnly = true)
    public RoleTaxonomy getRoleTaxonomy(UUID organizationId, UUID id) {
        tenantContext.applyCurrentOrg(organizationId);
        return roleTaxonomyRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Role taxonomy not found: " + id));
    }

    @Transactional
    public RoleTaxonomy updateRoleTaxonomy(UUID organizationId, UUID id, String title) {
        tenantContext.applyCurrentOrg(organizationId);
        RoleTaxonomy roleTaxonomy = roleTaxonomyRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Role taxonomy not found: " + id));
        if (title != null) {
            roleTaxonomy.setTitle(title);
        }
        return roleTaxonomy;
    }

    @Transactional
    public void deleteRoleTaxonomy(UUID organizationId, UUID id) {
        tenantContext.applyCurrentOrg(organizationId);
        RoleTaxonomy roleTaxonomy = roleTaxonomyRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Role taxonomy not found: " + id));
        if (requisitionRepository.existsByRoleTaxonomyId(id)) {
            throw new IllegalArgumentException("Cannot delete role taxonomy '" + roleTaxonomy.getTitle() + "' — it is referenced by an existing requisition.");
        }
        roleTaxonomyRepository.delete(roleTaxonomy);
    }
}
