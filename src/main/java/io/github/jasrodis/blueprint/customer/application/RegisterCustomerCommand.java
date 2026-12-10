package io.github.jasrodis.blueprint.customer.application;

import lombok.Value;
import lombok.experimental.Accessors;

@Value
@Accessors(fluent = true)
public class RegisterCustomerCommand {
    String firstName;
    String lastName;
}
