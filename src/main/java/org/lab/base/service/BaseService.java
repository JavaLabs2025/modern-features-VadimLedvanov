package org.lab.base.service;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.transaction.annotation.Transactional;
import org.lab.base.model.BaseEntity;
import org.lab.base.repository.BaseRepository;

import java.util.UUID;



public abstract class BaseService<E extends BaseEntity, CDTO, RDTO> {
    private final BaseRepository<E> repository;

    protected BaseService(BaseRepository<E> repository) {
        this.repository = repository;
    }

    public E findById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        STR."Entity with id: \{id} not found"
                ));
    }

    @Transactional
    public abstract RDTO create(CDTO createDto);
}
