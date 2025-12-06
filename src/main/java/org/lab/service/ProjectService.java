package org.lab.service;

import org.lab.base.repository.BaseRepository;
import org.lab.base.service.BaseService;
import org.lab.model.Project;
import org.lab.repository.ProjectRepository;
import org.springframework.stereotype.Service;

@Service
public class ProjectService extends BaseService<Project> {
    protected ProjectService(ProjectRepository repository) {
        super(repository);
    }
}
