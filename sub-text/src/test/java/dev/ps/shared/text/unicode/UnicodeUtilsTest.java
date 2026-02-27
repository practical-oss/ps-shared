package dev.ps.shared.text.unicode;

import dev.ps.shared.text.reader.incubating.WrappingCodePointReader;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import java.io.StringReader;
import java.util.stream.IntStream;

class UnicodeUtilsTest {

    @Test
    void testReaderToCodePoints() throws Exception {

        String input = "12😀3😀45";
        WrappingCodePointReader reader = new WrappingCodePointReader ( new StringReader ( input ) );
        IntStream intStream = UnicodeUtil.readerToCodePointsStream ( reader );

        int[] codePoints = {
            0x31, // 1
            0x32, // 2
            0x1F600, // 😀
            0x33, // 3
            0x1F600, // 😀
            0x34, // 4
            0x35, // 5
        };

        assertArrayEquals ( codePoints, intStream.toArray () );
        assertEquals ( input, new String ( codePoints, 0, codePoints.length ) );

        // empty input
        input = "";
        reader = new WrappingCodePointReader ( new StringReader ( input ) );
        intStream = UnicodeUtil.readerToCodePointsStream ( reader );
        assertEquals ( 0, intStream.toArray().length );

        // Unpaired high surrogate
        input = "Invalid \uD800a";
        reader = new WrappingCodePointReader ( new StringReader ( input ) );
        // TODO assertThrows ( IOException.class, () -> UnicodeUtils.readerToCodePointsStream ( reader ).toArray() );
    }
}
