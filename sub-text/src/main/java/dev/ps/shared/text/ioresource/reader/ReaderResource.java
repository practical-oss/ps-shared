package dev.ps.shared.text.ioresource.reader;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.text.reader.util.CodePointReaderUtil;
import dev.ps.shared.text.ioresource.IOResource;
import dev.ps.shared.text.range.FromToTextRange;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;

public abstract class ReaderResource implements IOResource {


    public abstract @NotNull Reader newReader() throws IOException;


    public @Nullable String readAll() throws IOException {

        try ( Reader reader = newReader() ) {
            return CodePointReaderUtil.readAll ( reader );
        }
    }

    public @Nullable String readLine ( long lineNumber ) throws IOException {

        try ( Reader reader = newReader() ) {
            return CodePointReaderUtil.readLine ( reader, lineNumber );
        }
    }

    public @NotNull String readSlice ( @NotNull FromToTextRange textSlice ) throws IOException {

        try ( Reader reader = newReader() ) {
            return CodePointReaderUtil.readFromTo (
                reader, textSlice.startLineColumn(), textSlice.endLineColumn() );
        }
    }

    /* TODO
    @NotNull List<String> readLines();

    @NotNull Stream<String> lineStream();

    @NotNull List<String> readLineRange (
        long fromLineNumber, boolean fromLineIsExclusive,
        long toLineNumber, boolean toLineIsExclusive ) throws IOException;

    @NotNull List<String> readLinesFrom ( long fromLineNumber, boolean lineIsExclusive ) throws IOException;

    @NotNull List<String> readLinesTo ( long toLineNumber, boolean lineIsExclusive ) throws IOException;

    @NotNull String readRange ( @NotNull TextRange range ) throws IOException;

    @Nullable String readTo ( @NotNull TextPosition position, boolean positionIsExclusive ) throws IOException;

    @Nullable String readFrom ( @NotNull TextPosition position, boolean positionIsExclusive ) throws IOException;
     */


    public @NotNull TextResourceReader toTextResourceReader() {

        try {
            return new TextResourceReader (
                newReader (), this, this instanceof StdinReaderResource );
        } catch ( IOException e ) {
            throw new UncheckedIOException ( e );
        }
    }


    @Override
    public boolean equals ( Object other ) {

        if ( this == other ) return true;

        if ( other == null || getClass() != other.getClass() ) return false;

        ReaderResource otherResource = (ReaderResource) other;
        return name().equals ( otherResource.name() );
    }

    @Override
    public int hashCode() {
        return name().hashCode();
    }

    @Override
    public @NotNull String toString() { return name(); }
}
