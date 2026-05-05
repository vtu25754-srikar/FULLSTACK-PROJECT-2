package com.jobportal.repository;

import com.jobportal.model.StudentProfile;
import com.jobportal.model.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentProfileRepository extends JpaRepository<StudentProfile, Long> {
    Optional<StudentProfile> findByUser(User user);
}
