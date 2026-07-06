package net.unit8.openenum.example;

import net.unit8.openenum.UnknownCode;

/**
 * Carrier for a payment status value not (yet) known to this code, preserving the raw
 * string so it survives round-trips through JSON and the database.
 */
public record UnknownPaymentStatusCode(String value)
        implements PaymentStatusCode, UnknownCode<String> {
}
