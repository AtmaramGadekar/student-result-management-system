package com.srms.result_management_system.service;

import com.srms.result_management_system.entity.Result;
import com.srms.result_management_system.repository.ResultRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ResultService {

    @Autowired
    private ResultRepository resultRepository;

    public Result saveResult(Result result) {
        // Automatically calculate the grade before saving to the database
        result.setGrade(calculateGrade(result.getMarksObtained()));
        return resultRepository.save(result);
    }

    public List<Result> getResultsByStudentId(Long studentId) {
        return resultRepository.findByStudentId(studentId);
    }

    // Simple grading logic helper method
    private String calculateGrade(Double marks) {
        if (marks >= 90) return "A+";
        if (marks >= 80) return "A";
        if (marks >= 70) return "B";
        if (marks >= 60) return "C";
        if (marks >= 50) return "D";
        return "F";
    }
    // Calculates the weighted GPA based on credits and grades
    public Double calculateStudentGPA(Long studentId) {
        List<Result> results = resultRepository.findByStudentId(studentId);
        if (results.isEmpty()) return 0.0;

        double totalPoints = 0;
        int totalCredits = 0;

        for (Result result : results) {
            int credits = result.getCourse().getCredits();
            double gradeValue = convertGradeToPoints(result.getGrade());
            
            totalPoints += (gradeValue * credits);
            totalCredits += credits;
        }

        if (totalCredits == 0) return 0.0;
        return Math.round((totalPoints / totalCredits) * 100.0) / 100.0; // Rounds to 2 decimal places
    }

    // Helper method to assign point values to letter grades
    private double convertGradeToPoints(String grade) {
        switch (grade) {
            case "A+": return 4.0;
            case "A": return 4.0;
            case "B": return 3.0;
            case "C": return 2.0;
            case "D": return 1.0;
            default: return 0.0; // F
        }
    }
}