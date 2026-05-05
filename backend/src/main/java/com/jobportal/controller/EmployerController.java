package com.jobportal.controller;

import com.jobportal.dto.ApplicationDtos.ApplicationResponse;
import com.jobportal.dto.DashboardDtos.EmployerDashboard;
import com.jobportal.dto.JobDtos.JobRequest;
import com.jobportal.dto.JobDtos.JobResponse;
import com.jobportal.model.ApplicationStatus;
import com.jobportal.service.EmployerService;
import com.jobportal.service.JobService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/employer")
@PreAuthorize("hasRole('EMPLOYER')")
public class EmployerController {
    private final JobService jobService;
    private final EmployerService employerService;

    public EmployerController(JobService jobService, EmployerService employerService) {
        this.jobService = jobService;
        this.employerService = employerService;
    }

    @GetMapping("/dashboard")
    public EmployerDashboard dashboard() {
        return employerService.dashboard();
    }

    @GetMapping("/jobs")
    public List<JobResponse> myJobs() {
        return jobService.employerJobs();
    }

    @PostMapping("/jobs")
    public JobResponse create(@Valid @RequestBody JobRequest request) {
        return jobService.create(request);
    }

    @PutMapping("/jobs/{id}")
    public JobResponse update(@PathVariable Long id, @Valid @RequestBody JobRequest request) {
        return jobService.update(id, request);
    }

    @DeleteMapping("/jobs/{id}")
    public void delete(@PathVariable Long id) {
        jobService.delete(id);
    }

    @GetMapping("/jobs/{jobId}/applicants")
    public List<ApplicationResponse> applicants(@PathVariable Long jobId) {
        return employerService.applicants(jobId);
    }

    @PatchMapping("/applications/{applicationId}/status")
    public ApplicationResponse updateStatus(@PathVariable Long applicationId, @RequestParam ApplicationStatus status) {
        return employerService.updateStatus(applicationId, status);
    }
}
