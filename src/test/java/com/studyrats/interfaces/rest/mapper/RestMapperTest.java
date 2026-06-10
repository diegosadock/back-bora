package com.studyrats.interfaces.rest.mapper;

import com.studyrats.domain.model.achievement.Achievement;
import com.studyrats.domain.model.achievement.UserAchievement;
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
import com.studyrats.interfaces.rest.dto.CreateAchievementRequest;
import com.studyrats.interfaces.rest.dto.CreateStudyGoalRequest;
import com.studyrats.interfaces.rest.dto.CreateStudySessionRequest;
import com.studyrats.interfaces.rest.dto.CreateSubjectRequest;
import com.studyrats.interfaces.rest.dto.CreateUserRequest;
import com.studyrats.interfaces.rest.dto.UpdateStudyGoalRequest;
import com.studyrats.interfaces.rest.dto.UpdateStudySessionRequest;
import com.studyrats.interfaces.rest.dto.studygroup.GroupMemberResponse;
import com.studyrats.interfaces.rest.dto.studygroup.GroupMessageResponse;
import com.studyrats.interfaces.rest.dto.studygroup.MyStudyGroupResponse;
import com.studyrats.interfaces.rest.dto.studygroup.StudyGroupResponse;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RestMapperTest {

    private final UserRestMapper userMapper = new UserRestMapper();
    private final SubjectRestMapper subjectMapper = new SubjectRestMapper();
    private final AchievementRestMapper achievementMapper = new AchievementRestMapper();
    private final StudySessionRestMapper sessionMapper = new StudySessionRestMapper();
    private final StudyGoalRestMapper goalMapper = new StudyGoalRestMapper();
    private final StudyGroupRestMapper groupMapper = new StudyGroupRestMapper();
    private final GroupMessageRestMapper messageMapper = new GroupMessageRestMapper();
    private final UserAchievementRestMapper userAchievementMapper = new UserAchievementRestMapper();

    @Test
    void simpleMappers_ShouldConvertRequestsAndModels() {
        CreateUserRequest userRequest = CreateUserRequest.builder()
                .name("Diego")
                .email("diego@bora.com")
                .password("secret")
                .country("Brasil")
                .city("Rio")
                .course("Computacao")
                .institution("IBMR")
                .build();

        User user = userMapper.toModel(userRequest);
        user.setPublicId(UUID.randomUUID());
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        assertEquals("Diego", user.getName());
        assertEquals("diego@bora.com", userMapper.toResponse(user).getEmail());
        assertNull(userMapper.toModel(null));
        assertNull(userMapper.toResponse(null));

        CreateSubjectRequest subjectRequest = CreateSubjectRequest.builder()
                .name("Qualidade")
                .description("Testes")
                .category("Software")
                .build();
        Subject subject = subjectMapper.toModel(subjectRequest);
        subject.setPublicId(UUID.randomUUID());

        assertEquals("Qualidade", subject.getName());
        assertEquals("Software", subjectMapper.toResponse(subject).getCategory());
        assertNull(subjectMapper.toModel(null));
        assertNull(subjectMapper.toResponse(null));

        CreateAchievementRequest achievementRequest = CreateAchievementRequest.builder()
                .name("Primeiro check-in")
                .description("Fez o primeiro registro")
                .criteria("FIRST_STUDY_SESSION")
                .points(10)
                .build();
        Achievement achievement = achievementMapper.toModel(achievementRequest);
        achievement.setPublicId(UUID.randomUUID());

        assertEquals("FIRST_STUDY_SESSION", achievement.getCriteria());
        assertEquals(10, achievementMapper.toResponse(achievement).getPoints());
        assertNull(achievementMapper.toModel(null));
        assertNull(achievementMapper.toResponse(null));
    }

    @Test
    void studySessionMapper_ShouldConvertCreateUpdateAndResponse() {
        LocalDate date = LocalDate.of(2026, 6, 9);
        CreateStudySessionRequest create = CreateStudySessionRequest.builder()
                .topic("Dashboard de qualidade")
                .studyMinutes(50)
                .focusLevel(9)
                .difficulty(Difficulty.MEDIUM)
                .status(StudySessionStatus.COMPLETED)
                .studyDate(date)
                .notes("Cobertura")
                .build();
        UpdateStudySessionRequest update = UpdateStudySessionRequest.builder()
                .topic("Pipeline CI")
                .studyMinutes(70)
                .focusLevel(8)
                .difficulty(Difficulty.HARD)
                .status(StudySessionStatus.PLANNED)
                .studyDate(date.plusDays(1))
                .notes("GitHub Actions")
                .build();

        StudySession created = sessionMapper.toModel(create);
        StudySession updated = sessionMapper.toModel(update);
        UUID userPublicId = UUID.randomUUID();
        UUID subjectPublicId = UUID.randomUUID();
        UUID groupPublicId = UUID.randomUUID();
        created.setPublicId(UUID.randomUUID());
        created.setCreatedAt(LocalDateTime.now());
        created.setUpdatedAt(LocalDateTime.now());

        assertEquals("Dashboard de qualidade", created.getTopic());
        assertEquals(Difficulty.HARD, updated.getDifficulty());
        assertEquals(groupPublicId, sessionMapper.toResponse(created, userPublicId, "Diego", subjectPublicId, groupPublicId).getGroupPublicId());
        assertNull(sessionMapper.toModel((CreateStudySessionRequest) null));
        assertNull(sessionMapper.toModel((UpdateStudySessionRequest) null));
        assertNull(sessionMapper.toResponse(null, userPublicId, "Diego", subjectPublicId, groupPublicId));
    }

    @Test
    void studyGoalMapper_ShouldConvertCreateUpdateAndResponse() {
        CreateStudyGoalRequest create = CreateStudyGoalRequest.builder()
                .title("Finalizar A3")
                .targetMinutes(300)
                .startDate(LocalDate.of(2026, 6, 1))
                .endDate(LocalDate.of(2026, 6, 10))
                .status(StudyGoalStatus.ACTIVE)
                .build();
        UpdateStudyGoalRequest update = UpdateStudyGoalRequest.builder()
                .title("Revisar pitch")
                .targetMinutes(120)
                .startDate(LocalDate.of(2026, 6, 9))
                .endDate(LocalDate.of(2026, 6, 11))
                .status(StudyGoalStatus.COMPLETED)
                .build();

        StudyGoal goal = goalMapper.toModel(create);
        StudyGoal updated = goalMapper.toModel(update);
        UUID userPublicId = UUID.randomUUID();
        UUID subjectPublicId = UUID.randomUUID();
        UUID groupPublicId = UUID.randomUUID();
        goal.setPublicId(UUID.randomUUID());
        goal.setCreatedAt(LocalDateTime.now());
        goal.setUpdatedAt(LocalDateTime.now());

        assertEquals(300, goal.getTargetMinutes());
        assertEquals(StudyGoalStatus.COMPLETED, updated.getStatus());
        assertEquals(subjectPublicId, goalMapper.toResponse(goal, userPublicId, subjectPublicId, groupPublicId).getSubjectPublicId());
        assertNull(goalMapper.toModel((CreateStudyGoalRequest) null));
        assertNull(goalMapper.toModel((UpdateStudyGoalRequest) null));
        assertNull(goalMapper.toResponse(null, userPublicId, subjectPublicId, groupPublicId));
    }

    @Test
    void studyGroupMapper_ShouldHandleMembersAndNullOptionalData() {
        UUID ownerPublicId = UUID.randomUUID();
        StudyGroup group = StudyGroup.builder()
                .id(1L)
                .publicId(UUID.randomUUID())
                .ownerUserId(10L)
                .name("Squad A3")
                .description("Entrega final")
                .visibility(GroupVisibility.PUBLIC)
                .inviteCode("A3BORA")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        GroupMember member = GroupMember.builder()
                .publicId(UUID.randomUUID())
                .groupId(1L)
                .userId(20L)
                .role(GroupMemberRole.ADMIN)
                .status(GroupMemberStatus.ACTIVE)
                .joinedAt(LocalDateTime.now())
                .build();
        User user = User.builder()
                .publicId(UUID.randomUUID())
                .name("Ana")
                .email("ana@bora.com")
                .course("ADS")
                .institution("IBMR")
                .build();

        StudyGroupResponse response = groupMapper.toResponse(group, ownerPublicId);
        MyStudyGroupResponse myResponse = groupMapper.toMyResponse(group, member, 4);
        GroupMemberResponse memberResponse = groupMapper.toMemberResponse(member, user);
        GroupMemberResponse memberWithoutUser = groupMapper.toMemberResponse(member, null);

        assertEquals("PUBLIC", response.getVisibility());
        assertEquals("ADMIN", myResponse.getRole());
        assertEquals(4, myResponse.getMembersCount());
        assertEquals("Ana", memberResponse.getUserName());
        assertNull(memberWithoutUser.getUserPublicId());
        assertNull(groupMapper.toResponse(null, ownerPublicId));
        assertNull(groupMapper.toMyResponse(null, member, 1));
        assertNull(groupMapper.toMemberResponse(null, user));
    }

    @Test
    void messageAndUserAchievementMappers_ShouldCalculateOwnershipAndIds() {
        StudyGroup group = StudyGroup.builder().publicId(UUID.randomUUID()).build();
        User author = User.builder().id(1L).publicId(UUID.randomUUID()).name("Lucas").build();
        User otherUser = User.builder().id(2L).publicId(UUID.randomUUID()).name("Maria").build();
        GroupMessage message = GroupMessage.builder()
                .publicId(UUID.randomUUID())
                .content("Bora finalizar")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        GroupMessageResponse mine = messageMapper.toResponse(message, group, author, author);
        GroupMessageResponse notMine = messageMapper.toResponse(message, group, author, otherUser);

        assertTrue(mine.isMine());
        assertFalse(notMine.isMine());
        assertEquals("Lucas", mine.getUserName());
        assertNull(messageMapper.toResponse(null, group, author, author));

        UserAchievement userAchievement = UserAchievement.builder()
                .publicId(UUID.randomUUID())
                .unlockedAt(LocalDateTime.now())
                .build();
        UUID userPublicId = UUID.randomUUID();
        UUID achievementPublicId = UUID.randomUUID();

        assertEquals(userPublicId, userAchievementMapper.toResponse(userAchievement, userPublicId, achievementPublicId).getUserPublicId());
        assertNull(userAchievementMapper.toResponse(null, userPublicId, achievementPublicId));
    }
}
