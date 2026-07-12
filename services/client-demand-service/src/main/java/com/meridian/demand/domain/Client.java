package com.meridian.demand.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "clients")
public class Client {

    @Id
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID organizationId;

    @Column(nullable = false)
    private String name;

    @Column(name = "account_code", nullable = false)
    private String accountCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "account_status", nullable = false)
    private ClientAccountStatus accountStatus = ClientAccountStatus.ACTIVE;

    @Enumerated(EnumType.STRING)
    @Column(name = "approval_status", nullable = false)
    private ClientApprovalStatus approvalStatus = ClientApprovalStatus.PENDING;

    @Column(name = "billing_model")
    private String billingModel;

    @Column(name = "margin_target_percent")
    private BigDecimal marginTargetPercent;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Client() {
    }

    public Client(UUID organizationId, String name, String accountCode, String billingModel, BigDecimal marginTargetPercent) {
        this.id = UUID.randomUUID();
        this.organizationId = organizationId;
        this.name = name;
        this.accountCode = accountCode;
        this.billingModel = billingModel;
        this.marginTargetPercent = marginTargetPercent;
        this.accountStatus = ClientAccountStatus.ACTIVE;
        this.approvalStatus = ClientApprovalStatus.PENDING;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAccountCode() {
        return accountCode;
    }

    public void setAccountCode(String accountCode) {
        this.accountCode = accountCode;
    }

    public ClientAccountStatus getAccountStatus() {
        return accountStatus;
    }

    public void setAccountStatus(ClientAccountStatus accountStatus) {
        this.accountStatus = accountStatus;
    }

    public ClientApprovalStatus getApprovalStatus() {
        return approvalStatus;
    }

    public void setApprovalStatus(ClientApprovalStatus approvalStatus) {
        this.approvalStatus = approvalStatus;
    }

    public String getBillingModel() {
        return billingModel;
    }

    public void setBillingModel(String billingModel) {
        this.billingModel = billingModel;
    }

    public BigDecimal getMarginTargetPercent() {
        return marginTargetPercent;
    }

    public void setMarginTargetPercent(BigDecimal marginTargetPercent) {
        this.marginTargetPercent = marginTargetPercent;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
