package com.meridian.sourcing.service;

import com.meridian.sourcing.domain.TalentPool;
import com.meridian.sourcing.domain.TalentPoolMember;
import com.meridian.sourcing.repository.TalentPoolMemberRepository;
import com.meridian.sourcing.repository.TalentPoolRepository;
import com.meridian.sourcing.security.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class TalentPoolService {

    private final TalentPoolRepository talentPoolRepository;
    private final TalentPoolMemberRepository talentPoolMemberRepository;
    private final TenantContext tenantContext;

    public TalentPoolService(TalentPoolRepository talentPoolRepository, TalentPoolMemberRepository talentPoolMemberRepository,
                              TenantContext tenantContext) {
        this.talentPoolRepository = talentPoolRepository;
        this.talentPoolMemberRepository = talentPoolMemberRepository;
        this.tenantContext = tenantContext;
    }

    @Transactional
    public TalentPool createPool(UUID organizationId, String name) {
        tenantContext.applyCurrentOrg(organizationId);
        return talentPoolRepository.save(new TalentPool(organizationId, name));
    }

    @Transactional(readOnly = true)
    public List<TalentPool> listPools(UUID organizationId) {
        tenantContext.applyCurrentOrg(organizationId);
        return talentPoolRepository.findAll();
    }

    @Transactional
    public TalentPoolMember addMember(UUID organizationId, UUID poolId, UUID candidateId) {
        tenantContext.applyCurrentOrg(organizationId);
        return talentPoolMemberRepository.save(new TalentPoolMember(organizationId, poolId, candidateId));
    }

    @Transactional(readOnly = true)
    public List<TalentPoolMember> listMembers(UUID organizationId, UUID poolId) {
        tenantContext.applyCurrentOrg(organizationId);
        return talentPoolMemberRepository.findByPoolId(poolId);
    }

    @Transactional(readOnly = true)
    public TalentPool getPool(UUID organizationId, UUID id) {
        tenantContext.applyCurrentOrg(organizationId);
        return talentPoolRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Talent pool not found: " + id));
    }

    @Transactional
    public TalentPool updatePool(UUID organizationId, UUID id, String name) {
        tenantContext.applyCurrentOrg(organizationId);
        TalentPool pool = talentPoolRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Talent pool not found: " + id));
        if (name != null) {
            pool.setName(name);
        }
        return pool;
    }

    /** Membership rows only exist to associate a candidate with this pool -- deleting the pool removes them too. */
    @Transactional
    public void deletePool(UUID organizationId, UUID id) {
        tenantContext.applyCurrentOrg(organizationId);
        TalentPool pool = talentPoolRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Talent pool not found: " + id));
        talentPoolMemberRepository.deleteByPoolId(id);
        talentPoolRepository.delete(pool);
    }

    @Transactional
    public void removeMember(UUID organizationId, UUID poolId, UUID candidateId) {
        tenantContext.applyCurrentOrg(organizationId);
        TalentPoolMember member = talentPoolMemberRepository.findByPoolIdAndCandidateId(poolId, candidateId)
                .orElseThrow(() -> new NoSuchElementException("Candidate " + candidateId + " is not a member of pool " + poolId));
        talentPoolMemberRepository.delete(member);
    }
}
