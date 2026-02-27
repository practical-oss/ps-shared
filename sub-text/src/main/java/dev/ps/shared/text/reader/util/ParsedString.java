package dev.ps.shared.text.reader.util;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.text.range.TextRange;

public class ParsedString<S extends TextRange> extends NullableParsedString<S> {

    public ParsedString (
        @NotNull String string,
        @NotNull S source ) {

        super ( string, source );

        /*
        if ( string.isEmpty() ) {
            throw new IllegalArgumentException ( "String cannot be empty." );
        }
         */
    }


    @Override
    public @NotNull String string() {
        String result = super.string();
        assert result != null;
        return result;
    }
}
