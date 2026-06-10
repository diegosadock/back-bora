package com.studyrats.domain.repository;

import com.studyrats.domain.model.user.User;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository {
    User save(User user);
    Optional<User> findByPublicId(UUID publicId);
    Optional<User> findById(Long id);
    List<User> findAll();
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    void delete(User user);
}
