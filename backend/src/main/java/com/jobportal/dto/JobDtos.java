package com.jobportal.dto;

import com.jobportal.model.Job;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class JobDtos {
    public record JobRequest(
            @NotNull @Size(min = 3, max = 160) String title,
            @NotNull @Size(min = 10) String description,
            String skills,
            BigDecimal salary,
            String location,
            String experience,
            String jobType
    ) {}

    public record JobResponse(
            Long id,
            String title,
            String description,
            String skills,
            BigDecimal salary,
            String location,
            String experience,
            String jobType,
            LocalDateTime createdAt,
            Long employerId,
            String employerName
    ) {
        public static JobResponse from(Job job) {
            return new JobResponse(
                    job.getId(),
                    job.getTitle(),
                    job.getDescription(),
                    job.getSkills(),
                    job.getSalary(),
                    job.getLocation(),
                    job.getExperience(),
                    job.getJobType(),
                    job.getCreatedAt(),
                    job.getEmployer().getId(),
                    job.getEmployer().getName()
            );
        }
    }
}
