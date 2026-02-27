package dev.ps.shared.text.utilities.file;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.basics.utilities.file.FileCheckUtils;
import dev.ps.shared.text.inspection.InvalidTextException;
import dev.ps.shared.text.range.TextRange;
import dev.ps.shared.text.reader.util.TextToken;

import java.io.*;
import java.nio.file.Path;

public class TextFileUtils {

    @Deprecated
    public static void checkIsExistingFile ( @NotNull Path filePath, @Nullable TextToken textToken ) throws InvalidTextException {

        try {
            FileCheckUtils.checkIsExistingFile ( filePath );
        } catch ( FileNotFoundException e ) {
            throw new InvalidTextException (
                e.getMessage(),
                "FILE_DOES_NOT_EXIST",
                textToken );
        }
    }

    public static void checkIsExistingFile (
        @NotNull Path filePath,
        @Nullable TextRange location ) throws InvalidTextException {

        try {
            FileCheckUtils.checkIsExistingFile ( filePath );
        } catch ( FileNotFoundException e ) {
            throw new InvalidTextException (
                e.getMessage(),
                "FILE_DOES_NOT_EXIST",
                location );
        }
    }

/*
    public static @Nullable String getLineWithMarkerInFile (
        @NotNull File file, long line, int column, @NotNull String marker ) throws IOException {

        String line = getNthLineInFile ( file, line );
        if ( line == null ) return null;

        if ( column <= 1 ) {
            return marker + line;
        } else if ( column > line.length() ) {
            return line + marker;
        } else {
            return line.substring ( 0, column - 1 ) + marker + line.substring ( column - 1 );
        }
    }
*/
}
