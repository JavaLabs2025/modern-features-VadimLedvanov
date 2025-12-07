package org.lab.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.lab.enums.MilestoneStatus;
import org.lab.base.model.BaseEntity;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "milestone")
@AllArgsConstructor
@NoArgsConstructor
public class Milestone extends BaseEntity {
    @Column(name = "name")
    private String name;

    @ManyToOne(optional = false)
    private Project project;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    private MilestoneStatus status = MilestoneStatus.OPEN;

    @OneToMany(mappedBy = "milestone")
    private Set<Ticket> tickets = new HashSet<>();
}
