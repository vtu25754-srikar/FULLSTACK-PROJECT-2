package com.jobportal.dto;

import com.jobportal.model.ApplicationStatus;
import com.jobportal.model.JobApplication;
import java.time.LocalDateTime;

public class ApplicationDtos {
    public record ApplicationResponse(
            Long id,
            ApplicationStatus status,
            LocalDateTime appliedAt,
            UserResponse student,
            JobDtos.JobResponse job
    ) {
        public static ApplicationResponse from(JobApplication application) {
            return new ApplicationResponse(
                    application.getId(),
                    application.getStatus(),
                    application.getAppliedAt(),
                    UserResponse.from(application.getStudent()),
                    JobDtos.JobResponse.from(application.getJob())
            );
        }
    }
}
