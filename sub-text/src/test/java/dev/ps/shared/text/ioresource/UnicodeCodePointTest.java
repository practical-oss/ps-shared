package dev.ps.shared.text.ioresource;

import static org.junit.jupiter.api.Assertions.*;

import dev.ps.shared.text.unicode.SurrogatesPair;
import dev.ps.shared.text.unicode.CodePointWrapper;
import org.junit.jupiter.api.Test;

class UnicodeCodePointTest {

    @Test
    void testIntConstructor() {

        CodePointWrapper ucp = new CodePointWrapper ( 0x41 ); // A
        assertEquals ( 0x41, ucp.codePoint() );
        assertEquals ( "A", ucp.toString() );
        assertEquals ("U+0041", ucp.toHexString() );
        assertEquals ( "A (U+0041)", ucp.toDebugString() );

        ucp = new CodePointWrapper ( 0x1F600 ); // 😀
        assertEquals ( 0x1F600, ucp.codePoint() );
        assertEquals ( "😀", ucp.toString() );
        assertEquals ("U+1F600", ucp.toHexString() );
        assertEquals ( "😀 (U+1F600)", ucp.toDebugString() );
    }

    @Test
    void testCharConstructor() {

        CodePointWrapper ucp = new CodePointWrapper ( 'A' );
        assertEquals ( 0x0041, ucp.codePoint() );

        assertThrows ( IllegalArgumentException.class, () -> new CodePointWrapper ( '\uD800' ) ); // High surrogate
    }

    @Test
    void testSurrogatePairConstructor() {

        CodePointWrapper ucp = new CodePointWrapper ( '\uD83D', '\uDE00' ); // 😀
        assertEquals ( 0x1F600, ucp.codePoint());

        assertThrows ( IllegalArgumentException.class, () -> new CodePointWrapper ( '\uD800', 'A' ) ); // Invalid pair
    }

    @Test
    void testStringConstructor() {

        CodePointWrapper ucp = CodePointWrapper.of ( "😀" );
        assertEquals(0x1F600, ucp.codePoint());

        assertThrows ( IllegalArgumentException.class, () -> CodePointWrapper.of ( "" ) );
        assertThrows ( IllegalArgumentException.class, () -> CodePointWrapper.of ( "AB" ) );
    }

    @Test
    void testStringAndIndexConstructor() {

        CodePointWrapper ucp = CodePointWrapper.of ("😀A", 0 );
        assertEquals ( 0x1F600, ucp.codePoint() );

        ucp = CodePointWrapper.of ("😀A", 1 );
        assertEquals ( 0x41, ucp.codePoint() );

        ucp = CodePointWrapper.of ("A😀", 0 );
        assertEquals ( 0x41, ucp.codePoint() );

        ucp = CodePointWrapper.of ("A😀", 1 );
        assertEquals ( 0x1F600, ucp.codePoint() );

        assertThrows ( Exception.class, () -> CodePointWrapper.of ( "AB", 2 ) );
    }


    @Test
    void testToChar() {

        CodePointWrapper ucp = new CodePointWrapper ('A') ;
        assertEquals ( 'A', ucp.toChar() );

        ucp = new CodePointWrapper ( 0x1F600 ); // 😀
        assertThrows ( IllegalStateException.class, ucp::toChar );
    }

    @Test
    void testToChars() {

        CodePointWrapper ucp = new CodePointWrapper ('A') ;
        assertEquals ( 1, ucp.toChars().length );
        assertEquals ( 'A', ucp.toChars()[0] );

        ucp = new CodePointWrapper ( 0x1F600 ); // 😀
        assertEquals ( 2, ucp.toChars().length );
        assertEquals ( '\uD83D', ucp.toChars()[0] );
        assertEquals ( '\uDE00', ucp.toChars()[1] );
    }

    @Test
    void testToSurrogates() {

        CodePointWrapper ucp = new CodePointWrapper ( 0x1F600 ); // 😀
        SurrogatesPair surrogates = ucp.toSurrogates();
        assertEquals ( '\uD83D', surrogates.high() );
        assertEquals ( '\uDE00', surrogates.low() );

        ucp = new CodePointWrapper ( 'A' );
        assertThrows ( IllegalStateException.class, ucp::toSurrogates );
    }

    @Test
    void testSurrogatesRecordValidation() {
        assertThrows ( IllegalArgumentException.class,
            () -> new SurrogatesPair ( 'A', '\uDE00') ); // Invalid high surrogate
    }
}
