package dev.ps.shared.text.reader.incubating.unicodedeprecated;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.text.ioresource.reader.ReaderResource;
import dev.ps.shared.text.ioresource.reader.StringReaderResource;

import java.io.IOException;

@Deprecated
public class CodePointScanner_OLD extends ChainableCodePointReader {


    public interface CodePointPredicate {
        boolean accept ( int codePoint );
    }

    public interface CodePointConsumer {
        void consume ( int codePoint );
    }


    /*
    public CodePointReader (
        @NotNull Reader reader,
        @NotNull ReaderResource readerResource ) throws IOException {

        super ( reader, readerResource );
    }
     */

    public CodePointScanner_OLD ( @NotNull BasicCodePointReader reader ) throws IOException {
        super ( reader );
    }

    public CodePointScanner_OLD ( @NotNull ReaderResource readerResource ) throws IOException {
        this ( new BasicCodePointReaderImpl ( readerResource ) );
    }

    public CodePointScanner_OLD ( @NotNull String string ) throws IOException {
        this ( new StringReaderResource ( string ) );
    }


    // Consume

    public boolean consumeWhile (
        @NotNull CodePointPredicate predicate,
        @NotNull CodePointConsumer consumer ) throws IOException {

        boolean codePointFound = false;
        while ( isNotAtEnd() ) {
            int currentCodePoint = currentCodePoint();
            if ( ! predicate.accept ( currentCodePoint ) ) return codePointFound;
            consumer.consume ( currentCodePoint() );
            codePointFound = true;
            advance();
        }
        return codePointFound;
    }


    // Append

    public boolean appendWhile (
        @NotNull CodePointPredicate predicate,
        @NotNull StringBuilder sb ) throws IOException {

        return consumeWhile ( predicate, sb::appendCodePoint );
    }


    // Read

    public@Nullable String readWhile ( @NotNull CodePointPredicate predicate ) throws IOException {

        StringBuilder sb = new StringBuilder();
        appendWhile ( predicate, sb );
        return sb.isEmpty() ? null : sb.toString();
    }

    /*
    public@Nullable ReaderResourceSegment readWhileAsToken ( @NotNull CodePointPredicate predicate ) throws IOException {

        long startPosition = currentCodePointPosition();
        String token = readWhile ( predicate );
        return token != null
            // TODO null
            ? new ReaderResourceSegment ( token, readerResource (), startPosition, currentCodePointPosition(), null )
            : null;
    }
     */
}
