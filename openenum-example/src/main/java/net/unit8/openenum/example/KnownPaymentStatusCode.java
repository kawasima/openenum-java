package net.unit8.openenum.example;

/**
 * The known payment statuses. New values arriving from an external system do not need
 * a constant here; they are preserved as {@link UnknownPaymentStatusCode}.
 */
public enum KnownPaymentStatusCode implements PaymentStatusCode {
    AUTHORIZED("authorized"),
    CAPTURED("captured"),
    FAILED("failed");

    private final String value;

    KnownPaymentStatusCode(String value) {
        this.value = value;
    }

    @Override
    public String value() {
        return value;
    }
}
