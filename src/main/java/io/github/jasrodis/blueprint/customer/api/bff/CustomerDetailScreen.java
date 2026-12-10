package io.github.jasrodis.blueprint.customer.api.bff;

import lombok.Builder;

/** Everything the customer detail screen needs, including what the signed-in user may do. */
@Builder
public record CustomerDetailScreen(String id, String displayName, String initials, String firstName, String lastName,
                                   boolean canRename, boolean canDelete) {
}
