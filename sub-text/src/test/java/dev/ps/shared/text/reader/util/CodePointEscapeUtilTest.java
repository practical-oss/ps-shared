package dev.ps.shared.text.reader.util;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.text.inspection.InvalidTextException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.IOException;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CodePointEscapeUtilTest {


    private static final @NotNull Map<Integer,Integer> TEST_ESCAPE_MAP = Map.of (
        (int) '\\', (int) '\\',
        (int) 'n', (int) '\n',
        (int) 'r', (int) '\r',
        (int) '[', (int) '[',
        (int) 's', 0x1F600
    );


    @ParameterizedTest
    @CsvSource ({
        "foo, foo",
        "a\\[b, a[b",
        "a\\u0050b, aPb",
        "a\\u{0050}b, aPb",
        "a\\u{50 51}b, aPQb",
        "1\\n2\\r\\n3\\u0050\\u{50}4, '1\n2\r\n3PP4'"
    })
    void generalTest (
        @NotNull String escapeSequence, @NotNull String expectedResult ) throws Exception {
        assertEquals ( expectedResult, unescape ( escapeSequence ) );
    }


    // Standard Escape Sequences

    @ParameterizedTest
    @CsvSource ({
        "\\\\, \\",
        "'\\n', '\n'",
        "'\\r', '\r'",
        "\\[, [",
        "\\s, 😀"
    })
    void standardEscapes (
        @NotNull String escapeSequence, @NotNull String expectedResult ) throws Exception {
        assertEquals ( expectedResult, unescape ( escapeSequence ) );
    }

    @ParameterizedTest
    @CsvSource ({
        "\\b",
        "\\😀",
        "\\ab",
        "\\"
        // "''"
    })
    void invalidStandardEscapes ( @NotNull String escapeSequence ) throws Exception {
        expectException ( escapeSequence );
    }


    // \\uHHHH Escape Sequences

    @ParameterizedTest
    @CsvSource ({
        "\\u0050, P",
        "\\u00aF, \u00aF",
        "1\\u0048abc, 1Habc",
        "\\n\\u0048\\r\\n2, '\nH\r\n2'",
        "\\u0048\\u0065ll\\u006f, Hello"
    })
    void simpleUnicodeEscapes (
        @NotNull String escapeSequence, @NotNull String expectedResult ) throws Exception {
        assertEquals ( expectedResult, unescape ( escapeSequence ) );
    }

    @ParameterizedTest
    @CsvSource ({
        "\\u005z", // z is invalid
        "\\u005",  // only 3 hex chars
        "\\u"      // no hex chars
    })
    void invalidSimpleUnicodeEscapes ( @NotNull String escapeSequence ) throws Exception {
        expectException ( escapeSequence );
    }


    // \\u{HHHH} Escape Sequences

    @ParameterizedTest
    @CsvSource ({
        "\\u{50}, P",
        "\\u{0050}, P",
        "\\u{000050}, P",
        "\\u{1F600}, 😀",
        "'\\u{50 0051 000052}', PQR",
        "'\\u{ 50 \t 0051 \r\n 000052}', PQR",
        "1\\u{48}3, 1H3",
        "\\u{48}\\u{0065}ll\\u{06f}, Hello",
        "\\n\\u{0048}\\r\\n2, '\nH\r\n2'",
        "1\\u{1F600}3, 1😀3"
    })
    void bracketedUnicodeEscapes (
        @NotNull String escapeSequence, @NotNull String expectedResult ) throws Exception {
        assertEquals ( expectedResult, unescape ( escapeSequence ) );
    }

    @ParameterizedTest
    @CsvSource ({
        "\\u{005z}",
        "\\u{11FFFF}",
        "\\u{1234567}",
        "\\u{@}",
        "\\u{}",
        "\\u{",
        "\\u}",
        "\\uu",
        "\\",
        "\\u{50, 51}"
    })
    void invalidBracketedUnicodeEscapes ( @NotNull String escapeSequence ) throws Exception {
        expectException ( escapeSequence );
    }


    private String unescape ( @NotNull String escapeSequence ) throws IOException, InvalidTextException {
        return CodePointEscapeUtil.unescapeText (
            escapeSequence, TEST_ESCAPE_MAP, null, null, true );
    }

    private void expectException ( @NotNull String escapeSequence ) {

        InvalidTextException exception = assertThrows ( InvalidTextException.class,
            () -> unescape ( escapeSequence ) );
        System.err.println ( exception.toString () );
    }
}
