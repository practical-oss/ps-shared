package dev.ps.shared.text.reader.incubating;

/*
import dev.pp.core.basics.annotations.NotNull;
import dev.pp.core.basics.annotations.Nullable;
import dev.pp.core.text.location.position.TextPositionImpl;
import dev.pp.core.text.location.position.ReaderResourcePosition;
import dev.pp.core.text.ioresource.reader.ReaderResource;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
 */

@Deprecated
public class LineColumnReader {}

/*
public class LineColumnReader extends BufferedReader {


    private record StateAtMark (
        char currentChar,
        long currentCharOffset,
        long currentLine,
        long currentColumn,
        boolean isAtEnd ) {}


    // private final @NotNull Reader reader;

    private final @Nullable ReaderResource readerResource;
    public @Nullable ReaderResource readerResource() { return readerResource; }

    private final @Nullable LineColumnReader parentReader;
    public @Nullable LineColumnReader parentReader() { return parentReader; }

    private char currentChar = 0;
    private long currentCharOffset = -1;
    private long currentLine = 1;
    private long currentColumn = 0;
    // TODO? private long currentColumn = 1;
    private boolean isAtEnd = false;
    private boolean isMarked = false;
    private @Nullable StateAtMark stateAtMark = null;


    private LineColumnReader (
        @NotNull Reader reader,
        @Nullable ReaderResource readerResource,
        @Nullable LineColumnReader parentReader ) {

        super ( reader );

        this.readerResource = readerResource;
        this.parentReader = parentReader;
    }

    public LineColumnReader (
        @NotNull ReaderResource readerResource,
        @Nullable LineColumnReader parentReader ) throws IOException {

        this ( readerResource.newReader(), readerResource, parentReader );
    }

    public LineColumnReader (
        @NotNull Reader reader,
        @Nullable LineColumnReader parentReader ) {

        this ( reader, null, parentReader );
    }

    public LineColumnReader ( @NotNull Reader reader ) {
        this ( reader, null, null );
    }


    // Current State

    public char currentChar() {
        checkIfPositionAvailable();
        return currentChar;
    }

    public @Nullable Integer currentCodePoint() {
        checkIfPositionAvailable();
        return ! Character.isSurrogate ( currentChar ) ? (int) currentChar : null;
    }

    public long currentCharOffset() {
        checkIfPositionAvailable();
        return currentCharOffset;
    }

    public long currentLine() {
        checkIfPositionAvailable();
        return currentLine;
    }

    public long currentColumn() {
        checkIfPositionAvailable();
        return currentColumn;
    }

    public boolean isAtEnd() { return isAtEnd; }

    public boolean isAtStart() { return currentCharOffset == -1 && ! isAtEnd; }

    public boolean isAtChar() { return currentCharOffset >= 0 && ! isAtEnd; }

    public @Nullable Boolean isEmptyReader() {

        if ( currentCharOffset >= 0 ) {
            return false;
        } else if ( isAtEnd ) {
            return true;
        } else {
            return null;
        }
    }

    public @NotNull TextPositionImpl currentPosition() {

        checkIfPositionAvailable();

        @Nullable ReaderResourcePosition currentPosition = currentResourcePosition();
        return currentPosition != null
            ? currentPosition
            : new TextPositionImpl ( currentLine, currentColumn, currentCodePoint(),
            parentReader != null ? parentReader.currentPosition() : null );
    }

    public @Nullable ReaderResourcePosition currentResourcePosition() {

        checkIfPositionAvailable();

        if ( readerResource != null ) {
            return new ReaderResourcePosition (
                currentLine, currentColumn, currentCodePoint(), readerResource,
                parentReader != null ? parentReader.currentPosition() : null );
        } else {
            return null;
        }
    }

    private void checkIfPositionAvailable() {

        if ( currentCharOffset == -1 ) {
            throw new RuntimeException (
                "Position is not available as long as no character has been read." );
        }
    }


    // Reader Methods

    // synchronized increases the time by 44%
    public int read() throws IOException {

        int result = super.read();
        handleOneCharRead ( result );
        return result;
    }

    @Override
    public int read ( @NotNull char[] chars ) throws IOException {
        return read ( chars, 0, chars.length );
    }

    @Override
    public int read ( @NotNull char[] chars, int offset, int length ) throws IOException {

        int numChars = super.read ( chars, offset, length );

        switch ( numChars ) {
            case -1 -> {
                isAtEnd = true;
                return -1;
            }
            case 0 -> {
                return 0;
            }
            case 1 -> {
                handleOneCharRead ( chars[offset] );
                return 1;
            }
            default -> {
                boolean readingLastLine = true;
                long startColumn = currentColumn;
                // long startColumn = currentColumn == 0 ? 1 : currentColumn;
                long columnIncrement = 0;
                // Read chars in reverse order, and update columnIncrement only when reading the last line
                int endIndex = offset + numChars - 1;
                for ( int bufferIndex = endIndex; bufferIndex >= offset; bufferIndex-- ) {
                    char c = chars[bufferIndex];
                    // if ( c == '\n' ) {
                    if ( c == '\n' && bufferIndex != endIndex ) {
                        currentLine++;
                        // startColumn = 1;
                        startColumn = 0;
                        readingLastLine = false;
                    } else {
                        if ( readingLastLine && ! Character.isHighSurrogate ( c ) ) {
                            columnIncrement++;
                        }
                    }
                }

                currentCharOffset += numChars;
                currentColumn = startColumn + columnIncrement;
                currentChar = chars[offset+numChars-1];

                return numChars;
            }
        }
    }

    private void handleOneCharRead ( int iChar ) {

        if ( iChar == -1 ) {
            isAtEnd = true;
            return;
        }

        currentCharOffset++;

        if ( currentChar == '\n' ) {
            currentLine++;
            currentColumn = 1;
        } else {
            // Surrogates are used for Unicode code points > U+FFFF
            if ( ! Character.isHighSurrogate ( currentChar ) ) {
                currentColumn++;
                // TODO
            }
        }

        currentChar = (char) iChar;
    }

    @Override
    public long skip ( long n ) throws IOException {

        // TODO check in int range
        char[] chars = new char[(int) n];
        return read ( chars );
    }

    @Override
    public boolean markSupported() { return true; }

    @Override
    public void mark ( int readAheadLimit ) throws IOException {

        if ( isMarked ) {
            throw new IllegalStateException (
                "Reader is already marked. After calling 'mark', 'reset' must be called before calling 'mark' again." );
        }

        stateAtMark = new StateAtMark (
            currentChar, currentCharOffset, currentLine, currentColumn, isAtEnd );
        super.mark ( readAheadLimit );
        isMarked = true;
    }

    @Override
    public void reset() throws IOException {

        if ( ! isMarked ) {
            throw new IllegalStateException (
                "Reader has not been marked by calling 'mark'. Therefore 'reset' cannot be called." );
        }

        super.reset();

        assert stateAtMark != null;
        // hasChar = stateAtMark.hasChar;
        currentChar = stateAtMark.currentChar;
        currentCharOffset = stateAtMark.currentCharOffset;
        currentLine = stateAtMark.currentLine;
        currentColumn = stateAtMark.currentColumn;
        isAtEnd = stateAtMark.isAtEnd;
        stateAtMark = null;

        isMarked = false;
    }

    @Override
    public boolean ready() throws IOException { return super.ready(); }

    @Override
    public void close() throws IOException { super.close(); }

    @Override
    public String toString() {
        return readerResource != null ? readerResource.toString() : super.toString();
    }


    public @NotNull String currentStateAsString() {

        return currentLine + ":" +
            currentColumn + "," +
            ( Character.isSurrogate ( currentChar ) ? '?' : currentChar );
    }
}

 */



    /*
    @Override
    public int read() throws IOException {

        if ( currentChar == '\n' ) {
            currentLine += 1;
            currentColumn = 1;
        } else {
            // Surrogates are used for Unicode code points > U+FFFF
            if ( ! Character.isHighSurrogate ( currentChar ) ) {
                currentColumn += 1;
            }
        }

        int result = reader.read();

        if ( result != -1 ) {
            currentChar = (char) result;
            hasChar = true;
        } else {
            currentChar = 0;
            hasChar = false;
        }

        return result;
    }
     */


        /*
        int count;
        for ( count = 0; count < length; count++ ) {
            int intRead = read();
            if ( intRead == -1 ) {
                break;
            }
            chars[offset+count] = (char) intRead;
        }
        return count;
         */

/*
        if ( count == -1 ) {
            currentChar = 0;
            hasChar = false;
        } else if ( count > 0 ) {
            // Update currentLine, currentColumn, and currentChar
            boolean readingLastLine = true;
            long startColumn = currentColumn;
            long columnIncrement = 0;
            // Read chars in reverse order, and update columnIncrement only when reading the last line
            for ( int bufferIndex = offset + count - 2; bufferIndex >= offset; bufferIndex-- ) {
                char c = chars[bufferIndex];
                if ( c == '\n' ) {
                    currentLine++;
                    startColumn = 1;
                    readingLastLine = false;
                } else {
                    if ( readingLastLine && ! Character.isHighSurrogate ( c ) ) {
                        columnIncrement++;
                    }
                }
            }
            currentColumn = startColumn + columnIncrement;
            currentChar = chars[offset+count-1];
        }
 */



    /*
    @Override
    public long skip ( long n ) throws IOException {

        if ( n < 0 ) {
            throw new IllegalArgumentException (
                "Invalid n " + n + ". The value must be >= 0" );
        }

        int count;
        for ( count = 0; count < n; count++ ) {
            int intRead = read();
            if ( intRead == -1 ) {
                break;
            }
        }
        return count;
    }
     */
