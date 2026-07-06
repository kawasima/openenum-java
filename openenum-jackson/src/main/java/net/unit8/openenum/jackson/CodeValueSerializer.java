package net.unit8.openenum.jackson;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import net.unit8.openenum.CodeValue;

import java.io.IOException;

/**
 * Serializes any {@link CodeValue} as its raw value. One serializer covers every domain
 * type, both known constants and unknown carriers, so unknown values round-trip losslessly.
 */
public final class CodeValueSerializer extends JsonSerializer<CodeValue<?>> {

    @Override
    public void serialize(CodeValue<?> code, JsonGenerator gen, SerializerProvider serializers)
            throws IOException {
        // Delegate to the default serializer for the raw value type (String, Integer, ...)
        serializers.defaultSerializeValue(code.value(), gen);
    }
}
