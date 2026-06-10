package com.studyrats.application.service;

import com.studyrats.domain.exception.DuplicatedResourceException;
import com.studyrats.domain.exception.ResourceNotFoundException;
import com.studyrats.domain.model.user.User;
import com.studyrats.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;

    @Transactional
    public User create(User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new DuplicatedResourceException("Email already exists");
        }
        if (user.getPublicId() == null) {
            user.setPublicId(UUID.randomUUID());
        }
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        return userRepository.save(user);
    }

    public User findByPublicId(UUID publicId) {
        return userRepository.findByPublicId(publicId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Transactional
    public User update(UUID publicId, User updatedFields) {
        User user = findByPublicId(publicId);
        user.setName(updatedFields.getName());
        user.setCountry(updatedFields.getCountry());
        user.setCity(updatedFields.getCity());
        user.setCourse(updatedFields.getCourse());
        user.setInstitution(updatedFields.getInstitution());
        user.setUpdatedAt(LocalDateTime.now());
        return userRepository.save(user);
    }

    @Transactional
    public void delete(UUID publicId) {
        User user = findByPublicId(publicId);
        userRepository.delete(user);
    }
}
