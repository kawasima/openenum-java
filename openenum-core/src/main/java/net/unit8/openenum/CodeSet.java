package net.unit8.openenum;

import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Resolves a raw value into a known constant or, failing that, an unknown carrier.
 * The known values are indexed once into an immutable map; duplicate raw values among
 * the known constants are rejected at construction time.
 *
 * @param <T> the domain code type (the sealed interface shared by known and unknown)
 * @param <V> the raw value type
 */
public final class CodeSet<T extends CodeValue<V>, V> {

    private final Map<V, T> known;
    private final Function<V, T> unknownFactory;

    private CodeSet(Map<V, T> known, Function<V, T> unknownFactory) {
        this.known = known;
        this.unknownFactory = unknownFactory;
    }

    /**
     * Builds a {@code CodeSet} from the known constants and a factory for unknown values.
     *
     * @param knownValues    the known constants (typically {@code SomeEnum.values()})
     * @param unknownFactory produces an unknown carrier from a raw value
     * @throws DuplicateCodeValueException if two known constants share a raw value
     */
    public static <T extends CodeValue<V>, V> CodeSet<T, V> of(
            T[] knownValues, Function<V, T> unknownFactory) {
        Map<V, T> map = Arrays.stream(knownValues)
                .collect(Collectors.toUnmodifiableMap(
                        CodeValue::value,
                        Function.identity(),
                        (a, b) -> {
                            throw new DuplicateCodeValueException(a.value());
                        }));
        return new CodeSet<>(map, unknownFactory);
    }

    /**
     * Returns the known constant for {@code value}, or an unknown carrier preserving it.
     *
     * @throws NullPointerException if {@code value} is null — a null code is missing data,
     *         not an unknown value. Integrations map JSON/SQL null to null upstream rather
     *         than routing it here, so all entry paths treat null the same way.
     */
    public T resolve(V value) {
        Objects.requireNonNull(value, "value");
        T hit = known.get(value);
        return hit != null ? hit : unknownFactory.apply(value);
    }

    /**
     * Whether {@code value} maps to a known constant. {@code null} is never known.
     */
    public boolean isKnown(V value) {
        return value != null && known.containsKey(value);
    }
}
