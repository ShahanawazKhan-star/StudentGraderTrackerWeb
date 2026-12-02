
package com.student.StudentGraderTrackerWeb.controller;

import com.student.StudentGraderTrackerWeb.dto.SemesterRequestDTO;
import com.student.StudentGraderTrackerWeb.entity.Semester;
import com.student.StudentGraderTrackerWeb.service.SemesterService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/semesters")
public class SemesterController {

    private final SemesterService semesterService;

    public SemesterController(SemesterService semesterService) {
        this.semesterService = semesterService;
    }

    @PostMapping
    public ResponseEntity<Semester> createSemester(
            @Valid @RequestBody SemesterRequestDTO dto) {
        return ResponseEntity.ok(
                semesterService.createSemester(toEntity(dto)));
    }

    @GetMapping
    public ResponseEntity<List<Semester>> getAllSemesters() {
        return ResponseEntity.ok(semesterService.getAllSemesters());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Semester> getSemesterById(@PathVariable Long id) {
        return ResponseEntity.ok(semesterService.getSemesterById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Semester> updateSemester(
            @PathVariable Long id,
            @Valid @RequestBody SemesterRequestDTO dto) {
        return ResponseEntity.ok(
                semesterService.updateSemester(id, toEntity(dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSemester(@PathVariable Long id) {
        semesterService.deleteSemester(id);
        return ResponseEntity.noContent().build();
    }

    private Semester toEntity(SemesterRequestDTO dto) {
        Semester semester = new Semester();
        semester.setSemesterNumber(dto.getSemesterNumber());
        semester.setAcademicYear(dto.getAcademicYear());
        semester.setSemesterName(dto.getSemesterName());
        return semester;
    }
}
