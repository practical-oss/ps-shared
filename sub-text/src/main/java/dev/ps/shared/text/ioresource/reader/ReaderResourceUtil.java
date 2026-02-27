package dev.ps.shared.text.ioresource.reader;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;

import java.nio.file.Path;

public class ReaderResourceUtil {

    public static final @NotNull String STDIN_FILE_NAME = "stdin";

    public static boolean isStdinFilePath (
        @Nullable Path filePath,
        boolean supportStdinFileName ) {

        if ( filePath == null ) {
            return true;
        } else {
            return supportStdinFileName &&
                filePath.toString().equalsIgnoreCase ( STDIN_FILE_NAME );
        }
    }

    public static @NotNull ReaderResource createForOptionalInputFile (
        @Nullable Path filePath,
        boolean supportStdinFileName ) {

        return isStdinFilePath ( filePath, supportStdinFileName )
            ? StdinReaderResource.INSTANCE
            : new FileReaderResource ( filePath );
    }
}
