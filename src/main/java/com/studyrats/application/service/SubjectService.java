package com.studyrats.application.service;

import com.studyrats.domain.exception.ResourceNotFoundException;
import com.studyrats.domain.model.subject.Subject;
import com.studyrats.domain.repository.SubjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SubjectService {

    private final SubjectRepository subjectRepository;

    @Transactional
    public Subject create(Subject subject) {
        if (subject.getPublicId() == null) {
            subject.setPublicId(UUID.randomUUID());
        }
        subject.setCreatedAt(LocalDateTime.now());
        subject.setUpdatedAt(LocalDateTime.now());
        return subjectRepository.save(subject);
    }

    public Subject findByPublicId(UUID publicId) {
        return subjectRepository.findByPublicId(publicId)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found"));
    }

    public Subject findById(Long id) {
        return subjectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found"));
    }

    public List<Subject> findAll() {
        return subjectRepository.findAll();
    }

    @Transactional
    public Subject update(UUID publicId, Subject updatedFields) {
        Subject subject = findByPublicId(publicId);
        subject.setName(updatedFields.getName());
        subject.setDescription(updatedFields.getDescription());
        subject.setCategory(updatedFields.getCategory());
        subject.setUpdatedAt(LocalDateTime.now());
        return subjectRepository.save(subject);
    }

    @Transactional
    public void delete(UUID publicId) {
        Subject subject = findByPublicId(publicId);
        subjectRepository.delete(subject);
    }
}
