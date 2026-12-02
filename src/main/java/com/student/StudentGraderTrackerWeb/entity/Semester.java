
package com.student.StudentGraderTrackerWeb.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "semesters")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Semester {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Integer semesterNumber;

    @Column(nullable = false)
    private String academicYear;

    @Column(nullable = false)
    private String semesterName;
}
