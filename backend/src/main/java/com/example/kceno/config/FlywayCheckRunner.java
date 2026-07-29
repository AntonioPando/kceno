package com.example.kceno.config;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;
import org.flywaydb.core.api.MigrationInfoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class FlywayCheckRunner implements ApplicationRunner {

    private final Logger log = LoggerFactory.getLogger(FlywayCheckRunner.class);
    private final Flyway flyway;

    public FlywayCheckRunner(Flyway flyway) {
        this.flyway = flyway;
    }

    @Override
    public void run(ApplicationArguments args) {
        try {
            MigrationInfoService info = flyway.info();
            MigrationInfo[] applied = info.applied();
            MigrationInfo[] pending = info.pending();
            log.info("Flyway migrations - applied: {}, pending: {}", applied.length, pending.length);
            if (applied.length > 0) {
                for (MigrationInfo m : applied) {
                    log.debug("Applied: {} - {}", m.getVersion(), m.getDescription());
                }
            }
            if (pending.length > 0) {
                for (MigrationInfo m : pending) {
                    log.warn("Pending: {} - {}", m.getVersion(), m.getDescription());
                }
            }
        } catch (Exception e) {
            log.error("Flyway check failed: {}", e.getMessage());
        }
    }
}
