package io.github.jasrodis.blueprint;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.time.ZoneOffset;
import java.util.TimeZone;

/**
 * The only class that scans for components, and only the root {@code config} package: its configuration classes
 * declare every bean programmatically and import the feature configurations.
 */
@SpringBootApplication(scanBasePackages = "io.github.jasrodis.blueprint.config")
public class Application {
    public static void main(String[] args) {
        TimeZone.setDefault(TimeZone.getTimeZone(ZoneOffset.UTC));
        SpringApplication.run(Application.class, args);
    }
}
