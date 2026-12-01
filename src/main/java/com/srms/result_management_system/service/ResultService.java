package com.srms.result_management_system.service;

import com.srms.result_management_system.dto.ReportCardDTO;
import com.srms.result_management_system.dto.ResultRequestDTO;
import com.srms.result_management_system.entity.Result;
import com.srms.result_management_system.entity.Student;
import com.srms.result_management_system.entity.Subject;
import com.srms.result_management_system.exception.ResourceNotFoundException;
import com.srms.result_management_system.repository.ResultRepository;
import com.srms.result_management_system.repository.StudentRepository;
import com.srms.result_management_system.repository.SubjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ResultService {

    private final ResultRepository resultRepository;
    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;

    @Transactional
    public Result saveOrUpdateResult(ResultRequestDTO request) {
        if (request.getRollNumber() == null || request.getRollNumber().trim().isEmpty()) {
            throw new IllegalArgumentException("Student roll number is required.");
        }
        if (request.getSubjectCode() == null || request.getSubjectCode().trim().isEmpty()) {
            throw new IllegalArgumentException("Subject code is required.");
        }
        if (request.getMarksObtained() == null) {
            throw new IllegalArgumentException("Marks obtained is required.");
        }

        String normalizedRoll = request.getRollNumber().trim().toUpperCase();
        String normalizedCode = request.getSubjectCode().trim().toUpperCase();

        Student student = studentRepository.findByRollNumber(normalizedRoll)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with roll number: " + normalizedRoll));

        Subject subject = subjectRepository.findBySubjectCode(normalizedCode)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found with code: " + normalizedCode));

        int marks = request.getMarksObtained();
        if (marks < 0 || marks > subject.getMaxMarks()) {
            throw new IllegalArgumentException(
                    "Marks for " + subject.getSubjectName() + " must be between 0 and " + subject.getMaxMarks() + "."
            );
        }

        Result result = resultRepository.findByStudentIdAndSubjectId(student.getId(), subject.getId())
                .orElse(Result.builder()
                        .student(student)
                        .subject(subject)
                        .build());

        result.setMarksObtained(marks);
        return resultRepository.save(result);
    }

    @Transactional(readOnly = true)
    public ReportCardDTO getReportCardByRollNumber(String rollNumber) {
        if (rollNumber == null || rollNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Roll number is required.");
        }

        String normalizedRoll = rollNumber.trim().toUpperCase();
        Student student = studentRepository.findByRollNumber(normalizedRoll)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with roll number: " + normalizedRoll));

        List<Result> results = resultRepository.findDetailedResultsByRollNumber(normalizedRoll);

        List<ReportCardDTO.SubjectScore> subjectScores = new ArrayList<>();
        int totalObtained = 0;
        int totalMax = 0;
        boolean hasFailedSubject = false;

        for (Result r : results) {
            Subject sub = r.getSubject();
            int obtained = r.getMarksObtained();
            int max = sub.getMaxMarks();
            int passing = sub.getPassingMarks();

            totalObtained += obtained;
            totalMax += max;

            boolean passed = obtained >= passing;
            if (!passed) {
                hasFailedSubject = true;
            }

            double subjectPercent = (max > 0) ? (obtained * 100.0) / max : 0.0;
            String subjectGrade = passed ? calculateGrade(subjectPercent) : "F";

            subjectScores.add(ReportCardDTO.SubjectScore.builder()
                    .resultId(r.getId())
                    .subjectCode(sub.getSubjectCode())
                    .subjectName(sub.getSubjectName())
                    .maxMarks(max)
                    .passingMarks(passing)
                    .marksObtained(obtained)
                    .grade(subjectGrade)
                    .status(passed ? "PASS" : "FAIL")
                    .build());
        }

        double overallPercentage = (totalMax > 0)
                ? Math.round(((totalObtained * 100.0) / totalMax) * 100.0) / 100.0
                : 0.0;

        String overallStatus;
        String overallGrade;

        if (subjectScores.isEmpty()) {
            overallStatus = "PENDING";
            overallGrade = "N/A";
        } else if (hasFailedSubject) {
            overallStatus = "FAIL";
            overallGrade = "F";
        } else {
            overallStatus = "PASS";
            overallGrade = calculateGrade(overallPercentage);
        }

        return ReportCardDTO.builder()
                .rollNumber(student.getRollNumber())
                .studentName(student.getName())
                .department(student.getDepartment())
                .semester(student.getSemester())
                .subjects(subjectScores)
                .totalMarksObtained(totalObtained)
                .totalMaxMarks(totalMax)
                .percentage(overallPercentage)
                .overallGrade(overallGrade)
                .overallStatus(overallStatus)
                .build();
    }

    @Transactional(readOnly = true)
    public List<ReportCardDTO> getAllReportCards() {
        return studentRepository.findAll().stream()
                .map(student -> getReportCardByRollNumber(student.getRollNumber()))
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteResult(Long resultId) {
        Result result = resultRepository.findById(resultId)
                .orElseThrow(() -> new ResourceNotFoundException("Result record not found with ID: " + resultId));
        resultRepository.delete(result);
    }

    private String calculateGrade(double percentage) {
        if (percentage >= 90.0) return "O";
        if (percentage >= 80.0) return "A+";
        if (percentage >= 70.0) return "A";
        if (percentage >= 60.0) return "B+";
        if (percentage >= 50.0) return "B";
        if (percentage >= 40.0) return "C";
        return "F";
    }
}