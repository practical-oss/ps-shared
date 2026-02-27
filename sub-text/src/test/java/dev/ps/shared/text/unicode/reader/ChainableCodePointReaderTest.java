package dev.ps.shared.text.unicode.reader;

import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class ChainableCodePointReaderTest {

    /*
    private static Function<String, CodePointReader> newReaderProvider() {

        return string -> {
            if ( string.codePointCount ( 0, string.length() ) >= 2 ) {

                DebugUtils.writeNameValue ( "string", string );

                // create chainableReader for the first code point
                Iterator<Integer> codePoints = string.codePoints().iterator();
                String firstCodePointString = Character.toString ( codePoints.next() );
                // DebugUtils.writeNameValue ( "firstCodePointString", firstCodePointString );
                ChainableCodePointReader chainableReader = new ChainableCodePointReader (
                    firstCodePointString );

                // append second reader for the remaining code points
                StringBuilder sb = new StringBuilder();
                codePoints.forEachRemaining ( sb::appendCodePoint );
                String remainingString = sb.toString();
                // DebugUtils.writeNameValue ( "remainingString", remainingString );
                chainableReader.appendString ( remainingString );

                return chainableReader;

            } else {
                return new ChainableCodePointReader ( string );
            }
        };
    }
     */

    @Test
    void sharedTests() throws IOException {
        // use only one reader
        CodePointReaderTest.sharedTests ( ChainableCodePointReader::new );

        // use two chained readers if possible
        // doesn't work currently because the tests use currentLine, currentColumn, etc.
        // CodePointReaderTest.sharedTests ( newReaderProvider() );
    }


    @Test
    void insert() throws IOException {

        ChainableCodePointReader reader = new ChainableCodePointReader ( "1256" );
        assertEquals ( '1', reader.currentCodePoint() );
        assertEquals ( '2', reader.advance() );
        assertEquals ( '2', reader.currentCodePoint() );
        reader.insertString ( "34" );
        assertEquals ( '3', reader.currentCodePoint() );
        assertEquals ( '4', reader.advance() );
        assertEquals ( '4', reader.currentCodePoint() );
        assertEquals ( '2', (char) reader.advance() ); // 3
        assertEquals ( '2', reader.currentCodePoint() );
        assertEquals ( '5', reader.advance() );
        assertEquals ( '6', reader.advance() );
        assertEquals ( -1, reader.advance() );
        assertTrue ( reader.isAtEnd() );

        reader = new ChainableCodePointReader ( "1256" );
        reader.advance();
        reader.advance();
        reader.insertString ( "34" );
        assertEquals ( "3456", reader.readRemaining() );
        assertTrue ( reader.isAtEnd() );

        reader = new ChainableCodePointReader ( "ac" );
        reader.advance();
        reader.insertString ( "b" );
        assertTrue ( reader.skipChar ( 'b' ) );
        assertEquals ( 'c', reader.currentCodePoint() );

        reader = new ChainableCodePointReader ( "56" );
        reader.insertString ( "34" );
        reader.insertString ( "12" );
        assertEquals ( '1', reader.currentCodePoint() );
        reader.advance();
        assertEquals ( '2', reader.currentCodePoint() );
        reader.advance();
        assertEquals ( '3', reader.currentCodePoint() );
        reader.advance();
        assertEquals ( '4', reader.currentCodePoint() );
        reader.advance();
        assertEquals ( '5', reader.currentCodePoint() );
        reader.advance();
        assertEquals ( '6', reader.currentCodePoint() );

        reader = new ChainableCodePointReader ( "56" );
        reader.insertString ( "34" );
        reader.insertString ( "12" );
        assertEquals ( "123456", reader.readRemaining() );

        reader = new ChainableCodePointReader ( "1" );
        reader.insertString ( "2" );
        reader.insertString ( "" );
        reader.insertString ( "3" );
        assertEquals ( "321", reader.readRemaining() );
    }

    @Test
    void append() throws IOException {

        ChainableCodePointReader reader = new ChainableCodePointReader ( "12" );
        reader.appendString ( "34" );
        reader.appendString ( "" );
        reader.appendString ( "5" );
        assertEquals ( "12345", reader.readRemaining () );
    }

    @Test
    void mark() throws IOException {

        ChainableCodePointReader reader = new ChainableCodePointReader ( "12" );
        reader.appendString ( "34" );
        reader.appendString ( "" );
        reader.appendString ( "5" );
        reader.setMark ( 100 );
        assertEquals ( "12345", reader.readRemaining() );
        reader.goBackToMark();
        assertEquals ( '1', reader.currentCodePoint() );
        reader.setMark ( 100 );
        assertEquals ( "12345", reader.readRemaining() );
        reader.goBackToMark();
        assertEquals ( '1', reader.currentCodePoint() );

        reader.advance();
        reader.setMark ( 100 );
        assertEquals ( "2345", reader.readRemaining() );
        reader.goBackToMark();
        assertEquals ( '2', reader.currentCodePoint() );
        reader.advance();
        assertEquals ( "345", reader.readRemaining() );

        reader = new ChainableCodePointReader ( "12" );
        reader.appendString ( "34" );
        reader.appendString ( "" );
        reader.appendString ( "5" );
        assertTrue ( reader.isAtString ( "12345" ) );
        reader.advance();
        assertTrue ( reader.isAtString ( "2345" ) );
        reader.advance();
        assertTrue ( reader.isAtString ( "345" ) );
        reader.advance();
        reader.advance();
        assertTrue ( reader.isAtString ( "5" ) );
    }
}
