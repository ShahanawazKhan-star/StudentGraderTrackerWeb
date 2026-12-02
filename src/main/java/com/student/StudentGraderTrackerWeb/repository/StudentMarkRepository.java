
package com.student.StudentGraderTrackerWeb.repository;

import com.student.StudentGraderTrackerWeb.entity.StudentMark;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentMarkRepository extends JpaRepository<StudentMark, Long> {

    List<StudentMark> findAllByStudent_Id(Long studentId);

    List<StudentMark> findAllBySubject_Id(Long subjectId);

    List<StudentMark> findAllByStudent_IdAndSemester_Id(
            Long studentId, Long semesterId);

    List<StudentMark> findAllBySubject_IdAndSemester_Id(
            Long subjectId, Long semesterId);

    Optional<StudentMark> findByStudent_IdAndSubject_IdAndSemester_Id(
            Long studentId, Long subjectId, Long semesterId);

    boolean existsByStudent_IdAndSubject_IdAndSemester_Id(
            Long studentId, Long subjectId, Long semesterId);

    boolean existsByStudent_Id(Long studentId);

    boolean existsBySubject_Id(Long subjectId);

    boolean existsBySemester_Id(Long semesterId);
}
