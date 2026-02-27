package dev.ps.shared.text.unicode.reader;

import org.junit.jupiter.api.Test;

import java.io.IOException;

class InMemoryCodePointReaderTest {

    @Test
    void sharedTests() throws IOException {
        CodePointReaderTest.sharedTests ( InMemoryCodePointReader::create );
    }
}
