package org.lab.service;

import org.lab.base.service.BaseService;
import org.lab.dto.*;
import org.lab.enums.MilestoneStatus;
import org.lab.enums.ProjectRole;
import org.lab.enums.TicketStatus;
import org.lab.exception.BadRequestException;
import org.lab.mapping.TicketToTicketReadDtoMapper;
import org.lab.model.*;
import org.lab.repository.TicketRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class TicketService extends BaseService<Ticket, TicketCreateDto, TicketReadDto> {

    private final TicketRepository ticketRepository;
    private final LabUserService labUserService;
    private final TicketToTicketReadDtoMapper mapper;
    private final ProjectMemberService projectMemberService;
    private final ProjectService projectService;
    private final MilestoneService milestoneService;

    protected TicketService(TicketRepository repository,
                            TicketRepository ticketRepository,
                            LabUserService labUserService, TicketToTicketReadDtoMapper mapper, ProjectMemberService projectMemberService, ProjectService projectService, MilestoneService milestoneService) {
        super(repository);
        this.ticketRepository = ticketRepository;
        this.labUserService = labUserService;
        this.mapper = mapper;
        this.projectMemberService = projectMemberService;
        this.projectService = projectService;
        this.milestoneService = milestoneService;
    }

    /**
     * Создание задачи
     */
    @Override
    public TicketReadDto create(TicketCreateDto createDto) {
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        projectMemberService.checkManagerOrTeamLead(userPrincipal.userId(), createDto.projectId());

        Milestone milestone = milestoneService.findById(createDto.milestoneId());
        if (milestone.getStatus() == MilestoneStatus.CLOSED) {
            throw new BadRequestException(STR."You can not create ticket to milestone with status \{MilestoneStatus.CLOSED}");
        }
        
        validationBeforeAssignToTicket(createDto.projectId(), createDto.assigneeId());

        Ticket ticket = new Ticket();
        ticket.setAssignee(labUserService.findById(createDto.assigneeId()));
        ticket.setMilestone(milestone);
        ticket.setProject(projectService.findById(createDto.projectId()));
        ticket.setTitle(createDto.title());
        ticket.setDescription(createDto.description());
        ticket.setStatus(TicketStatus.NEW);

        return mapper.map(ticketRepository.save(ticket));
    }

    /**
     * Получение всех задач пользователя
     */
    @Transactional(readOnly = true)
    public List<TicketReadDto> getTicketsByUserId(UUID userId) {
        LabUser user = labUserService.findById(userId);
        return mapper.mapList(ticketRepository.findByAssignee(user));
    }

    /**
     * Получение задачи
     */
    @Transactional(readOnly = true)
    public TicketReadDto getById(UUID id) {
        return mapper.map(findById(id));
    }

    /**
     * Привязка разработчика к задаче, который является участником проекта
     */
    @Transactional
    public TicketReadDto updateAssignee(UUID id, UpdateAssigneeDto dto, UserPrincipal principal) {
        Ticket ticket = findById(id);

        projectMemberService.checkManagerOrTeamLead(principal.userId(), ticket.getProject().getId());
        validationBeforeAssignToTicket(ticket.getProject().getId(), dto.assigneeId());

        ticket.setAssignee(labUserService.findById(dto.assigneeId()));
        return mapper.map(ticketRepository.save(ticket));
    }

    /**
     * Обновление статуса задачи
     */
    @Transactional
    public TicketReadDto updateStatus(UUID id, UpdateTicketStatusDto dto, UserPrincipal principal) {
        Ticket ticket = findById(id);

        projectMemberService.checkCanUpdateTicketStatus(principal.userId(), ticket);

        ticket.setStatus(dto.status());

        return mapper.map(ticketRepository.save(ticket));
    }

    private void validationBeforeAssignToTicket(UUID projectId, UUID assignee) {
        ProjectMember member = projectMemberService.findUserExistInProject(assignee, projectId);

        if (member.getRole() != ProjectRole.DEVELOPER) {
            throw new BadRequestException(
                    STR."You can assign ticket only to user with role \{ProjectRole.DEVELOPER}"
            );
        }
    }
}
