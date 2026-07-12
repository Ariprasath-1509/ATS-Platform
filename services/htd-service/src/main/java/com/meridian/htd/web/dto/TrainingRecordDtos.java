package com.meridian.htd.web.dto;

import com.meridian.htd.domain.AttendanceStatus;
import com.meridian.htd.domain.HtdTrainingRecord;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public final class TrainingRecordDtos {

    private TrainingRecordDtos() {
    }

    public record RecordTrainingRequest(@NotNull UUID batchResourceId, @NotNull LocalDate trainingDate, String topic,
                                         AttendanceStatus attendanceStatus, BigDecimal score) {
    }

    public record TrainingRecordResponse(UUID id, UUID batchResourceId, LocalDate trainingDate, String topic,
                                          AttendanceStatus attendanceStatus, BigDecimal score, Instant createdAt) {
        public static TrainingRecordResponse from(HtdTrainingRecord r) {
            return new TrainingRecordResponse(r.getId(), r.getBatchResourceId(), r.getTrainingDate(), r.getTopic(),
                    r.getAttendanceStatus(), r.getScore(), r.getCreatedAt());
        }
    }
}
