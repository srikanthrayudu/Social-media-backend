package com.pm.mediaservice.infrastructure.health;

import com.pm.mediaservice.infrastructure.storage.IStorageService;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
public class StorageHealthIndicator implements HealthIndicator {

    private final IStorageService storageService;

    public StorageHealthIndicator(IStorageService storageService) {
        this.storageService = storageService;
    }

    @Override
    public Health health() {
        try {
            boolean reachable = storageService.isBucketReachable();

            if (reachable) {
                return Health.up()
                        .withDetail("storage", "MinIO")
                        .withDetail("status", "Reachable")
                        .build();
            } else {
                return Health.down()
                        .withDetail("storage", "MinIO")
                        .withDetail("status", "Unreachable")
                        .build();
            }
        } catch (Exception e) {
            return Health.down()
                    .withDetail("storage", "MinIO")
                    .withDetail("error", e.getMessage())
                    .build();
        }
    }
}
