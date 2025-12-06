package org.lab.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.lab.enums.TicketStatus;
import org.lab.base.model.BaseEntity;

@Getter
@Setter
@Entity
@Table(name = "ticket")
@AllArgsConstructor
@NoArgsConstructor
public class Ticket extends BaseEntity {
    @ManyToOne(optional = false)
    private Project project;

    @ManyToOne(optional = false)
    private Milestone milestone;

    @Column(name = "title")
    private String title;

    @Column(name = "description")
    private String description;

    @ManyToOne
    private LabUser assignee;

    @Enumerated(EnumType.STRING)
    private TicketStatus status = TicketStatus.NEW;
}
