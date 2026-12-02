
package com.student.StudentGraderTrackerWeb.service;

import com.student.StudentGraderTrackerWeb.entity.Student;
import com.student.StudentGraderTrackerWeb.entity.Subject;
import com.student.StudentGraderTrackerWeb.entity.Semester;
import com.student.StudentGraderTrackerWeb.entity.StudentMark;
import com.student.StudentGraderTrackerWeb.repository.StudentMarkRepository;
import com.student.StudentGraderTrackerWeb.repository.StudentRepository;
import com.student.StudentGraderTrackerWeb.repository.SubjectRepository;
import com.student.StudentGraderTrackerWeb.repository.SemesterRepository;
import com.student.StudentGraderTrackerWeb.exception.ResourceNotFoundException;
import com.student.StudentGraderTrackerWeb.exception.DuplicateResourceException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StudentMarkService {

    private final StudentMarkRepository markRepository;
    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;
    private final SemesterRepository semesterRepository;

    public StudentMarkService(
            StudentMarkRepository markRepository,
            StudentRepository studentRepository,
            SubjectRepository subjectRepository,
            SemesterRepository semesterRepository) {

        this.markRepository = markRepository;
        this.studentRepository = studentRepository;
        this.subjectRepository = subjectRepository;
        this.semesterRepository = semesterRepository;
    }

    @Transactional
    public StudentMark addMarks(
            Long studentId,
            Long semesterId,
            Long subjectId,
            Double marksObtained,
            Double maxMarks) {

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Student not found"));

        Semester semester = semesterRepository.findById(semesterId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Semester not found"));

        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Subject not found"));

        validateMarks(marksObtained, maxMarks);

        if (markRepository.existsByStudent_IdAndSubject_IdAndSemester_Id(
                studentId, subjectId, semesterId)) {
            throw new DuplicateResourceException(
                    "Marks already exist for this student, subject and semester");
        }

        StudentMark mark = new StudentMark();
        mark.setStudent(student);
        mark.setSubject(subject);
        mark.setSemester(semester);
        mark.setMarksObtained(marksObtained);
        mark.setMaxMarks(maxMarks);

        return markRepository.save(mark);
    }

    public List<StudentMark> getStudentMarks(Long studentId) {

        if (!studentRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Student not found");
        }

        return markRepository.findAllByStudent_Id(studentId);
    }

    public List<StudentMark> getStudentMarksBySemester(
            Long studentId, Long semesterId) {

        validateStudentAndSemester(studentId, semesterId);

        return markRepository.findAllByStudent_IdAndSemester_Id(
                studentId, semesterId);
    }

    public List<StudentMark> getSubjectMarks(Long subjectId) {

        if (!subjectRepository.existsById(subjectId)) {
            throw new ResourceNotFoundException("Subject not found");
        }

        return markRepository.findAllBySubject_Id(subjectId);
    }

    public List<StudentMark> getSubjectMarksBySemester(
            Long subjectId, Long semesterId) {

        if (!subjectRepository.existsById(subjectId)) {
            throw new ResourceNotFoundException("Subject not found");
        }

        if (!semesterRepository.existsById(semesterId)) {
            throw new ResourceNotFoundException("Semester not found");
        }

        return markRepository.findAllBySubject_IdAndSemester_Id(
                subjectId, semesterId);
    }

    @Transactional
    public StudentMark updateMarks(
            Long studentId,
            Long semesterId,
            Long subjectId,
            Double marksObtained,
            Double maxMarks) {

        validateStudentAndSemester(studentId, semesterId);

        StudentMark mark = markRepository
                .findByStudent_IdAndSubject_IdAndSemester_Id(
                        studentId, subjectId, semesterId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Marks not found"));

        validateMarks(marksObtained, maxMarks);

        mark.setMarksObtained(marksObtained);
        mark.setMaxMarks(maxMarks);

        return markRepository.save(mark);
    }

    @Transactional
    public void deleteMarks(
            Long studentId, Long semesterId, Long subjectId) {

        StudentMark mark = markRepository
                .findByStudent_IdAndSubject_IdAndSemester_Id(
                        studentId, subjectId, semesterId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Marks not found"));

        markRepository.delete(mark);
    }

    private void validateStudentAndSemester(
            Long studentId, Long semesterId) {

        if (!studentRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Student not found");
        }

        if (!semesterRepository.existsById(semesterId)) {
            throw new ResourceNotFoundException("Semester not found");
        }
    }

    private void validateMarks(Double marksObtained, Double maxMarks) {

        if (marksObtained == null || maxMarks == null
                || maxMarks <= 0 || marksObtained < 0
                || marksObtained > maxMarks) {

            throw new IllegalArgumentException("Invalid marks");
        }
    }
}
