package io.github.jasrodis.blueprint.customer.api.cli;

import io.github.jasrodis.blueprint.common.search.FindCriteria;
import io.github.jasrodis.blueprint.customer.application.CustomerUseCases;
import io.github.jasrodis.blueprint.customer.application.RegisterCustomerCommand;
import io.github.jasrodis.blueprint.customer.application.RenameCustomerCommand;
import io.github.jasrodis.blueprint.customer.domain.Customer;
import io.github.jasrodis.blueprint.customer.domain.CustomerId;
import lombok.NonNull;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.Spec;

import java.io.PrintWriter;
import java.util.List;

/**
 * Command-line flavor of the customer API: {@code customer register|rename|get|list|remove}. The subcommands are
 * methods of this class and call the same use cases as the REST API.
 */
@Command(name = "customer", mixinStandardHelpOptions = true, description = "Manage customers.")
public class CustomerCommand {

    @Spec
    CommandSpec spec;

    private final CustomerUseCases customers;

    public CustomerCommand(@NonNull CustomerUseCases customers) {
        this.customers = customers;
    }

    @Command(description = "Register a new customer and print its id.")
    void register(@Parameters(paramLabel = "FIRST_NAME") String firstName,
                  @Parameters(paramLabel = "LAST_NAME") String lastName) {
        out().println(customers.register(new RegisterCustomerCommand(firstName, lastName)));
    }

    @Command(description = "Change the name of a customer.")
    void rename(@Parameters(paramLabel = "ID") String id,
                @Parameters(paramLabel = "FIRST_NAME") String firstName,
                @Parameters(paramLabel = "LAST_NAME") String lastName) {
        customers.rename(new RenameCustomerCommand(CustomerId.parse(id), firstName, lastName));
        out().println("renamed " + id);
    }

    @Command(description = "Print one customer.")
    void get(@Parameters(paramLabel = "ID") String id) {
        print(customers.get(CustomerId.parse(id)));
    }

    @Command(description = "Print the customers, optionally filtered, for example --filter firstName:Jo.")
    void list(@Option(names = "--filter", description = "field:prefix, field>min, or field<max") String filter) {
        List<FindCriteria> criteria = filter == null || filter.isBlank() ? FindCriteria.empty() : FindCriteria.from(filter);
        customers.list(criteria).forEach(this::print);
    }

    @Command(description = "Remove a customer.")
    void remove(@Parameters(paramLabel = "ID") String id) {
        customers.remove(CustomerId.parse(id));
        out().println("removed " + id);
    }

    private void print(Customer customer) {
        out().println(customer.id() + "\t" + customer.name().firstName() + "\t" + customer.name().lastName());
    }

    private PrintWriter out() {
        return spec.commandLine().getOut();
    }
}
