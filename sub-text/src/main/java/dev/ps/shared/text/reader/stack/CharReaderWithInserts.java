package dev.ps.shared.text.reader.stack;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.text.ioresource.reader.ReaderResource;
import dev.ps.shared.text.reader.CharReader;

import java.io.IOException;
import java.nio.file.Path;

public interface CharReaderWithInserts extends CharReader {

    // @NotNull CharReader getCurrentReader();

    void insert ( @NotNull CharReader iterator );

    @Deprecated // reader must be closed after reading
    void insert ( @NotNull Path path ) throws IOException;

    // @Deprecated // reader must be closed after reading
    // void insert ( @NotNull URL url ) throws IOException;

    void insert ( @NotNull String string, @NotNull ReaderResource textResource );

    void insert ( @NotNull String string );
}
