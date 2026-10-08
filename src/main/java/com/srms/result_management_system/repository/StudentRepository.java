package com.srms.result_management_system.repository;

import com.srms.result_management_system.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    // You can add custom query methods here later, like finding by roll number
    Student findByRollNumber(String rollNumber);
}