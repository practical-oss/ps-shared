package dev.ps.shared.text.unicode.reader;

import dev.ps.shared.text.ioresource.reader.ReaderResource;
import dev.ps.shared.text.ioresource.reader.StringReaderResource;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.util.function.Function;

class StreamingCodePointReaderTest {

    private static Function<String, CodePointReader> newReaderProvider() {

        return string -> {
            ReaderResource readerResource = new StringReaderResource ( string );
            // try ( Reader reader = readerResource.newReader() ) {
            try {
                Reader reader = readerResource.newReader();
                return new StreamingCodePointReader ( reader, readerResource );
            } catch ( IOException e ) {
                throw new UncheckedIOException ( e );
            }
        };
    }

    @Test
    void sharedTests() throws IOException {
        CodePointReaderTest.sharedTests ( newReaderProvider() );
    }
}
