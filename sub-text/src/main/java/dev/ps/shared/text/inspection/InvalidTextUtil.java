package dev.ps.shared.text.inspection;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.basics.utilities.SimpleLogger;
import dev.ps.shared.basics.utilities.file.FilePathUtils;
import dev.ps.shared.basics.utilities.os.process.OSCommand;
import dev.ps.shared.text.inspection.message.TextInspectionError;
import dev.ps.shared.text.range.TextRange;
import dev.ps.shared.text.ioresource.reader.ReaderResource;

import java.io.IOException;
import java.nio.file.Path;

public class InvalidTextUtil {

    public static void showInEditor (
        @NotNull TextInspectionError error,
        @NotNull String openFileOSCommandTemplate ) throws IOException {

        // @Nullable TextPositionImpl position = error.textSegmentStartLineColumn ();
        // if ( position == null ) return;

        @Nullable TextRange location = error.location();
        if ( location == null ) return;

        @Nullable Path filePath = null;
        ReaderResource readerResource = location.readerResource();
        if ( readerResource != null ) {
            filePath = readerResource.resourceAsFilePath();
        }
        if ( filePath == null ) return;
        filePath = FilePathUtils.toExistingOSPath ( filePath );

        @Nullable Long lineNumber = location.startLine();
        if ( lineNumber == null ) {
            return;
        }
        if ( lineNumber < 1 ) lineNumber = 1L;

        @Nullable Long columnNumber = location.startColumn();
        if ( columnNumber == null ) {
            return;
        }
        if ( columnNumber < 1 ) columnNumber = 1L;

        // TODO use parameters instead of hard-coded values for place-holders
        @NotNull String command = openFileOSCommandTemplate
            .replace ( "[[file]]", filePath.toString () )
            .replace ( "[[line]]", String.valueOf ( lineNumber ) )
            .replace ( "[[column]]", String.valueOf ( columnNumber ) );

        try {
            OSCommand.startAndContinue ( command );
        } catch ( IOException e ) {
            SimpleLogger.error (
                "The editor could not be opened. The following error occurred when executing " +
                command + ": " + e.getMessage () );
        }
    }
}
