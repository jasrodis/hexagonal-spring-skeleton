package io.github.jasrodis.blueprint.customer.api.bff;

import io.github.jasrodis.blueprint.common.search.FindCriteria;
import io.github.jasrodis.blueprint.customer.application.CustomerUseCases;
import io.github.jasrodis.blueprint.customer.domain.Customer;
import io.github.jasrodis.blueprint.customer.domain.CustomerId;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.UUID;

/**
 * Backend for the customer screens of a front end. Unlike the resource-oriented public API, each endpoint returns
 * what one screen needs, and one call can run several use cases. It is not a public contract: it changes with the UI.
 */
@RestController
@RequestMapping(path = CustomerScreenMapper.BASE_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class CustomerScreenController {

    @NonNull
    private final CustomerUseCases customers;

    /** @param lastName optional: shows only the customers whose last name starts with it */
    @GetMapping
    public CustomerListScreen list(@RequestParam(required = false) String lastName) {
        List<FindCriteria> criteria = StringUtils.hasText(lastName)
                ? List.of(FindCriteria.of("lastName", ":", lastName))
                : FindCriteria.empty();
        return CustomerScreenMapper.toListScreen(customers.list(criteria));
    }

    @GetMapping("/{id}")
    public CustomerDetailScreen detail(@PathVariable UUID id, Authentication user) {
        return detailOf(customers.get(new CustomerId(id)), user);
    }

    /** Registers the customer and returns the detail screen, so the front end needs one round trip. */
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CustomerDetailScreen> create(@RequestBody CustomerForm form, Authentication user) {
        CustomerId id = customers.register(CustomerScreenMapper.toRegisterCommand(form));
        return ResponseEntity
                .created(URI.create(CustomerScreenMapper.BASE_PATH + "/" + id))
                .body(detailOf(customers.get(id), user));
    }

    private static CustomerDetailScreen detailOf(Customer customer, Authentication user) {
        boolean admin = user.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_ADMIN"::equals);
        return CustomerScreenMapper.toDetailScreen(customer, true, admin);
    }
}
