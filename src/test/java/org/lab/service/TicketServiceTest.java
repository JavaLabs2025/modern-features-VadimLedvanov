package org.lab.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.lab.dto.*;
import org.lab.enums.MilestoneStatus;
import org.lab.enums.ProjectRole;
import org.lab.enums.TicketStatus;
import org.lab.exception.BadRequestException;
import org.lab.mapping.TicketToTicketReadDtoMapper;
import org.lab.model.*;
import org.lab.repository.TicketRepository;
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
class TicketServiceTest {

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private LabUserService labUserService;

    @Mock
    private TicketToTicketReadDtoMapper mapper;

    @Mock
    private ProjectMemberService projectMemberService;

    @Mock
    private ProjectService projectService;

    @Mock
    private MilestoneService milestoneService;

    @InjectMocks
    private TicketService service;

    private UUID userId;
    private UUID projectId;
    private UUID milestoneId;
    private UUID ticketId;
    private UUID assigneeId;
    private UserPrincipal userPrincipal;
    private Project project;
    private Milestone milestone;
    private LabUser assignee;
    private Ticket ticket;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        projectId = UUID.randomUUID();
        milestoneId = UUID.randomUUID();
        ticketId = UUID.randomUUID();
        assigneeId = UUID.randomUUID();

        userPrincipal = new UserPrincipal(userId, "teamlead");

        project = new Project();
        project.setId(projectId);
        project.setName("Test Project");

        milestone = new Milestone();
        milestone.setId(milestoneId);
        milestone.setName("Milestone 1");
        milestone.setStatus(MilestoneStatus.OPEN);

        assignee = new LabUser();
        assignee.setId(assigneeId);
        assignee.setUsername("developer");

        ticket = new Ticket();
        ticket.setId(ticketId);
        ticket.setTitle("Test Ticket");
        ticket.setDescription("Test Description");
        ticket.setStatus(TicketStatus.NEW);
        ticket.setProject(project);
        ticket.setMilestone(milestone);
        ticket.setAssignee(assignee);

        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);

        lenient().when(securityContext.getAuthentication()).thenReturn(authentication);
        lenient().when(authentication.getPrincipal()).thenReturn(userPrincipal);
        SecurityContextHolder.setContext(securityContext);
    }

    @Test
    @DisplayName("Создание задачи - успех")
    void create_thenSuccess() {
        TicketCreateDto createDto = new TicketCreateDto(
                projectId, milestoneId, "Test Ticket", "Description", assigneeId
        );

        Ticket savedTicket = new Ticket();
        savedTicket.setId(ticketId);
        savedTicket.setTitle("Test Ticket");

        TicketReadDto expectedDto = new TicketReadDto(
                ticketId,
                new CodeNameDto(projectId, "Test Project"),
                new CodeNameDto(milestoneId, "Milestone 1"),
                "Test Ticket",
                "Description",
                new LabUserReadDto(assigneeId, "developer"),
                TicketStatus.NEW
        );

        ProjectMember developerMember = new ProjectMember();
        developerMember.setRole(ProjectRole.DEVELOPER);

        doNothing().when(projectMemberService).checkManagerOrTeamLead(userId, projectId);
        when(milestoneService.findById(milestoneId)).thenReturn(milestone);
        when(projectMemberService.findUserExistInProject(assigneeId, projectId))
                .thenReturn(developerMember);
        when(labUserService.findById(assigneeId)).thenReturn(assignee);
        when(projectService.findById(projectId)).thenReturn(project);
        when(ticketRepository.save(any(Ticket.class))).thenReturn(savedTicket);
        when(mapper.map(savedTicket)).thenReturn(expectedDto);

        TicketReadDto result = service.create(createDto);

        assertNotNull(result);
        assertEquals(ticketId, result.id());
        assertEquals("Test Ticket", result.title());
        assertEquals(TicketStatus.NEW, result.status());

        verify(projectMemberService).checkManagerOrTeamLead(userId, projectId);
        verify(milestoneService).findById(milestoneId);
        verify(projectMemberService).findUserExistInProject(assigneeId, projectId);
        verify(labUserService).findById(assigneeId);
        verify(projectService).findById(projectId);
        verify(ticketRepository).save(any(Ticket.class));
        verify(mapper).map(savedTicket);
    }

    @Test
    @DisplayName("Создание задачи - ошибка если milestone закрыт")
    void create_whenMilestoneClosed_thenThrowException() {
        TicketCreateDto createDto = new TicketCreateDto(
                projectId, milestoneId, "Test Ticket", "Description", assigneeId
        );

        Milestone closedMilestone = new Milestone();
        closedMilestone.setId(milestoneId);
        closedMilestone.setStatus(MilestoneStatus.CLOSED);

        doNothing().when(projectMemberService).checkManagerOrTeamLead(userId, projectId);
        when(milestoneService.findById(milestoneId)).thenReturn(closedMilestone);

        BadRequestException exception = assertThrows(BadRequestException.class,
                () -> service.create(createDto));

        assertTrue(exception.getMessage().contains("CLOSED"));

        verify(projectMemberService).checkManagerOrTeamLead(userId, projectId);
        verify(milestoneService).findById(milestoneId);
        verify(projectMemberService, never()).findUserExistInProject(any(), any());
        verify(labUserService, never()).findById(any());
        verify(projectService, never()).findById(any());
        verify(ticketRepository, never()).save(any());
        verify(mapper, never()).map(any());
    }

    @Test
    @DisplayName("Создание задачи - ошибка если назначаем не разработчику")
    void create_whenAssigneeNotDeveloper_thenThrowException() {
        TicketCreateDto createDto = new TicketCreateDto(
                projectId, milestoneId, "Test Ticket", "Description", assigneeId
        );

        ProjectMember testerMember = new ProjectMember();
        testerMember.setRole(ProjectRole.TESTER);

        doNothing().when(projectMemberService).checkManagerOrTeamLead(userId, projectId);
        when(milestoneService.findById(milestoneId)).thenReturn(milestone);
        when(projectMemberService.findUserExistInProject(assigneeId, projectId))
                .thenReturn(testerMember);

        BadRequestException exception = assertThrows(BadRequestException.class,
                () -> service.create(createDto));

        assertTrue(exception.getMessage().contains("only to user with role DEVELOPER"));

        verify(projectMemberService).checkManagerOrTeamLead(userId, projectId);
        verify(milestoneService).findById(milestoneId);
        verify(projectMemberService).findUserExistInProject(assigneeId, projectId);
        verify(labUserService, never()).findById(any());
        verify(projectService, never()).findById(any());
        verify(ticketRepository, never()).save(any());
        verify(mapper, never()).map(any());
    }

    @Test
    @DisplayName("Получение задач пользователя - успех")
    void getTicketsByUserId_thenSuccess() {
        List<Ticket> tickets = List.of(ticket);
        TicketReadDto ticketDto = new TicketReadDto(
                ticketId,
                new CodeNameDto(projectId, "Test Project"),
                new CodeNameDto(milestoneId, "Milestone 1"),
                "Test Ticket",
                "Description",
                new LabUserReadDto(assigneeId, "developer"),
                TicketStatus.NEW
        );
        List<TicketReadDto> expectedDtos = List.of(ticketDto);

        when(labUserService.findById(userId)).thenReturn(assignee);
        when(ticketRepository.findByAssignee(assignee)).thenReturn(tickets);
        when(mapper.mapList(tickets)).thenReturn(expectedDtos);

        List<TicketReadDto> result = service.getTicketsByUserId(userId);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(ticketId, result.getFirst().id());
        assertEquals("Test Ticket", result.getFirst().title());

        verify(labUserService).findById(userId);
        verify(ticketRepository).findByAssignee(assignee);
        verify(mapper).mapList(tickets);
    }

    @Test
    @DisplayName("Получение задачи по ID - успех")
    void getById_thenSuccess() {
        TicketReadDto expectedDto = new TicketReadDto(
                ticketId,
                new CodeNameDto(projectId, "Test Project"),
                new CodeNameDto(milestoneId, "Milestone 1"),
                "Test Ticket",
                "Description",
                new LabUserReadDto(assigneeId, "developer"),
                TicketStatus.NEW
        );

        when(ticketRepository.findById(ticketId)).thenReturn(Optional.of(ticket));
        when(mapper.map(ticket)).thenReturn(expectedDto);

        TicketReadDto result = service.getById(ticketId);

        assertNotNull(result);
        assertEquals(ticketId, result.id());
        assertEquals("Test Ticket", result.title());

        verify(ticketRepository).findById(ticketId);
        verify(mapper).map(ticket);
    }

    @Test
    @DisplayName("Обновление ассайни задачи - успех")
    void updateAssignee_thenSuccess() {
        UUID newAssigneeId = UUID.randomUUID();
        UpdateAssigneeDto updateDto = new UpdateAssigneeDto(newAssigneeId);

        LabUser newAssignee = new LabUser();
        newAssignee.setId(newAssigneeId);
        newAssignee.setUsername("newdeveloper");

        Ticket savedTicket = new Ticket();
        savedTicket.setId(ticketId);
        savedTicket.setAssignee(newAssignee);

        TicketReadDto expectedDto = new TicketReadDto(
                ticketId,
                new CodeNameDto(projectId, "Test Project"),
                new CodeNameDto(milestoneId, "Milestone 1"),
                "Test Ticket",
                "Description",
                new LabUserReadDto(newAssigneeId, "newdeveloper"),
                TicketStatus.NEW
        );

        ProjectMember developerMember = new ProjectMember();
        developerMember.setRole(ProjectRole.DEVELOPER);

        when(ticketRepository.findById(ticketId)).thenReturn(Optional.of(ticket));
        doNothing().when(projectMemberService).checkManagerOrTeamLead(userId, projectId);
        when(projectMemberService.findUserExistInProject(newAssigneeId, projectId))
                .thenReturn(developerMember);
        when(labUserService.findById(newAssigneeId)).thenReturn(newAssignee);
        when(ticketRepository.save(ticket)).thenReturn(savedTicket);
        when(mapper.map(savedTicket)).thenReturn(expectedDto);

        TicketReadDto result = service.updateAssignee(ticketId, updateDto, userPrincipal);

        assertNotNull(result);
        assertEquals(newAssigneeId, result.assignee().id());
        assertEquals("newdeveloper", result.assignee().username());

        verify(ticketRepository).findById(ticketId);
        verify(projectMemberService).checkManagerOrTeamLead(userId, projectId);
        verify(projectMemberService).findUserExistInProject(newAssigneeId, projectId);
        verify(labUserService).findById(newAssigneeId);
        verify(ticketRepository).save(ticket);
        verify(mapper).map(savedTicket);
    }

    @Test
    @DisplayName("Обновление статуса задачи - успех если пользователь тим лид")
    void updateStatus_whenTeamLead_thenSuccess() {
        UpdateTicketStatusDto updateDto = new UpdateTicketStatusDto(TicketStatus.IN_PROGRESS);

        Ticket savedTicket = new Ticket();
        savedTicket.setId(ticketId);
        savedTicket.setStatus(TicketStatus.IN_PROGRESS);

        TicketReadDto expectedDto = new TicketReadDto(
                ticketId,
                new CodeNameDto(projectId, "Test Project"),
                new CodeNameDto(milestoneId, "Milestone 1"),
                "Test Ticket",
                "Description",
                new LabUserReadDto(assigneeId, "developer"),
                TicketStatus.IN_PROGRESS
        );

        when(ticketRepository.findById(ticketId)).thenReturn(Optional.of(ticket));
        doNothing().when(projectMemberService).checkCanUpdateTicketStatus(userId, ticket);
        when(ticketRepository.save(ticket)).thenReturn(savedTicket);
        when(mapper.map(savedTicket)).thenReturn(expectedDto);

        TicketReadDto result = service.updateStatus(ticketId, updateDto, userPrincipal);

        assertNotNull(result);
        assertEquals(ticketId, result.id());
        assertEquals(TicketStatus.IN_PROGRESS, result.status());

        verify(ticketRepository).findById(ticketId);
        verify(projectMemberService).checkCanUpdateTicketStatus(userId, ticket);
        verify(ticketRepository).save(ticket);
        verify(mapper).map(savedTicket);
    }

    @Test
    @DisplayName("Обновление статуса задачи - успех если пользователь разработчик и ассайни")
    void updateStatus_whenDeveloperAndAssignee_thenSuccess() {
        UUID developerId = UUID.randomUUID();
        UserPrincipal developerPrincipal = new UserPrincipal(developerId, "developer");

        UpdateTicketStatusDto updateDto = new UpdateTicketStatusDto(TicketStatus.DONE);

        Ticket developerTicket = new Ticket();
        developerTicket.setId(ticketId);
        developerTicket.setTitle("Developer Task");
        developerTicket.setStatus(TicketStatus.IN_PROGRESS);
        developerTicket.setProject(project);

        LabUser developer = new LabUser();
        developer.setId(developerId);
        developerTicket.setAssignee(developer);

        Ticket savedTicket = new Ticket();
        savedTicket.setId(ticketId);
        savedTicket.setStatus(TicketStatus.DONE);

        TicketReadDto expectedDto = new TicketReadDto(
                ticketId,
                new CodeNameDto(projectId, "Test Project"),
                new CodeNameDto(milestoneId, "Milestone 1"),
                "Developer Task",
                "Description",
                new LabUserReadDto(developerId, "developer"),
                TicketStatus.DONE
        );

        when(ticketRepository.findById(ticketId)).thenReturn(Optional.of(developerTicket));
        doNothing().when(projectMemberService).checkCanUpdateTicketStatus(developerId, developerTicket);
        when(ticketRepository.save(developerTicket)).thenReturn(savedTicket);
        when(mapper.map(savedTicket)).thenReturn(expectedDto);

        TicketReadDto result = service.updateStatus(ticketId, updateDto, developerPrincipal);

        assertNotNull(result);
        assertEquals(ticketId, result.id());
        assertEquals(TicketStatus.DONE, result.status());

        verify(ticketRepository).findById(ticketId);
        verify(projectMemberService).checkCanUpdateTicketStatus(developerId, developerTicket);
        verify(ticketRepository).save(developerTicket);
        verify(mapper).map(savedTicket);
    }
}