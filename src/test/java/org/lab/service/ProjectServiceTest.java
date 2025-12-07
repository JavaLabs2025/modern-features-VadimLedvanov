package org.lab.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.lab.dto.*;
import org.lab.enums.ProjectRole;
import org.lab.mapping.ProjectToProjectReadDtoMapper;
import org.lab.model.LabUser;
import org.lab.model.Project;
import org.lab.repository.ProjectRepository;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock
    ProjectRepository projectRepository;

    @Mock
    LabUserService labUserService;

    @Mock
    ProjectToProjectReadDtoMapper mapper;

    @Mock
    ProjectMemberService projectMemberService;

    @Mock
    ProjectRepository projectRepository1;


    ProjectService service;

    @BeforeEach
    void setUp() {
        service = new ProjectService(
                projectRepository,
                projectRepository1,
                labUserService,
                mapper,
                projectMemberService
        );
    }

    @Test
    @DisplayName("Должен создать проект")
    void whenCreate_thenSuccess() {
        UUID userId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();
        String name = "Test Project";
        ProjectCreateDto createDto = new ProjectCreateDto(name, userId);

        LabUser user = new LabUser();
        user.setId(userId);

        Project project = new Project();
        project.setId(projectId);
        project.setName(name);

        ProjectReadDto expectedDto = new ProjectReadDto(projectId, name, List.of());

        when(labUserService.findById(userId)).thenReturn(user);

        when(projectRepository1.save(any(Project.class))).thenReturn(project);

        when(mapper.map(any(Project.class))).thenReturn(expectedDto);

        ProjectReadDto actual = service.create(createDto);

        assertNotNull(actual);
        assertEquals(name, actual.name());
        assertEquals(projectId, actual.id());

        verify(labUserService).findById(userId);
        verify(projectRepository1).save(any(Project.class));
        verify(mapper).map(any(Project.class));
    }

    @Test
    @DisplayName("Вернуть все проекты, в которых участвует пользователь")
    void whenGetProjectsByUserId_thenSuccess() {
        UUID projectId = UUID.randomUUID();

        when(projectRepository1.findProjectsByUserId(any(UUID.class))).thenReturn(List.of(new Project()));
        when(mapper.mapList(anyList())).thenReturn(List.of(new CodeNameDto(projectId, "name")));

        List<CodeNameDto> actuals = service.getProjectsByUserId(UUID.randomUUID());

        assertEquals(1, actuals.size());

        verify(projectRepository1).findProjectsByUserId(any(UUID.class));
        verify(mapper).mapList(anyList());
    }

    @Test
    @DisplayName("Должен добавить пользователя в проект")
    void whenAddUserToProject_thenSuccess() {
        UUID projectId = UUID.randomUUID();
        UUID newUserId = UUID.randomUUID();
        ProjectRole role = ProjectRole.DEVELOPER;
        UUID userId = UUID.randomUUID();
        AddUserToProjectDto dto = new AddUserToProjectDto(newUserId, role);
        UserPrincipal userPrincipal = new UserPrincipal(userId, "username");

        doNothing().when(projectMemberService).checkManager(userId, projectId);
        when(projectMemberService.existsByUserId(newUserId, projectId)).thenReturn(false);
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(new Project()));
        when(labUserService.findById(newUserId)).thenReturn(new LabUser());

        assertDoesNotThrow(() -> service.addUserToProject(projectId, dto, userPrincipal));

        verify(projectMemberService).checkManager(userId, projectId);
        verify(projectMemberService).existsByUserId(newUserId, projectId);
        verify(labUserService).findById(newUserId);
    }

    @Test
    @DisplayName("Должен получить проект")
    void whenGetById_thenSuccess() {
        UUID projectId = UUID.randomUUID();

        when(projectRepository.findById(projectId)).thenReturn(Optional.of(new Project()));

        Project actual = service.findById(projectId);

        assertNotNull(actual);

        verify(projectRepository).findById(projectId);
    }
}