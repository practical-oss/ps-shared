package dev.ps.shared.text.reader.stack;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.basics.utilities.character.CharPredicate;
import dev.ps.shared.text.range.TextPosition;
import dev.ps.shared.text.ioresource.reader.ReaderResource;
import dev.ps.shared.text.utilities.file.TextFileReaderUtil;
import dev.ps.shared.text.reader.AbstractCharReader;
import dev.ps.shared.text.reader.CharReader;
import dev.ps.shared.text.reader.CharReaderImpl;
import dev.ps.shared.text.range.TextPositionImpl;
import dev.ps.shared.text.ioresource.reader.FileReaderResource;
import dev.ps.shared.text.ioresource.reader.StringReaderResource;
import dev.ps.shared.basics.utilities.string.StringConstants;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.nio.file.Path;
import java.util.Stack;


public class CharReaderWithInsertsImpl extends AbstractCharReader implements CharReaderWithInserts {


    private final @NotNull Stack<CharReader> readers;
    private @NotNull CharReader currentReader;


    // Constructors

    public CharReaderWithInsertsImpl ( @NotNull CharReader initialReader ) {

        this.readers = new Stack<>();
        insert ( initialReader );
    }

    /*
    public static @NotNull CharReaderWithInsertsImpl createAndAdvance (
        @NotNull Reader reader,
        @Nullable ReaderResource resource,
        @Nullable Integer currentLineNumber,
        @Nullable Integer currentColumnNumber ) throws IOException {

        CharReader charReader = CharReaderImpl.createAndAdvance (
            reader, resource, currentLineNumber, currentColumnNumber );
        return new CharReaderWithInsertsImpl ( charReader );
    }
     */

    public static @NotNull CharReaderWithInsertsImpl createAndAdvance (
        @NotNull Reader reader,
        @Nullable ReaderResource resource ) throws IOException {

        // return createAndAdvance ( reader, resource );
        CharReader charReader = CharReaderImpl.createAndAdvance (
            reader, resource );
        return new CharReaderWithInsertsImpl ( charReader );
    }


    // Insert

    @Override
    public void insert ( @NotNull CharReader reader ) {

        readers.push ( reader );
        currentReader = reader;
    }

    @Override
    public void insert ( @NotNull Path filePath ) throws IOException {

        // TODO fileReader must be closed later
        Reader fileReader = TextFileReaderUtil.createUTF8FileReader ( filePath );
//        CharReader charReader = new CharReaderImpl ( fileReader, new File_TextResource ( filePath ), null, null );
        CharReader charReader = CharReaderImpl.createAndAdvance ( fileReader, new FileReaderResource ( filePath ), null, null );
        insert ( charReader );
    }

    @Override
    public void insert ( @NotNull String string, @NotNull ReaderResource textResource ) {

        // TODO stringReader must be closed later
        StringReader stringReader = new StringReader ( string );
        try {
//            CharReader charReader = new CharReaderImpl ( stringReader, new String_TextResource ( string ), null, null );
            CharReader charReader = CharReaderImpl.createAndAdvance ( stringReader, textResource, null, null );
            insert ( charReader );
        } catch ( IOException e ) {
            throw new RuntimeException ( e );
        }
    }

    @Override
    public void insert ( @NotNull String string ) {
        insert ( string, new StringReaderResource ( string ) );
    }


    // Current State

    @Override
    public @Nullable ReaderResource currentResource() { return currentReader.currentResource(); }

    @Override
    public @NotNull TextPosition currentPosition() {

        if ( readers.isEmpty() ) {
            return currentReader.currentPosition();
        } else {
            TextPosition result = null;
            for ( CharReader reader : readers ) {
                ReaderResource resource = reader.currentResource();
                if ( resource != null ) {
                    TextPositionImpl readerResult = null;
                    if ( result instanceof TextPositionImpl rrp ) {
                        readerResult = rrp;
                    }
                    result = new TextPositionImpl (
                        resource, reader.currentLineNumber(), reader.currentColumnNumber(),
                        reader.currentChar(), readerResult );
                } else {
                    /*
                    result = new TextPositionImpl (
                        reader.currentLineNumber(), reader.currentColumnNumber(),
                        reader.currentChar() );
                     */
                    throw new RuntimeException ( "readerResource == null no more supported in CharReaderWithInsertsImpl" );
                }
            }
            return result;
        }
    }

    @Override
    public int currentLineNumber() { return currentReader.currentLineNumber(); }

    @Override
    public int currentColumnNumber() { return currentReader.currentColumnNumber(); }

    @Override
    public long currentCodePointOffset() { return currentReader.currentCodePointOffset(); }

    @Override
    public char currentChar() { return currentReader.currentChar(); }


    // Advance

    @Override
    public boolean advance() throws IOException {

        currentReader.advance();

        while ( true ) {

            if ( currentReader.isNotAtEnd() ) {
//                this.hasChar = true;
//                this.currentChar = currentReader.currentChar();
                return true;
            }

            readers.pop();

            if ( readers.empty() ) {
//                this.hasChar = false;
//                this.currentChar = 0;
                return false;
            }

            currentReader = readers.peek();
        }
    }


    // IsAt

    // TODO does not work if part of the end of the string is on stacked reader
    // can be fixed after 'mark' functions are fixed (see comment below)
    @Override
    public boolean isAtString ( @NotNull String s ) throws IOException { return currentReader.isAtString ( s ); }

    @Override
    public boolean isAtEnd() { return currentReader.isAtEnd(); }

    @Override
    public boolean isNotAtEnd() { return currentReader.isNotAtEnd(); }


    /*
        TODO !!!
        The following mark and peek functions do not work correctly if the current reader is finished
        and more non-finished readers are on the stack.
        Instead of delegating to currentReader, these functions should have their own implementation that considers
        all readers on the stack
    */

    // Read-ahead

    @Override
    public void setMark ( int readAheadLimit ) { currentReader.setMark ( readAheadLimit ); }

    @Override
    public void removeMark() { currentReader.removeMark(); }

    @Override
    public void goBackToMark() { currentReader.goBackToMark(); }


    // Peek

    @Override
    public @Nullable Character peekNextChar() throws IOException {
        return currentReader.peekNextChar(); }

    @Override
    public boolean isNextChar ( char c ) throws IOException {
        return currentReader.isNextChar ( c ); }

    @Override
    public @Nullable String peekNextMaxNChars ( int n ) throws IOException {
        return currentReader.peekNextMaxNChars ( n ); }

    @Override
    public @Nullable Character peekCharAfterRequired (
        @NotNull CharPredicate predicate, int lookAhead ) throws IOException {

        return currentReader.peekCharAfterRequired ( predicate, lookAhead );
    }

    @Override
    public @Nullable Character peekCharAfterOptional (
        @NotNull CharPredicate predicate, int lookAhead ) throws IOException {

        return currentReader.peekCharAfterOptional ( predicate, lookAhead );
    }


    // Debugging

    @Override
    public @NotNull String stateToString() {

        StringBuilder sb = new StringBuilder();

        sb.append ( "Readers on stack: " );
        sb.append ( readers.size() );
        sb.append ( StringConstants.OS_LINE_BREAK );

        int i = 1;
        for ( CharReader reader : readers ) {
            sb.append ( "#" + i + ": " + reader.stateToString() );
            sb.append ( StringConstants.OS_LINE_BREAK );
            i++;
        }
        sb.append ( "current reader: " );
        sb.append ( currentReader.stateToString() );

        return sb.toString();
    }


    @Override
    public String toString() { return currentReader.toString(); }
}
