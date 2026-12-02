package com.student.StudentGraderTrackerWeb.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StudentMarkRequestDTO {

    @NotNull
    @PositiveOrZero
    private Double marksObtained;

    @NotNull
    @Positive
    private Double maxMarks;
}