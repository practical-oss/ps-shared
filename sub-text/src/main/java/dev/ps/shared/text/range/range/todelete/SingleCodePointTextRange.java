package dev.ps.shared.text.range.range.todelete;

/*
import dev.pp.core.basics.annotations.NotNull;
import dev.pp.core.basics.annotations.Nullable;
import dev.pp.core.text.ioresource.position.TextLineColumn;
import dev.pp.core.text.ioresource.reader.ReaderResource;

import java.io.IOException;
import java.util.Objects;
 */

@Deprecated
public class SingleCodePointTextRange{}

/*
public class SingleCodePointTextRange
    extends AbstractTextPositionOrRange
    implements NonEmptyTextRange {


    protected final int codePoint;


    // Constructors

    public SingleCodePointTextRange (
        @NotNull TextLineColumn position,
        int codePoint ) {

        super ( position, false );
        this.codePoint = codePoint;
    }


    // TextPositionOrRange methods

    @Override
    public @Nullable ReaderResource readerResource() { return null; }

    @Override
    public @NotNull TextLineColumn endLineColumn () { return startPosition; }

    // @Override public boolean endPositionIsExclusive() { return false; }

    @Override
    public @NotNull String textRange () throws IOException { return Character.toString ( codePoint ); }


    @Override
    public boolean equals ( Object other ) {

        if ( this == other ) return true;

        // if ( ! (other instanceof TextPosition ) ) return false;
        if ( other == null || getClass() != other.getClass() ) return false;

        SingleCodePointTextRange otherTextRange = (SingleCodePointTextRange) other;
        return startPosition.equals ( otherTextRange.startPosition ) &&
            // startPositionIsExclusive == otherTextRange.startPositionIsExclusive &&
            codePoint == otherTextRange.codePoint;
    }

    @Override
    public int hashCode() {
        return Objects.hash ( startPosition, codePoint );
    }

    @Override
    public @NotNull String toString() {

        StringBuilder sb = new StringBuilder();

        sb.appendCodePoint ( codePoint );

        sb.append ( " at " );
        sb.append ( startPosition );
        // if ( startPositionIsExclusive ) {
        //     sb.append ( " (exclusive)" );
        // }

        return sb.toString();
    }
}
*/
