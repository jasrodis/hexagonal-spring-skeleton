package io.github.jasrodis.blueprint.customer.config.cli;

import io.github.jasrodis.blueprint.customer.api.cli.CustomerCliRunner;
import io.github.jasrodis.blueprint.customer.api.cli.CustomerCommand;
import io.github.jasrodis.blueprint.customer.application.CustomerUseCases;
import org.springframework.boot.ExitCodeGenerator;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Command-line flavor, active under the {@code cli} profile. Run it with
 * {@code --spring.profiles.active=cli,postgres customer list}.
 */
@Profile("cli")
@Configuration(proxyBeanMethods = false)
public class CustomerCliConfiguration {

    @Bean
    public CustomerCommand customerCommand(CustomerUseCases useCases) {
        return new CustomerCommand(useCases);
    }

    @Bean
    public CustomerCliRunner customerCliRunner(CustomerCommand command, ApplicationContext context) {
        return new CustomerCliRunner(command, code -> System.exit(SpringApplication.exit(context, (ExitCodeGenerator) () -> code)));
    }
}
