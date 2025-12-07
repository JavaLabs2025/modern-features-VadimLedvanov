package org.lab.repository;

import org.lab.model.LabUser;
import org.lab.base.repository.BaseRepository;

import java.util.Optional;

public interface LabUserRepository extends BaseRepository<LabUser> {
    boolean existsByUsername(String username);
    Optional<LabUser> findByUsername(String username);
}
