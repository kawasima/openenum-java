package net.unit8.openenum.example;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * MyBatis mapper for the {@code payment_ledger} table: the append-only log of the domain
 * effect a known status triggers (a hold placed, funds settled, a payment declined). Only
 * known statuses reach it, so every entry_type is one this service understands.
 */
@Mapper
public interface PaymentLedgerMapper {

    @Insert("INSERT INTO payment_ledger(payment_id, entry_type) VALUES(#{paymentId}, #{entryType})")
    void append(@Param("paymentId") String paymentId, @Param("entryType") String entryType);
}
