package dev.ps.shared.text.range.range.todelete;

/*
import dev.pp.core.basics.annotations.NotNull;
import dev.pp.core.text.ioresource.position.TextLineColumn;
import dev.pp.core.text.ioresource.reader.ReaderResource;
import dev.pp.core.text.reader.util.ReaderUtils;
import dev.pp.core.text.unicode.UnicodeCodePoint;

import java.io.IOException;
import java.io.Reader;
import java.util.Objects;
 */

@Deprecated
public class SingleCodePointTextResourceRange{}

/*
public class SingleCodePointTextResourceRange extends SingleCodePointTextRange {


    private final @NotNull ReaderResource readerResource;


    // Constructors

    public SingleCodePointTextResourceRange (
        @NotNull TextLineColumn position,
        int codePoint,
        @NotNull ReaderResource readerResource ) {

        super ( position, codePoint );
        this.readerResource = readerResource;
    }


    // TextPositionOrRange methods

    @Override
    public @NotNull ReaderResource readerResource() { return readerResource; }

    // @Override
    // public @NotNull String text() throws IOException { return Character.toString ( codePoint ); }

    public @NotNull String readText() throws IOException {

        try ( Reader reader = readerResource.newReader() ) {
            return ReaderUtils.readPosition ( reader, startPosition );
        }
    }

    public @NotNull UnicodeCodePoint readCodePoint() throws IOException {

        try ( Reader reader = readerResource.newReader() ) {
            return ReaderUtils.readPositionToCodePoint ( reader, startPosition );
        }
    }


    @Override
    public boolean equals ( Object other ) {

        if ( this == other ) return true;

        // if ( ! (other instanceof TextPosition ) ) return false;
        if ( other == null || getClass() != other.getClass() ) return false;

        SingleCodePointTextResourceRange otherTextRange = (SingleCodePointTextResourceRange) other;
        return startPosition.equals ( otherTextRange.startPosition ) &&
            // startPositionIsExclusive == otherTextRange.startPositionIsExclusive &&
            codePoint == otherTextRange.codePoint &&
            readerResource.equals ( otherTextRange.readerResource );
    }

    @Override
    public int hashCode() {
        return Objects.hash ( startPosition, codePoint, readerResource );
    }

    @Override
    public @NotNull String toString() {

        StringBuilder sb = new StringBuilder();

        sb.appendCodePoint ( codePoint );

        sb.append ( " at " );
        sb.append ( startPosition );

        sb.append ( " in " );
        sb.append ( readerResource );

        return sb.toString();
    }
}
 */
