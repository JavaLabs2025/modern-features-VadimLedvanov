package org.lab.repository;

import org.lab.enums.ProjectRole;
import org.lab.model.ProjectMember;
import org.lab.base.repository.BaseRepository;

import java.util.Optional;
import java.util.UUID;

public interface ProjectMemberRepository extends BaseRepository<ProjectMember> {
    Optional<ProjectMember> findByLabUserIdAndProjectId(UUID userId, UUID projectId);

    boolean existsByRoleAndProjectId(ProjectRole role, UUID projectId);

    boolean existsByLabUserIdAndProjectId(UUID userId, UUID projectId);
}
