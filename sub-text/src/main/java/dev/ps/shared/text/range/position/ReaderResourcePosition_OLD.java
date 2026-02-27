package dev.ps.shared.text.range.position;

/*
import dev.pp.core.basics.annotations.NotNull;
import dev.pp.core.basics.annotations.Nullable;
import dev.pp.core.basics.utilities.string.StringBuilderUtils;
import dev.pp.core.basics.utilities.string.StringConstants;
import dev.pp.core.text.ioresource.reader.FileReaderResource;
import dev.pp.core.text.ioresource.reader.ReaderResource;
import dev.pp.core.text.ioresource.reader.URLReaderResource;
import dev.pp.core.text.reader.util.ReaderUtils;

import java.io.IOException;
import java.io.Reader;
import java.net.URL;
import java.nio.file.Path;
import java.util.Objects;
 */

@Deprecated
public class ReaderResourcePosition_OLD {}

/*
public class ReaderResourcePosition_OLD extends TextPositionImpl {


    private final @NotNull ReaderResource readerResource;
    @Override
    public @NotNull ReaderResource readerResource() { return readerResource; }

    // private final @Nullable TextResourcePosition parentPosition;
    // public @Nullable TextResourcePosition getParentPosition() { return parentPosition; }


    public ReaderResourcePosition_OLD (
        long line,
        long column,
        @Nullable Integer unicodeCodePoint,
        @NotNull ReaderResource readerResource,
        @Nullable TextPositionImpl parentPosition ) {

        super ( line, column, unicodeCodePoint, parentPosition );

        this.readerResource = readerResource;
    }

    public ReaderResourcePosition_OLD (
        long line,
        long column,
        char ch,
        @NotNull ReaderResource readerResource,
        @Nullable TextPositionImpl parentPosition ) {

        this ( line, column,
            Character.isSurrogate ( ch ) ? null : (int) ch,
            readerResource, parentPosition );

        //
        if ( Character.isSurrogate ( ch ) ) {
            throw new IllegalArgumentException ( "Invalid character " + Integer.toHexString ( ch ) +
                " at line " + line + ", column " + column +
                ". The character is a surrogate, which is not allowed in this context." +
                " Resource: " + readerResource.name() );
        }
    }

    public ReaderResourcePosition_OLD (
        long line,
        long column,
        @NotNull Path filePath,
        @Nullable TextPositionImpl parentPosition ) {

        this ( line, column, null,
            new FileReaderResource ( filePath ), parentPosition );
    }

    public ReaderResourcePosition_OLD (
        long line,
        long column,
        @NotNull URL url,
        @Nullable TextPositionImpl parentPosition ) {

        this ( line, column, null,
            new URLReaderResource ( url ), parentPosition );
    }


    // TextPosition Methods

    @Override
    public @Nullable Integer codePoint() throws IOException {

        if ( codePoint == null ) {
            try ( Reader reader = readerResource.newReader () ) {
                codePoint = ReaderUtils.readPositionToIntegerCodePoint ( reader, this );
            }
        }
        return codePoint;
    }

    @Override
    public @Nullable String textLine() throws IOException {
        return readerResource.readLine ( line );
    }


    // Resource

    public @Nullable Path resourceAsFilePath() {
        return readerResource.resourceAsFilePath();
    }

    public @Nullable String resourceName() { return readerResource.name(); }


    @Override
    public boolean equals ( Object other ) {

        if ( this == other ) return true;

        if ( ! ( other instanceof ReaderResourcePosition_OLD otherPosition ) ) return false;

        return line == otherPosition.line &&
            column == otherPosition.column &&
            readerResource.equals ( otherPosition.readerResource );
    }

    @Override
    public int hashCode() {
        return Objects.hash ( line, column, readerResource );
    }

    @Override
    public @NotNull String toString() { return toString ( true ); }

    public @NotNull String toString ( boolean includeTextLine ) {

        StringBuilder sb = new StringBuilder();
        if ( readerResource instanceof FileReaderResource fileReaderResource ) {
            sb.append ( fileReaderResource.toDisplayString() );
        } else {
            sb.append ( readerResource.name() );
        }

        sb.append ( StringConstants.OS_LINE_BREAK );
        sb.append ( "Line " ).append ( line ).append ( ", column " ).append ( column );

        if ( includeTextLine ) {
            String line;
            try {
                line = textLineWithInlineMarker ();
            } catch ( IOException e ) {
                line = "Text line not available";
            }
            sb.append ( StringConstants.OS_LINE_BREAK );
            sb.append ( line );
        }

        StringBuilderUtils.removeOptionalLineBreakAtEnd ( sb );

        return sb.toString();
    }
}

 */
