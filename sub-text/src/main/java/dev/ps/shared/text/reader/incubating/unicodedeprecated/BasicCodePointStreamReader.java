package dev.ps.shared.text.reader.incubating.unicodedeprecated;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.text.ioresource.reader.ReaderResource;

import java.io.IOException;
import java.io.Reader;

/**
 * An implementation of BasicCodePointReader that reads code points from a
 * Reader.
 * Memory-efficient, but not as time-efficient as BasicCodePointReaderImpl
 * (especially for medium/large data, typically > 1MB)
 */
@Deprecated
public class BasicCodePointStreamReader implements BasicCodePointReader {


    private record StateAtMark (
        int currentCodePoint,
        long currentCodePointPosition,
        boolean isAtEnd ) {}


    private final Reader reader;

    private int currentCodePoint = -1;
    @Override
    public int currentCodePoint() { return currentCodePoint; }

    private long currentCodePointPosition = -1;
    @Override
    public long currentCodePointPosition() { return currentCodePointPosition; }

    private boolean isAtEnd = false;
    @Override
    public boolean isAtEnd() { return isAtEnd; }
    @Override
    public boolean isNotAtEnd() { return ! isAtEnd; }

    private final @NotNull ReaderResource readerResource;
    @Override
    public @NotNull ReaderResource readerResource() { return readerResource; }

    /* TODO needed?
    private final @Nullable ReaderResourcePosition parentPosition;
    public @Nullable ReaderWithPosition parentReader() { return parentReader; }
     */

    private boolean isMarked = false;

    private @Nullable StateAtMark stateAtMark = null;


    public BasicCodePointStreamReader (
        @NotNull Reader reader,
        @NotNull ReaderResource readerResource ) throws IOException {

        this.reader = reader;
        this.readerResource = readerResource;
        advance();
    }


    @Override
    public int advance() throws IOException {

        int highInt = reader.read();
        if ( highInt == -1 ) {
            if ( ! isAtEnd ) {
                currentCodePoint = -1;
                currentCodePointPosition++;
                // TODO? currentColumn++;
                isAtEnd = true;
            }
            return -1; // End of stream
        }

        /* TODO?
        if ( currentCodePoint == '\n' ) {
            currentLine++;
            currentColumn = 1;
        } else {
            currentColumn++;
        }
         */

        char highChar = (char) highInt;

        if ( ! Character.isHighSurrogate ( highChar ) ) {
            currentCodePoint = highInt;

        } else {
            int lowInt = reader.read();
            char lowChar = (char) lowInt;
            assert lowInt != -1 && Character.isLowSurrogate ( lowChar ) :
                "Expecting low surrogate char after high surrogate char";;
            currentCodePoint = Character.toCodePoint ( highChar, lowChar );
        }

        currentCodePointPosition++;
        return currentCodePoint;
    }

    @Override
    public boolean isMarkSupported() { return reader.markSupported(); }

    @Override
    public void mark ( int readAheadLimit ) throws IOException {

        if ( isMarked ) {
            throw new IllegalStateException (
                "Reader is already marked. After calling 'mark', 'goBackToMark' must be called before calling 'mark' again." );
        }

        stateAtMark = new StateAtMark (
            currentCodePoint, currentCodePointPosition, isAtEnd );
        reader.mark ( readAheadLimit );
        isMarked = true;
    }

    @Override
    public void goBackToMark() throws IOException {

        if ( ! isMarked ) {
            throw new IllegalStateException (
                "Reader has not been marked by calling 'mark'. Therefore 'goBackToMark' cannot be called." );
        }

        reader.reset();

        assert stateAtMark != null;
        currentCodePoint = stateAtMark.currentCodePoint;
        currentCodePointPosition = stateAtMark.currentCodePointPosition;
        isAtEnd = stateAtMark.isAtEnd;
        stateAtMark = null;

        isMarked = false;
    }
}
