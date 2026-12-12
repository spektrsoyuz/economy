/*
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.economy.model.data;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.math.BigDecimal;

/**
 * Gson type adapter for {@link BigDecimal}.
 *
 * @since 1.0.0
 */
public final class BigDecimalTypeAdapter extends TypeAdapter<BigDecimal> {

    @Override
    public void write(final @NotNull JsonWriter out, final BigDecimal value) throws IOException {
        if (value == null) {
            out.nullValue();
            return;
        }
        out.value(value.toPlainString());
    }

    @Override
    public BigDecimal read(final @NotNull JsonReader in) throws IOException {
        final JsonToken token = in.peek();
        if (token == JsonToken.NULL) {
            in.nextNull();
            return null;
        }
        if (token == JsonToken.STRING || token == JsonToken.NUMBER) {
            return new BigDecimal(in.nextString());
        }
        throw new IOException("Expected BigDecimal string or number, got: " + token);
    }

}