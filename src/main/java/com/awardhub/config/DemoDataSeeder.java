package com.awardhub.config;

import com.awardhub.user.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;

/**
 * Automatically populates comprehensive demo data on first boot when
 * `app.seed.enabled=true` (enabled by default in the `postgres` cloud profile)
 * and the `users` table is empty.
 *
 * Idempotent: if any users already exist, seeding is skipped so user-created
 * data is preserved across container restarts.
 */
@Component
public class DemoDataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);

    private final UserRepository userRepository;
    private final DataSource dataSource;
    private final boolean seedEnabled;

    public DemoDataSeeder(
            UserRepository userRepository,
            DataSource dataSource,
            @Value("${app.seed.enabled:false}") boolean seedEnabled
    ) {
        this.userRepository = userRepository;
        this.dataSource = dataSource;
        this.seedEnabled = seedEnabled;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!seedEnabled) {
            return;
        }

        long existingUsers = userRepository.count();
        if (existingUsers > 0) {
            log.info("DemoDataSeeder: database already contains {} user(s); skipping seed.", existingUsers);
            return;
        }

        ClassPathResource script = new ClassPathResource("db/seed_data_postgres.sql");
        if (!script.exists()) {
            log.warn("DemoDataSeeder: classpath resource db/seed_data_postgres.sql not found; skipping seed.");
            return;
        }

        log.info("DemoDataSeeder: empty database detected — seeding comprehensive demo data...");
        ResourceDatabasePopulator populator = new ResourceDatabasePopulator(script);
        populator.setContinueOnError(false);
        populator.execute(dataSource);
        log.info("DemoDataSeeder: demo data seeded successfully ({} users loaded).", userRepository.count());
    }
}

