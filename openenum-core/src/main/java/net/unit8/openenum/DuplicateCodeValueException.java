package net.unit8.openenum;

/**
 * Thrown when two known constants of an open enum share the same raw value, which would
 * make resolution ambiguous. Surfaced eagerly from {@link CodeSet#of}.
 */
public class DuplicateCodeValueException extends RuntimeException {

    public DuplicateCodeValueException(Object value) {
        super("Duplicate code value: " + value);
    }
}
