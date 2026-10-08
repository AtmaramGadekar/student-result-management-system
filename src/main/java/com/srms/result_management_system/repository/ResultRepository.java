package com.srms.result_management_system.repository;

import com.srms.result_management_system.entity.Result;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ResultRepository extends JpaRepository<Result, Long> {
    // Custom method to fetch all results for a specific student
    List<Result> findByStudentId(Long studentId);
}