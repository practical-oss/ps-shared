package dev.ps.shared.text.reader.incubating.unicodedeprecated;

import java.io.IOException;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;

public class BasicCodePointReaderTest {

    static void testAdvance (
        Function<String,BasicCodePointReader> readerProvider ) throws IOException {

        BasicCodePointReader reader = readerProvider.apply ( "a😀c" );

        // a
        assertEquals ( 'a', reader.currentCodePoint() );
        assertEquals ( 0, reader.currentCodePointPosition() );
        assertFalse ( reader.isAtEnd () );
        assertTrue ( reader.isNotAtEnd() );
        assertEquals ( "a 0 false", reader.toDebugString () );

        // 😀
        assertEquals ( 0x1F600, reader.advance() );
        assertEquals ( 0x1F600, reader.currentCodePoint() );
        assertEquals ( 1, reader.currentCodePointPosition() );
        assertFalse ( reader.isAtEnd () );
        assertTrue ( reader.isNotAtEnd() );
        assertEquals ( "😀 1 false", reader.toDebugString () );

        // c
        assertEquals ( 'c', reader.advance() );
        assertEquals ( 'c', reader.currentCodePoint() );
        assertEquals ( 2, reader.currentCodePointPosition() );
        assertFalse ( reader.isAtEnd () );
        assertTrue ( reader.isNotAtEnd() );
        assertEquals ( "c 2 false", reader.toDebugString () );

        // at end
        assertEquals ( -1, reader.advance() );
        assertEquals ( -1, reader.currentCodePoint() );
        assertEquals ( 3, reader.currentCodePointPosition() );
        assertTrue ( reader.isAtEnd () );
        assertFalse ( reader.isNotAtEnd() );
        assertEquals ( "null 3 true", reader.toDebugString () );

        assertEquals ( -1, reader.advance() );
        assertEquals ( -1, reader.currentCodePoint() );
        assertEquals ( 3, reader.currentCodePointPosition() );
        assertTrue ( reader.isAtEnd () );
        assertFalse ( reader.isNotAtEnd() );
        assertEquals ( "null 3 true", reader.toDebugString () );


        // Empty String

        reader = readerProvider.apply ( "" );
        assertEquals ( -1, reader.currentCodePoint() );
        assertEquals ( 0, reader.currentCodePointPosition() );
        assertTrue ( reader.isAtEnd () );
        assertFalse ( reader.isNotAtEnd() );
        assertEquals ( "null 0 true", reader.toDebugString () );

        assertEquals ( -1, reader.advance() );
        assertEquals ( "null 0 true", reader.toDebugString () );


        // One char

        reader = readerProvider.apply ( "a" );

        // a
        assertEquals ( 'a', reader.currentCodePoint() );
        assertEquals ( 0, reader.currentCodePointPosition() );
        assertFalse ( reader.isAtEnd () );
        assertTrue ( reader.isNotAtEnd() );
        assertEquals ( "a 0 false", reader.toDebugString () );

        // at end
        assertEquals ( -1, reader.advance() );
        assertEquals ( -1, reader.currentCodePoint() );
        assertEquals ( 1, reader.currentCodePointPosition() );
        assertTrue ( reader.isAtEnd () );
        assertFalse ( reader.isNotAtEnd() );
        assertEquals ( "null 1 true", reader.toDebugString () );


        // One Code Point

        reader = readerProvider.apply ( "😀" );

        // 😀
        assertEquals ( 0x1F600, reader.currentCodePoint() );
        assertEquals ( 0, reader.currentCodePointPosition() );
        assertFalse ( reader.isAtEnd () );
        assertTrue ( reader.isNotAtEnd() );
        assertEquals ( "😀 0 false", reader.toDebugString () );

        // at end
        assertEquals ( -1, reader.advance() );
        assertEquals ( -1, reader.currentCodePoint() );
        assertEquals ( 1, reader.currentCodePointPosition() );
        assertTrue ( reader.isAtEnd () );
        assertFalse ( reader.isNotAtEnd() );
    }

    static void testMark (
        Function<String,BasicCodePointReader> readerProvider ) throws IOException {

        BasicCodePointReader reader = readerProvider.apply ( "123abc" );
        reader.advance();
        reader.advance();
        reader.advance();

        assertEquals ( "a 3 false", reader.toDebugString () );
        reader.mark ( 5 );
        assertEquals ( "a 3 false", reader.toDebugString () );
        reader.advance();
        assertEquals ( "b 4 false", reader.toDebugString () );
        reader.advance();
        assertEquals ( "c 5 false", reader.toDebugString () );

        reader.goBackToMark();
        assertEquals ( "a 3 false", reader.toDebugString () );
        reader.advance();
        assertEquals ( "b 4 false", reader.toDebugString () );

        reader.mark ( 5 );
        reader.advance();
        reader.advance();
        assertEquals ( "null 6 true", reader.toDebugString () );
        reader.goBackToMark();
        assertEquals ( "b 4 false", reader.toDebugString () );
        reader.advance();
        assertEquals ( "c 5 false", reader.toDebugString () );

        // Code Pont > FFFF
        reader = readerProvider.apply ( "😀b😀😀" );
        assertEquals ( "😀 0 false", reader.toDebugString () );
        reader.mark ( 5 );
        assertEquals ( "😀 0 false", reader.toDebugString () );
        reader.advance();
        assertEquals ( "b 1 false", reader.toDebugString () );
        reader.goBackToMark();
        assertEquals ( "😀 0 false", reader.toDebugString () );
        reader.advance();
        assertEquals ( "b 1 false", reader.toDebugString () );
        reader.mark ( 5 );
        reader.advance();
        assertEquals ( "😀 2 false", reader.toDebugString () );
        reader.advance();
        assertEquals ( "😀 3 false", reader.toDebugString () );
        reader.advance();
        assertEquals ( "null 4 true", reader.toDebugString () );
        reader.goBackToMark();
        assertEquals ( "b 1 false", reader.toDebugString () );

        // Empty String
        reader = readerProvider.apply ( "" );
        assertEquals ( "null 0 true", reader.toDebugString () );
        reader.mark ( 5 );
        assertEquals ( "null 0 true", reader.toDebugString () );
        reader.advance();
        assertEquals ( "null 0 true", reader.toDebugString () );
        reader.goBackToMark();
        assertEquals ( "null 0 true", reader.toDebugString () );

        // Invalid Usages

        var reader2 = readerProvider.apply ( "123" );
        reader2.mark ( 5 );
        // mark while marked already
        assertThrows ( IllegalStateException.class, () -> reader2.mark ( 5 ) );

        var reader3 = readerProvider.apply ( "123" );
        // goBackToMark without previous mark
        assertThrows ( IllegalStateException.class, reader3::goBackToMark );

        var reader4 = readerProvider.apply ( "123" );
        reader4.mark ( 5 );
        reader4.goBackToMark();;
        // goBackToMark called twice
        assertThrows ( IllegalStateException.class, reader4::goBackToMark );
    }
}
