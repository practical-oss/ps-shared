package dev.ps.shared.text.ioresource.writer;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.text.ioresource.IOResource;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.io.Writer;

public abstract class WriterResource implements IOResource {

    public abstract @NotNull Writer newWriter() throws IOException;


    public @NotNull TextResourceWriter toTextResourceWriter() {

        try {
            return new TextResourceWriter (
                newWriter(), this,
                    this instanceof StdoutWriterResource, this instanceof StderrWriterResource );
        } catch ( IOException e ) {
            throw new UncheckedIOException ( e );
        }
    }

    /*
    default boolean isStdout() { return false; }
    default boolean isStderr() { return false; }
     */

    @Override
    public boolean equals ( Object other ) {

        if ( this == other ) return true;

        if ( other == null || getClass() != other.getClass() ) return false;

        WriterResource otherResource = (WriterResource) other;
        return name().equals ( otherResource.name() );
    }

    @Override
    public int hashCode() {
        return name().hashCode();
    }
}
