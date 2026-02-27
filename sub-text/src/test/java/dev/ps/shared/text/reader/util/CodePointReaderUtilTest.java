package dev.ps.shared.text.reader.util;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.text.range.LineColumn;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.IOException;
import java.io.StringReader;

import static org.junit.jupiter.api.Assertions.*;

class CodePointReaderUtilTest {

    @Test
    void readLineOrNull() throws IOException {
        String text = "line 1\r\nline 2\n\nline 4\n";
        StringReader reader = new StringReader ( text );
        assertEquals ( "line 1", CodePointReaderUtil.readLine ( reader, 1 ) );

        reader = new StringReader ( text );
        assertEquals ( "line 2", CodePointReaderUtil.readLine ( reader, 2 ) );

        reader = new StringReader ( text );
        assertNull ( CodePointReaderUtil.readLine ( reader, 3 ) );

        reader = new StringReader ( text );
        assertEquals ( "line 4", CodePointReaderUtil.readLine ( reader, 4 ) );

        // reader = new StringReader ( text );
        // assertNull ( ReaderUtils.readLine ( reader, 5 ) );
        StringReader reader2 = new StringReader ( text );
        assertThrows ( IllegalArgumentException.class, () -> CodePointReaderUtil.readLine ( reader2, 5 ) );

        StringReader reader3 = new StringReader ( text );
        // assertNull ( ReaderUtils.readLine ( reader, 5 ) );
        assertThrows ( IllegalArgumentException.class, () -> CodePointReaderUtil.readLine ( reader3, 6 ) );

        reader = new StringReader ( "" );
        assertNull ( CodePointReaderUtil.readLine ( reader, 1 ) );

        StringReader reader4 = new StringReader ( "" );
        assertThrows ( IllegalArgumentException.class, () -> CodePointReaderUtil.readLine ( reader4, 2 ) );

        StringReader reader5 = new StringReader ( "1\n2" );
        assertThrows ( IllegalArgumentException.class, () -> CodePointReaderUtil.readLine ( reader5, 3 ) );
    }

    @ParameterizedTest
    @CsvSource ( {
        "abc, 1, 1, a",
        "abc, 1, 2, b",
        "abc, 1, 3, c",
        "'line1\nline2\r\n\nline4', 4, 5, 4",
        "'line1\nline2\r\n\nline4', 2, 6, '\r'",
        "'line1\nline2\r\n\nline4', 2, 7, '\n'",
        "'😀\n😀\n😀😀', 3, 1, 😀" } )
    void readPositionAsString (
        @NotNull String string,
        int line, int column,
        @NotNull String expected ) throws IOException {

        StringReader reader = new StringReader ( string );
        assertEquals ( expected, CodePointReaderUtil.readPositionAsString (
            reader, new LineColumn ( line, column ) ) );
    }

    @ParameterizedTest
    @CsvSource ( {
        "abc, 1, 4",
        "abc, 1, 5",
        "abc, 2, 1" } )
    void readInvalidPositionAsString (
        @NotNull String string,
        int line, int column ) throws IOException {

        StringReader reader = new StringReader ( string );
        assertThrows ( IllegalArgumentException.class, () ->
            CodePointReaderUtil.readPositionAsString ( reader, new LineColumn ( line, column ) ) );
    }


    @ParameterizedTest
    @CsvSource ( {
        "123456, 1, 2, 1, 5, false, 2345",
        "123456, 1, 2, 1, 6, true, 2345",
        "123456, 1, 1, 1, 3, false, 123",
        "123456, 1, 1, 1, 4, true, 123",
        "123456, 1, 4, 1, 6, false, 456",
        "123456, 1, 4, 1, 7, true, 456",

        "123, 1, 1, 1, 1, false, 1",
        "123, 1, 1, 1, 2, true, 1",
        "123, 1, 2, 1, 2, false, 2",
        "123, 1, 2, 1, 3, true, 2",
        "123, 1, 3, 1, 3, false, 3",
        "123, 1, 3, 1, 4, true, 3",

        "123456, 1, 1, 1, 6, false, 123456",
        "123456, 1, 1, 1, 7, true, 123456",

        "'Line1\nLine2\nLine3', 1, 3, 3, 2, false, 'ne1\nLine2\nLi'",
        "'Line1\nLine2\nLine3', 1, 3, 3, 3, true, 'ne1\nLine2\nLi'"
        } )
    void readFromTo (
        @NotNull String string,
        int startLine, int startColumn,
        int endLine, int endColumn,
        boolean endPositionIsExclusive,
        @NotNull String expected ) throws IOException {

        StringReader reader = new StringReader ( string );
        assertEquals ( expected, CodePointReaderUtil.readFromTo ( reader,
            new LineColumn ( startLine,startColumn ), new LineColumn ( endLine, endColumn ), endPositionIsExclusive ) );
    }

    @ParameterizedTest
    @CsvSource ( {
        // end < start
        "123, 1, 2, 1, 1, false",
        "123, 1, 2, 1, 2, true",

        // end > max
        "123, 1, 2, 1, 4, false",
        "123, 1, 2, 1, 5, true",
        "123, 1, 2, 1, 5, false",
        "123, 1, 2, 1, 6, true",

        // start > max
        "123, 1, 4, 1, 4, false",
        "123, 1, 5, 1, 6, true"
    } )
    void invalidReadFromTo (
        @NotNull String string,
        int startLine, int startColumn,
        int endLine, int endColumn,
        boolean endPositionIsExclusive ) throws IOException {

        StringReader reader = new StringReader ( string );
        assertThrows ( IllegalArgumentException.class, () -> CodePointReaderUtil.readFromTo ( reader,
            new LineColumn ( startLine,startColumn ), new LineColumn ( endLine, endColumn ), endPositionIsExclusive ) );
    }

/*
    @Test
    void readRange () throws IOException {

        // Inclusive
        readRangeTester ( "12345",
            TextRangeImpl.inclusive ( 1, 2, 1, 4, "234" ) );
        readRangeTester ( "12345",
            TextRangeImpl.inclusive ( 1, 1, 1, 5, "12345" ) );
        readRangeTester ( "12345",
            TextRangeImpl.inclusive ( 1, 3, 1, 3, "3" ) );

        // Inclusive > U+FFFF
        readRangeTester ( "😀😄😁😆😂",
            TextRangeImpl.inclusive ( 1, 2, 1, 4, "😄😁😆" ) );
        readRangeTester ( "😀😄😁😆😂",
            TextRangeImpl.inclusive ( 1, 1, 1, 5, "😀😄😁😆😂" ) );
        readRangeTester ( "😀😄😁😆😂",
            TextRangeImpl.inclusive ( 1, 3, 1, 3, "😁" ) );
 */

        /*
        // Exclusive
        readRangeTester ( "12345",
            TextRangeImpl.exclusive ( 1, 2, 1, 4, "3" ) );
        readRangeTester ( "12345",
            TextRangeImpl.exclusive ( 1, 1, 1, 5, "234" ) );
        readRangeTester ( "12345",
            TextRangeImpl.exclusive ( 1, 1, 1, 6, "2345" ) );

        // Exclusive > U+FFFF
        readRangeTester ( "😀😄😁😆😂",
            TextRangeImpl.exclusive ( 1, 2, 1, 4, "😁" ) );
        readRangeTester ( "😀😄😁😆😂",
            TextRangeImpl.exclusive ( 1, 1, 1, 5, "😄😁😆" ) );
         */

/*
        String text = "line 1\nline 2\r\nline 3\n\r\nline 5";
        readRangeTester ( text,
            TextRangeImpl.inclusive ( 1, 1, 5, 6, text ) );
        readRangeTester ( text,
            TextRangeImpl.inclusive ( 2, 2, 2, 6, "ine 2" ) );
        readRangeTester ( text,
            TextRangeImpl.inclusive ( 2, 7, 4, 2, "\r\nline 3\n\r\n" ) );

        // Invalid

        StringReader reader1 = new StringReader ( "12345" );
        assertThrows ( IllegalArgumentException.class, () -> ReaderUtils.readRange ( reader1,
            TextRangeImpl.inclusive ( 1, 1, 1, 6, "12345" ) ) );

        // StringReader reader2 = new StringReader ( "12345" );
        // assertThrows ( IllegalArgumentException.class, () -> ReaderUtils.readRange ( reader2,
        //     TextRangeImpl.exclusive ( 1, 2, 1, 3, "12345" ) ) );
    }

    private void readRangeTester ( String text, TextRange range ) throws IOException {

        StringReader reader = new StringReader ( text );
        assertEquals ( range.textRange (), ReaderUtils.readRange ( reader, range ) );
    }
*/
}
