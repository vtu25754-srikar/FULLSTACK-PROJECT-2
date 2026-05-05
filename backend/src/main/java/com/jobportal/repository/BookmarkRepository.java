package com.jobportal.repository;

import com.jobportal.model.Bookmark;
import com.jobportal.model.Job;
import com.jobportal.model.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookmarkRepository extends JpaRepository<Bookmark, Long> {
    List<Bookmark> findByStudent(User student);
    Optional<Bookmark> findByStudentAndJob(User student, Job job);
    boolean existsByStudentAndJob(User student, Job job);
    void deleteByStudentAndJob(User student, Job job);
}
