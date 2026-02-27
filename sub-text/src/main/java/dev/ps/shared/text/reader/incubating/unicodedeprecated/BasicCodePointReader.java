package dev.ps.shared.text.reader.incubating.unicodedeprecated;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.text.ioresource.reader.ReaderResource;

import java.io.IOException;

@Deprecated
public interface BasicCodePointReader {

    @NotNull ReaderResource readerResource();

    int currentCodePoint();
    long currentCodePointPosition();
    boolean isAtEnd();
    boolean isNotAtEnd();

    int advance() throws IOException;

    boolean isMarkSupported();
    void mark ( int readAheadLimit ) throws IOException;
    void goBackToMark() throws IOException;


    default @Nullable String currentCodePointAsString() {
        int currentCodePoint = currentCodePoint();
        return currentCodePoint != -1 ? Character.toString ( currentCodePoint ) : null;
    }

    /*
    default @NotNull ReaderResourcePosition currentReaderResourcePosition() {
        return new ReaderResourcePosition ( readerResource(), currentCodePointPosition() );
    }
     */

    default @NotNull String toDebugString() {

        String currentCodePoint = currentCodePointAsString();
        return (currentCodePoint != null ? currentCodePoint : "null")
            + " " + currentCodePointPosition() + " " + isAtEnd();
    }
}
