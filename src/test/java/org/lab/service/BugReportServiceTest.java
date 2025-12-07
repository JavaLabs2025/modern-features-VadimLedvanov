package org.lab.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.lab.dto.*;
import org.lab.enums.BugStatus;
import org.lab.enums.ProjectRole;
import org.lab.exception.BadRequestException;
import org.lab.mapping.BugReportToBugReportReadDtoMapper;
import org.lab.model.BugReport;
import org.lab.model.LabUser;
import org.lab.model.Project;
import org.lab.model.ProjectMember;
import org.lab.repository.BugReportRepository;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BugReportServiceTest {

    @Mock
    private BugReportRepository bugReportRepository;

    @Mock
    private LabUserService labUserService;

    @Mock
    private BugReportToBugReportReadDtoMapper mapper;

    @Mock
    private ProjectMemberService projectMemberService;

    @Mock
    private ProjectService projectService;

    @InjectMocks
    private BugReportService service;

    private UUID userId;
    private UUID projectId;
    private UUID bugReportId;
    private UUID assigneeId;
    private UserPrincipal userPrincipal;
    private Project project;
    private LabUser creator;
    private LabUser assignee;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        projectId = UUID.randomUUID();
        bugReportId = UUID.randomUUID();
        assigneeId = UUID.randomUUID();

        userPrincipal = new UserPrincipal(userId, "tester");

        project = new Project();
        project.setId(projectId);
        project.setName("Test Project");

        creator = new LabUser();
        creator.setId(userId);
        creator.setUsername("tester");

        assignee = new LabUser();
        assignee.setId(assigneeId);
        assignee.setUsername("developer");

        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);

        lenient().when(securityContext.getAuthentication()).thenReturn(authentication);
        lenient().when(authentication.getPrincipal()).thenReturn(userPrincipal);
        SecurityContextHolder.setContext(securityContext);
    }

    @Test
    @DisplayName("Создание отчёта об ошибке - успех")
    void create_thenSuccess() {
        BugReportCreateDto createDto = new BugReportCreateDto(
                projectId, "Test Bug", "Bug description", assigneeId
        );

        BugReport bugReport = new BugReport();
        bugReport.setId(bugReportId);
        bugReport.setTitle("Test Bug");
        bugReport.setStatus(BugStatus.NEW);

        BugReportReadDto expectedDto = new BugReportReadDto(
                bugReportId, new CodeNameDto(projectId, "Bug 1"), "Test Bug","Bug description", new LabUserReadDto(userId, "username"), new LabUserReadDto(userId, "username"),  BugStatus.NEW);


        ProjectMember developerMember = new ProjectMember();
        developerMember.setRole(ProjectRole.DEVELOPER);

        doNothing().when(projectMemberService).checkDeveloperOrTester(userId, projectId);
        when(projectMemberService.findUserExistInProject(assigneeId, projectId))
                .thenReturn(developerMember);
        when(projectService.findById(projectId)).thenReturn(project);
        when(labUserService.findById(userId)).thenReturn(creator);
        when(labUserService.findById(assigneeId)).thenReturn(assignee);
        when(bugReportRepository.save(any(BugReport.class))).thenReturn(bugReport);
        when(mapper.map(bugReport)).thenReturn(expectedDto);

        BugReportReadDto result = service.create(createDto);

        assertNotNull(result);
        assertEquals(bugReportId, result.id());
        assertEquals("Test Bug", result.title());
        assertEquals(BugStatus.NEW, result.status());

        verify(projectMemberService).checkDeveloperOrTester(userId, projectId);
        verify(projectMemberService).findUserExistInProject(assigneeId, projectId);
        verify(projectService).findById(projectId);
        verify(labUserService).findById(userId);
        verify(labUserService).findById(assigneeId);
        verify(bugReportRepository).save(any(BugReport.class));
        verify(mapper).map(bugReport);
    }

    @Test
    @DisplayName("Создание отчёта об ошибке - ошибка если назначаем не разработчику")
    void create_whenAssigneeNotDeveloper_thenThrowException() {
        BugReportCreateDto createDto = new BugReportCreateDto(
                projectId, "Test Bug", "Bug description", assigneeId
        );

        ProjectMember testerMember = new ProjectMember();
        testerMember.setRole(ProjectRole.TESTER); // Не разработчик!

        doNothing().when(projectMemberService).checkDeveloperOrTester(userId, projectId);
        when(projectMemberService.findUserExistInProject(assigneeId, projectId))
                .thenReturn(testerMember);

        BadRequestException exception = assertThrows(BadRequestException.class,
                () -> service.create(createDto));

        assertTrue(exception.getMessage().contains("only to user with role DEVELOPER"));

        verify(projectMemberService).checkDeveloperOrTester(userId, projectId);
        verify(projectMemberService).findUserExistInProject(assigneeId, projectId);
        verify(projectService, never()).findById(any());
        verify(labUserService, never()).findById(any());
        verify(bugReportRepository, never()).save(any());
        verify(mapper, never()).map(any());
    }

    @Test
    @DisplayName("Получение отчётов об ошибке по пользователю - успех")
    void getBugReportsByUserId_thenSuccess() {
        BugReport bugReport = new BugReport();
        bugReport.setId(bugReportId);
        bugReport.setTitle("Bug 1");

        BugReportReadDto expectedDto = new BugReportReadDto(
                bugReportId, new CodeNameDto(projectId, "Bug 1"), "Bug 1","Desc1", new LabUserReadDto(userId, "username"), new LabUserReadDto(userId, "username"),  BugStatus.FIXED);


        List<BugReport> bugReports = List.of(bugReport);
        List<BugReportReadDto> expectedDtos = List.of(expectedDto);

        when(labUserService.findById(userId)).thenReturn(assignee);
        when(bugReportRepository.findByAssignee(assignee)).thenReturn(bugReports);
        when(mapper.mapList(bugReports)).thenReturn(expectedDtos);

        List<BugReportReadDto> result = service.getBugReportsByUserId(userId);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(bugReportId, result.getFirst().id());
        assertEquals("Bug 1", result.getFirst().title());

        verify(labUserService).findById(userId);
        verify(bugReportRepository).findByAssignee(assignee);
        verify(mapper).mapList(bugReports);
    }

    @Test
    @DisplayName("Получение отчёта об ошибке по ID - успех")
    void getById_thenSuccess() {
        BugReport bugReport = new BugReport();
        bugReport.setId(bugReportId);
        bugReport.setTitle("Test Bug");

        BugReportReadDto expectedDto = new BugReportReadDto(
                bugReportId, new CodeNameDto(projectId, "Bug 1"), "Test Bug","Desc1", new LabUserReadDto(userId, "username"), new LabUserReadDto(userId, "username"),  BugStatus.FIXED);


        when(bugReportRepository.findById(bugReportId)).thenReturn(Optional.of(bugReport));
        when(mapper.map(bugReport)).thenReturn(expectedDto);

        BugReportReadDto result = service.getById(bugReportId);

        assertNotNull(result);
        assertEquals(bugReportId, result.id());
        assertEquals("Test Bug", result.title());

        verify(bugReportRepository).findById(bugReportId);
        verify(mapper).map(bugReport);
    }

    @Test
    @DisplayName("Обновление статуса отчёта об ошибке - успех")
    void updateStatus_thenSuccess() {
        UpdateBugReportStatusDto updateDto = new UpdateBugReportStatusDto(BugStatus.FIXED);

        BugReport bugReport = new BugReport();
        bugReport.setId(bugReportId);
        bugReport.setTitle("Test Bug");
        bugReport.setStatus(BugStatus.NEW);
        bugReport.setAssignee(assignee);
        bugReport.setProject(project);

        BugReport savedBugReport = new BugReport();
        savedBugReport.setId(bugReportId);
        savedBugReport.setStatus(BugStatus.FIXED);

        BugReportReadDto expectedDto = new BugReportReadDto(
                bugReportId, new CodeNameDto(projectId, "Bug 1"), "title1","Desc1", new LabUserReadDto(userId, "username"), new LabUserReadDto(userId, "username"),  BugStatus.FIXED);


        when(bugReportRepository.findById(bugReportId)).thenReturn(Optional.of(bugReport));
        doNothing().when(projectMemberService).checkCanUpdateBugReportStatus(userId, bugReport);
        when(bugReportRepository.save(bugReport)).thenReturn(savedBugReport);
        when(mapper.map(savedBugReport)).thenReturn(expectedDto);

        BugReportReadDto result = service.updateStatus(bugReportId, updateDto, userPrincipal);

        assertNotNull(result);
        assertEquals(bugReportId, result.id());
        assertEquals(BugStatus.FIXED, result.status());

        verify(bugReportRepository).findById(bugReportId);
        verify(projectMemberService).checkCanUpdateBugReportStatus(userId, bugReport);
        verify(bugReportRepository).save(bugReport);
        verify(mapper).map(savedBugReport);
    }

    @Test
    @DisplayName("Тестирование проекта - успех если нет активных багов")
    void testProject_whenNoActiveBugs_thenSuccess() {

        List<BugReport> bugReports = List.of();

        doNothing().when(projectMemberService).checkTester(userId, projectId);
        when(projectService.findById(projectId)).thenReturn(project);
        when(bugReportRepository.findByProjectId(projectId)).thenReturn(bugReports);

        BugReportMessageDto result = service.testProject(projectId, userPrincipal);

        assertNotNull(result);
        assertTrue(result.message().contains("successfully tested"));

        verify(projectMemberService).checkTester(userId, projectId);
        verify(projectService).findById(projectId);
        verify(bugReportRepository).findByProjectId(projectId);
    }

    @Test
    @DisplayName("Тестирование проекта - сообщение о количестве багов")
    void testProject_whenActiveBugsExist_thenReturnMessageWithCount() {
        BugReport activeBug = new BugReport();
        activeBug.setId(bugReportId);
        activeBug.setStatus(BugStatus.FIXED);

        BugReport closedBug = new BugReport();
        closedBug.setId(UUID.randomUUID());
        closedBug.setStatus(BugStatus.CLOSED);

        List<BugReport> bugReports = List.of(activeBug, closedBug);

        doNothing().when(projectMemberService).checkTester(userId, projectId);
        when(projectService.findById(projectId)).thenReturn(project);
        when(bugReportRepository.findByProjectId(projectId)).thenReturn(bugReports);

        BugReportMessageDto result = service.testProject(projectId, userPrincipal);

        assertNotNull(result);
        assertTrue(result.message().contains("has 1 bugs"));

        verify(projectMemberService).checkTester(userId, projectId);
        verify(projectService).findById(projectId);
        verify(bugReportRepository).findByProjectId(projectId);
    }

    @Test
    @DisplayName("Получение всех ошибок по проекту - успех")
    void getAll_thenSuccess() {
        BugReport bugReport1 = new BugReport();
        bugReport1.setId(bugReportId);
        bugReport1.setTitle("Bug 1");

        BugReport bugReport2 = new BugReport();
        bugReport2.setId(UUID.randomUUID());
        bugReport2.setTitle("Bug 2");

        List<BugReport> bugReports = List.of(bugReport1, bugReport2);

        BugReportReadDto dto1 = new BugReportReadDto(
                bugReportId, new CodeNameDto(projectId, "Bug 1"), "Bug 1","Desc1", new LabUserReadDto(userId, "username"), new LabUserReadDto(userId, "username"),  BugStatus.NEW);
        BugReportReadDto dto2 = new BugReportReadDto(
                bugReportId, new CodeNameDto(projectId, "Bug 2"), "Bug 2","Desc2", new LabUserReadDto(userId, "username"), new LabUserReadDto(userId, "username"),  BugStatus.NEW);
        List<BugReportReadDto> expectedDtos = List.of(dto1, dto2);

        when(bugReportRepository.findByProjectId(projectId)).thenReturn(bugReports);
        when(mapper.mapList(bugReports)).thenReturn(expectedDtos);

        List<BugReportReadDto> result = service.getAll(projectId);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Bug 1", result.get(0).title());
        assertEquals("Bug 2", result.get(1).title());

        verify(bugReportRepository).findByProjectId(projectId);
        verify(mapper).mapList(bugReports);
    }
}