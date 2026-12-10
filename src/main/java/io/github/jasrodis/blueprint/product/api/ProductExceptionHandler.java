package io.github.jasrodis.blueprint.product.api;

import io.github.jasrodis.blueprint.product.domain.InvalidProductException;
import io.github.jasrodis.blueprint.product.domain.ProductDiscontinuedException;
import io.github.jasrodis.blueprint.product.domain.ProductNotFoundException;
import io.github.jasrodis.blueprint.product.domain.SkuAlreadyUsedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;

/** Maps product domain exceptions to RFC 9457 problem details. */
@RestControllerAdvice(basePackageClasses = ProductExceptionHandler.class)
public class ProductExceptionHandler {

    @ExceptionHandler
    ProblemDetail handle(ProductNotFoundException exception) {
        return problem(HttpStatus.NOT_FOUND, "Product not found", "product-not-found", exception);
    }

    @ExceptionHandler
    ProblemDetail handle(SkuAlreadyUsedException exception) {
        return problem(HttpStatus.CONFLICT, "SKU already used", "sku-already-used", exception);
    }

    @ExceptionHandler
    ProblemDetail handle(ProductDiscontinuedException exception) {
        return problem(HttpStatus.CONFLICT, "Product discontinued", "product-discontinued", exception);
    }

    @ExceptionHandler
    ProblemDetail handle(InvalidProductException exception) {
        return problem(HttpStatus.BAD_REQUEST, "Invalid product", "invalid-product", exception);
    }

    private static ProblemDetail problem(HttpStatus status, String title, String type, RuntimeException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, exception.getMessage());
        problem.setTitle(title);
        problem.setType(URI.create("https://jasrodis.github.io/problems/" + type));
        return problem;
    }
}
