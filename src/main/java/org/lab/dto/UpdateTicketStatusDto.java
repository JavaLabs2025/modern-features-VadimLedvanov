package org.lab.dto;

import org.lab.enums.TicketStatus;

public record UpdateTicketStatusDto(TicketStatus status) {
}
