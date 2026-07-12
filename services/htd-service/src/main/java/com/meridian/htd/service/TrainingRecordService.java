package com.meridian.htd.service;

import com.meridian.htd.domain.AttendanceStatus;
import com.meridian.htd.domain.HtdTrainingRecord;
import com.meridian.htd.repository.HtdTrainingRecordRepository;
import com.meridian.htd.security.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class TrainingRecordService {

    private final HtdTrainingRecordRepository trainingRecordRepository;
    private final TenantContext tenantContext;

    public TrainingRecordService(HtdTrainingRecordRepository trainingRecordRepository, TenantContext tenantContext) {
        this.trainingRecordRepository = trainingRecordRepository;
        this.tenantContext = tenantContext;
    }

    @Transactional
    public HtdTrainingRecord recordAttendance(UUID organizationId, UUID batchResourceId, LocalDate trainingDate,
                                               String topic, AttendanceStatus attendanceStatus, BigDecimal score) {
        tenantContext.applyCurrentOrg(organizationId);

        boolean alreadyRecorded = trainingRecordRepository.findByBatchResourceId(batchResourceId).stream()
                .anyMatch(existing -> existing.getTrainingDate().equals(trainingDate));
        if (alreadyRecorded) {
            throw new IllegalArgumentException("Training already recorded for " + trainingDate + " for this batch resource");
        }

        return trainingRecordRepository.save(
                new HtdTrainingRecord(organizationId, batchResourceId, trainingDate, topic, attendanceStatus, score));
    }

    @Transactional(readOnly = true)
    public List<HtdTrainingRecord> listByBatchResource(UUID organizationId, UUID batchResourceId) {
        tenantContext.applyCurrentOrg(organizationId);
        return trainingRecordRepository.findByBatchResourceId(batchResourceId);
    }
}
