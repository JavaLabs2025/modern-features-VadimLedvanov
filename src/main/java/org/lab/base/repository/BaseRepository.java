package org.lab.base.repository;

import org.lab.base.model.BaseEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface BaseRepository<E extends BaseEntity> extends JpaRepository<E, UUID> {
}
