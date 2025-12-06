package org.lab.service;

import org.lab.base.repository.BaseRepository;
import org.lab.base.service.BaseService;
import org.lab.model.Milestone;
import org.lab.repository.MilestoneRepository;
import org.springframework.stereotype.Service;

@Service
public class MilestoneService extends BaseService<Milestone> {
    protected MilestoneService(MilestoneRepository repository) {
        super(repository);
    }
}
