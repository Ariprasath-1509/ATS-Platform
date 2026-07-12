package com.meridian.demand.service;

import com.meridian.demand.domain.Client;
import com.meridian.demand.domain.ClientAccountStatus;
import com.meridian.demand.domain.ClientApprovalStatus;
import com.meridian.demand.repository.ClientRepository;
import com.meridian.demand.security.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class ClientService {

    private final ClientRepository clientRepository;
    private final TenantContext tenantContext;

    public ClientService(ClientRepository clientRepository, TenantContext tenantContext) {
        this.clientRepository = clientRepository;
        this.tenantContext = tenantContext;
    }

    @Transactional
    public Client createClient(UUID organizationId, UUID clientId, String name, String accountCode, String billingModel, BigDecimal marginTargetPercent) {
        tenantContext.applyCurrentOrg(organizationId);
        tenantContext.applyCurrentClient(clientId);
        return clientRepository.save(new Client(organizationId, name, accountCode, billingModel, marginTargetPercent));
    }

    @Transactional(readOnly = true)
    public List<Client> listClients(UUID organizationId, UUID clientId) {
        tenantContext.applyCurrentOrg(organizationId);
        tenantContext.applyCurrentClient(clientId);
        return clientRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Client getClient(UUID organizationId, UUID clientId, UUID id) {
        tenantContext.applyCurrentOrg(organizationId);
        tenantContext.applyCurrentClient(clientId);
        return clientRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Client not found: " + id));
    }

    /**
     * No delete for Client -- it's the tenant root for demands/requisitions/offers
     * in this service and beyond. Use {@code accountStatus = SUSPENDED} instead.
     */
    @Transactional
    public Client updateClient(UUID organizationId, UUID callerClientId, UUID id, String name, String accountCode,
                                ClientAccountStatus accountStatus, ClientApprovalStatus approvalStatus,
                                String billingModel, BigDecimal marginTargetPercent) {
        tenantContext.applyCurrentOrg(organizationId);
        tenantContext.applyCurrentClient(callerClientId);
        Client client = clientRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Client not found: " + id));
        if (name != null) {
            client.setName(name);
        }
        if (accountCode != null) {
            client.setAccountCode(accountCode);
        }
        if (accountStatus != null) {
            client.setAccountStatus(accountStatus);
        }
        if (approvalStatus != null) {
            client.setApprovalStatus(approvalStatus);
        }
        if (billingModel != null) {
            client.setBillingModel(billingModel);
        }
        if (marginTargetPercent != null) {
            client.setMarginTargetPercent(marginTargetPercent);
        }
        return client;
    }
}
