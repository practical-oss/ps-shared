package dev.ps.shared.text.reader.util;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.text.range.TextRange;

public class ParsedObject<O, S extends TextRange> {


    private final @Nullable O object;
    public @Nullable O object() { return object; }

    private final @NotNull S source;
    public @NotNull S source() { return source; }


    public ParsedObject (
        @Nullable O object,
        @NotNull S source) {

        this.object = object;
        this.source = source;
    }


    @Override
    public @NotNull String toString() {
        return object != null ? object.toString() : "null";
    }

    public @NotNull String toDebugString() {
        return source.toDebugString() +
            " " +
            (object != null ? object.toString() : "null");
    }
}
