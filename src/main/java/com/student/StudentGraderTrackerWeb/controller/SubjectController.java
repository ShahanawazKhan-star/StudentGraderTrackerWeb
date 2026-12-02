package com.student.StudentGraderTrackerWeb.controller;

import com.student.StudentGraderTrackerWeb.dto.SubjectRequestDTO;
import com.student.StudentGraderTrackerWeb.dto.SubjectResponseDTO;
import com.student.StudentGraderTrackerWeb.entity.Subject;
import com.student.StudentGraderTrackerWeb.service.SubjectService;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/subjects")
public class SubjectController {

    private final SubjectService subjectService;

    public SubjectController(SubjectService subjectService) {
        this.subjectService = subjectService;
    }

    @PostMapping
    public ResponseEntity<SubjectResponseDTO> createSubject(
            @Valid @RequestBody SubjectRequestDTO dto) {

        Subject subject = new Subject();
        subject.setSubjectName(dto.getSubjectName());
        subject.setSubjectCode(dto.getSubjectCode());
        subject.setDescription(dto.getDescription());
        subject.setCredits(dto.getCredits());

        Subject saved = subjectService.createSubject(subject);

        return ResponseEntity.ok(toResponse(saved));
    }

    @GetMapping
    public ResponseEntity<List<SubjectResponseDTO>> getAllSubjects() {

        List<SubjectResponseDTO> subjects = subjectService.getAllSubjects()
                .stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(subjects);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SubjectResponseDTO> getSubjectById(
            @PathVariable Long id) {

        Subject subject = subjectService.getSubjectById(id);

        return ResponseEntity.ok(toResponse(subject));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SubjectResponseDTO> updateSubject(
            @PathVariable Long id,
            @Valid @RequestBody SubjectRequestDTO dto) {

        Subject subject = new Subject();
        subject.setSubjectName(dto.getSubjectName());
        subject.setSubjectCode(dto.getSubjectCode());
        subject.setDescription(dto.getDescription());
        subject.setCredits(dto.getCredits());

        Subject updated = subjectService.updateSubject(id, subject);

        return ResponseEntity.ok(toResponse(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSubject(@PathVariable Long id) {

        subjectService.deleteSubject(id);

        return ResponseEntity.noContent().build();
    }

    private SubjectResponseDTO toResponse(Subject subject) {

        return new SubjectResponseDTO(
                subject.getId(),
                subject.getSubjectName(),
                subject.getSubjectCode(),
                subject.getDescription(),
                subject.getCredits()
        );
    }
}