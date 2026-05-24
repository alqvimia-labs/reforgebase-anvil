package com.alqvimialabs.anvil.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.NoRepositoryBean;
import java.util.Set;

/**
 * Base repository interface providing standard JPA operations,
 * specification-based queries (for authorization filtering), and ID-only queries.
 * All repositories MUST extend this.
 *
 * @param <T>  the entity type
 * @param <ID> the ID type
 */
@NoRepositoryBean
public interface BaseRepository<T, ID> extends JpaRepository<T, ID>,
                                               JpaSpecificationExecutor<T> {

    @Query("select e.id from #{#entityName} e")
    Set<ID> findAllIds();
}
