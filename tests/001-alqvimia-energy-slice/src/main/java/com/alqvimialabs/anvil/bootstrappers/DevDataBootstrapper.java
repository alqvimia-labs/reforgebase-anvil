package com.alqvimialabs.anvil.bootstrappers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Seeds development data on application startup.
 * Only runs in "dev" profile and only when the database is empty.
 */
@Component
@Profile("dev")
@RequiredArgsConstructor
@Slf4j
public class DevDataBootstrapper implements CommandLineRunner {

    // Inject repositories needed for seeding
    // private final OrgRepository orgRepository;
    // private final UserRepository userRepository;

    @Override
    public void run(String... args) {
        // Check if data already exists
        // if (orgRepository.count() > 0) {
        //     log.info("Dev data already exists, skipping bootstrap");
        //     return;
        // }

        log.info("=== Starting Dev Data Bootstrap ===");

        // Step 1: Create organizations
        // Step 2: Create realms
        // Step 3: Create users with roles
        // Step 4: Create sample entities

        log.info("=== Dev Data Bootstrap Complete ===");
    }
}
