
package com.student.StudentGraderTrackerWeb.service;

import com.student.StudentGraderTrackerWeb.dto.StudentResultDTO;
import com.student.StudentGraderTrackerWeb.dto.SubjectResultDTO;
import com.student.StudentGraderTrackerWeb.entity.Student;
import com.student.StudentGraderTrackerWeb.entity.StudentMark;
import com.student.StudentGraderTrackerWeb.repository.StudentMarkRepository;
import com.student.StudentGraderTrackerWeb.repository.StudentRepository;
import com.student.StudentGraderTrackerWeb.repository.SemesterRepository;
import com.student.StudentGraderTrackerWeb.exception.ResourceNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class GradeCalculationService {

    private final StudentRepository studentRepository;
    private final StudentMarkRepository markRepository;
    private final SemesterRepository semesterRepository;

    public GradeCalculationService(
            StudentRepository studentRepository,
            StudentMarkRepository markRepository,
            SemesterRepository semesterRepository) {

        this.studentRepository = studentRepository;
        this.markRepository = markRepository;
        this.semesterRepository = semesterRepository;
    }

    // Overall result across all semesters
    @Transactional(readOnly = true)
    public StudentResultDTO calculateResult(Long studentId) {

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Student not found"));

        List<StudentMark> marks =
                markRepository.findAllByStudent_Id(studentId);

        return calculate(student, marks);
    }

    // Result of a particular semester
    @Transactional(readOnly = true)
    public StudentResultDTO calculateResult(
            Long studentId, Long semesterId) {

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Student not found"));

        if (!semesterRepository.existsById(semesterId)) {
            throw new ResourceNotFoundException("Semester not found");
        }

        List<StudentMark> marks =
                markRepository.findAllByStudent_IdAndSemester_Id(
                        studentId, semesterId);

        return calculate(student, marks);
    }

    private StudentResultDTO calculate(
            Student student, List<StudentMark> marks) {

        if (marks.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No marks found for this student");
        }

        double totalMarks = 0;
        double totalMaxMarks = 0;

        double weightedGradePoints = 0;
        double totalCredits = 0;

        boolean failed = false;

        List<SubjectResultDTO> subjectResults = new ArrayList<>();

        for (StudentMark mark : marks) {

            double obtained = mark.getMarksObtained();
            double maximum = mark.getMaxMarks();

            double percentage = (obtained / maximum) * 100;

            int gradePoint;
            String grade;

            if (percentage >= 91) {
                grade = "A+";
                gradePoint = 10;
            } else if (percentage >= 81) {
                grade = "A";
                gradePoint = 9;
            } else if (percentage >= 71) {
                grade = "B+";
                gradePoint = 8;
            } else if (percentage >= 61) {
                grade = "B";
                gradePoint = 7;
            } else if (percentage >= 51) {
                grade = "C+";
                gradePoint = 6;
            } else if (percentage >= 41) {
                grade = "C";
                gradePoint = 5;
            } else if (percentage >= 31) {
                grade = "D";
                gradePoint = 4;
            } else {
                grade = "F";
                gradePoint = 0;
            }

            String result = gradePoint == 0 ? "FAIL" : "PASS";

            if (gradePoint == 0) {
                failed = true;
            }

            double credits = mark.getSubject().getCredits();

            totalMarks += obtained;
            totalMaxMarks += maximum;

            weightedGradePoints += gradePoint * credits;
            totalCredits += credits;

            SubjectResultDTO subjectResult = new SubjectResultDTO(
                    mark.getSubject().getSubjectName(),
                    mark.getSubject().getSubjectCode(),
                    credits,
                    obtained,
                    maximum,
                    round(percentage),
                    grade,
                    gradePoint,
                    result
            );

            subjectResults.add(subjectResult);
        }

        double overallPercentage =
                (totalMarks / totalMaxMarks) * 100;

        double cgpa = weightedGradePoints / totalCredits;

        String overallResult = failed ? "FAIL" : "PASS";

        return new StudentResultDTO(
                student.getId(),
                student.getName(),
                round(totalMarks),
                round(totalMaxMarks),
                round(overallPercentage),
                round(cgpa),
                overallResult,
                subjectResults
        );
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
