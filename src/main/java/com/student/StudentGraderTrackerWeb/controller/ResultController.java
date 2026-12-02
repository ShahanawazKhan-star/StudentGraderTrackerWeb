
package com.student.StudentGraderTrackerWeb.controller;

import com.student.StudentGraderTrackerWeb.dto.StudentResultDTO;
import com.student.StudentGraderTrackerWeb.service.GradeCalculationService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/results")
public class ResultController {

    private final GradeCalculationService gradeCalculationService;

    public ResultController(
            GradeCalculationService gradeCalculationService) {

        this.gradeCalculationService = gradeCalculationService;
    }

    // Overall result
    @GetMapping("/student/{studentId}")
    public ResponseEntity<StudentResultDTO> getStudentResult(
            @PathVariable Long studentId) {

        StudentResultDTO result =
                gradeCalculationService.calculateResult(studentId);

        return ResponseEntity.ok(result);
    }

    // Semester-wise result
    @GetMapping("/student/{studentId}/semester/{semesterId}")
    public ResponseEntity<StudentResultDTO> getSemesterResult(
            @PathVariable Long studentId,
            @PathVariable Long semesterId) {

        StudentResultDTO result =
                gradeCalculationService.calculateResult(
                        studentId, semesterId);

        return ResponseEntity.ok(result);
    }
}
