package org.lab.service;

import org.lab.base.repository.BaseRepository;
import org.lab.base.service.BaseService;
import org.lab.model.LabUser;
import org.lab.repository.LabUserRepository;
import org.springframework.stereotype.Service;

@Service
public class LabUserService extends BaseService<LabUser> {
    protected LabUserService(LabUserRepository repository) {
        super(repository);
    }
}
