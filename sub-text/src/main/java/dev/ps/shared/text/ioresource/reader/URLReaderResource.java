package dev.ps.shared.text.ioresource.reader;

import java.io.IOException;
import java.io.Reader;
import java.net.URL;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;

import dev.ps.shared.basics.utilities.URLUtils;

public class URLReaderResource extends ReaderResource {


    private final @NotNull URL URL;
    public @NotNull URL getURL() { return URL; }


    public URLReaderResource ( @NotNull URL URL ) {
        this.URL = URL;
    }


    @Override
    public @NotNull String name() { return URL.toString(); }

    @Override
    public @Nullable Object resource() { return URL; }

    @Override
    public @NotNull Reader newReader() throws IOException {
        return URLUtils.createUTF8URLReader ( URL );
    }

    /* TODO
    @Override
    public @Nullable String readAll() throws IOException {
        return Files.readString ( filePath );
    }
     */

    @Override
    public @NotNull String toString() { return "URL: " + URL; }
}
