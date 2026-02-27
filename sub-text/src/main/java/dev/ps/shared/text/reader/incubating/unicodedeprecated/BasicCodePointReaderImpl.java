package dev.ps.shared.text.reader.incubating.unicodedeprecated;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.text.ioresource.reader.ReaderResource;

import java.io.IOException;

/**
 * An implementation of BasicCodePointReader that loads all characters into
 * a CharSequence, and then uses the CharSequence to read code points.
 * Time-efficient (especially for medium/large data, typically > 1MB),
 * but not memory-efficient, because all data are loaded into memory
 */
@Deprecated
public class BasicCodePointReaderImpl implements BasicCodePointReader {


    private record StateAtMark (
        int currentCodePoint,
        long currentCodePointPosition,
        int currentCharPosition,
        boolean isAtEnd ) {}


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

    private final @NotNull CharSequence charSequence;
    private int currentCharPosition = -1;
    private final int charSequenceLength;
    private boolean isMarked = false;
    private @Nullable StateAtMark stateAtMark = null;


    public BasicCodePointReaderImpl (
        @NotNull ReaderResource readerResource ) throws IOException {

        this.readerResource = readerResource;
        CharSequence charSequence = readerResource.readAll();
        this.charSequence = charSequence != null ? charSequence : "";
        this.charSequenceLength = this.charSequence.length();

        advance();
    }


    @Override
    public int advance() throws IOException {

        if ( currentCharPosition >= charSequenceLength - 1 ) {
            if ( ! isAtEnd ) {
                currentCodePoint = -1;
                currentCharPosition++;
                currentCodePointPosition++;
                // TODO? currentColumn++;
                isAtEnd = true;
            }
            return -1; // End of stream
        }

        currentCharPosition++;
        char highChar = charSequence.charAt ( currentCharPosition );

        if ( ! Character.isHighSurrogate ( highChar ) ) {
            currentCodePoint = highChar;

        } else {
            currentCharPosition++;
            char lowChar = charSequence.charAt ( currentCharPosition );
            assert Character.isLowSurrogate ( lowChar ) :
                "Expecting low surrogate char after high surrogate char";;
            currentCodePoint = Character.toCodePoint ( highChar, lowChar );
        }

        currentCodePointPosition++;
        return currentCodePoint;
    }

    @Override
    public boolean isMarkSupported() { return true; }

    @Override
    public void mark ( int readAheadLimit ) throws IOException {

        if ( isMarked ) {
            throw new IllegalStateException (
                "Reader is already marked. After calling 'mark', 'goBackToMark' must be called before calling 'mark' again." );
        }

        stateAtMark = new StateAtMark (
            currentCodePoint, currentCodePointPosition, currentCharPosition, isAtEnd );
        isMarked = true;
    }

    @Override
    public void goBackToMark() throws IOException {

        if ( ! isMarked ) {
            throw new IllegalStateException (
                "Reader has not been marked by calling 'mark'. Therefore 'goBackToMark' cannot be called." );
        }

        assert stateAtMark != null;
        currentCodePoint = stateAtMark.currentCodePoint;
        currentCodePointPosition = stateAtMark.currentCodePointPosition;
        currentCharPosition = stateAtMark.currentCharPosition;
        isAtEnd = stateAtMark.isAtEnd;
        stateAtMark = null;

        isMarked = false;
    }
}
