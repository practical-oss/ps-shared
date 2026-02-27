package dev.ps.shared.text.utilities.text;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class StringRangeMarkerTest {

    @ParameterizedTest
    @CsvSource ( {
        // range
        "12345, 1, 4, <, >, 1<234>5",
        "12345, 0, 3, <, >, <123>45",
        "12345, 2, 5, <, >, 12<345>",
        "12345, 0, 5, <, >, <12345>",

        // position
        "12345, 2, 3, <, >, 12<3>45",
        "12345, 0, 1, <, >, <1>2345",
        "12345, 4, 5, <, >, 1234<5>",

        // range with code points >= U+FFFF
        "😀2😀4😀😀7, 2, 5, <, >, 😀2<😀4😀>😀7",
        "😀2😀4😀😀7, 0, 3, <, >, <😀2😀>4😀😀7",
        "😀2😀4😀😀7, 4, 7, <, >, 😀2😀4<😀😀7>",

        // position with code points >= U+FFFF
        "😀😀😀, 0, 1, <, >, <😀>😀😀",
        "😀😀😀, 1, 2, <, >, 😀<😀>😀",
        "😀😀😀, 2, 3, <, >, 😀😀<😀>" } )

    void markCodePointRange (
        String string,
        int startOffset, int endOffset,
        String startMarker, String endMarker,
        String expected ) {
        assertEquals ( expected, StringRangeMarker.markCodePointRange (
            string.codePoints().toArray(), startOffset, endOffset, startMarker, endMarker ) );
    }
}
