package io.github.jasrodis.blueprint.customer.api.cli;

import io.github.jasrodis.blueprint.customer.application.CustomerService;
import io.github.jasrodis.blueprint.customer.application.InMemoryCustomerRepository;
import io.github.jasrodis.blueprint.customer.domain.CustomerNameUniqueness;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import picocli.CommandLine;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static io.github.jasrodis.blueprint.customer.domain.CustomerId.parse;
import static org.assertj.core.api.Assertions.assertThat;

/** The CLI flavor with the real use cases on an in-memory repository: no Spring, no database. */
class CustomerCommandTest {

    InMemoryCustomerRepository repository = new InMemoryCustomerRepository();
    StringWriter out = new StringWriter();
    StringWriter err = new StringWriter();
    CustomerCliRunner runner;
    AtomicInteger exitCode = new AtomicInteger(-1);

    @BeforeEach
    void setUp() {
        CustomerService service = new CustomerService(repository,
                () -> parse(UUID.randomUUID().toString()), new CustomerNameUniqueness(repository));
        runner = new CustomerCliRunner(new CustomerCommand(service), exitCode::set);
    }

    int run(String... args) {
        CommandLine cli = new CommandLine(new CustomerCommand(new CustomerService(repository,
                () -> parse(UUID.randomUUID().toString()), new CustomerNameUniqueness(repository))));
        cli.setOut(new PrintWriter(out, true));
        cli.setErr(new PrintWriter(err, true));
        cli.setExecutionExceptionHandler((exception, line, parseResult) -> {
            line.getErr().println("error: " + exception.getMessage());
            return 1;
        });
        return cli.execute(args);
    }

    @Test
    void should_register_list_get_rename_and_remove_a_customer() {
        assertThat(run("register", "Ada", "Lovelace")).isZero();
        String id = out.toString().trim();
        out.getBuffer().setLength(0);

        assertThat(run("get", id)).isZero();
        assertThat(out.toString()).isEqualTo(id + "\tAda\tLovelace" + System.lineSeparator());

        assertThat(run("rename", id, "Ada", "King")).isZero();
        assertThat(run("list", "--filter", "lastName:Ki")).isZero();
        assertThat(out.toString()).contains("Ada\tKing");

        assertThat(run("remove", id)).isZero();
        assertThat(repository.store).isEmpty();
    }

    @Test
    void should_exit_with_1_and_print_the_domain_error_on_stderr() {
        run("register", "Ada", "Lovelace");

        assertThat(run("register", "Ada", "Lovelace")).isEqualTo(1);
        assertThat(err.toString()).contains("error: customer Ada Lovelace already exists.");
    }

    @Test
    void should_exit_with_2_on_a_usage_error() {
        assertThat(run("register", "Ada")).isEqualTo(2);
    }

    @Test
    void should_run_the_command_line_ignoring_spring_arguments_and_exit_with_its_code() {
        runner.run(new org.springframework.boot.DefaultApplicationArguments(
                "--spring.profiles.active=cli", "register", "Alan", "Turing"));

        assertThat(exitCode.get()).isZero();
        assertThat(repository.store).hasSize(1);
    }

    @Test
    void should_exit_with_1_when_the_command_fails() {
        runner.run(new org.springframework.boot.DefaultApplicationArguments("get", "not-a-uuid"));

        assertThat(exitCode.get()).isEqualTo(1);
    }
}
