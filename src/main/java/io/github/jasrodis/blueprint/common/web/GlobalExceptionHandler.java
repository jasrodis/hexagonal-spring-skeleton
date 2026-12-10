package io.github.jasrodis.blueprint.common.web;

import io.github.jasrodis.blueprint.common.search.InvalidFilterException;
import com.atlassian.oai.validator.report.ValidationReport;
import com.atlassian.oai.validator.springmvc.InvalidRequestException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.stream.Collectors;

/**
 * Application-wide error handling. Extends the Spring base class so that every standard Spring MVC
 * exception is rendered as an RFC 9457 problem detail (application/problem+json).
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler
    ProblemDetail handle(InvalidRequestException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detailOf(exception));
        problem.setTitle("Invalid request");
        return problem;
    }

    private static String detailOf(InvalidRequestException exception) {
        return exception.getValidationReport().getMessages().stream()
                .map(ValidationReport.Message::getMessage)
                .collect(Collectors.joining("; "));
    }

    @ExceptionHandler
    ProblemDetail handle(InvalidFilterException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
        problem.setTitle("Invalid filter");
        return problem;
    }

    /** A database constraint rejected a concurrent change that passed the domain checks. */
    @ExceptionHandler
    ProblemDetail handle(DataIntegrityViolationException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "The change conflicts with existing data");
        problem.setTitle("Conflict");
        return problem;
    }

    @ExceptionHandler
    ProblemDetail handle(AccessDeniedException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, exception.getMessage());
        problem.setTitle("Forbidden");
        return problem;
    }
}
