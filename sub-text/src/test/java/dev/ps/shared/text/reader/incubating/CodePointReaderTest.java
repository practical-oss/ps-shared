package dev.ps.shared.text.reader.incubating;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.StringReader;

import static org.junit.jupiter.api.Assertions.*;

class CodePointReaderTest {

    @Test
    void readCodePoint() throws IOException {

        String input = "12😀3😀45";
        try ( StringReader stringReader = new StringReader ( input ) ) {

            WrappingCodePointReader reader = new WrappingCodePointReader ( stringReader );

            assertEquals ( 0x31, reader.readCodePoint() );
            assertEquals ( 0x32, reader.readCodePoint() );
            assertEquals ( 0x1F600, reader.readCodePoint() );
            assertEquals ( 0x33, reader.readCodePoint() );
            assertEquals ( 0x1F600, reader.readCodePoint() );
            assertEquals ( 0x34, reader.readCodePoint() );
            assertEquals ( 0x35, reader.readCodePoint() );
            assertEquals ( -1, reader.readCodePoint() );
        }
    }
}
