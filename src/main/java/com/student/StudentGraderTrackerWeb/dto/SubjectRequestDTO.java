package com.student.StudentGraderTrackerWeb.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SubjectRequestDTO {

    @NotBlank
    private String subjectName;

    @NotBlank
    private String subjectCode;

    private String description;

    @NotNull
    @Positive
    private Double credits;
}