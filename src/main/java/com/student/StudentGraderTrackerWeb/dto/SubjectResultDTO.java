package com.student.StudentGraderTrackerWeb.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SubjectResultDTO {

    private String subjectName;
    private String subjectCode;
    private Double credits;
    private Double marksObtained;
    private Double maxMarks;
    private Double percentage;
    private String grade;
    private Integer gradePoint;
    private String result;
}