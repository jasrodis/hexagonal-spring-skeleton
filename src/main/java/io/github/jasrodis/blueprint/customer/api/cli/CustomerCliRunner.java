package io.github.jasrodis.blueprint.customer.api.cli;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import picocli.CommandLine;

import java.util.Arrays;
import java.util.function.IntConsumer;

/**
 * Runs one command line, prints the result, and exits the process with the command's exit code.
 *
 * <p>The CLI runs on the host of the operator, who already controls the database, so it acts as a trusted local
 * operator with every role. Spring's own {@code --spring.*} arguments are not passed to the command.
 */
@RequiredArgsConstructor
public class CustomerCliRunner implements ApplicationRunner {

    @NonNull
    private final CustomerCommand command;
    @NonNull
    private final IntConsumer exit;

    @Override
    public void run(ApplicationArguments arguments) {
        String[] commandLine = Arrays.stream(arguments.getSourceArgs())
                .filter(argument -> !argument.startsWith("--spring."))
                .toArray(String[]::new);
        SecurityContextHolder.getContext().setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                "cli-operator", null, AuthorityUtils.createAuthorityList("ROLE_USER", "ROLE_ADMIN")));
        try {
            exit.accept(execute(commandLine));
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    int execute(String... commandLine) {
        CommandLine cli = new CommandLine(command);
        cli.setExecutionExceptionHandler((exception, line, parseResult) -> {
            line.getErr().println("error: " + exception.getMessage());
            return 1;
        });
        return cli.execute(commandLine);
    }
}
