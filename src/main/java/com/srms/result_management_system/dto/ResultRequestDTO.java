package com.srms.result_management_system.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResultRequestDTO {

    private String rollNumber;
    private String subjectCode;
    private Integer marksObtained;
}