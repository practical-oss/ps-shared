package dev.ps.shared.text.ioresource.writer;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.utilities.os.OSIO;

import java.io.Writer;

public class StdoutWriterResource extends WriterResource {


    public static final @NotNull StdoutWriterResource INSTANCE = new StdoutWriterResource ();

    private StdoutWriterResource () {}


    @Override
    public @NotNull String name() { return "stdout"; }

    @Override
    public @NotNull Writer resource() { return OSIO.standardOutputUTF8Writer ( true ); }

    @Override
    public @NotNull Writer newWriter() {
        return OSIO.standardOutputUTF8Writer ( true );
    }

    @Override
    public @NotNull String toString() { return name(); }
}
