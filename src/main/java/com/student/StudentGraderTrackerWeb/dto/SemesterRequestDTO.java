
package com.student.StudentGraderTrackerWeb.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SemesterRequestDTO {

    @NotNull
    @Positive
    private Integer semesterNumber;

    @NotBlank
    private String academicYear;

    @NotBlank
    private String semesterName;
}
