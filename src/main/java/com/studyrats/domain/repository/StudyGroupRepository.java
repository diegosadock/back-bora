package com.studyrats.domain.repository;

import com.studyrats.domain.model.studygroup.StudyGroup;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StudyGroupRepository {
    StudyGroup save(StudyGroup group);
    Optional<StudyGroup> findByPublicId(UUID publicId);
    Optional<StudyGroup> findById(Long id);
    Optional<StudyGroup> findByInviteCode(String inviteCode);
    List<StudyGroup> findAll();
    void delete(StudyGroup group);
    boolean existsByInviteCode(String inviteCode);
}
