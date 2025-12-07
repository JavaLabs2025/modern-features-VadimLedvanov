package org.lab.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.lab.dto.*;
import org.lab.enums.MilestoneStatus;
import org.lab.exception.BadRequestException;
import org.lab.mapping.MilestoneToMilestoneReadDtoMapper;
import org.lab.model.Milestone;
import org.lab.model.Project;
import org.lab.repository.MilestoneRepository;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MilestoneServiceTest {

    @Mock
    private MilestoneRepository milestoneRepository;

    @Mock
    private ProjectService projectService;

    @Mock
    private MilestoneToMilestoneReadDtoMapper mapper;

    @Mock
    private ProjectMemberService projectMemberService;

    @InjectMocks
    private MilestoneService service;

    private UUID userId;
    private UUID projectId;
    private UUID milestoneId;
    private UserPrincipal userPrincipal;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        projectId = UUID.randomUUID();
        milestoneId = UUID.randomUUID();
        userPrincipal = new UserPrincipal(userId, "testuser");

        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);

        lenient().when(securityContext.getAuthentication()).thenReturn(authentication);
        lenient().when(authentication.getPrincipal()).thenReturn(userPrincipal);
        SecurityContextHolder.setContext(securityContext);
    }

    @Test
    @DisplayName("Создание майлстоуна - успех")
    void whenCreate_thenSuccess() throws BadRequestException {
        MilestoneCreateDto createDto = new MilestoneCreateDto(
                projectId,
                "Milestone 1",
                LocalDate.now(),
                LocalDate.now().plusDays(30)
        );

        Project project = new Project();
        project.setId(projectId);

        Milestone milestone = new Milestone();
        milestone.setId(milestoneId);
        milestone.setName("Milestone 1");
        milestone.setProject(project);

        MilestoneReadDto expectedDto = new MilestoneReadDto(
                milestoneId,
                "Milestone 1",
                LocalDate.now(),
                LocalDate.now().plusDays(30),
                MilestoneStatus.OPEN,
                new CodeNameDto(projectId, "projectName"),
                List.of()
        );

        doNothing().when(projectMemberService).checkManager(userId, projectId);
        when(milestoneRepository.findFirstByProjectIdOrderByStartDateDesc(projectId))
                .thenReturn(Optional.empty());
        when(projectService.findById(projectId)).thenReturn(project);
        when(milestoneRepository.save(any(Milestone.class))).thenReturn(milestone);
        when(mapper.map(milestone)).thenReturn(expectedDto);

        MilestoneReadDto result = service.create(createDto);

        assertNotNull(result);
        assertEquals(milestoneId, result.id());
        assertEquals("Milestone 1", result.name());
        assertEquals(MilestoneStatus.OPEN, result.status());

        verify(projectMemberService).checkManager(userId, projectId);
        verify(milestoneRepository).findFirstByProjectIdOrderByStartDateDesc(projectId);
        verify(projectService).findById(projectId);
        verify(milestoneRepository).save(any(Milestone.class));
        verify(mapper).map(milestone);
    }

    @Test
    @DisplayName("Обновление статуса - успех")
    void whenUpdateStatus_thenSuccess() {
        MilestoneUpdateStatusDto updateDto = new MilestoneUpdateStatusDto(MilestoneStatus.CLOSED);

        Milestone milestone = new Milestone();
        milestone.setId(milestoneId);
        milestone.setName("Milestone 1");
        milestone.setStatus(MilestoneStatus.OPEN);

        Milestone savedMilestone = new Milestone();
        savedMilestone.setId(milestoneId);
        savedMilestone.setName("Milestone 1");
        savedMilestone.setStatus(MilestoneStatus.CLOSED);

        MilestoneReadDto expectedDto = new MilestoneReadDto(
                milestoneId,
                "Milestone 1",
                LocalDate.now(),
                LocalDate.now().plusDays(30),
                MilestoneStatus.CLOSED,
                new CodeNameDto(projectId, "projectName"),
                List.of()
        );

        when(milestoneRepository.findById(milestoneId)).thenReturn(Optional.of(milestone));
        when(milestoneRepository.save(milestone)).thenReturn(savedMilestone);
        when(mapper.map(savedMilestone)).thenReturn(expectedDto);

        MilestoneReadDto result = service.updateStatus(milestoneId, updateDto);

        assertNotNull(result);
        assertEquals(milestoneId, result.id());
        assertEquals(MilestoneStatus.CLOSED, result.status());

        verify(milestoneRepository).findById(milestoneId);
        verify(milestoneRepository).save(milestone);
        verify(mapper).map(savedMilestone);
    }

    @Test
    @DisplayName("Получение майлстоуна по ID - успех")
    void whenGetById_thenSuccess() {
        Milestone milestone = new Milestone();
        milestone.setId(milestoneId);
        milestone.setName("Milestone 1");
        milestone.setStatus(MilestoneStatus.OPEN);

        MilestoneReadDto expectedDto = new MilestoneReadDto(
                milestoneId,
                "Milestone 1",
                LocalDate.now(),
                LocalDate.now().plusDays(30),
                MilestoneStatus.OPEN,
                new CodeNameDto(projectId, "projectName"),
                List.of()
        );

        when(milestoneRepository.findById(milestoneId)).thenReturn(Optional.of(milestone));
        when(mapper.map(milestone)).thenReturn(expectedDto);

        MilestoneReadDto result = service.getById(milestoneId);

        assertNotNull(result);
        assertEquals(milestoneId, result.id());
        assertEquals("Milestone 1", result.name());
        assertEquals(MilestoneStatus.OPEN, result.status());

        // Verify
        verify(milestoneRepository).findById(milestoneId);
        verify(mapper).map(milestone);
    }
}