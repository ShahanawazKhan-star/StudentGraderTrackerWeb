package com.student.StudentGraderTrackerWeb.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SubjectResponseDTO {

    private Long id;
    private String subjectName;
    private String subjectCode;
    private String description;
    private Double credits;
}