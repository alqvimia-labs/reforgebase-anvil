package com.alqvimialabs.anvil.models.dto.dtomappers;

import com.alqvimialabs.anvil.models.Energy;
import com.alqvimialabs.anvil.models.dto.EnergyDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EnergyDtoMapper {

    public EnergyDto toDto(Energy entity) {
        if (entity == null) {
            return null;
        }
        return EnergyDto.builder()
                .id(entity.getId())
                .state(entity.getState())
                .createdDate(entity.getCreatedDate())
                .updatedDate(entity.getUpdatedDate())
                .name(entity.getName())
                .originalId(entity.getOriginalId())
                .active(entity.isActive())
                .updatedBy(entity.getUpdatedBy())
                .lastEditedAt(entity.getLastEditedAt())
                .build();
    }

    public Energy toEntity(EnergyDto dto) {
        if (dto == null) {
            return null;
        }
        return Energy.builder()
                .name(dto.getName())
                .originalId(dto.getOriginalId())
                .active(dto.getActive() == null ? true : dto.getActive())
                .updatedBy(dto.getUpdatedBy())
                .lastEditedAt(dto.getLastEditedAt())
                .build();
    }
}
