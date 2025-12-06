package org.lab.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.lab.enums.BugStatus;
import org.lab.base.model.BaseEntity;

@Getter
@Setter
@Entity
@Table(name = "bug_report")
@AllArgsConstructor
@NoArgsConstructor
public class BugReport extends BaseEntity {
    @ManyToOne(optional = false)
    private Project project;

    @Column(name = "title")
    private String title;

    @Column(name = "description")
    private String description;

    @ManyToOne(optional = false)
    private LabUser createdBy;

    @ManyToOne
    private LabUser assignedTo;

    @Enumerated(EnumType.STRING)
    private BugStatus status = BugStatus.NEW;
}
