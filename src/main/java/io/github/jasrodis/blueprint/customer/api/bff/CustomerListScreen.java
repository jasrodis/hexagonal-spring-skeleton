package io.github.jasrodis.blueprint.customer.api.bff;

import lombok.Builder;

import java.util.List;

/** Everything the customer list screen needs in one response. */
@Builder
public record CustomerListScreen(String title, int total, List<CustomerListItem> items) {
}
