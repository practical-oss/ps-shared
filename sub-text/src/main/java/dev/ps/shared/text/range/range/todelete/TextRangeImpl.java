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
public class TextRangeImpl{}

/*
public class TextRangeImpl
    extends AbstractTextPositionOrRange
    implements NonEmptyTextRange {


    protected final @NotNull TextLineColumn endPosition;
    protected final boolean endPositionIsExclusive;

    protected final @NotNull String text;


    // Constructors

    public TextRangeImpl (
        @NotNull TextLineColumn startPosition,
        boolean startPositionIsExclusive,
        @NotNull TextLineColumn endPosition,
        boolean endPositionIsExclusive,
        @NotNull String text ) {

        super ( startPosition, startPositionIsExclusive );

        if ( endPosition.compareTo ( startPosition ) < 0 ) {
            throw new IllegalArgumentException ( "End-position (" + endPosition + ") cannot come before start-position (" + startPosition + ")." );
        }
        if ( startPosition.equals ( endPosition ) && ( startPositionIsExclusive || endPositionIsExclusive ) ) {
            throw new IllegalArgumentException ( "Invalid empty range: start equals end, and start or end is exclusive." );
        }

        this.endPosition = endPosition;
        this.endPositionIsExclusive = endPositionIsExclusive;
        this.text = text;
    }


    public static TextRangeImpl inclusive (
        @NotNull TextLineColumn start,
        @NotNull TextLineColumn end,
        @NotNull String text ) {

        return new TextRangeImpl ( start, false, end, false, text );
    }

    public static TextRangeImpl inclusive (
        long startLine, long startColumn,
        long endLine, long endColumn,
        @NotNull String text ) {

        return inclusive (
            new TextLineColumn ( startLine, startColumn ),
            new TextLineColumn ( endLine, endColumn ),
            text );
    }

    public static TextRangeImpl exclusive (
        @NotNull TextLineColumn start,
        @NotNull TextLineColumn end,
        @NotNull String text ) {

        return new TextRangeImpl ( start, true, end, true, text );
    }

    public static TextRangeImpl exclusive (
        long startLine, long startColumn,
        long endLine, long endColumn,
        @NotNull String text ) {

        return exclusive (
            new TextLineColumn ( startLine, startColumn ),
            new TextLineColumn ( endLine, endColumn ),
            text );
    }


    // TextPositionOrRange methods

    @Override
    public @Nullable ReaderResource readerResource() { return null; }

    @Override
    public @NotNull TextLineColumn endLineColumn () { return endPosition; }

    // @Override public boolean endPositionIsExclusive() { return endPositionIsExclusive; }

    @Override
    public @NotNull String textRange () throws IOException { return text; }




    @Override
    public boolean equals ( Object other ) {

        if ( this == other ) return true;

        // if ( ! (other instanceof TextPosition ) ) return false;
        if ( other == null || getClass() != other.getClass() ) return false;

        TextRangeImpl otherTextRange = (TextRangeImpl) other;
        return startPosition.equals ( otherTextRange.startPosition ) &&
            startPositionIsExclusive == otherTextRange.startPositionIsExclusive &&
            endPosition.equals ( otherTextRange.endPosition ) &&
            endPositionIsExclusive == otherTextRange.endPositionIsExclusive &&
            text.equals ( otherTextRange.text );
    }

    @Override
    public int hashCode() {
        return Objects.hash ( startPosition, endPosition, text );
    }

    @Override
    public @NotNull String toString() {

        StringBuilder sb = new StringBuilder();

        sb.append ( text );

        sb.append ( " at range " );
        sb.append ( startPosition );
        if ( startPositionIsExclusive ) {
            sb.append ( " (exclusive)" );
        }

        sb.append ( " to " );
        sb.append ( endPosition );
        if ( endPositionIsExclusive ) {
            sb.append ( " (exclusive)" );
        }

        return sb.toString();
    }
}
 */
