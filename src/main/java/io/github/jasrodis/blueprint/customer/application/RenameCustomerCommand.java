package io.github.jasrodis.blueprint.customer.application;

import io.github.jasrodis.blueprint.customer.domain.CustomerId;
import lombok.Value;
import lombok.experimental.Accessors;

@Value
@Accessors(fluent = true)
public class RenameCustomerCommand {
    CustomerId id;
    String firstName;
    String lastName;
}
