package com.jobportal.dto;

import com.jobportal.model.StudentProfile;
import jakarta.validation.constraints.Size;

public class ProfileDtos {
    public record ProfileRequest(@Size(max = 1000) String skills) {}

    public record ProfileResponse(Long id, UserResponse user, String skills, String resumeFileName) {
        public static ProfileResponse from(StudentProfile profile) {
            return new ProfileResponse(
                    profile.getId(),
                    UserResponse.from(profile.getUser()),
                    profile.getSkills(),
                    profile.getResumeFileName()
            );
        }
    }
}
