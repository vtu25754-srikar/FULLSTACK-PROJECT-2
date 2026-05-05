package com.jobportal.controller;

import com.jobportal.dto.JobDtos.JobResponse;
import com.jobportal.service.JobService;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/jobs")
public class JobController {
    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    @GetMapping
    public List<JobResponse> search(@RequestParam(required = false) String keyword,
                                    @RequestParam(required = false) String location,
                                    @RequestParam(required = false) BigDecimal minSalary,
                                    @RequestParam(required = false) BigDecimal maxSalary,
                                    @RequestParam(required = false) String experience,
                                    @RequestParam(required = false) String jobType,
                                    @RequestParam(defaultValue = "latest") String sortBy) {
        return jobService.search(keyword, location, minSalary, maxSalary, experience, jobType, sortBy);
    }
}
