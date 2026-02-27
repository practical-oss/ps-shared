package dev.ps.shared.text.unicode.reader;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.text.ioresource.reader.ReaderResource;
import dev.ps.shared.text.range.LineColumn;

import java.io.IOException;
import java.io.Reader;

/**
 * An implementation of CodePointReader that reads code points from a
 * Reader.
 * Memory-efficient, but not as time-efficient as BasicCodePointReaderImpl
 * (especially for medium/large data, typically > 1MB)
 */
public class StreamingCodePointReader extends AbstractCodePointReader {

    private record StateAtMark (
        int currentCodePoint,
        long currentCodePointOffset,
        long codePointOffsetAtCurrentLineStart,
        long currentLine,
        boolean isAtEnd,
        long lastColumnOfPreviousLine ) {}


    // Final Properties

    private final @NotNull Reader reader;

    private final @Nullable ReaderResource readerResource;
    @Override
    public @Nullable ReaderResource currentResource() { return readerResource; }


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


    public StreamingCodePointReader (
        @NotNull Reader reader,
        @Nullable ReaderResource readerResource ) throws IOException {

        this.reader = reader;
        this.readerResource = readerResource;
        advance();
    }

    public StreamingCodePointReader ( @NotNull Reader reader ) throws IOException {
        this ( reader, null );
    }


    @Override
    public int advance() throws IOException {

        int highInt = reader.read();
        if ( highInt == -1 ) {
            if ( ! isAtEnd ) {
                currentCodePoint = -1;
                currentCodePointOffset++;
                // TODO? currentColumn++;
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

        char highChar = (char) highInt;

        if ( ! Character.isHighSurrogate ( highChar ) ) {
            currentCodePoint = highInt;

        } else {
            int lowInt = reader.read();
            char lowChar = (char) lowInt;
            assert lowInt != -1 && Character.isLowSurrogate ( lowChar ) :
                "Expecting low surrogate char after high surrogate char";
            currentCodePoint = Character.toCodePoint ( highChar, lowChar );
        }

        // currentCodePointOffset++;
        return currentCodePoint;
    }

    @Override
    public boolean isMarkSupported() { return reader.markSupported(); }

    @Override
    public void setMark ( int readAheadLimit ) throws IOException {

        /*
        if ( isMarked ) {
            throw new IllegalStateException (
                "Reader is already marked. After calling 'mark', 'goBackToMark' must be called before calling 'mark' again." );
        }
         */

        stateAtMark = new StateAtMark ( currentCodePoint, currentCodePointOffset,
            codePointOffsetAtCurrentLineStart, currentLine, isAtEnd, lastColumnOfPreviousLine );
        reader.mark ( readAheadLimit );
        isMarked = true;
    }

    @Override
    public void goBackToMark() throws IOException {

        checkGoBackToMarkPrecondition ( isMarked );

        reader.reset();

        assert stateAtMark != null;
        currentCodePoint = stateAtMark.currentCodePoint;
        currentCodePointOffset = stateAtMark.currentCodePointOffset;
        codePointOffsetAtCurrentLineStart = stateAtMark.codePointOffsetAtCurrentLineStart;
        currentLine = stateAtMark.currentLine;
        isAtEnd = stateAtMark.isAtEnd;
        lastColumnOfPreviousLine = stateAtMark.lastColumnOfPreviousLine;

        stateAtMark = null;
        isMarked = false;
    }
}
