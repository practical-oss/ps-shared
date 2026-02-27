package dev.ps.shared.text.range;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.basics.utilities.string.StringBuilderUtils;
import dev.ps.shared.basics.utilities.string.StringConstants;
import dev.ps.shared.text.ioresource.reader.ReaderResource;

import java.io.IOException;
import java.util.Objects;

public class FromToTextRangeImpl implements FromToTextRange {


    private final @Nullable ReaderResource readerResource;
    @Override
    public @Nullable ReaderResource readerResource() { return readerResource; }

    private final long startLine;
    @Override
    public @NotNull Long startLine() { return startLine; }

    private final long startColumn;
    @Override
    public @NotNull Long startColumn () { return startColumn; }

    private final long endLine;
    @Override
    public @NotNull Long endLine() { return endLine; }

    private final long endColumn;
    @Override
    public @NotNull Long endColumn () { return endColumn; }

    private final @Nullable TextRange parentSpan;
    public @Nullable TextRange parentSpan() { return parentSpan; }


    public FromToTextRangeImpl (
        @Nullable ReaderResource readerResource,
        long startLine,
        long startColumn,
        long endLine,
        long endColumn,
        @Nullable TextRange parentSpan ) {

        LineColumn.checkLineColumnGE1 ( startLine, startColumn );
        LineColumn.checkLineColumnGE1 ( endLine, endColumn );
        FromToTextRange.checkStartEndValues ( startLine, startColumn, endLine, endColumn );

        this.readerResource = readerResource;
        this.startLine = startLine;
        this.startColumn = startColumn;
        this.endLine = endLine;
        this.endColumn = endColumn;
        this.parentSpan = parentSpan;
    }


    // Start

    @Override
    public @NotNull LineColumn startLineColumn() {
        return new LineColumn ( startLine, startColumn );
    }

    @Override
    public @NotNull TextPosition startPosition() { return new TextPositionImpl (
        readerResource, startLine, startColumn, null, parentSpan );
    }

    @Override
    public @Nullable String readStartTextLine () throws IOException {
        return readerResource != null ? readerResource.readLine ( startLine ) : null;
    }


    // End

    @Override
    public @NotNull LineColumn endLineColumn() {
        return new LineColumn ( endLine, endColumn );
    }

    @Override
    public @NotNull TextPosition endPosition() { return new TextPositionImpl (
        readerResource, endLine, endColumn, null, parentSpan );
    }

    @Override
    public @Nullable String readEndTextLine () throws IOException {
        return readerResource != null ? readerResource.readLine ( endLine ) : null;
    }


    @Override
    public @NotNull Boolean startLineEqualsEndLine () {
        return startLine == endLine;
    }

    @Override
    public @Nullable String readSpan () throws IOException {
        return readerResource != null ? readerResource.readSlice ( this ) : null;
    }


    @Override
    public boolean equals ( Object other ) {

        if ( this == other ) return true;

        if ( ! ( other instanceof FromToTextRangeImpl otherSlice ) ) return false;

        return startLine == otherSlice.startLine &&
            endLine == otherSlice.endLine &&
            startColumn == otherSlice.startColumn &&
            endColumn == otherSlice.endColumn &&
            Objects.equals ( readerResource, otherSlice.readerResource );
    }

    @Override
    public int hashCode() {
        return Objects.hash ( startLine, endLine, startColumn, endColumn, readerResource );
    }

    @Override
    public @NotNull String toString() { return toString ( true ); }

    public @NotNull String toString ( boolean includeTextLine ) {

        StringBuilder sb = new StringBuilder();

        sb.append ( startLineColumn().toDebugString () )
            .append ( " .. " )
            .append ( endLineColumn().toDebugString () );

        if ( readerResource != null ) {
            sb.append ( StringConstants.OS_LINE_BREAK );
            sb.append ( readerResource.displayName() );
        }

        if ( includeTextLine ) {
            String textLine;
            try {
                // textLine = startTextLineWithInlineMarker ();
                textLine = readStartTextLine ();
            } catch ( IOException e ) {
                textLine = "Text line not available";
            }
            if ( textLine != null ) {
                sb.append ( StringConstants.OS_LINE_BREAK );
                sb.append ( textLine );
            }
        }

        StringBuilderUtils.removeOptionalLineBreakAtEnd ( sb );

        return sb.toString();
    }
}
