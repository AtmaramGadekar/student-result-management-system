package com.srms.result_management_system.service;

import com.srms.result_management_system.entity.Student;
import com.srms.result_management_system.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentService {

    @Autowired
    private StudentRepository studentRepository;

    // Method to save a new student
    public Student addStudent(Student student) {
        return studentRepository.save(student);
    }

    // Method to fetch all students
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }
    // Method to update an existing student
    public Student updateStudent(Long id, Student updatedStudent) {
        Student existingStudent = studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        
        existingStudent.setName(updatedStudent.getName());
        existingStudent.setEmail(updatedStudent.getEmail());
        // Roll number is usually permanent, so we don't update it here
        
        return studentRepository.save(existingStudent);
    }

    // Method to delete a student
    public void deleteStudent(Long id) {
        studentRepository.deleteById(id);
    }
}