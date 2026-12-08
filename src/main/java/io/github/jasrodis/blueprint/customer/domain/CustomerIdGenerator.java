package io.github.jasrodis.blueprint.customer.domain;

/** Output port: provides identities for new customers. */
@FunctionalInterface
public interface CustomerIdGenerator {

    CustomerId next();
}
