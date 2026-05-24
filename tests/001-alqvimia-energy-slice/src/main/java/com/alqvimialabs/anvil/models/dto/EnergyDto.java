package com.alqvimialabs.anvil.models.dto;

import com.alqvimialabs.anvil.models.enums.State;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "Energy", description = "Editable energy reference record.")
public class EnergyDto {

    @Schema(description = "Primary key", example = "9c8f0e3a-7e1b-4f0a-b9e3-0a1d4f6b2e11")
    private UUID id;

    @Schema(description = "Lifecycle state", example = "ACTIVE")
    private State state;

    @Schema(description = "Creation timestamp")
    private LocalDateTime createdDate;

    @Schema(description = "Last update timestamp")
    private LocalDateTime updatedDate;

    @NotBlank
    @Size(max = 255)
    @Schema(description = "Display name (English)", example = "Pendulum 123")
    private String name;

    @Size(max = 64)
    @Schema(description = "Opaque legacy identifier from upstream catalog", example = "PND123")
    private String originalId;

    @Schema(description = "Whether this energy is selectable in the editable catalog", example = "true")
    private Boolean active;

    @Schema(description = "Opaque user code that last edited this row", example = "ua_alice")
    private String updatedBy;

    @Schema(description = "Domain-level last-edited timestamp (separate from auto updatedDate)")
    private LocalDateTime lastEditedAt;
}
