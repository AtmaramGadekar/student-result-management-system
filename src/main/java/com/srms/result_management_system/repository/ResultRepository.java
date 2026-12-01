package com.srms.result_management_system.repository;

import com.srms.result_management_system.entity.Result;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ResultRepository extends JpaRepository<Result, Long> {

    List<Result> findByStudentId(Long studentId);

    List<Result> findByStudentRollNumber(String rollNumber);

    Optional<Result> findByStudentIdAndSubjectId(Long studentId, Long subjectId);

    boolean existsByStudentIdAndSubjectId(Long studentId, Long subjectId);

    @Query("SELECT r FROM Result r JOIN FETCH r.subject WHERE r.student.rollNumber = :rollNumber")
    List<Result> findDetailedResultsByRollNumber(@Param("rollNumber") String rollNumber);
}