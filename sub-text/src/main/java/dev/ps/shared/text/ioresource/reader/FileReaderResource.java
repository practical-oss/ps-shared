package dev.ps.shared.text.ioresource.reader;

import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.basics.utilities.file.FilePathUtils;
import dev.ps.shared.text.utilities.file.TextFileReaderUtil;

public class FileReaderResource extends ReaderResource {


    private final @NotNull Path filePath;
    public @NotNull Path getPath() { return filePath; }


    public FileReaderResource ( @NotNull Path filePath ) {
        this.filePath = filePath;
    }

    public FileReaderResource ( @NotNull File file ) {
        this ( file.toPath() );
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
    public @NotNull Reader newReader() throws IOException {
        return TextFileReaderUtil.createUTF8FileReader ( filePath );
    }

    @Override
    public @Nullable String readAll() throws IOException {
        return Files.readString ( filePath );
    }

    @Override
    public @NotNull String toString() { return "File " + name(); }

    @Override
    public @NotNull String displayName() {
        return "File " + filePath.getFileName() +
            " (" + FilePathUtils.makeAbsoluteAndNormalize ( filePath ) + ")";
    }
}
