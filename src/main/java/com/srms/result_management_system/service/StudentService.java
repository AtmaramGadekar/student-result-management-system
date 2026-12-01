package com.srms.result_management_system.service;

import com.srms.result_management_system.entity.Result;
import com.srms.result_management_system.entity.Student;
import com.srms.result_management_system.exception.ResourceNotFoundException;
import com.srms.result_management_system.repository.ResultRepository;
import com.srms.result_management_system.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository studentRepository;
    private final ResultRepository resultRepository;

    @Transactional
    public Student createStudent(Student student) {
        if (student.getRollNumber() == null || student.getRollNumber().trim().isEmpty()) {
            throw new IllegalArgumentException("Roll number is required.");
        }
        if (student.getName() == null || student.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Student name is required.");
        }

        String normalizedRoll = student.getRollNumber().trim().toUpperCase();
        if (studentRepository.existsByRollNumber(normalizedRoll)) {
            throw new IllegalArgumentException("Student with roll number " + normalizedRoll + " already exists.");
        }

        if (student.getEmail() != null && !student.getEmail().trim().isEmpty()) {
            String normalizedEmail = student.getEmail().trim().toLowerCase();
            if (studentRepository.existsByEmail(normalizedEmail)) {
                throw new IllegalArgumentException("Email " + normalizedEmail + " is already registered.");
            }
            student.setEmail(normalizedEmail);
        } else {
            student.setEmail(null);
        }

        student.setRollNumber(normalizedRoll);
        student.setName(student.getName().trim());
        student.setDepartment(student.getDepartment() != null ? student.getDepartment().trim() : "General");

        return studentRepository.save(student);
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public Student getStudentById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + id));
    }

    public Student getStudentByRollNumber(String rollNumber) {
        String normalizedRoll = rollNumber.trim().toUpperCase();
        return studentRepository.findByRollNumber(normalizedRoll)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with roll number: " + normalizedRoll));
    }

    public List<Student> getStudentsByDepartmentAndSemester(String department, Integer semester) {
        return studentRepository.findByDepartmentAndSemester(department.trim(), semester);
    }

    @Transactional
    public Student updateStudent(Long id, Student updatedData) {
        Student existing = getStudentById(id);

        if (updatedData.getRollNumber() != null && !updatedData.getRollNumber().trim().isEmpty()) {
            String newRoll = updatedData.getRollNumber().trim().toUpperCase();
            if (!existing.getRollNumber().equals(newRoll) && studentRepository.existsByRollNumber(newRoll)) {
                throw new IllegalArgumentException("Roll number " + newRoll + " is already assigned to another student.");
            }
            existing.setRollNumber(newRoll);
        }

        if (updatedData.getName() != null && !updatedData.getName().trim().isEmpty()) {
            existing.setName(updatedData.getName().trim());
        }

        if (updatedData.getDepartment() != null && !updatedData.getDepartment().trim().isEmpty()) {
            existing.setDepartment(updatedData.getDepartment().trim());
        }

        if (updatedData.getSemester() != null) {
            existing.setSemester(updatedData.getSemester());
        }

        if (updatedData.getEmail() != null) {
            String newEmail = updatedData.getEmail().trim().toLowerCase();
            if (newEmail.isEmpty()) {
                existing.setEmail(null);
            } else {
                if (!newEmail.equals(existing.getEmail()) && studentRepository.existsByEmail(newEmail)) {
                    throw new IllegalArgumentException("Email " + newEmail + " is already registered.");
                }
                existing.setEmail(newEmail);
            }
        }

        return studentRepository.save(existing);
    }

    @Transactional
    public void deleteStudent(Long id) {
        Student existing = getStudentById(id);
        List<Result> studentResults = resultRepository.findByStudentId(existing.getId());
        if (!studentResults.isEmpty()) {
            resultRepository.deleteAll(studentResults);
        }
        studentRepository.delete(existing);
    }
}