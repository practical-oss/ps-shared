package dev.ps.shared.text.range.range.todelete;

/*
import dev.pp.core.basics.annotations.NotNull;
import dev.pp.core.text.ioresource.position.TextLineColumn;
import dev.pp.core.text.ioresource.reader.ReaderResource;
import dev.pp.core.text.reader.util.ReaderUtils;

import java.io.IOException;
import java.io.Reader;
import java.util.Objects;
 */

@Deprecated // not used
public class TextResourceRange{}

/*
public class TextResourceRange extends TextRangeImpl {


    private final @NotNull ReaderResource readerResource;
    // public @NotNull ReaderResource getReaderResource() { return resource; }


    public TextResourceRange (
        @NotNull TextLineColumn start,
        boolean startIsExclusive,
        @NotNull TextLineColumn end,
        boolean endIsExclusive,
        @NotNull String text,
        @NotNull ReaderResource readerResource ) {

        super ( start, startIsExclusive, end, endIsExclusive, text );

        this.readerResource = readerResource;
    }

    public static TextResourceRange inclusive (
        @NotNull TextLineColumn start,
        @NotNull TextLineColumn end,
        @NotNull String text,
        @NotNull ReaderResource resource ) {

        return new TextResourceRange ( start, false, end, false, text, resource );
    }

    public static TextResourceRange exclusive (
        @NotNull TextLineColumn start,
        @NotNull TextLineColumn end,
        @NotNull String text,
        @NotNull ReaderResource resource ) {

        return new TextResourceRange ( start, true, end, true, text, resource );
    }


    // TextPositionOrRange methods

    @Override
    public @NotNull ReaderResource readerResource() { return readerResource; }


    public @NotNull String readText() throws IOException {

        try ( Reader reader = readerResource.newReader() ) {
            // text = ReaderUtils.readRange ( reader, this );
            // return text;
            return ReaderUtils.readRange ( reader, this );
        }
    }


    @Override
    public boolean equals ( Object other ) {

        if ( this == other ) return true;

        // if ( ! (other instanceof TextPosition ) ) return false;
        if ( other == null || getClass() != other.getClass() ) return false;

        TextResourceRange otherRange = (TextResourceRange) other;
        return startPosition.equals ( otherRange.startPosition ) &&
            startPositionIsExclusive == otherRange.startPositionIsExclusive &&
            endPosition.equals ( otherRange.endPosition ) &&
            endPositionIsExclusive == otherRange.endPositionIsExclusive &&
            readerResource.equals ( otherRange.readerResource );
    }

    @Override
    public int hashCode() {
        return Objects.hash ( startPosition, endPosition, readerResource );
    }

    @Override
    public @NotNull String toString() {
        return super.toString() + " in " + readerResource.name();
    }
}
 */
