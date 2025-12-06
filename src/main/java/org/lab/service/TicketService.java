package org.lab.service;

import org.lab.base.repository.BaseRepository;
import org.lab.base.service.BaseService;
import org.lab.model.Ticket;
import org.lab.repository.TicketRepository;
import org.springframework.stereotype.Service;

@Service
public class TicketService extends BaseService<Ticket> {
    protected TicketService(TicketRepository repository) {
        super(repository);
    }
}
