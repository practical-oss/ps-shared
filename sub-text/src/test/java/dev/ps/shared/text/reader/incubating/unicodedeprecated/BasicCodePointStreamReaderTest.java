package dev.ps.shared.text.reader.incubating.unicodedeprecated;

import dev.ps.shared.text.ioresource.reader.ReaderResource;
import dev.ps.shared.text.ioresource.reader.StringReaderResource;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.util.function.Function;

class BasicCodePointStreamReaderTest {

    private static Function<String,BasicCodePointReader> newReaderProvider() {

        return string -> {
            ReaderResource readerResource = new StringReaderResource ( string );
            // try ( Reader reader = readerResource.newReader() ) {
            try {
                Reader reader = readerResource.newReader();
                return new BasicCodePointStreamReader ( reader, readerResource );
            } catch ( IOException e ) {
                throw new UncheckedIOException ( e );
            }
        };
    }

    @Test
    void advance() throws IOException {
        BasicCodePointReaderTest.testAdvance ( newReaderProvider() );
        BasicCodePointReaderTest.testMark ( newReaderProvider() );
    }
}
