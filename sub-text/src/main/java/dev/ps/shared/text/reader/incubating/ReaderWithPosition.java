package dev.ps.shared.text.reader.incubating;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.text.ioresource.reader.ReaderResource;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.util.stream.Stream;

public class ReaderWithPosition extends BufferedReader {


    private record StateAtMark (
        char currentChar,
        long currentCharPosition,
        boolean isAtEnd ) {}


    private char currentChar = 0;
    public char currentChar() { return currentChar; }

    private long currentCharPosition = -1;
    public long currentCharPosition() { return currentCharPosition; }

    private boolean isAtEnd = false;
    public boolean isAtEnd() { return isAtEnd; }

    /* TODO
        needed?
        @Nullable or @NotNull
        ReaderResource or IOResource
     */
    private final @NotNull ReaderResource readerResource;
    public @NotNull ReaderResource readerResource() { return readerResource; }

    // TODO needed?
    private final @Nullable ReaderWithPosition parentReader;
    public @Nullable ReaderWithPosition parentReader() { return parentReader; }

    private boolean isMarked = false;

    private @Nullable StateAtMark stateAtMark = null;


    private ReaderWithPosition (
        @NotNull Reader reader,
        @NotNull ReaderResource readerResource,
        @Nullable ReaderWithPosition parentReader ) {

        super ( reader );
        this.readerResource = readerResource;
        this.parentReader = parentReader;
    }

    public ReaderWithPosition (
        @NotNull ReaderResource readerResource,
        @Nullable ReaderWithPosition parentReader ) throws IOException {

        this ( readerResource.newReader(), readerResource, parentReader );
    }

    public ReaderWithPosition (
        @NotNull ReaderResource readerResource ) throws IOException {

        this ( readerResource, null );
    }

    /* TODO needed?
    public BufferedReaderWithPosition (
        @NotNull Supplier<Reader> newReaderSupplier ) throws IOException {

        this ( new UnspecifiedReaderResource ( newReaderSupplier ), null );
    }
     */

    /*
    public BufferedReaderWithPosition (
        @NotNull Reader reader,
        @Nullable BufferedReaderWithPosition parentReader ) {

        this ( reader, null, parentReader );
    }

    public BufferedReaderWithPosition ( @NotNull Reader reader ) {
        this ( reader, null, null );
    }
     */


    // Current State

    /*
    public @Nullable Integer currentCodePoint() {
        checkIfPositionAvailable();
        return ! Character.isSurrogate ( currentChar ) ? (int) currentChar : null;
    }
     */

    public boolean isAtStart() { return currentCharPosition == -1 && ! isAtEnd; }

    public boolean isAtChar() { return currentCharPosition >= 0 && ! isAtEnd; }

    public @Nullable Boolean isEmptyReader() {

        if ( currentCharPosition >= 0 ) {
            return false;
        } else if ( isAtEnd ) {
            return true;
        } else {
            return null;
        }
    }

    /*
    public @NotNull ReaderResourcePosition currentPosition() {
        return new ReaderResourcePosition ( readerResource, currentCharPosition );
    }
     */

    /* TODO
    public @NotNull TextPosition currentPosition() {

        checkIfPositionAvailable();

        @Nullable TextResourcePosition currentPosition = currentResourcePosition();
        return currentPosition != null
            ? currentPosition
            : new TextPosition ( currentLine, currentColumn, currentCodePoint(),
            parentReader != null ? parentReader.currentPosition() : null );
    }

    public @Nullable TextResourcePosition currentResourcePosition() {

        checkIfPositionAvailable();

        if ( readerResource != null ) {
            return new TextResourcePosition (
                currentLine, currentColumn, currentCodePoint(), readerResource,
                parentReader != null ? parentReader.currentPosition() : null );
        } else {
            return null;
        }
    }

    private void checkIfPositionAvailable() {

        if ( currentCharPosition == -1 ) {
            throw new RuntimeException (
                "Position is not available as long as no character has been read." );
        }
    }
     */


    // Reader Methods

    // synchronized increases the time by 44%
    @Override
    public int read() throws IOException {

        int result = super.read();
        handleOneCharRead ( result );
        return result;
    }

    /*
    @Override
    public int read ( @NotNull char[] chars ) throws IOException {
        return read ( chars, 0, chars.length );
    }

    @Override
    public int read ( CharBuffer target ) throws IOException {
    }
     */

    @Override
    public int read ( @NotNull char[] chars, int offset, int length ) throws IOException {

        int numCharsRead = super.read ( chars, offset, length );

        switch ( numCharsRead ) {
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
                currentChar = chars[offset+numCharsRead-1];
                currentCharPosition += numCharsRead;
                return numCharsRead;
            }
        }
    }

    private void handleOneCharRead ( int iChar ) {

        if ( iChar == -1 ) {
            isAtEnd = true;
            return;
        }

        currentChar = (char) iChar;
        currentCharPosition++;
    }

    @Override
    public long skip ( long n ) throws IOException {

        // TODO write better implementation to eliminate this restriction
        if ( n > Integer.MAX_VALUE ) {
            throw new IllegalArgumentException ( "'n' (" + n + ") cannot be greater than " + Integer.MAX_VALUE );
        }

        char[] chars = new char[(int) n];
        return read ( chars );
    }

    @Override
    public boolean markSupported() { return super.markSupported(); }

    @Override
    public void mark ( int readAheadLimit ) throws IOException {

        if ( isMarked ) {
            throw new IllegalStateException (
                "Reader is already marked. After calling 'mark', 'reset' must be called before calling 'mark' again." );
        }

        stateAtMark = new StateAtMark (
            currentChar, currentCharPosition, isAtEnd );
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
        currentChar = stateAtMark.currentChar;
        currentCharPosition = stateAtMark.currentCharPosition;
        isAtEnd = stateAtMark.isAtEnd;
        stateAtMark = null;

        isMarked = false;
    }

    @Override
    public boolean ready() throws IOException { return super.ready(); }

    @Override
    public void close() throws IOException { super.close(); }


    // BufferedReader Methods

    @Override
    public @Nullable String readLine() throws IOException {

        /*
            Javadoc of BufferedReader:
            A String containing the contents of the line,
            NOT INCLUDING any line-termination characters,
            or null if the end of the stream has been reached without reading any characters
         */

        /* TODO adapt currentChar and currentCharPosition
        String result = super.readLine();
        return result;
         */
        throw new RuntimeException ( "Not yet implemented." );
    }

    @Override
    public Stream<String> lines() {

        /*
            Javadoc of BufferedReader:
            The reader must not be operated on during the execution
            of the terminal stream operation. Otherwise, the result of the
            terminal stream operation is undefined.
            After execution of the terminal stream operation there are
            no guarantees that the reader will be at a specific position
            from which to read the next character or line.
         */
        // throw new RuntimeException ( "Not yet implemented." );
        return super.lines();
    }


    @Override
    public @NotNull String toString() {
        // return readerResource != null ? readerResource.toString() : super.toString();
        return readerResource.toString();
    }
}
