package net.unit8.openenum;

/**
 * A value that belongs to an open enum: a closed set of known constants plus an
 * open set of unknown values that must be preserved rather than dropped.
 *
 * <p>Both the known constants (an {@code enum}) and the unknown carrier (a {@code record}
 * implementing {@link UnknownCode}) implement this interface, so integration code can
 * treat them uniformly through {@link #value()}.
 *
 * @param <V> the raw value type (e.g. {@code String} or {@code Integer})
 */
public interface CodeValue<V> {

    /**
     * The raw value carried by this code, used for serialization and persistence.
     */
    V value();

    /**
     * Whether this instance is a known constant. Determined by the explicit
     * {@link UnknownCode} marker, not by the implementation mechanism.
     */
    default boolean isKnown() {
        return !(this instanceof UnknownCode);
    }
}
