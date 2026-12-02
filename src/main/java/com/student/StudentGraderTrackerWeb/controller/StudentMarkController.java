
package com.student.StudentGraderTrackerWeb.controller;

import com.student.StudentGraderTrackerWeb.dto.StudentMarkRequestDTO;
import com.student.StudentGraderTrackerWeb.dto.StudentMarkResponseDTO;
import com.student.StudentGraderTrackerWeb.entity.StudentMark;
import com.student.StudentGraderTrackerWeb.service.StudentMarkService;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/marks")
public class StudentMarkController {

    private final StudentMarkService markService;

    public StudentMarkController(StudentMarkService markService) {
        this.markService = markService;
    }

    @PostMapping("/student/{studentId}/semester/{semesterId}/subject/{subjectId}")
    public ResponseEntity<StudentMarkResponseDTO> addMarks(
            @PathVariable Long studentId,
            @PathVariable Long semesterId,
            @PathVariable Long subjectId,
            @Valid @RequestBody StudentMarkRequestDTO dto) {

        StudentMark mark = markService.addMarks(
                studentId, semesterId, subjectId,
                dto.getMarksObtained(), dto.getMaxMarks());

        return ResponseEntity.ok(toResponse(mark));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<StudentMarkResponseDTO>> getStudentMarks(
            @PathVariable Long studentId) {

        List<StudentMarkResponseDTO> marks = markService
                .getStudentMarks(studentId)
                .stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(marks);
    }

    @GetMapping("/student/{studentId}/semester/{semesterId}")
    public ResponseEntity<List<StudentMarkResponseDTO>> getStudentMarksBySemester(
            @PathVariable Long studentId,
            @PathVariable Long semesterId) {

        List<StudentMarkResponseDTO> marks = markService
                .getStudentMarksBySemester(studentId, semesterId)
                .stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(marks);
    }

    @GetMapping("/subject/{subjectId}")
    public ResponseEntity<List<StudentMarkResponseDTO>> getSubjectMarks(
            @PathVariable Long subjectId) {

        List<StudentMarkResponseDTO> marks = markService
                .getSubjectMarks(subjectId)
                .stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(marks);
    }

    @GetMapping("/subject/{subjectId}/semester/{semesterId}")
    public ResponseEntity<List<StudentMarkResponseDTO>> getSubjectMarksBySemester(
            @PathVariable Long subjectId,
            @PathVariable Long semesterId) {

        List<StudentMarkResponseDTO> marks = markService
                .getSubjectMarksBySemester(subjectId, semesterId)
                .stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(marks);
    }

    @PutMapping("/student/{studentId}/semester/{semesterId}/subject/{subjectId}")
    public ResponseEntity<StudentMarkResponseDTO> updateMarks(
            @PathVariable Long studentId,
            @PathVariable Long semesterId,
            @PathVariable Long subjectId,
            @Valid @RequestBody StudentMarkRequestDTO dto) {

        StudentMark updated = markService.updateMarks(
                studentId, semesterId, subjectId,
                dto.getMarksObtained(), dto.getMaxMarks());

        return ResponseEntity.ok(toResponse(updated));
    }

    @DeleteMapping("/student/{studentId}/semester/{semesterId}/subject/{subjectId}")
    public ResponseEntity<Void> deleteMarks(
            @PathVariable Long studentId,
            @PathVariable Long semesterId,
            @PathVariable Long subjectId) {

        markService.deleteMarks(studentId, semesterId, subjectId);

        return ResponseEntity.noContent().build();
    }

    private StudentMarkResponseDTO toResponse(StudentMark mark) {

        double percentage =
                (mark.getMarksObtained() / mark.getMaxMarks()) * 100;

        return new StudentMarkResponseDTO(
                mark.getId(),
                mark.getStudent().getId(),
                mark.getSubject().getId(),
                mark.getSemester().getId(),
                mark.getMarksObtained(),
                mark.getMaxMarks(),
                Math.round(percentage * 100.0) / 100.0
        );
    }
}
