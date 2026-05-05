package com.jobportal.repository;

import com.jobportal.model.Job;
import com.jobportal.model.User;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JobRepository extends JpaRepository<Job, Long> {
    List<Job> findByEmployer(User employer);
    long countByEmployer(User employer);

    @Query("""
        select j from Job j
        where (:location is null or lower(j.location) like lower(concat('%', :location, '%')))
          and (:experience is null or lower(j.experience) like lower(concat('%', :experience, '%')))
          and (:jobType is null or lower(j.jobType) = lower(:jobType))
          and (:minSalary is null or j.salary >= :minSalary)
          and (:maxSalary is null or j.salary <= :maxSalary)
          and (:keyword is null or lower(j.title) like lower(concat('%', :keyword, '%'))
               or lower(j.description) like lower(concat('%', :keyword, '%'))
               or lower(j.skills) like lower(concat('%', :keyword, '%')))
    """)
    List<Job> search(@Param("keyword") String keyword,
                     @Param("location") String location,
                     @Param("minSalary") BigDecimal minSalary,
                     @Param("maxSalary") BigDecimal maxSalary,
                     @Param("experience") String experience,
                     @Param("jobType") String jobType,
                     Sort sort);
}
