
package com.student.StudentGraderTrackerWeb.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StudentRankingDTO {

    private Long studentId;
    private String studentName;
    private Double percentage;
    private Double cgpa;
    private Integer rank;
}
