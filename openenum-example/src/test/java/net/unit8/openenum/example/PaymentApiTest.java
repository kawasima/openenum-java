package net.unit8.openenum.example;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Drives the full stack: HTTP request -> Jackson (open enum module) -> MyBatis (type handler)
 * -> H2 and back. Requests are sent as raw JSON, the way a real external caller would, so the
 * assertions exercise exactly what the server produces.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class PaymentApiTest {

    @Autowired
    private TestRestTemplate rest;

    @Autowired
    private JdbcTemplate jdbc;

    private ResponseEntity<Void> post(String json) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return rest.postForEntity("/payments", new HttpEntity<>(json, headers), Void.class);
    }

    @Test
    void knownStatusRoundTripsThroughTheApi() {
        assertThat(post("{\"id\":\"p1\",\"status\":\"captured\"}").getStatusCode())
                .isEqualTo(HttpStatus.CREATED);

        ResponseEntity<String> response = rest.getForEntity("/payments/p1", String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo("{\"id\":\"p1\",\"status\":\"captured\"}");
    }

    @Test
    void unknownStatusIsPreservedThroughTheApi() {
        assertThat(post("{\"id\":\"p2\",\"status\":\"chargeback\"}").getStatusCode())
                .isEqualTo(HttpStatus.CREATED);

        ResponseEntity<String> response = rest.getForEntity("/payments/p2", String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        // "chargeback" is unknown to this service, yet it survives the HTTP + DB round-trip.
        assertThat(response.getBody()).isEqualTo("{\"id\":\"p2\",\"status\":\"chargeback\"}");
    }

    @Test
    void knownStatusPostsItsOwnLedgerEntry() {
        post("{\"id\":\"p4\",\"status\":\"captured\"}");

        // "captured" means funds settled; the ledger records that specific effect, not a
        // generic "status changed" row.
        String entry = jdbc.queryForObject(
                "SELECT entry_type FROM payment_ledger WHERE payment_id = 'p4'", String.class);
        assertThat(entry).isEqualTo("FUNDS_SETTLED");
    }

    @Test
    void unknownStatusDrivesNoLedgerEntry() {
        post("{\"id\":\"p5\",\"status\":\"chargeback\"}");

        // The payment is preserved, but an unknown status triggers no domain effect: the
        // ledger stays empty for it until this service learns what "chargeback" should do.
        Integer entries = jdbc.queryForObject(
                "SELECT COUNT(*) FROM payment_ledger WHERE payment_id = 'p5'", Integer.class);
        assertThat(entries).isZero();
    }

    @Test
    void aRejectedPaymentLeavesNoLedgerEntry() {
        assertThat(post("{\"id\":\"p6\",\"status\":\"captured\"}").getStatusCode())
                .isEqualTo(HttpStatus.CREATED);

        // Re-posting the same id violates the payment primary key. record() is transactional,
        // and the payment row is written before the ledger entry, so the failed second attempt
        // adds no ledger row: exactly one entry survives, matching the one stored payment.
        post("{\"id\":\"p6\",\"status\":\"captured\"}");

        Integer entries = jdbc.queryForObject(
                "SELECT COUNT(*) FROM payment_ledger WHERE payment_id = 'p6'", Integer.class);
        assertThat(entries).isEqualTo(1);
    }

    @Test
    void missingPaymentReturns404() {
        assertThat(rest.getForEntity("/payments/none", String.class).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void nullStatusIsRejected() {
        // A null status is missing data, not an unknown value; the API rejects it. Non-null
        // status is enforced at every layer (the PaymentEvent invariant, the NOT NULL column,
        // and @Valid at the boundary), so this can never reach the database.
        assertThat(post("{\"id\":\"p3\",\"status\":null}").getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
    }
}
