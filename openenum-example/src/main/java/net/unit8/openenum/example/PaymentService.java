package net.unit8.openenum.example;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Records payment events and reads them back. Each known status drives its own domain
 * effect, written to the ledger; an unknown status is the real point of the pattern: instead
 * of failing, it is preserved on the payment row (and logged) but drives no ledger entry, so
 * a status a newer backend introduced survives until this service learns what it means.
 */
@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private final PaymentMapper mapper;
    private final PaymentLedgerMapper ledger;

    public PaymentService(PaymentMapper mapper, PaymentLedgerMapper ledger) {
        this.mapper = mapper;
        this.ledger = ledger;
    }

    @Transactional
    public void record(PaymentEvent event) {
        // Persist the payment, then its domain effect. @Transactional makes the two writes
        // atomic: if either fails the whole record rolls back, so the ledger never keeps an
        // entry for a payment that was not stored.
        mapper.insert(event.id(), event.status());

        // One switch over the open enum: each known constant posts the distinct ledger entry
        // it means, while the unknown carrier is only preserved. The switch is exhaustive
        // without a default — covering all known constants plus the unknown carrier — so
        // adding a new known status makes this stop compiling until it is handled.
        switch (event.status()) {
            case KnownPaymentStatusCode.AUTHORIZED -> ledger.append(event.id(), "HOLD_PLACED");
            case KnownPaymentStatusCode.CAPTURED -> ledger.append(event.id(), "FUNDS_SETTLED");
            case KnownPaymentStatusCode.FAILED -> ledger.append(event.id(), "PAYMENT_DECLINED");
            case UnknownPaymentStatusCode(var raw) ->
                    log.warn("Recording payment {} with unknown status '{}' "
                            + "(preserved for forward compatibility)", event.id(), raw);
        }
    }

    public Optional<PaymentEvent> find(String id) {
        // Presence is decided by the row existing: findById returns null only when there is no
        // such payment. A stored payment always carries a status (the column is NOT NULL).
        return Optional.ofNullable(mapper.findById(id));
    }
}
