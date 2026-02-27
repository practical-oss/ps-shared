package dev.ps.shared.text.unicode.reader;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.text.ioresource.reader.FileReaderResource;
import dev.ps.shared.text.ioresource.reader.ReaderResource;
import dev.ps.shared.text.range.LineColumn;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class ChainableCodePointReader extends AbstractCodePointReader {


    private final @NotNull List<CodePointReader> readers;
    private @NotNull CodePointReader currentReader;
    private int currentReaderIndex = 0;
    private boolean isMarked = false;
    private int firstMarkedReaderIndex = -1;
    // private @Nullable CodePointReader pendingReaderToInsert = null;


    public ChainableCodePointReader ( @NotNull List<CodePointReader> readers ) {

        if ( readers.isEmpty() ) {
            throw new IllegalArgumentException ( "'readers' cannot be empty." );
        }

        this.readers = readers;
        this.currentReader = readers.get ( 0 );
    }

    public ChainableCodePointReader ( @NotNull CodePointReader reader ) {

        this.readers = new ArrayList<>();
        this.readers.add ( reader );
        this.currentReader = reader;
    }

    public ChainableCodePointReader ( @NotNull String string ) {
        this ( InMemoryCodePointReader.create ( string ) );
    }


    // Advance

    @Override
    public int advance() throws IOException {

        // if ( pendingReaderToInsert == null ) {
            int result = currentReader.advance();
            if ( result != -1 ) {
                return result;
            } else {
                nextReader();
                // return currentReader.advance ();
                if ( currentReader.isNotAtEnd() ) {
                    return currentReader.currentCodePoint ();
                } else {
                    return -1;
                }
            }
        /*
        } else {
            readers.add ( currentReaderIndex, pendingReaderToInsert );
            currentReader = pendingReaderToInsert;
            pendingReaderToInsert = null;
            return currentReader.currentCodePoint();
        }
         */
    }

    private void nextReader() {

        while ( currentReaderIndex < readers.size() - 1 ) {
            currentReaderIndex++;
            currentReader = readers.get ( currentReaderIndex );
            if ( currentReader.isNotAtEnd() ) {
                break;
            }
        }
    }


    // Insert

    public void insertReader ( @NotNull CodePointReader reader ) {

        if ( isMarked ) {
            throw new IllegalStateException (
                "Insert operations are not allowed while the chained reader is marked." );
        }

        if ( reader.isNotAtEnd() ) {
            // pendingReaderToInsert = reader;
            readers.add ( currentReaderIndex, reader );
            currentReader = reader;
        }
    }

    public void insertReaderResource ( @NotNull ReaderResource readerResource ) throws IOException {
        insertReader ( new InMemoryCodePointReader ( readerResource ) );
    }

    public void insertString ( @NotNull String string ) {
        // insertReaderResource ( new StringReaderResource ( string ) );
        insertReader ( InMemoryCodePointReader.create ( string ) );
    }

    public void insertFile ( @NotNull Path filePath ) throws IOException {
        insertReaderResource ( new FileReaderResource ( filePath ) );
    }


    // Append

    public void appendReader ( @NotNull CodePointReader reader ) {
        readers.add ( reader );
    }

    public void appendReaderResource ( @NotNull ReaderResource readerResource ) throws IOException {
        appendReader ( new InMemoryCodePointReader ( readerResource ) );
    }

    public void appendString ( @NotNull String string ) {
        // appendReaderResource ( new StringReaderResource ( string ) );
        appendReader ( InMemoryCodePointReader.create ( string ) );
    }

    public void appendFile ( @NotNull Path filePath ) throws IOException {
        appendReaderResource ( new FileReaderResource ( filePath ) );
    }

    // Mark Operations

    @Override
    public boolean isMarkSupported() {

        for ( int i = currentReaderIndex; i < readers.size(); i++ ) {
            if ( ! readers.get ( i ).isMarkSupported() ) {
                return false;
            }
        }
        return true;
    }

    @Override
    public void setMark ( int readAheadLimit ) throws IOException {

        for ( int i = currentReaderIndex; i < readers.size(); i++ ) {
            readers.get ( i ).setMark ( readAheadLimit );
        }
        isMarked = true;
        firstMarkedReaderIndex = currentReaderIndex;
    }

    @Override
    public void goBackToMark() throws IOException {

        checkGoBackToMarkPrecondition ( isMarked );

        for ( int i = firstMarkedReaderIndex; i < readers.size(); i++ ) {
            readers.get ( i ).goBackToMark();
        }
        currentReaderIndex = firstMarkedReaderIndex;
        currentReader = readers.get ( currentReaderIndex );
        isMarked = false;
        firstMarkedReaderIndex = -1;
    }


    // Current State

    @Override
    public boolean isAtEnd() {

        for ( int i = currentReaderIndex; i < readers.size(); i++ ) {
            if ( readers.get ( i ).isNotAtEnd() ) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean isNotAtEnd() {
        return ! isAtEnd();
    }

    @Override
    public @Nullable ReaderResource currentResource() {
        return currentReader.currentResource();
    }

    @Override
    public int currentCodePoint() {
        return currentReader.currentCodePoint();
    }

    @Override
    public long currentOffset () {
        return currentReader.currentOffset();
    }

    @Override
    public long currentPosition() {
        return currentReader.currentPosition();
    }

    @Override
    public long currentLine() {
        return currentReader.currentLine();
    }

    @Override
    public long currentColumn() {
        return currentReader.currentColumn();
    }

    @Override
    public @Nullable Long previousLine() {
        return currentReader.previousLine();
    }

    @Override
    public @Nullable Long previousColumn() {
        return currentReader.previousColumn();
    }

    @Override
    public @Nullable LineColumn previousLineColumn() {
        return currentReader.previousLineColumn();
    }
}
