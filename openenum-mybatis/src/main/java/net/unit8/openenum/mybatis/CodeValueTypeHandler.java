package net.unit8.openenum.mybatis;

import net.unit8.openenum.CodeSet;
import net.unit8.openenum.CodeValue;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Base MyBatis {@link BaseTypeHandler} for open enums. The conversion logic lives here; a
 * concrete handler only supplies the domain's {@link CodeSet} and the raw value's type:
 *
 * <pre>{@code
 * public class PaymentStatusCodeTypeHandler
 *         extends CodeValueTypeHandler<PaymentStatusCode, String> {
 *     public PaymentStatusCodeTypeHandler() { super(PaymentStatusCode.CODES, String.class); }
 * }
 * }</pre>
 *
 * <p>Results are read with the JDBC 4.1 {@code getObject(column, valueType)} overload so the
 * driver converts to the declared value type, rather than the plain {@code getObject} whose
 * boxed type is driver-dependent (e.g. {@code Long} for an integer column, which would never
 * match an {@code Integer} key). This requires a JDBC 4.1+ driver that implements the typed
 * {@code getObject} for the value type (mainstream drivers do).
 *
 * @param <T> the domain code type
 * @param <V> the raw value type
 */
public abstract class CodeValueTypeHandler<T extends CodeValue<V>, V> extends BaseTypeHandler<T> {

    private final CodeSet<T, V> codeSet;
    private final Class<V> valueType;

    protected CodeValueTypeHandler(CodeSet<T, V> codeSet, Class<V> valueType) {
        this.codeSet = codeSet;
        this.valueType = valueType;
    }

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, T parameter, JdbcType jdbcType)
            throws SQLException {
        ps.setObject(i, parameter.value());
    }

    @Override
    public T getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return resolve(rs.getObject(columnName, valueType));
    }

    @Override
    public T getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return resolve(rs.getObject(columnIndex, valueType));
    }

    @Override
    public T getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return resolve(cs.getObject(columnIndex, valueType));
    }

    private T resolve(V raw) {
        return raw == null ? null : codeSet.resolve(raw);
    }
}
