package org.lab.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.lab.dto.ProjectCreateDto;
import org.lab.enums.ProjectRole;
import org.lab.exception.BadRequestException;
import org.lab.model.*;
import org.lab.repository.ProjectMemberRepository;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectMemberServiceTest {

    @Mock
    ProjectMemberRepository baseRepository;

    @Mock
    ProjectMemberRepository repository;

    ProjectMemberService service;

    private UUID userId;
    private UUID projectId;
    private UUID memberId;
    private ProjectMember managerMember;
    private ProjectMember teamLeadMember;
    private ProjectMember developerMember;
    private ProjectMember testerMember;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        projectId = UUID.randomUUID();
        memberId = UUID.randomUUID();

        managerMember = createProjectMember(memberId, userId, projectId, ProjectRole.MANAGER);
        teamLeadMember = createProjectMember(memberId, userId, projectId, ProjectRole.TEAM_LEAD);
        developerMember = createProjectMember(memberId, userId, projectId, ProjectRole.DEVELOPER);
        testerMember = createProjectMember(memberId, userId, projectId, ProjectRole.TESTER);

        service = new ProjectMemberService(baseRepository, repository);
    }

    @Test
    @DisplayName("Создание ProjectMember - всегда возвращает null")
    void create() {
        ProjectCreateDto createDto = new ProjectCreateDto("Test Project", userId);

        var result = service.create(createDto);

        assertNull(result);
    }

    @Test
    @DisplayName("Сохранение ProjectMember - успех")
    void save() {
        ProjectMember projectMember = new ProjectMember();
        projectMember.setId(memberId);

        when(repository.save(projectMember)).thenReturn(projectMember);

        service.save(projectMember);

        verify(repository, times(1)).save(projectMember);
    }

    @Test
    @DisplayName("Проверка менеджера - успех если пользователь менеджер")
    void checkManager_whenManager_thenSuccess() {
        when(repository.findByLabUserIdAndProjectId(userId, projectId))
                .thenReturn(Optional.of(managerMember));

        assertDoesNotThrow(() -> service.checkManager(userId, projectId));

        verify(repository).findByLabUserIdAndProjectId(userId, projectId);
    }

    @Test
    @DisplayName("Проверка менеджера - ошибка если пользователь не менеджер")
    void checkManager_whenNotManager_thenThrowException() {
        when(repository.findByLabUserIdAndProjectId(userId, projectId))
                .thenReturn(Optional.of(developerMember)); // Не менеджер!

        BadRequestException exception = assertThrows(BadRequestException.class,
                () -> service.checkManager(userId, projectId));

        assertTrue(exception.getMessage().contains("Only manager can do this action"));

        verify(repository).findByLabUserIdAndProjectId(userId, projectId);
    }

    @Test
    @DisplayName("Проверка существования роли в проекте - возвращает true если роль существует")
    void existsByRole_whenRoleExists_thenReturnTrue() {
        when(repository.existsByRoleAndProjectId(ProjectRole.MANAGER, projectId))
                .thenReturn(true);

        boolean result = service.existsByRole(ProjectRole.MANAGER, projectId);

        assertTrue(result);
        verify(repository).existsByRoleAndProjectId(ProjectRole.MANAGER, projectId);
    }

    @Test
    @DisplayName("Проверка существования пользователя в проекте - возвращает true если пользователь существует")
    void existsByUserId_whenUserExists_thenReturnTrue() {
        when(repository.existsByLabUserIdAndProjectId(userId, projectId))
                .thenReturn(true);

        boolean result = service.existsByUserId(userId, projectId);

        assertTrue(result);
        verify(repository).existsByLabUserIdAndProjectId(userId, projectId);
    }

    @Test
    @DisplayName("Проверка менеджера или тим лида - успех если пользователь менеджер")
    void checkManagerOrTeamLead_whenManager_thenSuccess() {
        // Arrange
        when(repository.findByLabUserIdAndProjectId(userId, projectId))
                .thenReturn(Optional.of(managerMember));

        assertDoesNotThrow(() -> service.checkManagerOrTeamLead(userId, projectId));

        verify(repository).findByLabUserIdAndProjectId(userId, projectId);
    }

    @Test
    @DisplayName("Проверка менеджера или тим лида - успех если пользователь тим лид")
    void checkManagerOrTeamLead_whenTeamLead_thenSuccess() {
        // Arrange
        when(repository.findByLabUserIdAndProjectId(userId, projectId))
                .thenReturn(Optional.of(teamLeadMember));

        assertDoesNotThrow(() -> service.checkManagerOrTeamLead(userId, projectId));

        verify(repository).findByLabUserIdAndProjectId(userId, projectId);
    }

    @Test
    @DisplayName("Проверка разработчика или тестировщика - успех если пользователь разработчик")
    void checkDeveloperOrTester_whenDeveloper_thenSuccess() {
        // Arrange
        when(repository.findByLabUserIdAndProjectId(userId, projectId))
                .thenReturn(Optional.of(developerMember));

        assertDoesNotThrow(() -> service.checkDeveloperOrTester(userId, projectId));

        verify(repository).findByLabUserIdAndProjectId(userId, projectId);
    }

    @Test
    @DisplayName("Проверка разработчика или тестировщика - ошибка если пользователь менеджер")
    void checkDeveloperOrTester_whenManager_thenThrowException() {
        when(repository.findByLabUserIdAndProjectId(userId, projectId))
                .thenReturn(Optional.of(managerMember));

        BadRequestException exception = assertThrows(BadRequestException.class,
                () -> service.checkDeveloperOrTester(userId, projectId));

        assertTrue(exception.getMessage().contains("Only developer or tester can do this action"));

        verify(repository).findByLabUserIdAndProjectId(userId, projectId);
    }

    @Test
    @DisplayName("Проверка обновления статуса тикета - успех если пользователь тим лид")
    void checkCanUpdateTicketStatus_whenTeamLead_thenSuccess() {
        Ticket ticket = new Ticket();
        ticket.setId(UUID.randomUUID());
        Project project = new Project();
        project.setId(projectId);
        ticket.setProject(project);

        when(repository.findByLabUserIdAndProjectId(userId, projectId))
                .thenReturn(Optional.of(teamLeadMember));

        assertDoesNotThrow(() -> service.checkCanUpdateTicketStatus(userId, ticket));

        verify(repository).findByLabUserIdAndProjectId(userId, projectId);
    }

    @Test
    @DisplayName("Проверка обновления статуса баг репорта - успех если пользователь разработчик и ассайни")
    void checkCanUpdateBugReportStatus_whenDeveloperAndAssignee_thenSuccess() {
        BugReport bugReport = new BugReport();
        bugReport.setId(UUID.randomUUID());
        Project project = new Project();
        project.setId(projectId);
        bugReport.setProject(project);

        LabUser assignee = new LabUser();
        assignee.setId(userId);
        bugReport.setAssignee(assignee);

        when(repository.findByLabUserIdAndProjectId(userId, projectId))
                .thenReturn(Optional.of(developerMember));

        assertDoesNotThrow(() -> service.checkCanUpdateBugReportStatus(userId, bugReport));

        verify(repository).findByLabUserIdAndProjectId(userId, projectId);
    }

    @Test
    @DisplayName("Проверка тестировщика - успех если пользователь тестировщик")
    void checkTester_whenTester_thenSuccess() {
        when(repository.findByLabUserIdAndProjectId(userId, projectId))
                .thenReturn(Optional.of(testerMember));

        assertDoesNotThrow(() -> service.checkTester(userId, projectId));

        verify(repository).findByLabUserIdAndProjectId(userId, projectId);
    }

    @Test
    @DisplayName("Поиск пользователя в проекте - возвращает ProjectMember если существует")
    void findUserExistInProject_whenExists_thenReturnMember() {
        when(repository.findByLabUserIdAndProjectId(userId, projectId))
                .thenReturn(Optional.of(developerMember));

        ProjectMember result = service.findUserExistInProject(userId, projectId);

        assertNotNull(result);
        assertEquals(userId, result.getLabUser().getId());
        assertEquals(projectId, result.getProject().getId());
        assertEquals(ProjectRole.DEVELOPER, result.getRole());

        verify(repository).findByLabUserIdAndProjectId(userId, projectId);
    }

    @Test
    @DisplayName("Поиск пользователя в проекте - ошибка если не существует")
    void findUserExistInProject_whenNotExists_thenThrowException() {
        when(repository.findByLabUserIdAndProjectId(userId, projectId))
                .thenReturn(Optional.empty());

        BadRequestException exception = assertThrows(BadRequestException.class,
                () -> service.findUserExistInProject(userId, projectId));

        assertTrue(exception.getMessage().contains("does not exist in project"));

        verify(repository).findByLabUserIdAndProjectId(userId, projectId);
    }

    private ProjectMember createProjectMember(UUID memberId, UUID userId, UUID projectId, ProjectRole role) {
        LabUser user = new LabUser();
        user.setId(userId);

        Project project = new Project();
        project.setId(projectId);

        ProjectMember member = new ProjectMember();
        member.setId(memberId);
        member.setLabUser(user);
        member.setProject(project);
        member.setRole(role);
        return member;
    }
}