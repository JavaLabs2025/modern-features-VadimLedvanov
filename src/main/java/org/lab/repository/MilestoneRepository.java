package org.lab.repository;

import org.lab.model.Milestone;
import org.lab.base.repository.BaseRepository;

import java.util.Optional;
import java.util.UUID;

public interface MilestoneRepository extends BaseRepository<Milestone> {
    Optional<Milestone> findFirstByProjectIdOrderByStartDateDesc(UUID projectId);
}
