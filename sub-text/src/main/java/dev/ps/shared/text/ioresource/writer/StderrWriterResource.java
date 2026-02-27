package dev.ps.shared.text.ioresource.writer;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.utilities.os.OSIO;

import java.io.Writer;

public class StderrWriterResource extends WriterResource {


    public static final @NotNull StderrWriterResource INSTANCE = new StderrWriterResource ();

    private StderrWriterResource () {}


    @Override
    public @NotNull String name() { return "stderr"; }

    @Override
    public @NotNull Writer resource() { return OSIO.standardErrorUTF8Writer ( true ); }

    @Override
    public @NotNull Writer newWriter () {
        return OSIO.standardErrorUTF8Writer ( true );
    }

    @Override
    public @NotNull String toString() { return name(); }
}
