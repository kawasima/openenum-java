package net.unit8.openenum.example;

import org.apache.ibatis.annotations.Arg;
import org.apache.ibatis.annotations.ConstructorArgs;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * MyBatis mapper for the {@code payment} table. The status column is handled by
 * {@link PaymentStatusCodeTypeHandler}, named at each statement: the insert names it inline so
 * MyBatis applies it regardless of the parameter's runtime subtype (the enum or the record), and
 * the read names it by class literal in {@link Arg}.
 *
 * <p>{@code findById} selects the whole row so presence is decided by the row existing, not by
 * the status value: a row with a NULL status is still returned (as a payment with null status).
 */
@Mapper
public interface PaymentMapper {

    // The handler is named inline so it is applied by the parameter's runtime subtype, not looked
    // up by runtime class — robust even if a known constant later gains a class body, whose
    // synthetic subclass a type-keyed registration would miss (falling back to name()).
    @Insert("INSERT INTO payment(id, status) VALUES("
            + "#{id}, "
            + "#{status, typeHandler=net.unit8.openenum.example.PaymentStatusCodeTypeHandler})")
    void insert(@Param("id") String id, @Param("status") PaymentStatusCode status);

    @Select("SELECT id, status FROM payment WHERE id = #{id}")
    @ConstructorArgs({
            @Arg(column = "id", javaType = String.class, id = true),
            @Arg(column = "status", javaType = PaymentStatusCode.class,
                    typeHandler = PaymentStatusCodeTypeHandler.class)
    })
    PaymentEvent findById(@Param("id") String id);
}
