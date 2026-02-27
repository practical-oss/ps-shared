package dev.ps.shared.text.reader.util;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.text.range.TextRange;

public class NullableParsedString<S extends TextRange> extends ParsedObject<String,S> {


    public NullableParsedString (
        @Nullable String string,
        @NotNull S source ) {

        super ( string, source );
    }


    // The parsed string is not necessarily the same as the text in the text resource (e.g. file)
    // Example:
    // the text in the resource is <"a\sb">, and the parsed string is <a b>
    public @Nullable String string() { return object(); };
}
