package net.unit8.openenum.example;

import net.unit8.openenum.CodeSet;
import net.unit8.openenum.CodeValue;

/**
 * An open enum of payment statuses: a closed set of known constants
 * ({@link KnownPaymentStatusCode}) plus an unknown carrier
 * ({@link UnknownPaymentStatusCode}) for values a newer backend may introduce.
 *
 * <p>The resolver lives here, next to the type it resolves: {@link #of} maps a raw value to a
 * known constant or an unknown carrier, and {@link #CODES} is the shared {@link CodeSet} the
 * Jackson and MyBatis integrations bind to.
 */
public sealed interface PaymentStatusCode extends CodeValue<String>
        permits KnownPaymentStatusCode, UnknownPaymentStatusCode {

    CodeSet<PaymentStatusCode, String> CODES =
            CodeSet.of(KnownPaymentStatusCode.values(), UnknownPaymentStatusCode::new);

    static PaymentStatusCode of(String value) {
        return CODES.resolve(value);
    }
}
