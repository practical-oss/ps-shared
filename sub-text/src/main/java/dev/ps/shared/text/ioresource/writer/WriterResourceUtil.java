package dev.ps.shared.text.ioresource.writer;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;

import java.nio.file.Path;

public class WriterResourceUtil {

    public static final @NotNull String STDOUT_FILE_NAME = "stdout";

    public static boolean isStdoutFilePath (
        @Nullable Path filePath,
        boolean supportStdoutFileName ) {

        if ( filePath == null ) {
            return true;
        } else {
            return supportStdoutFileName &&
                filePath.toString().equalsIgnoreCase ( STDOUT_FILE_NAME );
        }
    }

    public static @NotNull WriterResource createForOptionalOutputFile (
        @Nullable Path filePath,
        boolean supportStdoutFileName,
        boolean createDirIfNotExists ) {

        return isStdoutFilePath ( filePath, supportStdoutFileName )
            ? StdoutWriterResource.INSTANCE
            : new FileWriterResource ( filePath, createDirIfNotExists );
    }
}
