package com.alqvimialabs.anvil.services.impl;

import com.alqvimialabs.anvil.exceptions.ResourceNotFoundException;
import com.alqvimialabs.anvil.models.Energy;
import com.alqvimialabs.anvil.models.dto.EnergyDto;
import com.alqvimialabs.anvil.models.dto.UserAccessContext;
import com.alqvimialabs.anvil.models.dto.dtomappers.EnergyDtoMapper;
import com.alqvimialabs.anvil.models.enums.State;
import com.alqvimialabs.anvil.repositories.EnergyRepository;
import com.alqvimialabs.anvil.security.authorization.AuthorizationSpecificationFactory;
import com.alqvimialabs.anvil.security.authorization.PolicyEvaluator;
import com.alqvimialabs.anvil.security.enums.PermissionAction;
import com.alqvimialabs.anvil.services.EnergyService;
import com.alqvimialabs.anvil.services.ResourceAccessService;
import com.alqvimialabs.anvil.utils.EntityUpdater;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class EnergyServiceImpl implements EnergyService {

    private static final String ERR_NOT_FOUND = "Energy not found: ";
    private static final String ERR_DENIED = "Access denied for energy: ";

    private final EnergyRepository energyRepository;
    private final EnergyDtoMapper energyDtoMapper;
    private final ResourceAccessService resourceAccessService;
    private final PolicyEvaluator policyEvaluator;
    private final AuthorizationSpecificationFactory authorizationSpecificationFactory;

    @Override
    @Transactional
    public EnergyDto create(EnergyDto dto, OidcUser principal) {
        UserAccessContext context = resourceAccessService.getUserAccessContext(principal);
        if (!policyEvaluator.evaluate(context, null, PermissionAction.CREATE, Energy.class)) {
            throw new AccessDeniedException(ERR_DENIED + "create");
        }
        Energy entity = energyDtoMapper.toEntity(dto);
        Energy saved = energyRepository.save(entity);
        return energyDtoMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public EnergyDto getById(UUID id, OidcUser principal) {
        UserAccessContext context = resourceAccessService.getUserAccessContext(principal);
        Energy entity = energyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ERR_NOT_FOUND + id));
        if (!policyEvaluator.evaluate(context, entity, PermissionAction.READ, Energy.class)) {
            throw new AccessDeniedException(ERR_DENIED + id);
        }
        return energyDtoMapper.toDto(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EnergyDto> list(Pageable pageable, OidcUser principal) {
        UserAccessContext context = resourceAccessService.getUserAccessContext(principal);
        Specification<Energy> spec = authorizationSpecificationFactory.createSpecification(Energy.class, context);
        return energyRepository.findAll(spec, pageable).map(energyDtoMapper::toDto);
    }

    @Override
    @Transactional
    public EnergyDto update(UUID id, EnergyDto dto, OidcUser principal) {
        UserAccessContext context = resourceAccessService.getUserAccessContext(principal);
        Energy entity = energyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ERR_NOT_FOUND + id));
        if (!policyEvaluator.evaluate(context, entity, PermissionAction.UPDATE, Energy.class)) {
            throw new AccessDeniedException(ERR_DENIED + id);
        }
        EntityUpdater.updateFields(dto, entity);
        Energy saved = energyRepository.save(entity);
        return energyDtoMapper.toDto(saved);
    }

    @Override
    @Transactional
    public void deactivate(UUID id, OidcUser principal) {
        UserAccessContext context = resourceAccessService.getUserAccessContext(principal);
        Energy entity = energyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ERR_NOT_FOUND + id));
        if (!policyEvaluator.evaluate(context, entity, PermissionAction.DEACTIVATE, Energy.class)) {
            throw new AccessDeniedException(ERR_DENIED + id);
        }
        entity.setState(State.DISABLED);
        entity.setActive(false);
        energyRepository.save(entity);
    }
}
