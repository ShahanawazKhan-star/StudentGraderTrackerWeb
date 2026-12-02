
package com.student.StudentGraderTrackerWeb.service;

import com.student.StudentGraderTrackerWeb.entity.Subject;
import com.student.StudentGraderTrackerWeb.repository.SubjectRepository;
import com.student.StudentGraderTrackerWeb.repository.StudentMarkRepository;
import com.student.StudentGraderTrackerWeb.exception.ResourceNotFoundException;
import com.student.StudentGraderTrackerWeb.exception.DuplicateResourceException;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SubjectService {

    private final SubjectRepository subjectRepository;
    private final StudentMarkRepository markRepository;

    public SubjectService(
            SubjectRepository subjectRepository,
            StudentMarkRepository markRepository) {
        this.subjectRepository = subjectRepository;
        this.markRepository = markRepository;
    }

    public Subject createSubject(Subject subject) {

        if (subjectRepository.existsBySubjectCode(subject.getSubjectCode())) {
            throw new DuplicateResourceException("Subject code already exists");
        }

        return subjectRepository.save(subject);
    }

    public List<Subject> getAllSubjects() {
        return subjectRepository.findAll();
    }

    public Subject getSubjectById(Long id) {
        return subjectRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Subject not found with id: " + id));
    }

    public Subject updateSubject(Long id, Subject updatedSubject) {

        Subject subject = getSubjectById(id);

        if (!subject.getSubjectCode().equals(updatedSubject.getSubjectCode())
                && subjectRepository.existsBySubjectCode(
                updatedSubject.getSubjectCode())) {
            throw new DuplicateResourceException(
                    "Subject code already exists");
        }

        subject.setSubjectName(updatedSubject.getSubjectName());
        subject.setSubjectCode(updatedSubject.getSubjectCode());
        subject.setDescription(updatedSubject.getDescription());
        subject.setCredits(updatedSubject.getCredits());

        return subjectRepository.save(subject);
    }

    public void deleteSubject(Long id) {

        Subject subject = getSubjectById(id);

        if (markRepository.existsBySubject_Id(id)) {
            throw new IllegalArgumentException(
                    "Cannot delete subject because marks are linked to it");
        }

        subjectRepository.delete(subject);
    }
}
