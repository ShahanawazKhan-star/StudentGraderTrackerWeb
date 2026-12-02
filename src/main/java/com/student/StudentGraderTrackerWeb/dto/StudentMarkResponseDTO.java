
package com.student.StudentGraderTrackerWeb.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StudentMarkResponseDTO {

    private Long id;
    private Long studentId;
    private Long subjectId;
    private Long semesterId;
    private Double marksObtained;
    private Double maxMarks;
    private Double percentage;
}
