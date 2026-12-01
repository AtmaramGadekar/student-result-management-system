package com.srms.result_management_system.service;

import com.srms.result_management_system.entity.Subject;
import com.srms.result_management_system.exception.ResourceNotFoundException;
import com.srms.result_management_system.repository.ResultRepository;
import com.srms.result_management_system.repository.SubjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SubjectService {

    private final SubjectRepository subjectRepository;
    private final ResultRepository resultRepository;

    @Transactional
    public Subject createSubject(Subject subject) {
        if (subject.getSubjectCode() == null || subject.getSubjectCode().trim().isEmpty()) {
            throw new IllegalArgumentException("Subject code is required.");
        }
        if (subject.getSubjectName() == null || subject.getSubjectName().trim().isEmpty()) {
            throw new IllegalArgumentException("Subject name is required.");
        }

        String normalizedCode = subject.getSubjectCode().trim().toUpperCase();
        if (subjectRepository.existsBySubjectCode(normalizedCode)) {
            throw new IllegalArgumentException("Subject with code " + normalizedCode + " already exists.");
        }

        int maxMarks = (subject.getMaxMarks() != null) ? subject.getMaxMarks() : 100;
        int passingMarks = (subject.getPassingMarks() != null) ? subject.getPassingMarks() : 40;

        if (maxMarks <= 0) {
            throw new IllegalArgumentException("Maximum marks must be greater than 0.");
        }
        if (passingMarks < 0 || passingMarks > maxMarks) {
            throw new IllegalArgumentException("Passing marks must be between 0 and " + maxMarks + ".");
        }

        subject.setSubjectCode(normalizedCode);
        subject.setSubjectName(subject.getSubjectName().trim());
        subject.setMaxMarks(maxMarks);
        subject.setPassingMarks(passingMarks);

        return subjectRepository.save(subject);
    }

    public List<Subject> getAllSubjects() {
        return subjectRepository.findAll();
    }

    public Subject getSubjectById(Long id) {
        return subjectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found with ID: " + id));
    }

    public Subject getSubjectByCode(String subjectCode) {
        String normalizedCode = subjectCode.trim().toUpperCase();
        return subjectRepository.findBySubjectCode(normalizedCode)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found with code: " + normalizedCode));
    }

    @Transactional
    public Subject updateSubject(Long id, Subject updatedData) {
        Subject existing = getSubjectById(id);

        if (updatedData.getSubjectCode() != null && !updatedData.getSubjectCode().trim().isEmpty()) {
            String newCode = updatedData.getSubjectCode().trim().toUpperCase();
            if (!existing.getSubjectCode().equals(newCode) && subjectRepository.existsBySubjectCode(newCode)) {
                throw new IllegalArgumentException("Subject code " + newCode + " is already in use.");
            }
            existing.setSubjectCode(newCode);
        }

        if (updatedData.getSubjectName() != null && !updatedData.getSubjectName().trim().isEmpty()) {
            existing.setSubjectName(updatedData.getSubjectName().trim());
        }

        int newMax = (updatedData.getMaxMarks() != null) ? updatedData.getMaxMarks() : existing.getMaxMarks();
        int newPass = (updatedData.getPassingMarks() != null) ? updatedData.getPassingMarks() : existing.getPassingMarks();

        if (newMax <= 0) {
            throw new IllegalArgumentException("Maximum marks must be greater than 0.");
        }
        if (newPass < 0 || newPass > newMax) {
            throw new IllegalArgumentException("Passing marks must be between 0 and " + newMax + ".");
        }

        existing.setMaxMarks(newMax);
        existing.setPassingMarks(newPass);

        return subjectRepository.save(existing);
    }

    @Transactional
    public void deleteSubject(Long id) {
        Subject existing = getSubjectById(id);
        boolean hasResults = resultRepository.findAll().stream()
                .anyMatch(result -> result.getSubject().getId().equals(existing.getId()));

        if (hasResults) {
            throw new IllegalArgumentException("Cannot delete subject " + existing.getSubjectCode() + " because student marks are already recorded for it.");
        }

        subjectRepository.delete(existing);
    }
}