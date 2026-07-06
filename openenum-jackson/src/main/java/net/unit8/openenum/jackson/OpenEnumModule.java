package net.unit8.openenum.jackson;

import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.module.SimpleModule;
import net.unit8.openenum.CodeSet;
import net.unit8.openenum.CodeValue;

/**
 * Jackson module for open enums. Serialization is handled once for all {@link CodeValue}
 * types; deserialization is wired per domain type with {@link #register}, which keeps the
 * domain types free of any Jackson annotations.
 *
 * <pre>{@code
 * ObjectMapper mapper = new ObjectMapper().registerModule(
 *     new OpenEnumModule()
 *         .register(PaymentStatusCode.class, PaymentStatusCode.CODES, String.class));
 * }</pre>
 */
public final class OpenEnumModule extends SimpleModule {

    @SuppressWarnings({"unchecked", "rawtypes"})
    public OpenEnumModule() {
        super("OpenEnumModule");
        addSerializer((Class) CodeValue.class, (JsonSerializer) new CodeValueSerializer());
    }

    /**
     * Registers deserialization for one domain type.
     *
     * @param type      the domain code type (the sealed interface)
     * @param codeSet   the domain's known/unknown resolver
     * @param valueType the raw value type
     * @return this module, for chaining
     */
    public <T extends CodeValue<V>, V> OpenEnumModule register(
            Class<T> type, CodeSet<T, V> codeSet, Class<V> valueType) {
        addDeserializer(type, new CodeValueDeserializer<>(codeSet, valueType));
        return this;
    }
}
