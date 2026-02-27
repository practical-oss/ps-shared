package dev.ps.shared.text.unicode.reader;

import dev.ps.shared.text.reader.util.ParsedString;
import dev.ps.shared.text.range.LineColumn;

import java.io.IOException;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;

class CodePointReaderTest {

    static void sharedTests (
        Function<String, CodePointReader> readerProvider ) throws IOException {

        testAdvance ( readerProvider );
        testLineColumn ( readerProvider );
        testMark ( readerProvider );

        // readXXX
        testReadWhileAsRange ( readerProvider );
        testReadToLineColumnInclusive ( readerProvider );
        testReadToLineColumnExclusive ( readerProvider );
        readLineAsRange ( readerProvider );
        readRemainingAsRange ( readerProvider );

        // isAtXXX
        testIsAtString ( readerProvider );
    }

    static void testAdvance (
        Function<String, CodePointReader> readerProvider ) throws IOException {

        CodePointReader reader = readerProvider.apply ( "a😀c" );

        // a
        assertEquals ( 'a', reader.currentCodePoint() );
        assertEquals ( 0, reader.currentOffset () );
        assertEquals ( 1, reader.currentLine() );
        assertEquals ( 1, reader.currentColumn() );
        assertFalse ( reader.isAtEnd () );
        assertTrue ( reader.isNotAtEnd() );
        assertEquals ( "a 1:1 0 false", reader.toDebugString () );

        // 😀
        assertEquals ( 0x1F600, reader.advance() );
        assertEquals ( 0x1F600, reader.currentCodePoint() );
        assertEquals ( 1, reader.currentOffset() );
        assertEquals ( 1, reader.currentLine() );
        assertEquals ( 2, reader.currentColumn() );
        assertFalse ( reader.isAtEnd () );
        assertTrue ( reader.isNotAtEnd() );
        assertEquals ( "😀 1:2 1 false", reader.toDebugString () );

        // c
        assertEquals ( 'c', reader.advance() );
        assertEquals ( 'c', reader.currentCodePoint() );
        assertEquals ( 2, reader.currentOffset () );
        assertEquals ( 1, reader.currentLine() );
        assertEquals ( 3, reader.currentColumn() );
        assertFalse ( reader.isAtEnd () );
        assertTrue ( reader.isNotAtEnd() );
        assertEquals ( "c 1:3 2 false", reader.toDebugString () );

        // at end
        assertEquals ( -1, reader.advance() );
        assertEquals ( -1, reader.currentCodePoint() );
        assertEquals ( 3, reader.currentOffset () );
        assertEquals ( 1, reader.currentLine() );
        assertEquals ( 4, reader.currentColumn() );
        assertTrue ( reader.isAtEnd () );
        assertFalse ( reader.isNotAtEnd() );
        assertEquals ( "null 1:4 3 true", reader.toDebugString () );

        assertEquals ( -1, reader.advance() );
        assertEquals ( -1, reader.currentCodePoint() );
        assertEquals ( 3, reader.currentOffset () );
        assertEquals ( 1, reader.currentLine() );
        assertEquals ( 4, reader.currentColumn() );
        assertTrue ( reader.isAtEnd () );
        assertFalse ( reader.isNotAtEnd() );
        assertEquals ( "null 1:4 3 true", reader.toDebugString () );


        // Empty String

        reader = readerProvider.apply ( "" );
        assertEquals ( -1, reader.currentCodePoint() );
        assertEquals ( 0, reader.currentOffset () );
        assertEquals ( 1, reader.currentLine() );
        assertEquals ( 1, reader.currentColumn() );
        assertTrue ( reader.isAtEnd () );
        assertFalse ( reader.isNotAtEnd() );
        assertEquals ( "null 1:1 0 true", reader.toDebugString () );

        assertEquals ( -1, reader.advance() );
        assertEquals ( "null 1:1 0 true", reader.toDebugString () );


        // One char

        reader = readerProvider.apply ( "a" );

        // a
        assertEquals ( 'a', reader.currentCodePoint() );
        assertEquals ( 0, reader.currentOffset () );
        assertEquals ( 1, reader.currentLine() );
        assertEquals ( 1, reader.currentColumn() );
        assertFalse ( reader.isAtEnd () );
        assertTrue ( reader.isNotAtEnd() );
        assertEquals ( "a 1:1 0 false", reader.toDebugString () );

        // at end
        assertEquals ( -1, reader.advance() );
        assertEquals ( -1, reader.currentCodePoint() );
        assertEquals ( 1, reader.currentOffset () );
        assertEquals ( 1, reader.currentLine() );
        assertEquals ( 2, reader.currentColumn() );
        assertTrue ( reader.isAtEnd () );
        assertFalse ( reader.isNotAtEnd() );
        assertEquals ( "null 1:2 1 true", reader.toDebugString () );


        // One Code Point

        reader = readerProvider.apply ( "😀" );

        // 😀
        assertEquals ( 0x1F600, reader.currentCodePoint() );
        assertEquals ( 0, reader.currentOffset () );
        assertEquals ( 1, reader.currentLine() );
        assertEquals ( 1, reader.currentColumn() );
        assertFalse ( reader.isAtEnd () );
        assertTrue ( reader.isNotAtEnd() );
        assertEquals ( "😀 1:1 0 false", reader.toDebugString () );

        // at end
        assertEquals ( -1, reader.advance() );
        assertEquals ( -1, reader.currentCodePoint() );
        assertEquals ( 1, reader.currentOffset () );
        assertEquals ( 1, reader.currentLine() );
        assertEquals ( 2, reader.currentColumn() );
        assertTrue ( reader.isAtEnd () );
        assertFalse ( reader.isNotAtEnd() );
        assertEquals ( "null 1:2 1 true", reader.toDebugString () );
    }

    static void testLineColumn (
        Function<String, CodePointReader> readerProvider ) throws IOException {

        CodePointReader reader = readerProvider.apply ( "12\n4\r\n😀😀\n\nA" );

        assertEquals ( "1 1:1 0 false", reader.toDebugString() );
        assertNull ( reader.previousLineColumn() );
        assertNull ( reader.previousLine() );
        assertNull ( reader.previousColumn() );

        reader.advance();
        assertEquals ( "2 1:2 1 false", reader.toDebugString() );
        assertEquals ( "1:1", reader.previousLineColumn().toDebugString () );
        assertEquals ( 1, reader.previousLine() );
        assertEquals ( 1, reader.previousColumn() );

        reader.advance();
        assertEquals ( "\n 1:3 2 false", reader.toDebugString() );
        assertEquals ( "1:2", reader.previousLineColumn().toDebugString () );
        assertEquals ( 1, reader.previousLine() );
        assertEquals ( 2, reader.previousColumn() );

        reader.advance();
        assertEquals ( "4 2:1 3 false", reader.toDebugString() );
        assertEquals ( "1:3", reader.previousLineColumn().toDebugString () );
        assertEquals ( 1, reader.previousLine() );
        assertEquals ( 3, reader.previousColumn() );

        reader.advance();
        assertEquals ( "\r 2:2 4 false", reader.toDebugString() );
        assertEquals ( "2:1", reader.previousLineColumn().toDebugString () );
        assertEquals ( 2, reader.previousLine() );
        assertEquals ( 1, reader.previousColumn() );

        reader.advance();
        assertEquals ( "\n 2:3 5 false", reader.toDebugString() );
        assertEquals ( "2:2", reader.previousLineColumn().toDebugString () );
        assertEquals ( 2, reader.previousLine() );
        assertEquals ( 2, reader.previousColumn() );

        reader.advance();
        assertEquals ( "😀 3:1 6 false", reader.toDebugString() );
        assertEquals ( "2:3", reader.previousLineColumn().toDebugString () );
        assertEquals ( 2, reader.previousLine() );
        assertEquals ( 3, reader.previousColumn() );

        reader.advance();
        assertEquals ( "😀 3:2 7 false", reader.toDebugString() );
        assertEquals ( "3:1", reader.previousLineColumn().toDebugString () );
        assertEquals ( 3, reader.previousLine() );
        assertEquals ( 1, reader.previousColumn() );

        reader.advance();
        assertEquals ( "\n 3:3 8 false", reader.toDebugString() );
        assertEquals ( "3:2", reader.previousLineColumn().toDebugString () );
        assertEquals ( 3, reader.previousLine() );
        assertEquals ( 2, reader.previousColumn() );

        reader.advance();
        assertEquals ( "\n 4:1 9 false", reader.toDebugString() );
        assertEquals ( "3:3", reader.previousLineColumn().toDebugString () );
        assertEquals ( 3, reader.previousLine() );
        assertEquals ( 3, reader.previousColumn() );

        reader.advance();
        assertEquals ( "A 5:1 10 false", reader.toDebugString() );
        assertEquals ( "4:1", reader.previousLineColumn().toDebugString () );
        assertEquals ( 4, reader.previousLine() );
        assertEquals ( 1, reader.previousColumn() );

        reader.advance();
        assertEquals ( "null 5:2 11 true", reader.toDebugString() );
        assertEquals ( "5:1", reader.previousLineColumn().toDebugString () );
        assertEquals ( 5, reader.previousLine() );
        assertEquals ( 1, reader.previousColumn() );

        reader.advance();
        assertEquals ( "null 5:2 11 true", reader.toDebugString() );
        assertEquals ( "5:1", reader.previousLineColumn().toDebugString () );
        assertEquals ( 5, reader.previousLine() );
        assertEquals ( 1, reader.previousColumn() );
    }

    static void testMark (
        Function<String, CodePointReader> readerProvider ) throws IOException {

        CodePointReader reader = readerProvider.apply ( "123a\nc" );
        reader.advance();
        reader.advance();
        reader.advance();

        assertEquals ( "a 1:4 3 false", reader.toDebugString () );
        assertEquals ( "1:3", reader.previousLineColumn().toDebugString () );
        reader.setMark ( 5 );
        assertEquals ( "a 1:4 3 false", reader.toDebugString () );
        reader.advance();
        assertEquals ( "\n 1:5 4 false", reader.toDebugString () );
        reader.advance();
        assertEquals ( "c 2:1 5 false", reader.toDebugString () );
        assertEquals ( "1:5", reader.previousLineColumn().toDebugString () );

        reader.goBackToMark();
        assertEquals ( "a 1:4 3 false", reader.toDebugString () );
        assertEquals ( "1:3", reader.previousLineColumn().toDebugString () );
        reader.advance();
        assertEquals ( "\n 1:5 4 false", reader.toDebugString () );

        reader.setMark ( 5 );
        reader.advance();
        reader.advance();
        assertEquals ( "null 2:2 6 true", reader.toDebugString () );
        assertEquals ( "2:1", reader.previousLineColumn().toDebugString () );
        reader.goBackToMark();
        assertEquals ( "\n 1:5 4 false", reader.toDebugString () );
        assertEquals ( "1:4", reader.previousLineColumn().toDebugString () );
        reader.advance();
        assertEquals ( "c 2:1 5 false", reader.toDebugString () );

        // Code Pont > FFFF
        reader = readerProvider.apply ( "😀b😀😀" );
        assertEquals ( "😀 1:1 0 false", reader.toDebugString () );
        reader.setMark ( 5 );
        assertEquals ( "😀 1:1 0 false", reader.toDebugString () );
        reader.advance();
        assertEquals ( "b 1:2 1 false", reader.toDebugString () );
        reader.goBackToMark();
        assertEquals ( "😀 1:1 0 false", reader.toDebugString () );
        reader.advance();
        assertEquals ( "b 1:2 1 false", reader.toDebugString () );
        reader.setMark ( 5 );
        reader.advance();
        assertEquals ( "😀 1:3 2 false", reader.toDebugString () );
        reader.advance();
        assertEquals ( "😀 1:4 3 false", reader.toDebugString () );
        reader.advance();
        assertEquals ( "null 1:5 4 true", reader.toDebugString () );
        reader.goBackToMark();
        assertEquals ( "b 1:2 1 false", reader.toDebugString () );

        // Empty String
        reader = readerProvider.apply ( "" );
        assertEquals ( "null 1:1 0 true", reader.toDebugString () );
        reader.setMark ( 5 );
        assertEquals ( "null 1:1 0 true", reader.toDebugString () );
        reader.advance();
        assertEquals ( "null 1:1 0 true", reader.toDebugString () );
        reader.goBackToMark();
        assertEquals ( "null 1:1 0 true", reader.toDebugString () );

        // Invalid Usages

        /*
        var reader2 = readerProvider.apply ( "123" );
        reader2.mark ( 5 );
        // mark while marked already
        assertThrows ( IllegalStateException.class, () -> reader2.mark ( 5 ) );
         */

        var reader3 = readerProvider.apply ( "123" );
        // goBackToMark without previous mark
        assertThrows ( IllegalStateException.class, reader3::goBackToMark );

        var reader4 = readerProvider.apply ( "123" );
        reader4.setMark ( 5 );
        reader4.goBackToMark();
        // goBackToMark called twice
        assertThrows ( IllegalStateException.class, reader4::goBackToMark );
    }


    // readXXX Tests

    static void testReadWhileAsRange (
        Function<String, CodePointReader> readerProvider ) throws IOException {

        CodePointReader reader = readerProvider.apply ( "ab😀😀12" );
        ParsedString result = reader.readWhileAsRange ( i -> i <= 0xFFFF );
        assertNotNull ( result );

        assertEquals ( "ab", result.string() );
        assertEquals ( "1:1..1:2 ab", result.source().toDebugString() );
        assertEquals ( "😀 1:3 2 false", reader.toDebugString() );

        result = reader.readWhileAsRange ( i -> i <= 0xFFFF );
        assertNull ( result );
        assertEquals ( "😀 1:3 2 false", reader.toDebugString() );

        result = reader.readWhileAsRange ( i -> i >= 0xFFFF );
        assertNotNull ( result );
        // assertEquals ( "😀😀 2..4", result.toDebugString() );
        assertEquals ( "1:3..1:4 😀😀", result.source().toDebugString() );
        assertEquals ( "1 1:5 4 false", reader.toDebugString() );

        result = reader.readWhileAsRange ( i -> i >= 0xFFFF );
        assertNull ( result );
        assertEquals ( "1 1:5 4 false", reader.toDebugString() );

        result = reader.readWhileAsRange ( i -> i <= 0xFFFF );
        assertNotNull ( result );
        assertEquals ( "1:5..1:6 12 12", result.toDebugString() );
        assertEquals ( "null 1:7 6 true", reader.toDebugString() );

        result = reader.readWhileAsRange ( i -> i <= 0xFFFF );
        assertNull ( result );
        assertEquals ( "null 1:7 6 true", reader.toDebugString() );

        // Empty String
        reader = readerProvider.apply ( "" );
        result = reader.readWhileAsRange ( i -> i <= 0xFFFF );
        assertNull ( result );

        // One Code Point
        reader = readerProvider.apply ( "😀" );
        result = reader.readWhileAsRange ( i -> i <= 0xFFFF );
        assertNull ( result );

        result = reader.readWhileAsRange ( i -> i >= 0xFFFF );
        assertNotNull ( result );
        assertEquals ( "1:1..1:1 😀 😀", result.toDebugString() );
    }

    static void readLineAsRange (
        Function<String, CodePointReader> readerProvider ) throws IOException {

        String text = "Line😀1\r\nLine2😀\n\r\n\n😀Line5";
        boolean includeLineBreak = true;
        CodePointReader reader = readerProvider.apply ( text );
        assertEquals ( "1:1..1:8 Line😀1\r\n Line😀1\r\n", reader.readLineAsRange ( includeLineBreak ).toDebugString() );
        assertEquals ( "2:1..2:7 Line2😀\n Line2😀\n", reader.readLineAsRange ( includeLineBreak ).toDebugString() );
        assertEquals ( "3:1..3:2 \r\n \r\n", reader.readLineAsRange ( includeLineBreak ).toDebugString() );
        assertEquals ( "4:1..4:1 \n \n", reader.readLineAsRange ( includeLineBreak ).toDebugString() );
        assertEquals ( "5:1..5:6 😀Line5 😀Line5", reader.readLineAsRange ( includeLineBreak ).toDebugString() );
        assertNull ( reader.readLineAsRange ( includeLineBreak ) );

        reader = readerProvider.apply ( text );
        includeLineBreak = false;
        assertEquals ( "1:1..1:6 Line😀1 Line😀1", reader.readLineAsRange ( includeLineBreak ).toDebugString() );
        reader.skipLineBreak();
        assertEquals ( "2:1..2:6 Line2😀 Line2😀", reader.readLineAsRange ( includeLineBreak ).toDebugString() );
        reader.skipLineBreak();
        assertNull ( reader.readLineAsRange ( includeLineBreak ) );
        reader.skipLineBreak();
        assertNull ( reader.readLineAsRange ( includeLineBreak ) );
        reader.skipLineBreak();
        assertEquals ( "5:1..5:6 😀Line5 😀Line5", reader.readLineAsRange ( includeLineBreak ).toDebugString() );
        assertNull ( reader.readLineAsRange ( includeLineBreak ) );

        // "Line"
        reader = readerProvider.apply ( "Line" );
        assertEquals ( "1:1..1:4 Line Line", reader.readLineAsRange ( true ).toDebugString() );
        assertNull ( reader.readLineAsRange ( true ) );
        reader = readerProvider.apply ( "Line" );
        assertEquals ( "1:1..1:4 Line Line", reader.readLineAsRange ( false ).toDebugString() );

        // "Line\n"
        reader = readerProvider.apply ( "Line\n" );
        assertEquals ( "1:1..1:5 Line\n Line\n", reader.readLineAsRange ( true ).toDebugString() );
        assertNull ( reader.readLineAsRange ( true ) );
        reader = readerProvider.apply ( "Line\n" );
        assertEquals ( "1:1..1:4 Line Line", reader.readLineAsRange ( false ).toDebugString() );

        // "Line\r\n"
        reader = readerProvider.apply ( "Line\r\n" );
        assertEquals ( "1:1..1:6 Line\r\n Line\r\n", reader.readLineAsRange ( true ).toDebugString() );
        assertNull ( reader.readLineAsRange ( true ) );
        reader = readerProvider.apply ( "Line\r\n" );
        assertEquals ( "1:1..1:4 Line Line", reader.readLineAsRange ( false ).toDebugString() );

        // ""
        reader = readerProvider.apply ( "" );
        assertNull ( reader.readLineAsRange ( true ) );
    }

    static void readRemainingAsRange (
        Function<String, CodePointReader> readerProvider ) throws IOException {

        CodePointReader reader = readerProvider.apply ( "a😀c" );
        assertEquals ( "1:1..1:3 a😀c a😀c", reader.readRemainingAsRange().toDebugString() );
        assertNull ( reader.readRemainingAsRange () );

        reader = readerProvider.apply ( "a😀c" );
        reader.advance();
        assertEquals ( "1:2..1:3 😀c 😀c", reader.readRemainingAsRange().toDebugString() );

        reader = readerProvider.apply ( "a😀c" );
        reader.advance();
        reader.advance();
        assertEquals ( "1:3..1:3 c c", reader.readRemainingAsRange ().toDebugString() );

        reader = readerProvider.apply ( "a😀c" );
        reader.advance();
        reader.advance();
        reader.advance();
        assertNull ( reader.readRemainingAsRange () );

        reader = readerProvider.apply ( "" );
        assertNull ( reader.readRemainingAsRange() );
    }

    static void testReadToLineColumnInclusive (
        Function<String, CodePointReader> readerProvider ) throws IOException {

        CodePointReader reader = readerProvider.apply ( "123456" );
        ParsedString result = reader.readToLineColumnInclusiveAsRange (
            new LineColumn ( 1,3 ) );
        assertEquals ( "123", result.string() );
        assertEquals ( "1:1..1:3 123", result.source().toDebugString() );
        assertEquals ( "4 1:4 3 false", reader.toDebugString() );

        result = reader.readToLineColumnInclusiveAsRange (
            new LineColumn ( 1,4 ) );
        assertEquals ( "4", result.string() );
        assertEquals ( "1:4..1:4 4", result.source().toDebugString() );
        assertEquals ( "5 1:5 4 false", reader.toDebugString() );

        result = reader.readToLineColumnInclusiveAsRange (
            new LineColumn ( 1,6 ) );
        assertEquals ( "56", result.string() );
        assertEquals ( "1:5..1:6 56", result.source().toDebugString() );
        assertEquals ( "null 1:7 6 true", reader.toDebugString() );


        // Invalid Input

        CodePointReader reader2 = readerProvider.apply ( "123" );
        reader2.advance();

        assertThrows ( IllegalArgumentException.class,
            () -> reader2.readToLineColumnInclusiveAsRange ( new LineColumn ( 1,1 ) ) );

        assertThrows ( IllegalArgumentException.class,
            () -> reader2.readToLineColumnInclusiveAsRange ( new LineColumn ( 1,4 ) ) );

        assertThrows ( IllegalArgumentException.class,
            () -> reader2.readToLineColumnInclusiveAsRange ( new LineColumn ( 1,5 ) ) );
    }

    static void testReadToLineColumnExclusive (
        Function<String, CodePointReader> readerProvider ) throws IOException {

        CodePointReader reader = readerProvider.apply ( "123456" );
        ParsedString result = reader.readToLineColumnExclusiveAsRange (
            new LineColumn ( 1,4 ) );
        assertEquals ( "123", result.string() );
        assertEquals ( "1:1..1:3 123", result.source().toDebugString() );
        assertEquals ( "4 1:4 3 false", reader.toDebugString() );

        result = reader.readToLineColumnExclusiveAsRange (
            new LineColumn ( 1,5 ) );
        assertEquals ( "4", result.string() );
        assertEquals ( "1:4..1:4 4", result.source().toDebugString() );
        assertEquals ( "5 1:5 4 false", reader.toDebugString() );

        result = reader.readToLineColumnExclusiveAsRange (
            new LineColumn ( 1,7 ) );
        assertEquals ( "56", result.string() );
        assertEquals ( "1:5..1:6 56", result.source().toDebugString() );
        assertEquals ( "null 1:7 6 true", reader.toDebugString() );

        reader = readerProvider.apply ( "123" );
        assertNull ( reader.readToLineColumnExclusiveAsRange ( new LineColumn ( 1,1 ) ) );

        reader.advance();
        assertNull ( reader.readToLineColumnExclusiveAsRange ( new LineColumn ( 1,2 ) ) );


        // Invalid Input

        CodePointReader reader2 = readerProvider.apply ( "123" );

        // assertThrows ( IllegalArgumentException.class,
        //    () -> reader2.readToLineColumnExclusiveAsRange ( new LineColumn ( 1,1 ) ) );

        reader2.advance();

        assertThrows ( IllegalArgumentException.class,
            () -> reader2.readToLineColumnExclusiveAsRange ( new LineColumn ( 1,1 ) ) );

        assertThrows ( IllegalArgumentException.class,
            () -> reader2.readToLineColumnExclusiveAsRange ( new LineColumn ( 1,5 ) ) );

        assertThrows ( IllegalArgumentException.class,
            () -> reader2.readToLineColumnExclusiveAsRange ( new LineColumn ( 1,6 ) ) );
    }


    // isAtXXX Tests

    static void testIsAtString (
        Function<String, CodePointReader> readerProvider ) throws IOException {

        CodePointReader reader = readerProvider.apply ( "a😀c" );
        assertTrue ( reader.isAtString ( "a" ) );
        assertTrue ( reader.isAtString ( "a😀" ) );
        assertTrue ( reader.isAtString ( "a😀c" ) );
        assertFalse ( reader.isAtString ( "b" ) );
        assertFalse ( reader.isAtString ( "a😀cd" ) );

        reader = readerProvider.apply ( "" );
        assertFalse ( reader.isAtString ( "a" ) );

        CodePointReader reader2 = readerProvider.apply ( "123" );
        assertThrows ( IllegalArgumentException.class, () -> reader2.isAtString ( "" ) );
    }
}
