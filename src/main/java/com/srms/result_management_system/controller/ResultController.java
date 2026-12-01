package com.srms.result_management_system.controller;
import com.srms.result_management_system.dto.ReportCardDTO;
import com.srms.result_management_system.dto.ResultRequestDTO;
import com.srms.result_management_system.entity.Result;
import com.srms.result_management_system.service.ResultService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
@RestController
@RequestMapping("/api/results")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ResultController {
    private final ResultService resultService;
    @PostMapping
    public ResponseEntity<Result> saveOrUpdateResult(@RequestBody ResultRequestDTO request) {
        return new ResponseEntity<>(resultService.saveOrUpdateResult(request), HttpStatus.CREATED);
    }
    @GetMapping("/report/{rollNumber}")
    public ResponseEntity<ReportCardDTO> getReportCardByRollNumber(@PathVariable String rollNumber) {
        return ResponseEntity.ok(resultService.getReportCardByRollNumber(rollNumber));
    }
    @GetMapping("/reports")
    public ResponseEntity<List<ReportCardDTO>> getAllReportCards() {
        return ResponseEntity.ok(resultService.getAllReportCards());
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Object> deleteResult(@PathVariable Long id) {
        resultService.deleteResult(id);
        return ResponseEntity.ok(Map.of("message", "Result record deleted successfully."));
    }
}