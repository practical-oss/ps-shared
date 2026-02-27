package dev.ps.shared.text.ioresource.writer;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.basics.utilities.file.FilePathUtils;
import dev.ps.shared.text.utilities.file.TextFileWriterUtil;

import java.io.File;
import java.io.IOException;
import java.io.Writer;
import java.nio.file.Path;

public class FileWriterResource extends WriterResource {


    private final @NotNull Path filePath;
    public @NotNull Path getPath() { return filePath; }

    private final boolean createDirIfNotExists;
    public boolean getCreateDirIfNotExists() { return createDirIfNotExists; }


    public FileWriterResource (
        @NotNull Path filePath,
        boolean createDirIfNotExists ) {

        this.filePath = filePath;
        this.createDirIfNotExists = createDirIfNotExists;
    }

    public FileWriterResource (
        @NotNull File file,
        boolean createDirIfNotExists ) {

        this ( file.toPath(), createDirIfNotExists );
    }


    @Override
    public @NotNull String name() { return FilePathUtils.makeAbsoluteAndNormalize ( filePath ).toString(); }

    @Override
    public @NotNull Path resource() { return filePath; }

    @Override
    public @Nullable Path resourceAsFilePath() {
        return filePath;
    }

    @Override
    public @NotNull Writer newWriter () throws IOException {
        return TextFileWriterUtil.createUTF8FileWriter ( filePath, createDirIfNotExists );
    }

    @Override
    public String toString() { return "File " + name (); }
}
