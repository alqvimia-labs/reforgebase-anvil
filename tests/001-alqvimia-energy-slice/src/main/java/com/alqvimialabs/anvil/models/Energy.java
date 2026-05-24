package com.alqvimialabs.anvil.models;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

/**
 * Energy — first-slice scaffold drawn from the Alqvimia Supabase
 * "energies_editable" prototype. Pure flat entity; no relationships
 * in this slice (i18n jsonb + audit-log child table belong to later
 * slices that exercise relationship skills).
 */
@Entity
@Table(
        name = "energies",
        indexes = {
                @Index(name = "idx_energy_active", columnList = "active"),
                @Index(name = "idx_energy_original_id", columnList = "original_id")
        }
)
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Energy extends BaseEntity {

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "original_id", length = 64)
    private String originalId;

    @Column(name = "active", nullable = false)
    @Builder.Default
    private boolean active = true;

    @Column(name = "updated_by")
    private String updatedBy;

    @Column(name = "last_edited_at")
    private LocalDateTime lastEditedAt;
}
