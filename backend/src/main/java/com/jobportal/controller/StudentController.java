package com.jobportal.controller;

import com.jobportal.dto.ApplicationDtos.ApplicationResponse;
import com.jobportal.dto.DashboardDtos.StudentDashboard;
import com.jobportal.dto.JobDtos.JobResponse;
import com.jobportal.dto.ProfileDtos.ProfileRequest;
import com.jobportal.dto.ProfileDtos.ProfileResponse;
import com.jobportal.service.StudentService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/student")
@PreAuthorize("hasRole('STUDENT')")
public class StudentController {
    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/dashboard")
    public StudentDashboard dashboard() {
        return studentService.dashboard();
    }

    @GetMapping("/profile")
    public ProfileResponse profile() {
        return studentService.getProfile();
    }

    @PutMapping("/profile")
    public ProfileResponse updateProfile(@Valid @RequestBody ProfileRequest request) {
        return studentService.updateProfile(request);
    }

    @PostMapping("/profile/resume")
    public ProfileResponse uploadResume(@RequestParam MultipartFile file) {
        return studentService.uploadResume(file);
    }

    @PostMapping("/jobs/{jobId}/apply")
    public ApplicationResponse apply(@PathVariable Long jobId) {
        return studentService.apply(jobId);
    }

    @GetMapping("/applications")
    public List<ApplicationResponse> applications() {
        return studentService.applications();
    }

    @PostMapping("/bookmarks/{jobId}")
    public JobResponse saveJob(@PathVariable Long jobId) {
        return studentService.saveJob(jobId);
    }

    @DeleteMapping("/bookmarks/{jobId}")
    public void removeSavedJob(@PathVariable Long jobId) {
        studentService.removeSavedJob(jobId);
    }

    @GetMapping("/bookmarks")
    public List<JobResponse> savedJobs() {
        return studentService.savedJobs();
    }

    @GetMapping("/recommendations")
    public List<JobResponse> recommendations() {
        return studentService.recommendations();
    }
}
