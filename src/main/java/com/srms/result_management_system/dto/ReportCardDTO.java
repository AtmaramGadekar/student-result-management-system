package com.srms.result_management_system.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReportCardDTO {

    private String rollNumber;
    private String studentName;
    private String department;
    private Integer semester;
    private List<SubjectScore> subjects;
    private Integer totalMarksObtained;
    private Integer totalMaxMarks;
    private Double percentage;
    private String overallGrade;
    private String overallStatus;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SubjectScore {
        private Long resultId;
        private String subjectCode;
        private String subjectName;
        private Integer maxMarks;
        private Integer passingMarks;
        private Integer marksObtained;
        private String grade;
        private String status;
    }
}