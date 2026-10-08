package com.srms.result_management_system.controller;

import com.srms.result_management_system.entity.Result;
import com.srms.result_management_system.service.ResultService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/results") // <-- This is the exact path it couldn't find
public class ResultController {
    
    @Autowired
    private ResultService resultService;

    @PostMapping
    public Result addResult(@RequestBody Result result) {
        return resultService.saveResult(result);
    }

    @GetMapping("/student/{studentId}")
    public List<Result> getStudentResults(@PathVariable Long studentId) {
        return resultService.getResultsByStudentId(studentId);
    }
    // GET endpoint to fetch the calculated GPA
    @GetMapping("/student/{studentId}/gpa")
    public Double getStudentGPA(@PathVariable Long studentId) {
        return resultService.calculateStudentGPA(studentId);
    }
}