package io.github.jasrodis.blueprint.product.api.rest;

import io.github.jasrodis.blueprint.product.application.command.ProductCommands;
import io.github.jasrodis.blueprint.product.domain.ProductId;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.Map;
import java.util.UUID;

/** Command side of the product API: changes state, returns no read model. Reads are in {@link ProductQueryController}. */
@RestController
@RequestMapping(path = "/products", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class ProductCommandController {

    @NonNull
    private final ProductCommands commands;

    @PostMapping
    public ResponseEntity<Map<String, String>> register(@RequestBody RegisterProductRequest request) {
        ProductId id = commands.register(ProductRestMapper.toCommand(request));
        return ResponseEntity.created(URI.create("/products/" + id)).body(Map.of("id", id.toString()));
    }

    @PutMapping("/{id}/price")
    public ResponseEntity<Void> changePrice(@PathVariable UUID id, @RequestBody ChangePriceRequest request) {
        commands.changePrice(ProductRestMapper.toCommand(id, request));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/discontinue")
    public ResponseEntity<Void> discontinue(@PathVariable UUID id) {
        commands.discontinue(ProductRestMapper.toId(id));
        return ResponseEntity.noContent().build();
    }
}
