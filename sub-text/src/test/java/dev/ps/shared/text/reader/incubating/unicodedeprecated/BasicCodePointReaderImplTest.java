package dev.ps.shared.text.reader.incubating.unicodedeprecated;

import dev.ps.shared.text.ioresource.reader.StringReaderResource;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.function.Function;

class BasicCodePointReaderImplTest {

    private static Function<String,BasicCodePointReader> newReaderProvider() {

        return string -> {
            try {
                return new BasicCodePointReaderImpl ( new StringReaderResource ( string ) );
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
