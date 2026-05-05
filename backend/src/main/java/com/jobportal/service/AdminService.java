package com.jobportal.service;

import com.jobportal.dto.DashboardDtos.AdminDashboard;
import com.jobportal.dto.JobDtos.JobResponse;
import com.jobportal.dto.UserResponse;
import com.jobportal.repository.JobApplicationRepository;
import com.jobportal.repository.JobRepository;
import com.jobportal.repository.UserRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminService {
    private final UserRepository userRepository;
    private final JobRepository jobRepository;
    private final JobApplicationRepository applicationRepository;

    public AdminService(UserRepository userRepository,
                        JobRepository jobRepository,
                        JobApplicationRepository applicationRepository) {
        this.userRepository = userRepository;
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
    }

    @Transactional(readOnly = true)
    public List<UserResponse> users() {
        return userRepository.findAll().stream().map(UserResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<JobResponse> jobs() {
        return jobRepository.findAll().stream().map(JobResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public AdminDashboard dashboard() {
        return new AdminDashboard(userRepository.count(), jobRepository.count(), applicationRepository.count());
    }
}
