package io.github.jasrodis.blueprint.common.search;

/** The filter names an unknown field or an unsupported operation. */
public class InvalidFilterException extends RuntimeException {

    public InvalidFilterException(String message) {
        super(message);
    }
}
