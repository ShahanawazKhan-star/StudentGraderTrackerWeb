
package com.student.StudentGraderTrackerWeb.service;

import com.student.StudentGraderTrackerWeb.entity.Student;
import com.student.StudentGraderTrackerWeb.repository.StudentRepository;
import com.student.StudentGraderTrackerWeb.repository.StudentMarkRepository;
import com.student.StudentGraderTrackerWeb.exception.ResourceNotFoundException;
import com.student.StudentGraderTrackerWeb.exception.DuplicateResourceException;

import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Set;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final StudentMarkRepository markRepository;

    public StudentService(
            StudentRepository studentRepository,
            StudentMarkRepository markRepository) {
        this.studentRepository = studentRepository;
        this.markRepository = markRepository;
    }

    public Student createStudent(Student student) {

        if (studentRepository.existsByEmail(student.getEmail())) {
            throw new DuplicateResourceException("Email already exists");
        }

        if (studentRepository.existsByRollNumber(student.getRollNumber())) {
            throw new DuplicateResourceException("Roll number already exists");
        }

        return studentRepository.save(student);
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public Page<Student> getStudentsPage(
            int page, int size, String sortBy, String direction) {

        Set<String> allowedFields =
                Set.of("id", "name", "email", "rollNumber");

        if (!allowedFields.contains(sortBy)) {
            sortBy = "name";
        }

        Sort.Direction sortDirection =
                "desc".equalsIgnoreCase(direction)
                        ? Sort.Direction.DESC
                        : Sort.Direction.ASC;

        page = Math.max(page, 0);
        size = Math.min(Math.max(size, 1), 100);

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(sortDirection, sortBy)
        );

        return studentRepository.findAll(pageable);
    }

    public Student getStudentById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Student not found with id: " + id));
    }

    public List<Student> searchStudents(
            String name, String email, String rollNumber) {

        if (name != null && !name.isBlank()) {
            return studentRepository.findByNameContainingIgnoreCase(name);
        }

        if (email != null && !email.isBlank()) {
            return studentRepository.findByEmailContainingIgnoreCase(email);
        }

        if (rollNumber != null && !rollNumber.isBlank()) {
            return studentRepository.findByRollNumberContainingIgnoreCase(
                    rollNumber);
        }

        return getAllStudents();
    }

    public Student updateStudent(Long id, Student updatedStudent) {

        Student student = getStudentById(id);

        if (!student.getEmail().equals(updatedStudent.getEmail())
                && studentRepository.existsByEmail(updatedStudent.getEmail())) {
            throw new DuplicateResourceException("Email already exists");
        }

        if (!student.getRollNumber().equals(updatedStudent.getRollNumber())
                && studentRepository.existsByRollNumber(
                updatedStudent.getRollNumber())) {
            throw new DuplicateResourceException("Roll number already exists");
        }

        student.setName(updatedStudent.getName());
        student.setEmail(updatedStudent.getEmail());
        student.setRollNumber(updatedStudent.getRollNumber());

        return studentRepository.save(student);
    }

    public void deleteStudent(Long id) {

        Student student = getStudentById(id);

        if (markRepository.existsByStudent_Id(id)) {
            throw new IllegalArgumentException(
                    "Cannot delete student because academic marks are linked to it");
        }

        studentRepository.delete(student);
    }
}
