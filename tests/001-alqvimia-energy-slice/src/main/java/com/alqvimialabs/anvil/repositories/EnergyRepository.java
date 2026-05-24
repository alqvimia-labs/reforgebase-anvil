package com.alqvimialabs.anvil.repositories;

import com.alqvimialabs.anvil.models.Energy;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Repository
public interface EnergyRepository extends BaseRepository<Energy, UUID> {

    Optional<Energy> findByOriginalId(String originalId);

    List<Energy> findAllByActiveTrue();

    @Query("select e.id from Energy e where e.active = true")
    Set<UUID> findActiveIds();
}
