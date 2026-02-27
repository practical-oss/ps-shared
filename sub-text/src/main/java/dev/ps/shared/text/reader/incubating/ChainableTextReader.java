package dev.ps.shared.text.reader.incubating;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.basics.utilities.URLUtils;
import dev.ps.shared.text.utilities.file.TextFileReaderUtil;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.net.URL;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ChainableTextReader extends Reader {


    private final @NotNull List<Reader> readers;
    private @Nullable Reader currentReader = null;
    private int currentReaderIndex = -1;
    // TODO? private boolean isAtEnd = false;


    public ChainableTextReader ( @NotNull List<Reader> readers ) throws IOException {

        if ( readers.isEmpty() ) {
            throw new IllegalArgumentException ( "'readers' must not be empty." );
        }

        this.readers = readers;
        nextReader();
    }

    public ChainableTextReader ( @NotNull Reader... readers ) throws IOException {
        // this ( Arrays.asList ( readers ) );
        this ( new ArrayList<> ( Arrays.asList ( readers ) ) );
    }

    public ChainableTextReader ( @NotNull Reader reader ) throws IOException {
        this ( createSingletonList ( reader ) );
    }

    private static List<Reader> createSingletonList ( @NotNull Reader reader ) {

        List<Reader> list = new ArrayList<> ( 1 );
        list.add ( reader );
        return list;
    }


    private void nextReader() throws IOException {

        if ( currentReader != null ) {
            currentReader.close();
            currentReader = null;
        }

        currentReaderIndex++;
        if ( currentReaderIndex < readers.size() ) {
            currentReader = readers.get ( currentReaderIndex );
        }
    }

    @Override
    public int read() throws IOException {

        if ( currentReader == null ) {
            return -1;
        }

        int result = currentReader.read();
        if ( result >= 0 ) {
            return result;
        } else {
            nextReader();
            return read();
        }
    }

    @Override
    public int read ( @NotNull char[] chars, int offset, int length ) throws IOException {

        if ( currentReader == null ) {
            return -1;
        }

        int count = currentReader.read ( chars, offset, length );
        // DebugUtils.writeNameValue ( "count", count );
        if ( count >= 0 ) {
            return count;
        } else {
            nextReader();
            return read ( chars, offset, length );
        }
    }

    @Override
    public void close() throws IOException {

        for ( int i = currentReaderIndex; i < readers.size(); i++ ) {
            readers.get ( i ).close();
        }
        currentReader = null;
    }

    public @Nullable String readRemaining() throws IOException {

        StringBuilder sb = new StringBuilder();
        // TODO use read ( char[], int, int ) for better performance
        int c;
        while ( ( c = read() ) != -1 ) {
            sb.append ( (char) c );
        }
        return sb.isEmpty() ? null : sb.toString();
    }


    // Insert

    public void insertReader ( @NotNull Reader reader ) {

        if ( currentReader == null ) {
            throw new IllegalStateException ( "Cannot insert reader after all readers have been read." );
        }

        readers.add ( currentReaderIndex, reader );
        currentReader = reader;
    }

    public void insertFileReader ( @NotNull Path filePath ) throws IOException {
        insertReader ( TextFileReaderUtil.createUTF8FileReader ( filePath ) );
    }

    public void insertStringReader ( @NotNull String string ) {
        insertReader ( new StringReader ( string ) );
    }

    public void insertURLReader ( @NotNull URL url ) throws IOException {
        insertReader ( URLUtils.createUTF8URLReader ( url ) );
    }


    // Append

    public void appendReader ( @NotNull Reader reader ) {

        if ( currentReader == null ) {
            throw new IllegalStateException ( "Cannot append reader after all readers have been read." );
        }

        readers.add ( reader );
    }

    public void appendFileReader ( @NotNull Path filePath ) throws IOException {
        appendReader ( TextFileReaderUtil.createUTF8FileReader ( filePath ) );
    }

    public void appendStringReader ( @NotNull String string ) {
        appendReader ( new StringReader ( string ) );
    }

    public void appendURLReader ( @NotNull URL url ) throws IOException {
        appendReader ( URLUtils.createUTF8URLReader ( url ) );
    }
}
