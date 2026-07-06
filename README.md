# open-enum-java

An *open enum* for Java: a closed set of known constants plus lossless preservation of
unknown values. When a value arrives from an external API, protocol, or store that this
code does not (yet) recognize, it is neither dropped nor turned into an exception — it is
carried through as-is and can be logged, stored, and sent back unchanged.

This is the "quasi-enumeration" pattern used in production by Spring's
[`HttpStatusCode`](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/http/HttpStatusCode.html)
(an interface implemented by the `HttpStatus` enum, with a default implementation for
unknown codes) and, in Kotlin, by
[`codified`](https://azabost.com/forward-compatible-enums-in-kotlin/)'s sealed
`Known`/`Unknown` split. Here it is expressed with Java 21 sealed interfaces, an enum for
known constants, and a record for the unknown carrier.

This repository is a reference, not a library seeking adoption: the reusable surface is
small enough (a resolver plus two thin integration adapters) that most teams should copy
the pattern rather than take a dependency.

## Modules

| Module | Depends on | Contents |
|--------|-----------|----------|
| `openenum-core` | — (no framework deps) | `CodeValue`, `UnknownCode`, `CodeSet`, `DuplicateCodeValueException` |
| `openenum-jackson` | core, jackson-databind (provided) | `OpenEnumModule` — one serializer for all types, per-type deserializer registration |
| `openenum-mybatis` | core, mybatis (provided) | `CodeValueTypeHandler` — a base `TypeHandler` |
| `openenum-example` | core, jackson, mybatis, Spring Boot | a Spring Boot REST API using a `PaymentStatusCode` open enum end to end |

The core carries no dependency on Jackson or MyBatis; each integration lives in its own
module.

## The pattern

A domain type is a sealed interface over a known enum and an unknown record:

```java
public sealed interface PaymentStatusCode extends CodeValue<String>
        permits KnownPaymentStatusCode, UnknownPaymentStatusCode {}

public enum KnownPaymentStatusCode implements PaymentStatusCode {
    AUTHORIZED("authorized"), CAPTURED("captured"), FAILED("failed");
    // value() ...
}

public record UnknownPaymentStatusCode(String value)
        implements PaymentStatusCode, UnknownCode<String> {}
```

A `CodeSet` resolves a raw value to a known constant or an unknown carrier, and rejects
duplicate known values at construction:

```java
static final CodeSet<PaymentStatusCode, String> CODES =
    CodeSet.of(KnownPaymentStatusCode.values(), UnknownPaymentStatusCode::new);
```

`isKnown()` is decided by the explicit `UnknownCode` marker, not by `instanceof Enum`, so
it does not couple the semantics to the implementation mechanism. Callers branch with an
exhaustive switch:

```java
String label = switch (code) {
    case KnownPaymentStatusCode k          -> k.name();
    case UnknownPaymentStatusCode(var raw) -> "UNSUPPORTED:" + raw;
};
```

## Serialization and persistence

Jackson: register the module once; domain types stay annotation-free.

```java
ObjectMapper mapper = new ObjectMapper().registerModule(
    new OpenEnumModule().register(PaymentStatusCode.class, PaymentStatusCode.CODES, String.class));
```

An unknown value round-trips losslessly: `{"status":"chargeback"}` reads back as
`UnknownPaymentStatusCode("chargeback")` and serializes again to `"chargeback"`.

MyBatis: extend the base handler; the concrete class is three lines.

```java
public class PaymentStatusCodeTypeHandler extends CodeValueTypeHandler<PaymentStatusCode, String> {
    public PaymentStatusCodeTypeHandler() { super(PaymentStatusCode.CODES, String.class); }
}
```

Open enums fit columns that accept external-origin values. They are a poor fit for a column
constrained by a `CHECK` or a foreign key to a controlled master, which would reject the
unknown value.

## The example: a Spring Boot REST API

`openenum-example` is a small Spring Boot service that persists payment events with MyBatis.
Wiring is one config class: the `OpenEnumModule` bean is auto-registered on the application's
Jackson `ObjectMapper`; the MyBatis `TypeHandler` is named inline on each mapper statement. The
domain type stays free of framework annotations.

Known and unknown statuses are handled differently, and that difference is the point. Each
known status drives its own domain effect, recorded in a `payment_ledger` table; an unknown
status is preserved on the payment row and logged, but drives no ledger entry — there is no
effect to run until this service learns what the value means. One exhaustive switch over the
open enum expresses both, with no `default`:

```java
@Transactional
public void record(PaymentEvent event) {
    mapper.insert(event.id(), event.status());     // payment and ledger are written atomically
    switch (event.status()) {
        case KnownPaymentStatusCode.AUTHORIZED -> ledger.append(event.id(), "HOLD_PLACED");
        case KnownPaymentStatusCode.CAPTURED   -> ledger.append(event.id(), "FUNDS_SETTLED");
        case KnownPaymentStatusCode.FAILED     -> ledger.append(event.id(), "PAYMENT_DECLINED");
        case UnknownPaymentStatusCode(var raw)  -> log.warn("unknown status '{}' preserved", raw);
    }
}
```

Covering every known constant plus the unknown carrier makes the switch exhaustive, so adding a
known status stops this compiling until it is handled, and `@Transactional` keeps the payment
row and its ledger entry atomic.

An *unknown* status is still not a *missing* one. An unrecognized value is accepted and
preserved; a null status is rejected as malformed. Non-null status is enforced at every layer —
the `payment.status` column is `NOT NULL`, `PaymentEvent`'s compact constructor rejects null for
any caller, and `@Valid` turns a boundary violation into a 400.

Driven live, an unknown status survives the full HTTP → Jackson → MyBatis → H2 round-trip:

```console
$ curl -XPOST localhost:8080/payments -H 'Content-Type: application/json' \
       -d '{"id":"p2","status":"chargeback"}'        # 201, "chargeback" is unknown here
$ curl localhost:8080/payments/p2
{"id":"p2","status":"chargeback"}                     # preserved, not dropped or rejected
```

`PaymentApiTest` asserts this through `TestRestTemplate`: the unknown round-trip, the
per-status ledger entries, and that a null status is rejected.

## Build

Requires JDK 21+ (compiled with `--release 21`; runs on newer JVMs).

```sh
mvn clean test                        # core + Jackson unit tests + Spring Boot API test
mvn -pl openenum-example spring-boot:run   # starts the REST API on :8080
```
