package dev.ps.shared.text.range;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.text.unicode.CodePointWrapper;

import java.io.IOException;

// public interface TextPosition extends TextSpan, Comparable<TextPosition> {
public interface TextPosition extends TextRange {


    // Override @Nullable -> @NotNull

    // Start

    @Override
    @NotNull Long startLine();

    @Override
    @NotNull Long startColumn();

    @Override
    @NotNull LineColumn startLineColumn();

    @Override
    @NotNull  TextPosition startPosition();

    // End

    @Override
    @NotNull Long endLine();

    @Override
    @NotNull Long endColumn();

    @Override
    @NotNull LineColumn endLineColumn();

    @Override
    @NotNull  TextPosition endPosition();


    default long line() { return startLine(); }
    default long column() { return startColumn(); }
    default @NotNull LineColumn lineColumn() { return startLineColumn(); };

    // Code Point

    @Nullable Integer codePoint() throws IOException;

    default @Nullable CodePointWrapper codePointWrapper() throws IOException {

        @Nullable Integer codePoint = codePoint();
        return codePoint != null ? new CodePointWrapper ( codePoint ) : null;
    }

    default @Nullable String codePointAsString() throws IOException {

        @Nullable Integer codePoint = codePoint();
        return codePoint != null ? Character.toString ( codePoint ) : null;
    }


    @Override
    default @NotNull Boolean startLineEqualsEndLine() {
        return true;
    }

    @Override
    default @Nullable String readSpan () throws IOException {
        return codePointAsString();
    }


    // Comparisons

    /* TODO? duplicate with LineColumn?
    default boolean isBefore ( @NotNull TextPosition other ) {
        return this.compareTo ( other ) < 0;
    }

    default boolean isEqualOrBefore ( @NotNull TextPosition other ) {
        return this.compareTo ( other ) <= 0;
    }

    default boolean isAfter ( @NotNull TextPosition other ) {
        return this.compareTo ( other ) > 0;
    }

    default boolean isEqualOrAfter ( @NotNull TextPosition other ) {
        return this.compareTo ( other ) >= 0;
    }

    default boolean isWithin ( @NotNull TextPosition start, @NotNull TextPosition end ) {
        if ( end.isBefore ( start ) ) {
            throw new IllegalArgumentException ( "End (" + end + ") cannot be before start (" + start + ")." );
        }

        return ( this.compareTo ( start ) >= 0 && this.compareTo ( end ) <= 0);
    }
     */

    /*
    @Override
    default int compareTo ( @NotNull TextPosition other ) {
        return startPosition().compareTo ( other );
    }
     */

    default boolean isAt ( long line, long column ) {
        return startLine() == line && startColumn () == column;
    }

/*
    default @NotNull String toPositionDebugString() {

        try {
            String cp = codePointAsString ();
            return startLine () + ":" + startColumn () + "," + ( cp != null ? cp : "null" );
        } catch ( IOException e ) {
            throw new UncheckedIOException ( e );
        }
    }
 */
}
