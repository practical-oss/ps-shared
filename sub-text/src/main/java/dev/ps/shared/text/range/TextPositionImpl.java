package dev.ps.shared.text.range;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.basics.utilities.string.StringBuilderUtils;
import dev.ps.shared.basics.utilities.string.StringConstants;
import dev.ps.shared.text.ioresource.reader.FileReaderResource;
import dev.ps.shared.text.ioresource.reader.ReaderResource;
import dev.ps.shared.text.ioresource.reader.StringReaderResource;
import dev.ps.shared.text.ioresource.reader.URLReaderResource;
import dev.ps.shared.text.reader.util.CodePointReaderUtil;
import dev.ps.shared.text.unicode.CodePointWrapper;

import java.io.IOException;
import java.io.Reader;
import java.net.URL;
import java.nio.file.Path;
import java.util.Objects;

public class TextPositionImpl implements TextPosition {


    private final @Nullable ReaderResource readerResource;
    @Override
    public @Nullable ReaderResource readerResource() { return readerResource; }

    private final long line;
    @Override
    public @NotNull Long startLine() { return line; }
    @Override
    public @NotNull Long endLine() { return line; }
    @Override
    public @NotNull LineColumn startLineColumn() {
        return new LineColumn ( line, column );
    }

    private final long column;
    @Override
    public @NotNull Long startColumn() { return column; }
    @Override
    public @NotNull Long endColumn() { return column; }
    @Override
    public @NotNull LineColumn endLineColumn() {
        return new LineColumn ( line, column );
    }

    private @Nullable Integer codePoint;
    @Override
    // public @Nullable Integer codePoint() throws IOException { return codePoint; }
    public @Nullable Integer codePoint() throws IOException {

        if ( codePoint == null && readerResource != null ) {
            try ( Reader reader = readerResource.newReader() ) {
                // codePoint = CodePointReaderUtil.readPositionToIntegerCodePoint ( reader, this );
                codePoint = CodePointReaderUtil.readPositionAsCodePoint ( reader, lineColumn() );
            }
        }
        return codePoint;
    }

    @Override
    public @Nullable CodePointWrapper codePointWrapper() {
        return codePoint != null ? new CodePointWrapper ( codePoint ) : null;
    }

    @Override
    public @Nullable String codePointAsString() {
        return codePoint != null ? Character.toString ( codePoint ) : null;
    }

    private final @Nullable TextRange parentSpan;
    public @Nullable TextRange parentSpan() { return parentSpan; }


    public TextPositionImpl (
        @Nullable ReaderResource readerResource,
        long line,
        long column,
        @Nullable Integer codePoint,
        @Nullable TextRange parentSpan ) {

        LineColumn.checkLineColumnGE1 ( line, column );

        this.readerResource = readerResource;
        this.line = line;
        this.column = column;
        this.codePoint = codePoint;
        this.parentSpan = parentSpan;
    }

    public TextPositionImpl (
        @Nullable ReaderResource readerResource,
        long line,
        long column,
        char ch,
        @Nullable TextRange parentSpan ) {

        this ( readerResource, line, column,
            Character.isSurrogate ( ch ) ? null : (int) ch,
            parentSpan );

        // TODO?
        if ( Character.isSurrogate ( ch ) ) {
            throw new IllegalArgumentException ( "Invalid character " + Integer.toHexString ( ch ) +
                " at line " + line + ", column " + column +
                ". The character is a surrogate, which is not allowed in this context." +
                " Resource: " + readerResource.name() );
        }
    }

    public TextPositionImpl (
        @NotNull Path filePath,
        long line,
        long column,
        @Nullable Integer codePoint,
        @Nullable TextRange parentSpan ) {

        this ( new FileReaderResource ( filePath ), line, column, codePoint, parentSpan );
    }

    public TextPositionImpl (
        @NotNull String string,
        long line,
        long column,
        @Nullable Integer codePoint,
        @Nullable TextRange parentSpan ) {

        this ( new StringReaderResource ( string ), line, column, codePoint, parentSpan );
    }

    public TextPositionImpl (
        @NotNull URL url,
        long line,
        long column,
        @Nullable Integer codePoint,
        @Nullable TextRange parentSpan ) {

        this ( new URLReaderResource ( url ), line, column, codePoint, parentSpan );
    }


    @Override
    public @NotNull TextPosition startPosition() { return this; }

    @Override
    public @NotNull TextPosition endPosition() { return this; }

    @Override
    public @Nullable String readStartTextLine () throws IOException {
        return readerResource != null ? readerResource.readLine ( line ) : null;
    }

    @Override
    public @Nullable String readEndTextLine () throws IOException {
        return readStartTextLine ();
    }


    @Override
    public boolean equals ( Object other ) {

        if ( this == other ) return true;

        if ( ! ( other instanceof TextPositionImpl otherPosition ) ) return false;

        return line == otherPosition.line &&
            column == otherPosition.column &&
            Objects.equals ( readerResource, otherPosition.readerResource );
    }

    @Override
    public int hashCode() {
        return Objects.hash ( line, column, readerResource );
    }

    /*
    @Override
    public int compareTo ( @NotNull TextPosition other ) {
        return startPosition().compareTo ( other );
    }
     */

    @Override
    public @NotNull String toString() { return toString ( false ); }

    public @NotNull String toString ( boolean includeTextLine ) {

        StringBuilder sb = new StringBuilder();

        // sb.append ( "Line " ).append ( line ).append ( ", column " ).append ( column );
        sb.append ( startLineColumn().toDebugString () );

        String codePoint = codePointAsString();
        if ( codePoint != null ) {
            sb.append ( " " ).append ( codePoint );
        }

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
