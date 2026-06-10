package com.studyrats.application.service;

import com.studyrats.domain.exception.DuplicatedResourceException;
import com.studyrats.domain.exception.ResourceNotFoundException;
import com.studyrats.domain.model.achievement.Achievement;
import com.studyrats.domain.model.subject.Subject;
import com.studyrats.domain.model.user.User;
import com.studyrats.domain.repository.AchievementRepository;
import com.studyrats.domain.repository.SubjectRepository;
import com.studyrats.domain.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CrudServicesTest {

    @Mock private UserRepository userRepository;
    @Mock private SubjectRepository subjectRepository;
    @Mock private AchievementRepository achievementRepository;

    private User user;
    private Subject subject;
    private Achievement achievement;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .publicId(UUID.randomUUID())
                .name("Diego")
                .email("diego@bora.dev")
                .country("BR")
                .city("Sao Paulo")
                .course("ADS")
                .institution("Universidade")
                .build();
        subject = Subject.builder()
                .id(2L)
                .publicId(UUID.randomUUID())
                .name("Qualidade")
                .description("Testes e metricas")
                .category("Software")
                .build();
        achievement = Achievement.builder()
                .id(3L)
                .publicId(UUID.randomUUID())
                .name("Primeira meta")
                .description("Concluir uma meta")
                .criteria("FIRST_GOAL")
                .points(10)
                .build();
    }

    @Test
    void userService_ShouldCreateUpdateFindAndDeleteUser() {
        UserService service = new UserService(userRepository);
        User incoming = User.builder()
                .name("Novo")
                .email("novo@bora.dev")
                .build();
        User updates = User.builder()
                .name("Diego Atualizado")
                .country("BR")
                .city("Campinas")
                .course("Engenharia")
                .institution("Nova Universidade")
                .build();

        when(userRepository.existsByEmail(incoming.getEmail())).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(userRepository.findByPublicId(user.getPublicId())).thenReturn(Optional.of(user));
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(userRepository.findAll()).thenReturn(List.of(user));

        User created = service.create(incoming);
        User byPublicId = service.findByPublicId(user.getPublicId());
        User byId = service.findById(user.getId());
        User updated = service.update(user.getPublicId(), updates);

        assertNotNull(created.getPublicId());
        assertNotNull(created.getCreatedAt());
        assertEquals(user, byPublicId);
        assertEquals(user, byId);
        assertEquals(1, service.findAll().size());
        assertEquals("Diego Atualizado", updated.getName());
        assertEquals("Campinas", updated.getCity());

        service.delete(user.getPublicId());
        verify(userRepository).delete(user);
    }

    @Test
    void userService_ShouldRejectDuplicateEmailAndMissingUser() {
        UserService service = new UserService(userRepository);
        User duplicate = User.builder().email("diego@bora.dev").build();
        UUID missing = UUID.randomUUID();

        when(userRepository.existsByEmail(duplicate.getEmail())).thenReturn(true);
        when(userRepository.findByPublicId(missing)).thenReturn(Optional.empty());

        assertThrows(DuplicatedResourceException.class, () -> service.create(duplicate));
        assertThrows(ResourceNotFoundException.class, () -> service.findByPublicId(missing));
    }

    @Test
    void subjectService_ShouldCreateUpdateFindAndDeleteSubject() {
        SubjectService service = new SubjectService(subjectRepository);
        Subject incoming = Subject.builder().name("DevOps").category("Software").build();
        Subject updates = Subject.builder()
                .name("Qualidade Atualizada")
                .description("Automacao e cobertura")
                .category("Engenharia")
                .build();

        when(subjectRepository.save(any(Subject.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(subjectRepository.findByPublicId(subject.getPublicId())).thenReturn(Optional.of(subject));
        when(subjectRepository.findById(subject.getId())).thenReturn(Optional.of(subject));
        when(subjectRepository.findAll()).thenReturn(List.of(subject));

        Subject created = service.create(incoming);
        Subject byPublicId = service.findByPublicId(subject.getPublicId());
        Subject byId = service.findById(subject.getId());
        Subject updated = service.update(subject.getPublicId(), updates);

        assertNotNull(created.getPublicId());
        assertNotNull(created.getCreatedAt());
        assertEquals(subject, byPublicId);
        assertEquals(subject, byId);
        assertEquals(1, service.findAll().size());
        assertEquals("Qualidade Atualizada", updated.getName());
        assertEquals("Engenharia", updated.getCategory());

        service.delete(subject.getPublicId());
        verify(subjectRepository).delete(subject);
    }

    @Test
    void subjectService_ShouldThrowWhenMissing() {
        SubjectService service = new SubjectService(subjectRepository);
        UUID missing = UUID.randomUUID();
        when(subjectRepository.findByPublicId(missing)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.findByPublicId(missing));
    }

    @Test
    void achievementService_ShouldCreateUpdateFindAndDeleteAchievement() {
        AchievementService service = new AchievementService(achievementRepository);
        Achievement incoming = Achievement.builder().name("Sequencia").criteria("STREAK_7").points(30).build();
        Achievement updates = Achievement.builder()
                .name("Sequencia Atualizada")
                .description("Estudar sete dias")
                .criteria("STREAK_7")
                .points(40)
                .build();

        when(achievementRepository.save(any(Achievement.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(achievementRepository.findByPublicId(achievement.getPublicId())).thenReturn(Optional.of(achievement));
        when(achievementRepository.findById(achievement.getId())).thenReturn(Optional.of(achievement));
        when(achievementRepository.findAll()).thenReturn(List.of(achievement));

        Achievement created = service.create(incoming);
        Achievement byPublicId = service.findByPublicId(achievement.getPublicId());
        Achievement byId = service.findById(achievement.getId());
        Achievement updated = service.update(achievement.getPublicId(), updates);

        assertNotNull(created.getPublicId());
        assertNotNull(created.getCreatedAt());
        assertEquals(achievement, byPublicId);
        assertEquals(achievement, byId);
        assertEquals(1, service.findAll().size());
        assertEquals("Sequencia Atualizada", updated.getName());
        assertEquals(40, updated.getPoints());

        service.delete(achievement.getPublicId());
        verify(achievementRepository).delete(achievement);
    }

    @Test
    void achievementService_ShouldThrowWhenMissing() {
        AchievementService service = new AchievementService(achievementRepository);
        UUID missing = UUID.randomUUID();
        when(achievementRepository.findByPublicId(missing)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.findByPublicId(missing));
    }
}
