package org.lab.service;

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
import org.lab.base.service.BaseService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class BugReportService extends BaseService<BugReport, BugReportCreateDto, BugReportReadDto> {

    private final BugReportRepository bugReportRepository;
    private final LabUserService labUserService;
    private final BugReportToBugReportReadDtoMapper mapper;
    private final ProjectMemberService projectMemberService;
    private final ProjectService projectService;

    protected BugReportService(BugReportRepository repository,
                               BugReportRepository bugReportRepository, LabUserService labUserService,
                               BugReportToBugReportReadDtoMapper mapper, ProjectMemberService projectMemberService, ProjectService projectService) {
        super(repository);
        this.bugReportRepository = bugReportRepository;
        this.labUserService = labUserService;
        this.mapper = mapper;
        this.projectMemberService = projectMemberService;
        this.projectService = projectService;
    }

    /**
     * Создание отчёта об ошибке
     */
    @Override
    public BugReportReadDto create(BugReportCreateDto createDto) {
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        projectMemberService.checkDeveloperOrTester(userPrincipal.userId(), createDto.projectId());
        validationBeforeAssignToBugReport(createDto.projectId(), createDto.assigneeId());

        BugReport bugReport = new BugReport();
        bugReport.setProject(projectService.findById(createDto.projectId()));
        bugReport.setCreatedBy(labUserService.findById(userPrincipal.userId()));
        bugReport.setAssignee(labUserService.findById(createDto.assigneeId()));
        bugReport.setTitle(createDto.title());
        bugReport.setDescription(createDto.description());
        bugReport.setStatus(BugStatus.NEW);

        return mapper.map(bugReportRepository.save(bugReport));
    }

    /**
     * Получиние списка отчётов об ошибке, которые нужно выполнить
     */
    @Transactional(readOnly = true)
    public List<BugReportReadDto> getBugReportsByUserId(UUID userId) {
        LabUser user = labUserService.findById(userId);
        return mapper.mapList(bugReportRepository.findByAssignee(user));
    }

    /**
     * Получение отчёта об ошибке
     */
    @Transactional(readOnly = true)
    public BugReportReadDto getById(UUID id) {
        return mapper.map(findById(id));
    }

    @Transactional
    public BugReportReadDto updateStatus(UUID id, UpdateBugReportStatusDto dto, UserPrincipal principal) {
        BugReport bugReport = findById(id);

        projectMemberService.checkCanUpdateBugReportStatus(principal.userId(), bugReport);
        bugReport.setStatus(dto.status());

        return mapper.map(bugReportRepository.save(bugReport));
    }

    @Transactional(readOnly = true)
    public BugReportMessageDto testProject(UUID projectId, UserPrincipal principal) {
        projectMemberService.checkTester(principal.userId(), projectId);

        Project project = projectService.findById(projectId);
        long activeBugsCount = bugReportRepository.findByProjectId(projectId).stream()
                .filter(bug -> bug.getStatus() != BugStatus.CLOSED)
                .count();

        String message = activeBugsCount == 0 ?
                STR."Project with name \{project.getName()} has successfully tested" :
                STR."Project with name \{project.getName()} has \{activeBugsCount} bugs";
        return new BugReportMessageDto(message);
    }

    /**
     * Получение всех ошибок по проекту
     */
    @Transactional(readOnly = true)
    public List<BugReportReadDto> getAll(UUID projectId) {
        return mapper.mapList(bugReportRepository.findByProjectId(projectId));
    }

    private void validationBeforeAssignToBugReport(UUID projectId, UUID assignee) {
        ProjectMember member = projectMemberService.findUserExistInProject(assignee, projectId);

        if (member.getRole() != ProjectRole.DEVELOPER) {
            throw new BadRequestException(
                    STR."You can assign bug report only to user with role \{ProjectRole.DEVELOPER}"
            );
        }
    }
}
