package com.alqvimialabs.anvil.services;

import com.alqvimialabs.anvil.models.dto.EnergyDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

import java.util.UUID;

public interface EnergyService {

    EnergyDto create(EnergyDto dto, OidcUser principal);

    EnergyDto getById(UUID id, OidcUser principal);

    Page<EnergyDto> list(Pageable pageable, OidcUser principal);

    EnergyDto update(UUID id, EnergyDto dto, OidcUser principal);

    void deactivate(UUID id, OidcUser principal);
}
