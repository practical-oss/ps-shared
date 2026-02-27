package dev.ps.shared.text.ioresource.reader;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.utilities.os.OSIO;

import java.io.Reader;

public class StdinReaderResource extends ReaderResource {


    public static final @NotNull StdinReaderResource INSTANCE = new StdinReaderResource ();

    private StdinReaderResource () {}


    @Override
    public @NotNull String name() { return "stdin"; }

    @Override
    public @NotNull Reader resource() { return OSIO.standardInputUTF8Reader ( true ); }

    @Override
    public @NotNull Reader newReader() {
        return OSIO.standardInputUTF8Reader ( true );
    }

    @Override
    public @NotNull String toString() { return name(); }
}
