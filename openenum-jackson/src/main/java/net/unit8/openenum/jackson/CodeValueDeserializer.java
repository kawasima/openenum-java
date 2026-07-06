package net.unit8.openenum.jackson;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import net.unit8.openenum.CodeSet;
import net.unit8.openenum.CodeValue;

import java.io.IOException;

/**
 * Deserializes a raw value into a known constant or an unknown carrier via {@link CodeSet}.
 * Unlike serialization this is per-type: it needs the domain's {@code CodeSet} to know which
 * constants exist, so one instance is registered per domain type on {@link OpenEnumModule}.
 *
 * @param <T> the domain code type
 * @param <V> the raw value type
 */
public final class CodeValueDeserializer<T extends CodeValue<V>, V> extends JsonDeserializer<T> {

    private final CodeSet<T, V> codeSet;
    private final Class<V> valueType;

    public CodeValueDeserializer(CodeSet<T, V> codeSet, Class<V> valueType) {
        this.codeSet = codeSet;
        this.valueType = valueType;
    }

    @Override
    public T deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        V raw = ctxt.readValue(p, valueType);
        return raw == null ? null : codeSet.resolve(raw);
    }
}
