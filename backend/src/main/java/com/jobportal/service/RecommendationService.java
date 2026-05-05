package com.jobportal.service;

import com.jobportal.dto.JobDtos.JobResponse;
import com.jobportal.model.Job;
import com.jobportal.model.JobApplication;
import com.jobportal.model.StudentProfile;
import com.jobportal.model.User;
import com.jobportal.repository.JobApplicationRepository;
import com.jobportal.repository.JobRepository;
import com.jobportal.repository.StudentProfileRepository;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RecommendationService {
    private final JobRepository jobRepository;
    private final StudentProfileRepository profileRepository;
    private final JobApplicationRepository applicationRepository;

    public RecommendationService(JobRepository jobRepository,
                                 StudentProfileRepository profileRepository,
                                 JobApplicationRepository applicationRepository) {
        this.jobRepository = jobRepository;
        this.profileRepository = profileRepository;
        this.applicationRepository = applicationRepository;
    }

    @Transactional(readOnly = true)
    public List<JobResponse> recommend(User student) {
        String profileSkills = profileRepository.findByUser(student).map(StudentProfile::getSkills).orElse("");
        String appliedKeywords = applicationRepository.findByStudent(student).stream()
                .map(JobApplication::getJob)
                .map(job -> job.getTitle() + " " + job.getSkills())
                .collect(Collectors.joining(" "));
        Set<String> userKeywords = keywords(profileSkills + " " + appliedKeywords);

        return jobRepository.findAll().stream()
                .filter(job -> applicationRepository.findByStudentAndJob(student, job).isEmpty())
                .map(job -> new ScoredJob(job, score(userKeywords, job)))
                .filter(scored -> scored.score > 0)
                .sorted(Comparator.comparingInt(ScoredJob::score).reversed())
                .limit(10)
                .map(scored -> JobResponse.from(scored.job))
                .toList();
    }

    private int score(Set<String> userKeywords, Job job) {
        Set<String> jobKeywords = keywords(job.getTitle() + " " + job.getDescription() + " " + job.getSkills());
        int matches = 0;
        for (String keyword : userKeywords) {
            if (jobKeywords.contains(keyword)) {
                matches++;
            }
        }
        return matches;
    }

    private Set<String> keywords(String text) {
        if (text == null) {
            return Set.of();
        }
        return Arrays.stream(text.toLowerCase().split("[^a-z0-9+#]+"))
                .filter(token -> token.length() > 1)
                .collect(Collectors.toCollection(HashSet::new));
    }

    private record ScoredJob(Job job, int score) {}
}
