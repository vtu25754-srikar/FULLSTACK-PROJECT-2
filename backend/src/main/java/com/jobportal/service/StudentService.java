package com.jobportal.service;

import com.jobportal.dto.ApplicationDtos.ApplicationResponse;
import com.jobportal.dto.DashboardDtos.StudentDashboard;
import com.jobportal.dto.JobDtos.JobResponse;
import com.jobportal.dto.ProfileDtos.ProfileRequest;
import com.jobportal.dto.ProfileDtos.ProfileResponse;
import com.jobportal.exception.BadRequestException;
import com.jobportal.exception.ResourceNotFoundException;
import com.jobportal.model.ApplicationStatus;
import com.jobportal.model.Bookmark;
import com.jobportal.model.Job;
import com.jobportal.model.JobApplication;
import com.jobportal.model.StudentProfile;
import com.jobportal.model.User;
import com.jobportal.repository.BookmarkRepository;
import com.jobportal.repository.JobApplicationRepository;
import com.jobportal.repository.StudentProfileRepository;
import java.io.IOException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class StudentService {
    private final UserService userService;
    private final JobService jobService;
    private final StudentProfileRepository profileRepository;
    private final JobApplicationRepository applicationRepository;
    private final BookmarkRepository bookmarkRepository;
    private final RecommendationService recommendationService;

    public StudentService(UserService userService,
                          JobService jobService,
                          StudentProfileRepository profileRepository,
                          JobApplicationRepository applicationRepository,
                          BookmarkRepository bookmarkRepository,
                          RecommendationService recommendationService) {
        this.userService = userService;
        this.jobService = jobService;
        this.profileRepository = profileRepository;
        this.applicationRepository = applicationRepository;
        this.bookmarkRepository = bookmarkRepository;
        this.recommendationService = recommendationService;
    }

    @Transactional
    public ProfileResponse updateProfile(ProfileRequest request) {
        StudentProfile profile = profile();
        profile.setSkills(request.skills());
        return ProfileResponse.from(profile);
    }

    @Transactional
    public ProfileResponse uploadResume(MultipartFile file) {
        if (file.isEmpty()) {
            throw new BadRequestException("Resume file is required");
        }
        try {
            StudentProfile profile = profile();
            profile.setResumeFileName(file.getOriginalFilename());
            profile.setResumeContentType(file.getContentType());
            profile.setResumeData(file.getBytes());
            return ProfileResponse.from(profile);
        } catch (IOException ex) {
            throw new BadRequestException("Could not read uploaded resume");
        }
    }

    @Transactional(readOnly = true)
    public ProfileResponse getProfile() {
        return ProfileResponse.from(profile());
    }

    @Transactional
    public ApplicationResponse apply(Long jobId) {
        User student = userService.currentUser();
        Job job = jobService.getJob(jobId);
        if (applicationRepository.findByStudentAndJob(student, job).isPresent()) {
            throw new BadRequestException("Already applied to this job");
        }
        JobApplication application = new JobApplication();
        application.setStudent(student);
        application.setJob(job);
        return ApplicationResponse.from(applicationRepository.save(application));
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> applications() {
        return applicationRepository.findByStudent(userService.currentUser()).stream()
                .map(ApplicationResponse::from)
                .toList();
    }

    @Transactional
    public JobResponse saveJob(Long jobId) {
        User student = userService.currentUser();
        Job job = jobService.getJob(jobId);
        if (!bookmarkRepository.existsByStudentAndJob(student, job)) {
            Bookmark bookmark = new Bookmark();
            bookmark.setStudent(student);
            bookmark.setJob(job);
            bookmarkRepository.save(bookmark);
        }
        return JobResponse.from(job);
    }

    @Transactional
    public void removeSavedJob(Long jobId) {
        bookmarkRepository.deleteByStudentAndJob(userService.currentUser(), jobService.getJob(jobId));
    }

    @Transactional(readOnly = true)
    public List<JobResponse> savedJobs() {
        return bookmarkRepository.findByStudent(userService.currentUser()).stream()
                .map(Bookmark::getJob)
                .map(JobResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<JobResponse> recommendations() {
        return recommendationService.recommend(userService.currentUser());
    }

    @Transactional(readOnly = true)
    public StudentDashboard dashboard() {
        User student = userService.currentUser();
        return new StudentDashboard(
                applicationRepository.countByStudent(student),
                applicationRepository.countByStudentAndStatus(student, ApplicationStatus.SHORTLISTED),
                bookmarkRepository.findByStudent(student).size(),
                recommendations().size()
        );
    }

    private StudentProfile profile() {
        User user = userService.currentUser();
        return profileRepository.findByUser(user).orElseGet(() -> {
            StudentProfile profile = new StudentProfile();
            profile.setUser(user);
            return profileRepository.save(profile);
        });
    }
}
