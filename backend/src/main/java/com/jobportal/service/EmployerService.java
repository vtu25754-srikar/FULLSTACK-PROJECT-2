package com.jobportal.service;

import com.jobportal.dto.ApplicationDtos.ApplicationResponse;
import com.jobportal.dto.DashboardDtos.EmployerDashboard;
import com.jobportal.exception.ResourceNotFoundException;
import com.jobportal.model.ApplicationStatus;
import com.jobportal.model.Job;
import com.jobportal.model.JobApplication;
import com.jobportal.model.User;
import com.jobportal.repository.JobApplicationRepository;
import com.jobportal.repository.JobRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmployerService {
    private final UserService userService;
    private final JobRepository jobRepository;
    private final JobApplicationRepository applicationRepository;

    public EmployerService(UserService userService,
                           JobRepository jobRepository,
                           JobApplicationRepository applicationRepository) {
        this.userService = userService;
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> applicants(Long jobId) {
        Job job = employerJob(jobId);
        return applicationRepository.findByJob(job).stream().map(ApplicationResponse::from).toList();
    }

    @Transactional
    public ApplicationResponse updateStatus(Long applicationId, ApplicationStatus status) {
        User employer = userService.currentUser();
        JobApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
        if (!application.getJob().getEmployer().getId().equals(employer.getId())) {
            throw new ResourceNotFoundException("Application not found for this employer");
        }
        application.setStatus(status);
        return ApplicationResponse.from(application);
    }

    @Transactional(readOnly = true)
    public EmployerDashboard dashboard() {
        User employer = userService.currentUser();
        return new EmployerDashboard(
                jobRepository.countByEmployer(employer),
                applicationRepository.countByJobEmployer(employer)
        );
    }

    private Job employerJob(Long jobId) {
        User employer = userService.currentUser();
        Job job = jobRepository.findById(jobId).orElseThrow(() -> new ResourceNotFoundException("Job not found"));
        if (!job.getEmployer().getId().equals(employer.getId())) {
            throw new ResourceNotFoundException("Job not found for this employer");
        }
        return job;
    }
}
