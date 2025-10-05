package com.ecommerce.service_discovery;

import jakarta.annotation.PostConstruct;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

//import javax.annotation.PostConstruct;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@Component
public class CustomStartupHealthIndicator implements HealthIndicator {
    private final AtomicBoolean ready = new AtomicBoolean(false);

    @PostConstruct
    public void init() {
        // Simulate startup delay or check for actual readiness
        Executors.newSingleThreadScheduledExecutor().schedule(() -> ready.set(true), 30, TimeUnit.SECONDS);
    }

    @Override
    public Health health() {
        if (ready.get()) {
            return Health.up().build();
        } else {
            return Health.down().withDetail("reason", "Service not ready").build();
        }
    }
}

