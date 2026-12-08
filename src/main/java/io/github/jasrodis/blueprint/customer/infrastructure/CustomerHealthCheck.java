package io.github.jasrodis.blueprint.customer.infrastructure;

import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
public class CustomerHealthCheck implements HealthIndicator {
    @Override
    public Health health() {
        return Health.up().withDetail("heartRate", "50").build();
    }
}
