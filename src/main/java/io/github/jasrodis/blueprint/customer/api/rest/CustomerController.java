package io.github.jasrodis.blueprint.customer.api.rest;

import io.github.jasrodis.blueprint.common.search.FindCriteria;
import io.github.jasrodis.blueprint.customer.application.CustomerUseCases;
import io.micrometer.core.annotation.Timed;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

import static org.springframework.http.HttpHeaders.CONTENT_TYPE;
import static org.springframework.http.ResponseEntity.*;

@Timed("customers.summary")
@RequestMapping(path = "/customers", produces = MediaType.APPLICATION_JSON_VALUE)
@RestController
public class CustomerController {

    private final CustomerUseCases customers;

    public CustomerController(CustomerUseCases customers, MeterRegistry registry) {
        this.customers = customers;
        registry.timer("customers.summary");
    }

    @GetMapping
    public ResponseEntity<List<CustomerResponse>> list(@RequestParam(required = false) String filter) {
        return ok(customers
                .list(StringUtils.hasText(filter) ? FindCriteria.from(filter) : FindCriteria.empty())
                .stream().map(CustomerRestMapper::toResponse)
                .toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> get(@PathVariable UUID id) {
        return ok(CustomerRestMapper.toResponse(customers.get(CustomerRestMapper.toId(id))));
    }

    @PostMapping(produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> create(@RequestBody CustomerRequest request) {
        return status(HttpStatus.CREATED)
                .header(CONTENT_TYPE, MediaType.TEXT_PLAIN_VALUE)
                .body(customers.register(CustomerRestMapper.toRegisterCommand(request)).value().toString());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> replace(@PathVariable UUID id, @RequestBody CustomerRequest request) {
        customers.rename(CustomerRestMapper.toRenameCommand(id, request));
        return noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remove(@PathVariable UUID id) {
        customers.remove(CustomerRestMapper.toId(id));
        return noContent().build();
    }
}
