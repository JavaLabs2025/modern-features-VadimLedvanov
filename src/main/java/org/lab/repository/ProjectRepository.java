package org.lab.repository;

import org.lab.model.Project;
import org.lab.base.repository.BaseRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface ProjectRepository extends BaseRepository<Project> {
    @Query("""
        select pm.project
        from ProjectMember pm
        where pm.labUser.id = :userId
    """)
    List<Project> findProjectsByUserId(UUID userId);
}
