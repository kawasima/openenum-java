package net.unit8.openenum.example;

import com.fasterxml.jackson.databind.ObjectMapper;
import net.unit8.openenum.jackson.OpenEnumModule;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;

class JacksonRoundTripTest {

    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new OpenEnumModule()
                    .register(PaymentStatusCode.class, PaymentStatusCode.CODES, String.class));

    @Test
    void knownValueDeserializesToTheConstant() throws Exception {
        PaymentEvent event =
                mapper.readValue("{\"id\":\"p1\",\"status\":\"captured\"}", PaymentEvent.class);

        assertSame(KnownPaymentStatusCode.CAPTURED, event.status());
    }

    @Test
    void unknownValueIsPreserved() throws Exception {
        PaymentEvent event =
                mapper.readValue("{\"id\":\"p2\",\"status\":\"chargeback\"}", PaymentEvent.class);

        assertEquals(new UnknownPaymentStatusCode("chargeback"), event.status());
        assertFalse(event.status().isKnown());
    }

    @Test
    void knownValueSerializesToItsRawValue() throws Exception {
        PaymentEvent event = new PaymentEvent("p1", KnownPaymentStatusCode.CAPTURED);

        assertEquals("{\"id\":\"p1\",\"status\":\"captured\"}", mapper.writeValueAsString(event));
    }

    @Test
    void unknownValueSerializesLosslessly() throws Exception {
        PaymentEvent event =
                new PaymentEvent("p2", PaymentStatusCode.of("chargeback"));

        assertEquals("{\"id\":\"p2\",\"status\":\"chargeback\"}", mapper.writeValueAsString(event));
    }
}
