package dev.ps.shared.basics.utilities.directory;

import dev.ps.shared.basics.annotations.NotNull;

import java.io.FileNotFoundException;
import java.nio.file.Files;
import java.nio.file.Path;

public class DirectoryCheckUtils {

    public static void checkIsExistingDirectory ( @NotNull Path directoryPath ) throws FileNotFoundException {

        if ( ! Files.isDirectory ( directoryPath ) ) throw new FileNotFoundException (
            "Directory '" + DirectoryPathUtils.makeAbsoluteAndNormalize ( directoryPath ) + "' does not exist." );
    }
}
