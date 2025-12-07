package org.lab.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.lab.enums.ProjectRole;
import org.lab.base.model.BaseEntity;

@Getter
@Setter
@Entity
@Table(name = "project_member")
@AllArgsConstructor
@NoArgsConstructor
public class ProjectMember extends BaseEntity {
    @ManyToOne(optional = false)
    private LabUser labUser;

    @ManyToOne(optional = false)
    private Project project;

    @Enumerated(EnumType.STRING)
    private ProjectRole role;
}
