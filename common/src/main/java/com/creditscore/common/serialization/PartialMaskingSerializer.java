package com.creditscore.common.serialization;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;

/** Masks personal data in JSON output, e.g. john@x.com -> j***@x.com. Use: @JsonSerialize(using = PartialMaskingSerializer.class) */
public class PartialMaskingSerializer extends JsonSerializer<String> {

    @Override
    public void serialize(String value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        gen.writeString(mask(value));
    }

    public static String mask(String value) {
        if (value == null || value.isEmpty()) return value;
        int at = value.indexOf('@');
        if (at > 0) return value.charAt(0) + "***" + value.substring(at);
        return value.length() <= 4 ? "****" : "****" + value.substring(value.length() - 4);
    }
}
