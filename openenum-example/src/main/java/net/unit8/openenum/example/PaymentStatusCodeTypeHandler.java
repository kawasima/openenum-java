package net.unit8.openenum.example;

import net.unit8.openenum.mybatis.CodeValueTypeHandler;

/**
 * MyBatis handler for {@link PaymentStatusCode}. All conversion lives in the base class;
 * this only supplies the domain's {@code CodeSet}.
 */
public class PaymentStatusCodeTypeHandler extends CodeValueTypeHandler<PaymentStatusCode, String> {
    public PaymentStatusCodeTypeHandler() {
        super(PaymentStatusCode.CODES, String.class);
    }
}
