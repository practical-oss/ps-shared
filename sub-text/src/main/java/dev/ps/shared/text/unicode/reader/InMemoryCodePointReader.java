package dev.ps.shared.text.unicode.reader;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.text.ioresource.reader.ReaderResource;
import dev.ps.shared.text.ioresource.reader.StringReaderResource;
import dev.ps.shared.text.reader.util.CodePointReaderUtil;
import dev.ps.shared.text.range.LineColumn;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;

/**
 * An implementation of CodePointReader that loads all characters into
 * a CharSequence, and then uses the CharSequence to read code points.
 * Time-efficient (especially for medium/large data, typically > 1MB),
 * but not memory-efficient, because all data are loaded into memory
 */
public class InMemoryCodePointReader extends AbstractCodePointReader {


    private record StateAtMark (
        int currentCodePoint,
        long currentCodePointOffset,
        long codePointOffsetAtCurrentLineStart,
        int currentCharOffset,
        long currentLine,
        boolean isAtEnd,
        long lastColumnOfPreviousLine ) {}


    // Final Properties

    private final @Nullable ReaderResource readerResource;
    @Override
    public @Nullable ReaderResource currentResource() { return readerResource; }

    private final @NotNull CharSequence charSequence;

    private final int charSequenceLength;


    // Variable Properties

    private int currentCodePoint = -1;
    @Override
    public int currentCodePoint() { return currentCodePoint; }

    private long currentCodePointOffset = -1;
    @Override
    public long currentOffset () { return currentCodePointOffset; }

    @Override
    public long currentPosition() { return currentCodePointOffset + 1; }

    private long codePointOffsetAtCurrentLineStart = 0;

    private int currentCharOffset = -1;

    private long currentLine = 1;
    @Override
    public long currentLine() { return currentLine; }

    @Override
    public long currentColumn() {
        return currentCodePointOffset - codePointOffsetAtCurrentLineStart + 1;
    }

    private boolean isAtEnd = false;
    @Override
    public boolean isAtEnd() { return isAtEnd; }
    @Override
    public boolean isNotAtEnd() { return ! isAtEnd; }

    private long lastColumnOfPreviousLine = 0;

    @Override
    public @Nullable Long previousLine() {

        if ( currentColumn() > 1 ) {
            return currentLine;
        } else if ( currentLine > 1 ) {
            return currentLine - 1;
        } else {
            return null;
        }
    }

    @Override
    public @Nullable Long previousColumn() {

        if ( currentColumn() > 1 ) {
            return currentColumn() - 1;
        } else if ( currentLine > 1 ) {
            return lastColumnOfPreviousLine;
        } else {
            return null;
        }
    }

    public @Nullable LineColumn previousLineColumn() {

        if ( currentColumn() > 1 ) {
            return new LineColumn ( currentLine, currentColumn() - 1 );
        } else if ( currentLine > 1 ) {
            return new LineColumn ( currentLine - 1, lastColumnOfPreviousLine );
        } else {
            return null;
        }
    }

    /* TODO needed?
    private final @Nullable ReaderResourcePosition parentPosition;
    public @Nullable ReaderWithPosition parentReader() { return parentReader; }
     */

    private boolean isMarked = false;
    private @Nullable StateAtMark stateAtMark = null;


    private InMemoryCodePointReader (
        @Nullable CharSequence charSequence,
        @Nullable ReaderResource readerResource ) throws IOException {

        this.readerResource = readerResource;
        this.charSequence = charSequence != null ? charSequence : "";
        this.charSequenceLength = this.charSequence.length();

        advance();
    }

    public InMemoryCodePointReader ( @NotNull ReaderResource readerResource ) throws IOException {
        this ( readerResource.readAll(), readerResource );
    }

    public InMemoryCodePointReader ( @NotNull Reader reader ) throws IOException {
        this ( CodePointReaderUtil.readAll ( reader ), null );
    }

    public InMemoryCodePointReader ( @NotNull String string ) throws IOException {
        this ( new StringReaderResource ( string ) );
    }

    public static @NotNull InMemoryCodePointReader create ( @NotNull String string ) {
        try {
            return new InMemoryCodePointReader ( string );
        } catch ( IOException e ) {
            // should never happen
            throw new UncheckedIOException ( e );
        }
    }


    @Override
    public int advance() throws IOException {

        if ( currentCharOffset >= charSequenceLength - 1 ) {
            if ( ! isAtEnd ) {
                currentCodePoint = -1;
                currentCharOffset++;
                currentCodePointOffset++;
                isAtEnd = true;
            }
            return -1; // End of stream
        }

        currentCodePointOffset++;

        if ( currentCodePoint == '\n' ) {
            lastColumnOfPreviousLine =
                currentCodePointOffset - codePointOffsetAtCurrentLineStart;
            currentLine++;
            codePointOffsetAtCurrentLineStart = currentCodePointOffset;
        }

        currentCharOffset++;
        char highChar = charSequence.charAt ( currentCharOffset );

        if ( ! Character.isHighSurrogate ( highChar ) ) {
            currentCodePoint = highChar;

        } else {
            currentCharOffset++;
            char lowChar = charSequence.charAt ( currentCharOffset );
            assert Character.isLowSurrogate ( lowChar ) :
                "Expecting low surrogate char after high surrogate char";
            currentCodePoint = Character.toCodePoint ( highChar, lowChar );
        }

        // currentCodePointOffset++;

        return currentCodePoint;
    }

    @Override
    public boolean isMarkSupported() { return true; }

    @Override
    public void setMark ( int readAheadLimit ) throws IOException {

        /* TODO?
        if ( isMarked ) {
            throw new IllegalStateException (
                "Reader is already marked. After calling 'mark', 'goBackToMark' must be called before calling 'mark' again." );
        }
         */

        stateAtMark = new StateAtMark (
            currentCodePoint, currentCodePointOffset, codePointOffsetAtCurrentLineStart,
            currentCharOffset, currentLine, isAtEnd, lastColumnOfPreviousLine );
        isMarked = true;
    }

    @Override
    public void goBackToMark() throws IOException {

        checkGoBackToMarkPrecondition ( isMarked );

        assert stateAtMark != null;
        currentCodePoint = stateAtMark.currentCodePoint;
        currentCodePointOffset = stateAtMark.currentCodePointOffset;
        codePointOffsetAtCurrentLineStart = stateAtMark.codePointOffsetAtCurrentLineStart;
        currentCharOffset = stateAtMark.currentCharOffset;
        currentLine = stateAtMark.currentLine;
        isAtEnd = stateAtMark.isAtEnd;
        lastColumnOfPreviousLine = stateAtMark.lastColumnOfPreviousLine;

        stateAtMark = null;
        isMarked = false;
    }


    // Overridden methods for better performance
    // TODO add other methods for better performance

    // isAt

    @Override
    public boolean isAtString ( @NotNull String string ) throws IOException {

        if ( string.isEmpty() ) {
            throw new IllegalArgumentException ( "'string' cannot be empty." );
        }

        int endPos = currentCharOffset + string.length();
        if ( endPos > charSequenceLength ) {
            return false;
        }

        CharSequence nextString = charSequence.subSequence (
            currentCharOffset, endPos );
        // DebugUtils.writeNameValue ( "nextString", nextString );
        return CharSequence.compare ( nextString, string ) == 0;
    }
}
