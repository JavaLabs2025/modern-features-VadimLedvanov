package org.lab.service;

import org.lab.dto.*;
import org.lab.exception.BadRequestException;
import org.lab.base.service.BaseService;
import org.lab.enums.ProjectRole;
import org.lab.mapping.ProjectToProjectReadDtoMapper;
import org.lab.model.Project;
import org.lab.model.ProjectMember;
import org.lab.repository.ProjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class ProjectService extends BaseService<Project, ProjectCreateDto, ProjectReadDto> {

    private final ProjectRepository projectRepository;

    private final LabUserService labUserService;

    private final ProjectToProjectReadDtoMapper mapper;

    private final ProjectMemberService projectMemberService;

    protected ProjectService(ProjectRepository repository,
                             ProjectRepository projectRepository,
                             LabUserService labUserService,
                             ProjectToProjectReadDtoMapper mapper, ProjectMemberService projectMemberService) {
        super(repository);
        this.projectRepository = projectRepository;
        this.labUserService = labUserService;
        this.mapper = mapper;
        this.projectMemberService = projectMemberService;
    }

    /**
     * Создание проекта
     */
    @Override
    public ProjectReadDto create(ProjectCreateDto createDto) {
        Project project = new Project();
        project.setName(createDto.name());

        ProjectMember manager = new ProjectMember();
        manager.setProject(project);
        manager.setRole(ProjectRole.MANAGER);
        manager.setLabUser(labUserService.findById(createDto.userId()));

        Set<ProjectMember> projectMembers = new HashSet<>();
        projectMembers.add(manager);
        project.setMembers(projectMembers);

        return mapper.map(projectRepository.save(project));
    }

    /**
     * Вернуть все проекты, в которых участвует пользователь
     */
    @Transactional(readOnly = true)
    public List<CodeNameDto> getProjectsByUserId(UUID userId) {
        return mapper.mapList(projectRepository.findProjectsByUserId(userId));
    }

    /**
     * Добавление пользователя в проект
     */
    @Transactional
    public void addUserToProject(UUID projectId, AddUserToProjectDto dto, UserPrincipal principal) throws BadRequestException {
        projectMemberService.checkManager(principal.userId(), projectId);

        if (projectMemberService.existsByUserId(dto.newUserId(), projectId)) {
            throw new BadRequestException(STR."User with id: \{dto.newUserId()} already added to project");
        }

        if (dto.role() == ProjectRole.MANAGER) {
            throw new BadRequestException(STR."Permission denied for add user with role \{dto.role()}");
        }

        if (dto.role() == ProjectRole.TEAM_LEAD && projectMemberService.existsByRole(ProjectRole.TEAM_LEAD,projectId)) {
            throw new BadRequestException(STR."Permission denied for add more than one user with role \{dto.role()}");
        }

        ProjectMember pm = new ProjectMember();
        pm.setProject(findById(projectId));
        pm.setLabUser(labUserService.findById(dto.newUserId()));
        pm.setRole(dto.role());

        projectMemberService.save(pm);
    }

    @Transactional(readOnly = true)
    public ProjectReadDto getById(UUID id) {
        return mapper.map(findById(id));
    }
}
