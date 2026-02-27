package dev.ps.shared.text.reader.incubating.unicodedeprecated;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.text.ioresource.reader.ReaderResource;

import java.io.IOException;

@Deprecated
public class ChainableCodePointReader implements BasicCodePointReader {


    // private final @NotNull List<CodePointReader> readers;
    private @Nullable BasicCodePointReader currentReader = null;
    // private int currentReaderIndex = -1;


    // TODO
    public ChainableCodePointReader (
        @NotNull BasicCodePointReader reader ) throws IOException {

        this.currentReader = reader;
    }


    @Override
    public @NotNull ReaderResource readerResource() {
        // TODO
        return currentReader.readerResource();
    }

    @Override
    public int currentCodePoint() {
        // TODO
        return currentReader.currentCodePoint();
    }

    @Override
    public long currentCodePointPosition() {
        // TODO
        return currentReader.currentCodePointPosition();
    }

    @Override
    public boolean isAtEnd() {
        // TODO
        return currentReader.isAtEnd();
    }

    @Override
    public boolean isNotAtEnd() {
        // TODO
        return currentReader.isNotAtEnd();
    }

    @Override
    public int advance() throws IOException {
        // TODO
        return currentReader.advance();
    }


    @Override
    public boolean isMarkSupported() {
        // TODO
        return currentReader.isMarkSupported();
    }

    @Override
    public void mark ( int readAheadLimit ) throws IOException {
        // TODO
        currentReader.mark ( readAheadLimit );
    }

    @Override
    public void goBackToMark() throws IOException {
        // TODO
        currentReader.goBackToMark();
    }
}
