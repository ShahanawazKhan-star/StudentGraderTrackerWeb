
package com.student.StudentGraderTrackerWeb.service;

import com.student.StudentGraderTrackerWeb.dto.StudentRankingDTO;
import com.student.StudentGraderTrackerWeb.entity.StudentMark;
import com.student.StudentGraderTrackerWeb.repository.StudentMarkRepository;
import com.student.StudentGraderTrackerWeb.repository.StudentRepository;
import com.student.StudentGraderTrackerWeb.repository.SemesterRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.student.StudentGraderTrackerWeb.exception.ResourceNotFoundException;

import java.util.*;

@Service
public class StudentRankingService {

    private final StudentRepository studentRepository;
    private final StudentMarkRepository studentMarkRepository;
    private final GradeCalculationService gradeCalculationService;
    private final SemesterRepository semesterRepository;

    public StudentRankingService(
            StudentRepository studentRepository,
            StudentMarkRepository studentMarkRepository,
            GradeCalculationService gradeCalculationService,
            SemesterRepository semesterRepository) {

        this.studentRepository = studentRepository;
        this.studentMarkRepository = studentMarkRepository;
        this.gradeCalculationService = gradeCalculationService;
        this.semesterRepository = semesterRepository;
    }

    @Transactional(readOnly = true)
    public List<StudentRankingDTO> getStudentRanking() {

        List<StudentRankingDTO> rankings = new ArrayList<>();

        studentRepository.findAll().forEach(student -> {

            List<StudentMark> marks =
                    studentMarkRepository.findAllByStudent_Id(student.getId());

            if (marks.isEmpty()) {
                return;
            }

            var result =
                    gradeCalculationService.calculateResult(student.getId());

            rankings.add(new StudentRankingDTO(
                    student.getId(),
                    student.getName(),
                    result.getOverallPercentage(),
                    result.getCgpa(),
                    0
            ));
        });

        return assignRanks(rankings);
    }

    @Transactional(readOnly = true)
    public List<StudentRankingDTO> getSemesterRanking(Long semesterId) {

        if (!semesterRepository.existsById(semesterId)) {
            throw new ResourceNotFoundException(
                    "Semester not found with id: " + semesterId
            );
        }

        List<StudentRankingDTO> rankings = new ArrayList<>();

        studentRepository.findAll().forEach(student -> {

            List<StudentMark> marks =
                    studentMarkRepository.findAllByStudent_IdAndSemester_Id(
                            student.getId(), semesterId
                    );

            if (marks.isEmpty()) {
                return;
            }

            var result = gradeCalculationService.calculateResult(
                    student.getId(), semesterId
            );

            rankings.add(new StudentRankingDTO(
                    student.getId(),
                    student.getName(),
                    result.getOverallPercentage(),
                    result.getCgpa(),
                    0
            ));
        });

        return assignRanks(rankings);
    }

    private List<StudentRankingDTO> assignRanks(
            List<StudentRankingDTO> rankings) {

        rankings.sort(
                Comparator.comparing(
                        StudentRankingDTO::getCgpa
                ).reversed()
        );

        int rank = 0;
        double previousCgpa = -1;

        for (int i = 0; i < rankings.size(); i++) {

            double currentCgpa = rankings.get(i).getCgpa();

            if (Double.compare(currentCgpa, previousCgpa) != 0) {
                rank = i + 1;
            }

            rankings.get(i).setRank(rank);
            previousCgpa = currentCgpa;
        }

        return rankings;
    }
}
