package com.student.StudentGraderTrackerWeb.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StudentResultDTO {

    private Long studentId;
    private String studentName;

    private Double totalMarks;
    private Double totalMaxMarks;
    private Double overallPercentage;
    private Double cgpa;

    private String overallResult;

    private List<SubjectResultDTO> subjectResults;
}