
package com.student.StudentGraderTrackerWeb.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "subjects")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Subject {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String subjectName;

    @Column(nullable = false, unique = true)
    private String subjectCode;

    private String description;

    @Column(nullable = false)
    private Double credits;

    @OneToMany(mappedBy = "subject")
    private List<StudentMark> studentMarks = new ArrayList<>();
}
