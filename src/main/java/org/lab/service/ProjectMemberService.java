package org.lab.service;

import org.lab.base.service.BaseService;
import org.lab.dto.ProjectCreateDto;
import org.lab.dto.ProjectMemberReadDto;
import org.lab.enums.ProjectRole;
import org.lab.exception.BadRequestException;
import org.lab.model.BugReport;
import org.lab.model.ProjectMember;
import org.lab.model.Ticket;
import org.lab.repository.ProjectMemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class ProjectMemberService extends BaseService<ProjectMember, ProjectCreateDto, ProjectMemberReadDto> {

    private final ProjectMemberRepository projectMemberRepository;

    protected ProjectMemberService(ProjectMemberRepository repository, ProjectMemberRepository projectMemberRepository) {
        super(repository);
        this.projectMemberRepository = projectMemberRepository;
    }

    @Override
    public ProjectMemberReadDto create(ProjectCreateDto createDto) {
        return null;
    }

    @Transactional
    public void save(ProjectMember projectMember) {
        projectMemberRepository.save(projectMember);
    }

    /**
     * Проверяет, что действие может выполнить только менеджер
     */
    @Transactional(readOnly = true)
    public void checkManager(UUID userId, UUID projectId) {
        ProjectMember member = findUserExistInProject(userId, projectId);

        ProjectRole role = member.getRole();
        if (role != ProjectRole.MANAGER) {
            throw new BadRequestException("Only manager can do this action");
        }

    }

    /**
     * Проверяет существование роли в проекте
     */
    @Transactional(readOnly = true)
    public boolean existsByRole(ProjectRole role, UUID projectId) {
        return projectMemberRepository.existsByRoleAndProjectId(role, projectId);
    }

    /**
     * Проверяет сущестсование пользователя в проекте
     */
    @Transactional(readOnly = true)
    public boolean existsByUserId(UUID userId, UUID projectId) {
        return projectMemberRepository.existsByLabUserIdAndProjectId(userId, projectId);
    }

    /**
     * Проверяет, что действие может выполнить только менеджер или тим лид
     */
    @Transactional(readOnly = true)
    public void checkManagerOrTeamLead(UUID userId, UUID projectId) {
        ProjectMember member = findUserExistInProject(userId, projectId);

        if (member.getRole() != ProjectRole.MANAGER && member.getRole() != ProjectRole.TEAM_LEAD) {
            throw new BadRequestException("Only manager or team lead can do this action");
        }
    }

    @Transactional(readOnly = true)
    public void checkDeveloperOrTester(UUID userId, UUID projectId) {
        ProjectMember member = findUserExistInProject(userId, projectId);

        if (member.getRole() != ProjectRole.DEVELOPER && member.getRole() != ProjectRole.TESTER) {
            throw new BadRequestException("Only developer or tester can do this action");
        }
    }

    /**
     * Проверяет, может ли пользователь обновлять статус тикета
     */
    @Transactional
    public void checkCanUpdateTicketStatus(UUID userId, Ticket ticket) {
        UUID projectId = ticket.getProject().getId();
        ProjectMember member = findUserExistInProject(userId, projectId);

        if (member.getRole() == ProjectRole.TEAM_LEAD) {
            return;
        }

        if (member.getRole() == ProjectRole.DEVELOPER) {
            if (ticket.getAssignee() == null || !ticket.getAssignee().getId().equals(userId)) {
                throw new BadRequestException(STR."User must be the assignee to update this ticket");
            }
            return;
        }

        throw new BadRequestException(STR."Role \{member.getRole()} cannot update ticket status");
    }

    /**
     * Проверяет, может ли пользователь обновлять статус отчёта об ошибке
     */
    @Transactional
    public void checkCanUpdateBugReportStatus(UUID userId, BugReport bugReport) {
        UUID projectId = bugReport.getProject().getId();
        ProjectMember member = findUserExistInProject(userId, projectId);

        if (member.getRole() == ProjectRole.DEVELOPER) {
            if (bugReport.getAssignee() == null || !bugReport.getAssignee().getId().equals(userId)) {
                throw new BadRequestException(STR."User must be the assignee to update this bug report");
            }
            return;
        }

        throw new BadRequestException(STR."Role \{member.getRole()} cannot update bug report status");
    }

    @Transactional(readOnly = true)
    public void checkTester(UUID userId, UUID projectId) {
        ProjectMember member = findUserExistInProject(userId, projectId);
        if (member.getRole() != ProjectRole.TESTER) {
            throw new BadRequestException(STR."Only tester can do this action");
        }
    }

    /**
     * Проверяет существование пользователя в проекта
     */
    @Transactional(readOnly = true)
    public ProjectMember findUserExistInProject(UUID userId, UUID projectId) {
        return projectMemberRepository.findByLabUserIdAndProjectId(userId, projectId)
                .orElseThrow(() -> new BadRequestException(STR."User with id \{userId} does not exist in project with id \{projectId}"));
    }
}
