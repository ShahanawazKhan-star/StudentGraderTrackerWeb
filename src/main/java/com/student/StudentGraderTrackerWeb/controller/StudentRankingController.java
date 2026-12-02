
package com.student.StudentGraderTrackerWeb.controller;

import com.student.StudentGraderTrackerWeb.dto.StudentRankingDTO;
import com.student.StudentGraderTrackerWeb.service.StudentRankingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rankings")
public class StudentRankingController {

    private final StudentRankingService studentRankingService;

    public StudentRankingController(
            StudentRankingService studentRankingService) {
        this.studentRankingService = studentRankingService;
    }

    @GetMapping
    public ResponseEntity<List<StudentRankingDTO>> getStudentRanking() {
        return ResponseEntity.ok(
                studentRankingService.getStudentRanking()
        );
    }

    @GetMapping("/semester/{semesterId}")
    public ResponseEntity<List<StudentRankingDTO>> getSemesterRanking(
            @PathVariable Long semesterId) {

        return ResponseEntity.ok(
                studentRankingService.getSemesterRanking(semesterId)
        );
    }
}
