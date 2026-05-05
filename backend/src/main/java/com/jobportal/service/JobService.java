package com.jobportal.service;

import com.jobportal.dto.JobDtos.JobRequest;
import com.jobportal.dto.JobDtos.JobResponse;
import com.jobportal.exception.ResourceNotFoundException;
import com.jobportal.model.Job;
import com.jobportal.model.User;
import com.jobportal.repository.JobRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JobService {
    private final JobRepository jobRepository;
    private final UserService userService;

    public JobService(JobRepository jobRepository, UserService userService) {
        this.jobRepository = jobRepository;
        this.userService = userService;
    }

    @Transactional(readOnly = true)
    public List<JobResponse> search(String keyword, String location, BigDecimal minSalary, BigDecimal maxSalary,
                                    String experience, String jobType, String sortBy) {
        Sort sort = "salary".equalsIgnoreCase(sortBy)
                ? Sort.by(Sort.Direction.DESC, "salary")
                : Sort.by(Sort.Direction.DESC, "createdAt");
        return jobRepository.search(blankToNull(keyword), blankToNull(location), minSalary, maxSalary,
                        blankToNull(experience), blankToNull(jobType), sort)
                .stream()
                .map(JobResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public Job getJob(Long id) {
        return jobRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Job not found"));
    }

    @Transactional
    public JobResponse create(JobRequest request) {
        User employer = userService.currentUser();
        Job job = new Job();
        applyRequest(job, request);
        job.setEmployer(employer);
        return JobResponse.from(jobRepository.save(job));
    }

    @Transactional
    public JobResponse update(Long id, JobRequest request) {
        User employer = userService.currentUser();
        Job job = getJob(id);
        if (!job.getEmployer().getId().equals(employer.getId())) {
            throw new ResourceNotFoundException("Job not found for this employer");
        }
        applyRequest(job, request);
        return JobResponse.from(job);
    }

    @Transactional
    public void delete(Long id) {
        User employer = userService.currentUser();
        Job job = getJob(id);
        if (!job.getEmployer().getId().equals(employer.getId())) {
            throw new ResourceNotFoundException("Job not found for this employer");
        }
        jobRepository.delete(job);
    }

    @Transactional(readOnly = true)
    public List<JobResponse> employerJobs() {
        return jobRepository.findByEmployer(userService.currentUser()).stream().map(JobResponse::from).toList();
    }

    private void applyRequest(Job job, JobRequest request) {
        job.setTitle(request.title());
        job.setDescription(request.description());
        job.setSkills(request.skills());
        job.setSalary(request.salary());
        job.setLocation(request.location());
        job.setExperience(request.experience());
        job.setJobType(request.jobType());
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
