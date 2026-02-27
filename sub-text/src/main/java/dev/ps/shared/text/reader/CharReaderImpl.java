package dev.ps.shared.text.reader;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.basics.utilities.character.CharPredicate;
import dev.ps.shared.text.ioresource.IOResource;
import dev.ps.shared.text.range.TextPosition;
import dev.ps.shared.text.ioresource.reader.ReaderResource;
import dev.ps.shared.text.range.TextPositionImpl;

import java.io.*;

public class CharReaderImpl extends AbstractCharReader implements CharReader {


    private final @NotNull Reader reader;

    private boolean hasChar;
    private char currentChar;

    private final @Nullable ReaderResource readerResource;
    private int currentLineNumber;
    private int currentColumnNumber;
    private long currentCodePointOffset;


    private boolean hasNextAtMark;
    private char nextCharAtMark;
    private int nextLineNumberAtMark;
    private int nextColumnNumberAtMark;
    private long nextCodePointOffsetAtMark;

    private boolean isMarked;


    // Constructors

    private CharReaderImpl (
        @NotNull Reader reader,
        @Nullable ReaderResource readerResource,
        @Nullable Integer currentLineNumber,
        @Nullable Integer currentColumnNumber ) {

        if ( currentLineNumber != null && currentLineNumber == 0 ) {
            throw new IllegalArgumentException ( "currentLineNumber cannot be 0. It must be null or >= 1" );
        }
        if ( currentColumnNumber != null && currentColumnNumber == 0 ) {
            throw new IllegalArgumentException ( "currentColumnNumber cannot be 0. It must be null or >= 1" );
        }

        Reader readerWithMarkSupport = reader.markSupported() ? reader : new BufferedReader ( reader );
        assert readerWithMarkSupport.markSupported();
        this.reader = readerWithMarkSupport;

        this.hasChar = false;
        this.currentChar = 0;

        this.readerResource = readerResource;
        this.currentLineNumber = currentLineNumber == null ? 1 : currentLineNumber;
        this.currentColumnNumber = currentColumnNumber == null ? 0 : currentColumnNumber - 1;
        this.currentCodePointOffset = -1;

        this.isMarked = false;
    }

    @Deprecated
    public static @NotNull CharReaderImpl createAndAdvance (
        @NotNull Reader reader,
        @Nullable IOResource resource,
        @Nullable Integer currentLineNumber,
        @Nullable Integer currentColumnNumber ) throws IOException {

        return createAndAdvance ( reader, (ReaderResource) resource, currentLineNumber, currentColumnNumber );
    }

    public static @NotNull CharReaderImpl createAndAdvance (
        @NotNull Reader reader,
        @Nullable ReaderResource readerResource,
        @Nullable Integer currentLineNumber,
        @Nullable Integer currentColumnNumber ) throws IOException {

        CharReaderImpl result = new CharReaderImpl ( reader, readerResource, currentLineNumber, currentColumnNumber );
        result.advance();
        return result;
    }

    public static @NotNull CharReaderImpl createAndAdvance (
        @NotNull Reader reader,
        @NotNull ReaderResource readerResource ) throws IOException {

        return createAndAdvance ( reader, readerResource, null, null );
    }

    /*
    public static @NotNull CharReaderImpl createAndAdvance (
        @NotNull Reader reader ) throws IOException {

        return createAndAdvance ( reader, null, null, null );
    }
     */


    // Current State

    @Override
    public @Nullable ReaderResource currentResource() { return readerResource; }

    @Override
    public @NotNull TextPosition currentPosition() {

        if ( readerResource != null ) {
            return new TextPositionImpl (
                readerResource, currentLineNumber, currentColumnNumber,
                Character.isSurrogate ( currentChar ) ? null : (int) currentChar,
                null );
        } else {
            // return new TextPositionImpl ( currentLineNumber, currentColumnNumber, currentChar );
            throw new RuntimeException ( "readerResource == null no more supported in CharReaderImpl" );
        }
    }

    @Override
    public int currentLineNumber() { return currentLineNumber; }

    @Override
    public int currentColumnNumber() { return currentColumnNumber; }

    @Override
    public long currentCodePointOffset() { return currentCodePointOffset; }

    @Override
    public char currentChar() { return currentChar; }


    // Advance

    @Override
    public boolean advance() throws IOException {

        if ( currentChar == '\n' ) {
            currentLineNumber++;
            currentColumnNumber = 1;
            currentCodePointOffset++;

        } else {
            // Surrogates are used for Unicode code points > U+FFFF
            if ( ! Character.isHighSurrogate ( currentChar ) ) {
                currentColumnNumber++;
                currentCodePointOffset++;
            }
        }

        int nextInt = reader.read();
        if ( nextInt == -1 ) {
            hasChar = false;
            currentChar = 0;
            return false;
        } else {
            hasChar = true;
            currentChar = (char) nextInt;
            return true;
        }
    }


    // IsAt

    @Override
    public boolean isAtString ( @NotNull String s ) throws IOException {

        // fast return if current character doesn't match
        if ( currentChar != s.charAt ( 0 ) ) return false;

        setMark ( s.length() );

        boolean result = true;
        for ( int i = 1; i < s.length(); i++ ) {

            int nextInt = reader.read();

            if ( nextInt == -1 ) {
                result = false;
                break;
            }

            if ( (char) nextInt != s.charAt ( i ) ) {
                result = false;
                break;
            }
        }

        goBackToMark();

        return result;
    }

    @Override
    public boolean isAtEnd() {
        return ! hasChar;
    }

    @Override
    public boolean isNotAtEnd() {
        return hasChar;
    }


    // Read-ahead

    @Override
    public void setMark ( int readAheadLimit ) {

        if ( isMarked ) {
            throw new RuntimeException (
                "Reader is marked already. After calling 'setMark', either 'removeMark' or 'goBackToMark' must be called before calling 'setMark' again." );
        }

        hasNextAtMark = hasChar;
        nextCharAtMark = currentChar;
        nextLineNumberAtMark = currentLineNumber;
        nextColumnNumberAtMark = currentColumnNumber;
        nextCodePointOffsetAtMark = currentCodePointOffset;

        try {
            reader.mark ( readAheadLimit );
            isMarked = true;
        } catch ( IOException e ) {
            // should never happen because markSupported() is ensured in constructor
            throw new RuntimeException ( e );
        }
    }

    @Override
    public void removeMark() {

        if ( ! isMarked ) {
            throw new RuntimeException (
                "Reader is not marked. Therefore 'removeMark' cannot be called." );
        }

        isMarked = false;
    }

    @Override
    public void goBackToMark() {

        if ( ! isMarked ) {
            throw new RuntimeException (
                "Reader is not marked. Therefore 'goBackToMark' cannot be called." );
        }

        try {
            reader.reset();
            isMarked = false;
        } catch ( IOException e ) {
            // should never happen because markSupported() is ensured in constructor
            throw new RuntimeException ( e );
        }

        hasChar = hasNextAtMark;
        currentChar = nextCharAtMark;
        currentLineNumber = nextLineNumberAtMark;
        currentColumnNumber = nextColumnNumberAtMark;
        currentCodePointOffset = nextCodePointOffsetAtMark;
    }


    // Peek

    @Override
    public @Nullable Character peekNextChar() throws IOException {

        // assert checkHasChar();
        if ( ! hasChar ) return null;

        setMark ( 1 );
        int peekedInt = reader.read();
        goBackToMark();

        if ( peekedInt == -1 ) {
            return null;
        } else {
            return (char) peekedInt;
        }
    }

    @Override
    public boolean isNextChar ( char c ) throws IOException {

        Character next = peekNextChar();
        if ( next != null ) {
            return next == c;
        } else {
            return false;
        }
    }

    @Override
    public @Nullable String peekNextMaxNChars ( int n ) throws IOException {

        assert n > 0;

        if ( ! hasChar ) return null;

        setMark ( n + 1 );
        advance();
        String result = readMaxNChars ( n );
        goBackToMark();
        return result;
    }

    @Override
    public @Nullable Character peekCharAfterRequired ( @NotNull CharPredicate predicate, int lookAhead ) throws IOException {
        return peekCharAfter ( predicate, lookAhead, true );
    }

    @Override
    public @Nullable Character peekCharAfterOptional ( @NotNull CharPredicate predicate, int lookAhead ) throws IOException {
        return peekCharAfter ( predicate, lookAhead, false );
    }

    private @Nullable Character peekCharAfter (
        @NotNull CharPredicate predicate, int lookAhead, boolean required ) throws IOException {

        if ( required ) {
            if ( ! predicate.accept ( currentChar ) ) return null;
        }

        setMark ( lookAhead );
        skipWhile ( predicate );
        Character result = hasChar ? currentChar : null;
        goBackToMark();

        return result;
    }

/*
    public @NotNull String peekCurrentString ( int length ) throws IOException {
        if ( length <= 0 ) throw new IllegalArgumentException ( "length cannot be <= 0, but is " + length + "." );

        StringBuilder sb = new StringBuilder();
        sb.append ( previousChar );
        if ( length == 1 || ! hasNext ) return sb.toString();

        sb.append ( nextChar );
        if ( length == 2 ) return sb.toString();

        setMark ( length );
        for ( int i = 3; i <= length; i++ ) {
            int peekedInt = reader.read();
            if ( peekedInt == -1 ) break;
            sb.append ( (char) peekedInt );
        }
        goBackToMark();

        return sb.toString();
    }

*/

    // Debugging

    public @NotNull String stateToString() {

        StringBuilder sb = new StringBuilder();

        sb.append ( "at " );
        sb.append ( currentChar );
        sb.append ( " (" );
        sb.append ( currentLineNumber );
        sb.append ( "," );
        sb.append ( currentColumnNumber );
        sb.append ( ")" );

        return sb.toString();
    }


    @Override
    public String toString() { return readerResource == null ? "CharReader" : readerResource.toString(); }
}
