package org.lab.repository;

import org.lab.model.LabUser;
import org.lab.model.Ticket;
import org.lab.base.repository.BaseRepository;

import java.util.List;

public interface TicketRepository extends BaseRepository<Ticket> {
    List<Ticket> findByAssignee(LabUser user);
}
