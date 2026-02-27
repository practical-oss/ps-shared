package dev.ps.shared.text.range;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.basics.utilities.string.StringConstants;
import dev.ps.shared.text.ioresource.reader.ReaderResource;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public interface TextRange {

    @Nullable ReaderResource readerResource();

    default @Nullable Path resourceAsFilePath() {
        ReaderResource resource = readerResource();
        return resource != null ? resource.resourceAsFilePath() : null;
    }


    // Start

    @Nullable Long startLine();

    @Nullable Long startColumn();

    @Nullable LineColumn startLineColumn();

    @Nullable TextPosition startPosition();

    @Nullable String readStartTextLine() throws IOException;


    // End

    @Nullable Long endLine();

    @Nullable Long endColumn();

    @Nullable LineColumn endLineColumn();

    @Nullable TextPosition endPosition();

    @Nullable String readEndTextLine() throws IOException;


    @Nullable Boolean startLineEqualsEndLine();

    /*
    default @Nullable Boolean startLineEqualsEndLine() {

        Long startLine = startLine();
        if ( startLine == null ) {
            return null;
        }

        Long endLine = endLine();
        if ( endLine == null ) {
            return null;
        }

        return startLine.equals ( endLine );
    }
     */

    @Nullable String readSpan() throws IOException;

    // TODO? @Nullable List<@Nullable String> textLines() throws IOException;


    // Parent Span

    @Nullable TextRange parentSpan();

    default boolean isRootSpan() { return parentSpan() == null; }

    default @NotNull List<TextRange> path() {

        @NotNull List<TextRange> path = new ArrayList<>();
        TextRange parentLocation = parentSpan ();
        if ( parentLocation != null ) {
            path.addAll ( parentLocation.path() );
        }
        path.add ( this );
        return path;
    }

    default @Nullable List<TextRange> parentPath() {
        TextRange parentLocation = parentSpan ();
        return parentLocation != null ? parentLocation.path() : null;
    }

    default @NotNull String reversedPathAsString() {

        StringBuilder sb = new StringBuilder();
        sb.append ( toString() );
        TextRange parentLocation = parentSpan ();
        if ( parentLocation != null ) {
            sb.append ( StringConstants.OS_LINE_BREAK );
            // sb.append ( "Parent Position:" );
            sb.append ( ">" );
            sb.append ( StringConstants.OS_LINE_BREAK );
            sb.append ( parentLocation.reversedPathAsString() );
        }
        return sb.toString();
    }

    default @Nullable String reversedParentPathAsString() {
        TextRange parentLocation = parentSpan ();
        return parentLocation != null ? parentLocation.reversedPathAsString() : null;
    }

    default @NotNull String toDebugString() {

        try {
            return nullableLong ( startLine() ) + ":" + nullableLong ( startColumn() )
                + ".."
                + nullableLong ( endLine() ) + ":" + nullableLong ( endColumn() )
                + " "
                + readSpan ();
        } catch ( IOException e ) {
            throw new UncheckedIOException ( e );
        }
    }

    private static @NotNull String nullableLong ( @Nullable Long l ) {
        return l != null ? String.valueOf ( l ) : "_";
    }

    /*
    // TODO needed?

    default boolean isPositionContained ( @NotNull TextPosition position ) {

    default @Nullable String startTextLineWithInlineMarker ( @NotNull String marker ) throws IOException {

        String line = startTextLine ();
        if ( line == null ) return null;
        return TextMarker.insertInlineMarker ( line, (int) startColumn (), marker );
    }

    // TODO needed? only used in ReaderResourcePosition
    default @Nullable String startTextLineWithInlineMarker () throws IOException {
        return startTextLineWithInlineMarker ( " ==> " );
    }
     */
}
