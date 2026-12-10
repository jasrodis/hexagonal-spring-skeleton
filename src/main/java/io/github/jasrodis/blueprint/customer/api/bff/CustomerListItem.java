package io.github.jasrodis.blueprint.customer.api.bff;

import lombok.Builder;

/** One row of the customer list screen. */
@Builder
public record CustomerListItem(String id, String displayName, String initials, String detailsPath) {
}
