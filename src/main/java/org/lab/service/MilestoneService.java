package org.lab.service;

import org.lab.base.service.BaseService;
import org.lab.dto.MilestoneCreateDto;
import org.lab.dto.MilestoneReadDto;
import org.lab.dto.MilestoneUpdateStatusDto;
import org.lab.dto.UserPrincipal;
import org.lab.enums.MilestoneStatus;
import org.lab.exception.BadRequestException;
import org.lab.mapping.MilestoneToMilestoneReadDtoMapper;
import org.lab.model.Milestone;
import org.lab.repository.MilestoneRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
public class MilestoneService extends BaseService<Milestone, MilestoneCreateDto, MilestoneReadDto> {

    private final MilestoneRepository milestoneRepository;

    private final ProjectService projectService;

    private final MilestoneToMilestoneReadDtoMapper mapper;

    private final ProjectMemberService projectMemberService;

    protected MilestoneService(MilestoneRepository repository, MilestoneRepository milestoneRepository, ProjectService projectService, MilestoneToMilestoneReadDtoMapper mapper, ProjectMemberService projectMemberService) {
        super(repository);
        this.milestoneRepository = milestoneRepository;
        this.projectService = projectService;
        this.mapper = mapper;
        this.projectMemberService = projectMemberService;
    }

    public MilestoneReadDto create(MilestoneCreateDto createDto) throws BadRequestException {
        UserPrincipal principal = (UserPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        projectMemberService.checkManager(principal.userId(), createDto.projectId());

        Optional<Milestone> lastMilestone = milestoneRepository
                .findFirstByProjectIdOrderByStartDateDesc(createDto.projectId());

        if (lastMilestone.isPresent()) {
            Milestone milestone = lastMilestone.get();
            if (milestone.getStatus() != MilestoneStatus.CLOSED) {
                throw new BadRequestException(STR."Last milestone '\{milestone.getName()}' must be closed");
            }
        }

        Milestone milestone = new Milestone();
        milestone.setProject(projectService.findById(createDto.projectId()));
        milestone.setName(createDto.name());
        milestone.setStartDate(createDto.startDate());
        milestone.setEndDate(createDto.endDate());

        return mapper.map(milestoneRepository.save(milestone));
    }

    @Transactional
    public MilestoneReadDto updateStatus(UUID id, MilestoneUpdateStatusDto updateDto) {
        Milestone milestone = findById(id);
        milestone.setStatus(updateDto.status());

        return mapper.map(milestoneRepository.save(milestone));
    }

    @Transactional(readOnly = true)
    public MilestoneReadDto getById(UUID id) {
        return mapper.map(findById(id));
    }
}
