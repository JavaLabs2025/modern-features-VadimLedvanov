package org.lab.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;
import org.lab.base.model.BaseEntity;

@Getter
@Setter
@Entity
@Table(name = "lab_user")
@AllArgsConstructor
@NoArgsConstructor
public class LabUser extends BaseEntity {
    @Column(name = "username", nullable = false, unique = true)
    private String username;
    @Column(name = "password_hash", nullable = false, unique = true)
    private String passwordHash;
}
