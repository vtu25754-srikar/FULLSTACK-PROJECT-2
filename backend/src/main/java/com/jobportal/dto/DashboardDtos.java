package com.jobportal.dto;

public class DashboardDtos {
    public record StudentDashboard(long totalApplications, long shortlistedJobs, long savedJobs, long recommendedJobs) {}
    public record EmployerDashboard(long jobsPosted, long applicationsReceived) {}
    public record AdminDashboard(long totalUsers, long totalJobs, long totalApplications) {}
}
