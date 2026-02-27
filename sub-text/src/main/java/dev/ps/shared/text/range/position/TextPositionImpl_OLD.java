package dev.ps.shared.text.range.position;

/*
import dev.pp.core.basics.annotations.NotNull;
import dev.pp.core.basics.annotations.Nullable;
import dev.pp.core.text.location.TextLocation;
import dev.pp.core.text.ioresource.reader.ReaderResource;
import dev.pp.core.text.unicode.CodePointWrapper;

import java.io.IOException;
import java.util.Objects;
 */

@Deprecated
public class TextPositionImpl_OLD{}

/*
public class TextPositionImpl implements TextPosition {


    // public static final TextPosition LINE_1_COLUM_1 = new TextPositionImpl ( 1, 1 );


    protected final long line;
    @Override
    public long startLine () { return line; }

    protected final long column;
    @Override
    public long startColumn () { return column; }

    protected @Nullable Integer codePoint;
    @Override
    public @Nullable Integer codePoint() throws IOException { return codePoint; }

    @Override
    public @Nullable CodePointWrapper codePointWrapper() {
        return codePoint != null ? new CodePointWrapper ( codePoint ) : null;
    }

    @Override
    public @Nullable String codePointAsString() {
        return codePoint != null ? Character.toString ( codePoint ) : null;
    }

    protected final @Nullable TextPositionImpl parentPosition;
    public @Nullable TextLocation parentLocation() { return null; }


    // only used in tests
    TextPositionImpl (
        long line,
        long column,
        @Nullable Integer codePoint,
        @Nullable TextPositionImpl parentPosition ) {

        if ( line < 1 ) {
            throw new IllegalArgumentException (
                "Invalid line number + " + line + ". Line number must be >= 1.");
        }

        if ( column < 1 ) {
            throw new IllegalArgumentException (
                "Invalid column number + " + column + ". Column number must be >= 1.");
        }

        this.line = line;
        this.column = column;
        this.codePoint = codePoint;
        this.parentPosition = parentPosition;
    }

    // only used in tests
    public TextPositionImpl (
        long line,
        long column ) {

        this ( line, column, null, null );
    }

    // TextPositionOrRange methods

    @Override
    public @Nullable @NotNull ReaderResource readerResource() { return null; }

    @Override
    public @NotNull TextPosition toPosition () { return this; }

    @Override
    public @Nullable String startTextLine () throws IOException {
        // TODO
        return null;
    }





    @Override
    public boolean equals ( Object other ) {

        if ( this == other ) return true;

        // if ( ! (other instanceof TextPosition ) ) return false;
        if ( other == null || getClass() != other.getClass() ) return false;

        TextPositionImpl otherTextPosition = (TextPositionImpl) other;
        return line == otherTextPosition.line &&
            column == otherTextPosition.column;
    }

    @Override
    public int hashCode() {
        return Objects.hash ( line, column );
    }

    @Override
    public int compareTo ( @NotNull TextPosition other ) {

        int lineCompare = Long.compare ( this.line, other.startLine () );
        if ( lineCompare != 0 ) {
            return lineCompare;
        } else {
            return Long.compare ( this.column, other.startColumn () );
        }
    }

    @Override
    public @NotNull String toString() {
        return "Line " + line + ", column " + column;
    }
}
 */
