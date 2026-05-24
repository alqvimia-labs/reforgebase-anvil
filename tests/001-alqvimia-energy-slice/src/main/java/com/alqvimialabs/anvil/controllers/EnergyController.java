package com.alqvimialabs.anvil.controllers;

import com.alqvimialabs.anvil.models.dto.EnergyDto;
import com.alqvimialabs.anvil.security.annotations.RequiresPermission;
import com.alqvimialabs.anvil.security.enums.PermissionAction;
import com.alqvimialabs.anvil.security.enums.PermissionResource;
import com.alqvimialabs.anvil.services.EnergyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/energies")
@RequiredArgsConstructor
public class EnergyController {

    private final EnergyService energyService;

    @PostMapping
    @RequiresPermission(resource = PermissionResource.ENERGY, action = PermissionAction.CREATE)
    @Operation(summary = "Create an energy")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Created"),
            @ApiResponse(responseCode = "400", description = "Validation error"),
            @ApiResponse(responseCode = "403", description = "Forbidden")
    })
    public ResponseEntity<EnergyDto> create(@Valid @RequestBody EnergyDto dto,
                                            @AuthenticationPrincipal OidcUser principal) {
        EnergyDto created = energyService.create(dto, principal);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{id}")
    @RequiresPermission(resource = PermissionResource.ENERGY, action = PermissionAction.READ)
    @Operation(summary = "Get an energy by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Found"),
            @ApiResponse(responseCode = "404", description = "Not found"),
            @ApiResponse(responseCode = "403", description = "Forbidden")
    })
    public ResponseEntity<EnergyDto> getById(@PathVariable UUID id,
                                             @AuthenticationPrincipal OidcUser principal) {
        return ResponseEntity.ok(energyService.getById(id, principal));
    }

    @GetMapping
    @RequiresPermission(resource = PermissionResource.ENERGY, action = PermissionAction.READ)
    @Operation(summary = "List energies (paginated, authorization-filtered)")
    @ApiResponses(@ApiResponse(responseCode = "200", description = "OK"))
    public ResponseEntity<Page<EnergyDto>> list(
            @PageableDefault(size = 20, sort = "createdDate", direction = Sort.Direction.DESC) Pageable pageable,
            @AuthenticationPrincipal OidcUser principal) {
        return ResponseEntity.ok(energyService.list(pageable, principal));
    }

    @PutMapping("/{id}")
    @RequiresPermission(resource = PermissionResource.ENERGY, action = PermissionAction.UPDATE)
    @Operation(summary = "Update an energy")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Updated"),
            @ApiResponse(responseCode = "400", description = "Validation error"),
            @ApiResponse(responseCode = "404", description = "Not found"),
            @ApiResponse(responseCode = "403", description = "Forbidden")
    })
    public ResponseEntity<EnergyDto> update(@PathVariable UUID id,
                                            @Valid @RequestBody EnergyDto dto,
                                            @AuthenticationPrincipal OidcUser principal) {
        return ResponseEntity.ok(energyService.update(id, dto, principal));
    }

    @DeleteMapping("/{id}")
    @RequiresPermission(resource = PermissionResource.ENERGY, action = PermissionAction.DEACTIVATE)
    @Operation(summary = "Deactivate an energy (soft delete)")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Deactivated"),
            @ApiResponse(responseCode = "404", description = "Not found"),
            @ApiResponse(responseCode = "403", description = "Forbidden")
    })
    public ResponseEntity<Void> deactivate(@PathVariable UUID id,
                                           @AuthenticationPrincipal OidcUser principal) {
        energyService.deactivate(id, principal);
        return ResponseEntity.noContent().build();
    }
}
