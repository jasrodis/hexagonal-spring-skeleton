package io.github.jasrodis.blueprint.customer.api.bff;

import io.github.jasrodis.blueprint.customer.application.RegisterCustomerCommand;
import io.github.jasrodis.blueprint.customer.domain.Customer;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.List;

/** Shapes domain customers into the view models of the screens. Display rules belong here, not in the domain. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class CustomerScreenMapper {

    static final String BASE_PATH = "/bff/customers";

    public static RegisterCustomerCommand toRegisterCommand(CustomerForm form) {
        return new RegisterCustomerCommand(form.firstName(), form.lastName());
    }

    public static CustomerListScreen toListScreen(List<Customer> customers) {
        List<CustomerListItem> items = customers.stream()
                .sorted(java.util.Comparator.comparing((Customer c) -> c.name().lastName())
                        .thenComparing(c -> c.name().firstName()))
                .map(CustomerScreenMapper::toListItem)
                .toList();
        return CustomerListScreen.builder().title("Customers (" + items.size() + ")").total(items.size()).items(items).build();
    }

    public static CustomerDetailScreen toDetailScreen(Customer customer, boolean canRename, boolean canDelete) {
        return CustomerDetailScreen.builder()
                .id(customer.id().toString())
                .displayName(displayName(customer))
                .initials(initials(customer))
                .firstName(customer.name().firstName())
                .lastName(customer.name().lastName())
                .canRename(canRename)
                .canDelete(canDelete)
                .build();
    }

    private static CustomerListItem toListItem(Customer customer) {
        return CustomerListItem.builder()
                .id(customer.id().toString())
                .displayName(displayName(customer))
                .initials(initials(customer))
                .detailsPath(BASE_PATH + "/" + customer.id())
                .build();
    }

    private static String displayName(Customer customer) {
        return customer.name().lastName() + ", " + customer.name().firstName();
    }

    private static String initials(Customer customer) {
        return ("" + customer.name().firstName().charAt(0) + customer.name().lastName().charAt(0)).toUpperCase();
    }
}
