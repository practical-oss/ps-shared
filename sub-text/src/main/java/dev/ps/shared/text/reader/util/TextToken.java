package dev.ps.shared.text.reader.util;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.basics.utilities.string.StringTruncator;

import dev.ps.shared.text.range.TextRange;
import dev.ps.shared.text.range.TextPositionImpl;
import dev.ps.shared.text.ioresource.reader.ReaderResource;

import java.nio.file.Path;

@Deprecated() // use ParsedText instead
public class TextToken {


    private final @NotNull String text;
    public @NotNull String getText() { return text; }

    private final @NotNull TextRange location;
    public @NotNull TextRange getLocation() { return location; }


    // No more used
    private TextToken (
        @NotNull String text,
        @NotNull TextRange location ) {

        // An empty string represents a null value
        // if ( text.isEmpty() ) throw new IllegalArgumentException ( "'text' cannot be empty." );

        this.text = text;
        this.location = location;
    }

    // public TextToken ( @NotNull String text ) { this ( text, null ); }

    /*
    public TextToken ( char c, @Nullable TextSpan location ) {
        this ( String.valueOf ( c ), location );
    }
     */

/*
    @Deprecated
    public static @Nullable TextToken create ( @Nullable TextPositionOrRange textLocation ) {

        if ( textLocation == null ) return null;

        String text;
        try {
            text = textLocation.text();
            DebugUtils.writeNameValue ( "text", text );
        } catch ( Exception e ) {
            return null;
        }
        if ( text == null ) return null;

        return new TextToken ( text, textLocation.startPosition() );
    }
 */


    // Resource

    public @Nullable ReaderResource readerResource() {
        return location != null ? location.readerResource() : null;
    }

    public @Nullable Path resourceAsFilePath() {

        ReaderResource rr = readerResource();
        return rr == null ? null : rr.resourceAsFilePath();
    }


    // Position

    @Deprecated
    public @Nullable TextPositionImpl readerResourcePosition() {

        if ( location instanceof TextPositionImpl rrp ) {
            return rrp;
        } else {
            return null;
        }
    }

    /*
    public @Nullable TextPositionImpl startPosition() {
        return location != null ? location.startLineColumn_OLD () : null;
    }

    public @Nullable Long startLine() {
        return location != null ? location.startLineColumn_OLD ().lineNumber () : null;
    }

    public @Nullable Long startColumn() {
        return location != null ? location.startLineColumn_OLD ().columnNumber () : null;
    }
     */


    @Override
    public String toString() {
        return StringTruncator.truncateWithEllipses ( text ) +
        ( location != null ? " at " + location : "" ); }

    /* TODO
        public @Nullable TextLocation getEndLocation () {
            // compute from text and position
        }
    */
}
