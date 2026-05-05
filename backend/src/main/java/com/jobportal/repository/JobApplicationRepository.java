package com.jobportal.repository;

import com.jobportal.model.ApplicationStatus;
import com.jobportal.model.Job;
import com.jobportal.model.JobApplication;
import com.jobportal.model.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {
    List<JobApplication> findByStudent(User student);
    List<JobApplication> findByJob(Job job);
    Optional<JobApplication> findByStudentAndJob(User student, Job job);
    long countByStudent(User student);
    long countByJobEmployer(User employer);
    long countByStudentAndStatus(User student, ApplicationStatus status);
}
