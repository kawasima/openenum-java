package net.unit8.openenum.example;

import jakarta.validation.constraints.NotNull;

import java.util.Objects;

/**
 * A DTO carrying an open enum field. The field type is the sealed interface, so an
 * unknown status is preserved rather than rejected.
 *
 * <p>{@code status} being <em>absent</em> is a different thing from being <em>unknown</em>:
 * an unrecognized value is accepted (that is the whole point), but a payment with no status
 * at all is not a valid payment. Non-null status is an invariant of this type, enforced at
 * every layer: the compact constructor below rejects null for any caller, the
 * {@code payment.status} column is {@code NOT NULL}, and {@link NotNull} keeps the same rule
 * visible at the HTTP boundary, where {@code @Valid} turns a violation into a 400. "Not yet
 * settled" is expressed as a status value (a known constant or an unknown carrier), never null.
 */
public record PaymentEvent(String id, @NotNull PaymentStatusCode status) {
    public PaymentEvent {
        Objects.requireNonNull(status, "status is required");
    }
}
