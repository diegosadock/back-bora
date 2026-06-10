package com.studyrats.infrastructure.persistence.mapper;

import com.studyrats.domain.model.achievement.Achievement;
import com.studyrats.domain.model.achievement.UserAchievement;
import com.studyrats.domain.model.auth.RefreshToken;
import com.studyrats.domain.model.studygoal.StudyGoal;
import com.studyrats.domain.model.studygoal.StudyGoalStatus;
import com.studyrats.domain.model.studygroup.GroupMember;
import com.studyrats.domain.model.studygroup.GroupMemberRole;
import com.studyrats.domain.model.studygroup.GroupMemberStatus;
import com.studyrats.domain.model.studygroup.GroupMessage;
import com.studyrats.domain.model.studygroup.GroupVisibility;
import com.studyrats.domain.model.studygroup.StudyGroup;
import com.studyrats.domain.model.studysession.Difficulty;
import com.studyrats.domain.model.studysession.StudySession;
import com.studyrats.domain.model.studysession.StudySessionStatus;
import com.studyrats.domain.model.subject.Subject;
import com.studyrats.domain.model.user.User;
import com.studyrats.infrastructure.persistence.entity.UserEntity;
import com.studyrats.infrastructure.persistence.repository.JpaUserRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PersistenceMapperTest {

    private final AchievementPersistenceMapper achievementMapper = new AchievementPersistenceMapper();
    private final GroupMemberPersistenceMapper memberMapper = new GroupMemberPersistenceMapper();
    private final GroupMessagePersistenceMapper messageMapper = new GroupMessagePersistenceMapper();
    private final StudyGoalPersistenceMapper goalMapper = new StudyGoalPersistenceMapper();
    private final StudyGroupPersistenceMapper groupMapper = new StudyGroupPersistenceMapper();
    private final StudySessionPersistenceMapper sessionMapper = new StudySessionPersistenceMapper();
    private final SubjectPersistenceMapper subjectMapper = new SubjectPersistenceMapper();
    private final UserAchievementPersistenceMapper userAchievementMapper = new UserAchievementPersistenceMapper();
    private final UserPersistenceMapper userMapper = new UserPersistenceMapper();

    @Test
    void entityMappers_ShouldRoundTripCoreDomainObjects() {
        LocalDateTime now = LocalDateTime.of(2026, 6, 9, 20, 0);
        UUID publicId = UUID.randomUUID();

        Achievement achievement = Achievement.builder()
                .id(1L).publicId(publicId).name("Primeiro check-in").description("Descricao")
                .criteria("FIRST_STUDY_SESSION").points(10).createdAt(now).updatedAt(now)
                .build();
        assertEquals("Primeiro check-in", achievementMapper.toDomain(achievementMapper.toEntity(achievement)).getName());
        assertNull(achievementMapper.toEntity(null));
        assertNull(achievementMapper.toDomain(null));

        Subject subject = Subject.builder()
                .id(2L).publicId(publicId).name("Qualidade").description("Testes").category("Software")
                .createdAt(now).updatedAt(now)
                .build();
        assertEquals("Software", subjectMapper.toDomain(subjectMapper.toEntity(subject)).getCategory());
        assertNull(subjectMapper.toEntity(null));
        assertNull(subjectMapper.toDomain(null));

        User user = User.builder()
                .id(3L).publicId(publicId).name("Diego").email("diego@bora.com").password("hash")
                .country("BR").city("Rio").course("Computacao").institution("IBMR")
                .createdAt(now).updatedAt(now)
                .build();
        assertEquals("diego@bora.com", userMapper.toDomain(userMapper.toEntity(user)).getEmail());
        assertNull(userMapper.toEntity(null));
        assertNull(userMapper.toDomain(null));

        UserAchievement userAchievement = UserAchievement.builder()
                .id(4L).publicId(publicId).userId(3L).achievementId(1L).unlockedAt(now)
                .build();
        assertEquals(1L, userAchievementMapper.toDomain(userAchievementMapper.toEntity(userAchievement)).getAchievementId());
        assertNull(userAchievementMapper.toEntity(null));
        assertNull(userAchievementMapper.toDomain(null));

        GroupMessage message = GroupMessage.builder()
                .id(5L).publicId(publicId).groupId(7L).userId(3L).content("Bora!")
                .createdAt(now).updatedAt(now)
                .build();
        assertEquals("Bora!", messageMapper.toDomain(messageMapper.toEntity(message)).getContent());
        assertNull(messageMapper.toEntity(null));
        assertNull(messageMapper.toDomain(null));
    }

    @Test
    void groupMappers_ShouldHandleEnumsAndNullableEnumFields() {
        LocalDateTime now = LocalDateTime.of(2026, 6, 9, 20, 10);
        UUID publicId = UUID.randomUUID();

        StudyGroup group = StudyGroup.builder()
                .id(10L).publicId(publicId).ownerUserId(3L).name("Squad A3")
                .description("Entrega").visibility(GroupVisibility.PRIVATE).inviteCode("BORA2026")
                .createdAt(now).updatedAt(now)
                .build();
        assertEquals(GroupVisibility.PRIVATE, groupMapper.toDomain(groupMapper.toEntity(group)).getVisibility());
        group.setVisibility(null);
        assertNull(groupMapper.toEntity(group).getVisibility());
        assertNull(groupMapper.toEntity(null));
        assertNull(groupMapper.toDomain(null));

        GroupMember member = GroupMember.builder()
                .id(11L).publicId(publicId).groupId(10L).userId(3L)
                .role(GroupMemberRole.OWNER).status(GroupMemberStatus.ACTIVE).joinedAt(now)
                .build();
        assertEquals(GroupMemberRole.OWNER, memberMapper.toDomain(memberMapper.toEntity(member)).getRole());
        member.setRole(null);
        member.setStatus(null);
        assertNull(memberMapper.toEntity(member).getRole());
        assertNull(memberMapper.toEntity(member).getStatus());
        assertNull(memberMapper.toEntity(null));
        assertNull(memberMapper.toDomain(null));
    }

    @Test
    void studyMappers_ShouldRoundTripGoalsAndSessions() {
        LocalDateTime now = LocalDateTime.of(2026, 6, 9, 20, 20);
        LocalDate date = LocalDate.of(2026, 6, 9);
        UUID publicId = UUID.randomUUID();

        StudyGoal goal = StudyGoal.builder()
                .id(20L).publicId(publicId).userId(3L).groupId(10L).subjectId(2L)
                .title("Fechar qualidade").targetMinutes(300).startDate(date).endDate(date.plusDays(2))
                .status(StudyGoalStatus.ACTIVE).createdAt(now).updatedAt(now)
                .build();
        assertEquals(StudyGoalStatus.ACTIVE, goalMapper.toDomain(goalMapper.toEntity(goal)).getStatus());
        assertNull(goalMapper.toEntity(null));
        assertNull(goalMapper.toDomain(null));

        StudySession session = StudySession.builder()
                .id(21L).publicId(publicId).userId(3L).groupId(10L).subjectId(2L)
                .topic("JaCoCo").studyMinutes(60).focusLevel(9).difficulty(Difficulty.HARD)
                .status(StudySessionStatus.COMPLETED).studyDate(date).notes("Cobertura")
                .createdAt(now).updatedAt(now)
                .build();
        assertEquals(Difficulty.HARD, sessionMapper.toDomain(sessionMapper.toEntity(session)).getDifficulty());
        assertEquals(StudySessionStatus.COMPLETED, sessionMapper.toDomain(sessionMapper.toEntity(session)).getStatus());
        assertNull(sessionMapper.toEntity(null));
        assertNull(sessionMapper.toDomain(null));
    }

    @Test
    void refreshTokenMapper_ShouldMapUserRelationAndTokenState() {
        JpaUserRepository userRepository = mock(JpaUserRepository.class);
        RefreshTokenPersistenceMapper mapper = new RefreshTokenPersistenceMapper(userRepository);
        LocalDateTime now = LocalDateTime.now();
        UUID tokenPublicId = UUID.randomUUID();
        UserEntity userEntity = UserEntity.builder().id(99L).publicId(UUID.randomUUID()).email("diego@bora.com").build();
        when(userRepository.findById(99L)).thenReturn(Optional.of(userEntity));

        RefreshToken token = RefreshToken.builder()
                .id(30L)
                .publicId(tokenPublicId.toString())
                .userId(99L)
                .tokenHash("hash")
                .expiresAt(now.plusDays(1))
                .usedAt(null)
                .revokedAt(null)
                .createdAt(now)
                .build();

        var entity = mapper.toEntity(token);
        var domain = mapper.toDomain(entity);

        assertEquals(userEntity, entity.getUser());
        assertEquals(tokenPublicId.toString(), domain.getPublicId());
        assertEquals(99L, domain.getUserId());
        assertTrue(domain.isValid());
        domain.markAsUsed();
        domain.revoke();
        assertTrue(domain.isUsed());
        assertTrue(domain.isRevoked());
        assertFalse(RefreshToken.builder().expiresAt(now.minusDays(1)).build().isValid());
        assertNull(mapper.toEntity(null));
        assertNull(mapper.toDomain(null));
    }
}
