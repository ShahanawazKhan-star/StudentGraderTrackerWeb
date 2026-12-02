
package com.student.StudentGraderTrackerWeb.service;

import com.student.StudentGraderTrackerWeb.entity.Semester;
import com.student.StudentGraderTrackerWeb.repository.SemesterRepository;
import com.student.StudentGraderTrackerWeb.repository.StudentMarkRepository;
import com.student.StudentGraderTrackerWeb.exception.ResourceNotFoundException;
import com.student.StudentGraderTrackerWeb.exception.DuplicateResourceException;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SemesterService {

    private final SemesterRepository semesterRepository;
    private final StudentMarkRepository markRepository;

    public SemesterService(
            SemesterRepository semesterRepository,
            StudentMarkRepository markRepository) {
        this.semesterRepository = semesterRepository;
        this.markRepository = markRepository;
    }

    public Semester createSemester(Semester semester) {

        if (semesterRepository.existsBySemesterNumber(
                semester.getSemesterNumber())) {
            throw new DuplicateResourceException(
                    "Semester number already exists");
        }

        return semesterRepository.save(semester);
    }

    public List<Semester> getAllSemesters() {
        return semesterRepository.findAll();
    }

    public Semester getSemesterById(Long id) {
        return semesterRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Semester not found with id: " + id));
    }

    public Semester updateSemester(Long id, Semester updatedSemester) {

        Semester semester = getSemesterById(id);

        if (!semester.getSemesterNumber().equals(
                updatedSemester.getSemesterNumber())
                && semesterRepository.existsBySemesterNumber(
                updatedSemester.getSemesterNumber())) {
            throw new DuplicateResourceException(
                    "Semester number already exists");
        }

        semester.setSemesterNumber(updatedSemester.getSemesterNumber());
        semester.setAcademicYear(updatedSemester.getAcademicYear());
        semester.setSemesterName(updatedSemester.getSemesterName());

        return semesterRepository.save(semester);
    }

    public void deleteSemester(Long id) {

        Semester semester = getSemesterById(id);

        if (markRepository.existsBySemester_Id(id)) {
            throw new IllegalArgumentException(
                    "Cannot delete semester because marks are linked to it");
        }

        semesterRepository.delete(semester);
    }
}
