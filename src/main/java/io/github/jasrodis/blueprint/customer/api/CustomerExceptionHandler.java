package io.github.jasrodis.blueprint.customer.api;

import io.github.jasrodis.blueprint.customer.domain.CustomerAlreadyExistException;
import io.github.jasrodis.blueprint.customer.domain.CustomerNotFoundException;
import io.github.jasrodis.blueprint.customer.domain.InvalidCustomerNameException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;

/** Maps customer domain exceptions to RFC 9457 problem details, for every API flavor of the feature. */
@RestControllerAdvice(basePackageClasses = CustomerExceptionHandler.class)
public class CustomerExceptionHandler {

    @ExceptionHandler
    ProblemDetail handle(CustomerNotFoundException exception) {
        return problem(HttpStatus.NOT_FOUND, "Customer not found", "not-found", exception);
    }

    @ExceptionHandler
    ProblemDetail handle(CustomerAlreadyExistException exception) {
        return problem(HttpStatus.BAD_REQUEST, "Customer exists", "already-exist", exception);
    }

    @ExceptionHandler
    ProblemDetail handle(InvalidCustomerNameException exception) {
        return problem(HttpStatus.BAD_REQUEST, "Invalid customer", "invalid-customer", exception);
    }

    private static ProblemDetail problem(HttpStatus status, String title, String type, RuntimeException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, exception.getMessage());
        problem.setTitle(title);
        problem.setType(URI.create("https://jasrodis.github.io/problems/" + type));
        return problem;
    }
}
