package dev.ps.shared.text.ioresource.reader;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.basics.utilities.file.FilePathUtils;
import dev.ps.shared.text.utilities.file.TextFileReaderUtil;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.function.Supplier;

// TODO needed?; can replace all others?
public class GenericReaderResource extends ReaderResource {


    private final @NotNull String name;
    private final @Nullable Object resource;
    private final @NotNull Supplier<Reader> readerSupplier;


    public GenericReaderResource (
        @NotNull String name,
        @Nullable Object resource,
        @NotNull Supplier<Reader> readerSupplier ) {

        this.name = name;
        this.resource = resource;
        this.readerSupplier = readerSupplier;
    }

    public GenericReaderResource (
        @NotNull Path filePath ) {

        this (
            FilePathUtils.makeAbsoluteAndNormalize ( filePath ).toString (),
            filePath,
            () -> {
                // TODO use failable supplier; see public class TextLeaf extends UntaggedLeafNode
                try {
                    return TextFileReaderUtil.createUTF8FileReader ( filePath );
                } catch ( IOException e ) {
                    throw new UncheckedIOException ( e );
                }
            }
        );
    }


    @Override
    public @NotNull String name() { return name; }

    @Override
    public @Nullable Object resource() { return resource; }

    @Override
    public @Nullable Path resourceAsFilePath(){
        return resource instanceof Path p ? p : null;
    }

    @Override
    public @NotNull Reader newReader() throws IOException {
        return readerSupplier.get();
    }
}
