package dev.ps.shared.text.ioresource.reader;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.basics.utilities.string.StringTruncator;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;

public class StringReaderResource extends ReaderResource {


    private final @NotNull String string;
    public @NotNull String getString() { return string; }

    private final @NotNull String name;
    public @NotNull String getName() { return name; }


    public StringReaderResource ( @NotNull String string, @NotNull String name ) {
        this.string = string;
        this.name = name;
    }

    public StringReaderResource ( @NotNull String string ) {
        this ( string, "String" );
    }


    @Override
    public @NotNull String name() { return name; }

    @Override
    public @Nullable Object resource() { return string; }

    @Override
    public @NotNull Reader newReader() throws IOException {
        return new StringReader ( string );
    }

    @Override
    public @NotNull String toString() { return "String: " + StringTruncator.truncateWithEllipses ( string ); }
}
