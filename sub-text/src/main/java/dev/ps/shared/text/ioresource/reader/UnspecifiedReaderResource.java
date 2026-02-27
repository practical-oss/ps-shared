package dev.ps.shared.text.ioresource.reader;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;

import java.io.IOException;
import java.io.Reader;
import java.util.function.Supplier;

// TODO needed?
public class UnspecifiedReaderResource extends ReaderResource {


    private final @NotNull Supplier<Reader> readerSupplier;


    public UnspecifiedReaderResource ( @NotNull Supplier<Reader> readerSupplier ) {
        this.readerSupplier = readerSupplier;
    }


    @Override
    public @NotNull String name() { return "Unspecified"; }

    @Override
    public @Nullable Object resource() { return null; }

    @Override
    public @NotNull Reader newReader() throws IOException {
        return readerSupplier.get();
    }
}
