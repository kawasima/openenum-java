package net.unit8.openenum;

/**
 * Marker for the carrier of an unknown value. A domain type's {@code Unknown*} record
 * implements this so that {@link CodeValue#isKnown()} and framework integrations can
 * detect unknown values without depending on the concrete type.
 *
 * @param <V> the raw value type
 */
public interface UnknownCode<V> extends CodeValue<V> {
}
