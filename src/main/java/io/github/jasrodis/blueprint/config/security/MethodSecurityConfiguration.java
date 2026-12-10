package io.github.jasrodis.blueprint.config.security;

import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

/** Role checks on the use cases apply to every entry point: REST, BFF, and CLI. */
@EnableMethodSecurity
@Configuration(proxyBeanMethods = false)
public class MethodSecurityConfiguration {
}
