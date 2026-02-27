package dev.ps.shared.text.reader.incubating.unicodedeprecated;

/*
import dev.pp.core.text.location.ReaderResourceSegment;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
 */

class CodePointReaderTest {

/*
    @Test
    void readWhileAsToken () throws IOException {

        CodePointReader reader = new CodePointReader ( "ab😀😀12" );
        assertEquals ( "a 0 false", reader.toDebugString() );
        ReaderResourceSegment token = reader.readWhileAsToken ( i -> i <= 0xFFFF );
        assertNotNull ( token );
        assertEquals ( "ab 0..2", token.toDebugString() );
        assertEquals ( "😀 2 false", reader.toDebugString() );

        token = reader.readWhileAsToken ( i -> i <= 0xFFFF );
        assertNull ( token );
        assertEquals ( "😀 2 false", reader.toDebugString() );

        token = reader.readWhileAsToken ( i -> i >= 0xFFFF );
        assertNotNull ( token );
        assertEquals ( "😀😀 2..4", token.toDebugString() );
        assertEquals ( "1 4 false", reader.toDebugString() );

        token = reader.readWhileAsToken ( i -> i >= 0xFFFF );
        assertNull ( token );
        assertEquals ( "1 4 false", reader.toDebugString() );

        token = reader.readWhileAsToken ( i -> i <= 0xFFFF );
        assertNotNull ( token );
        assertEquals ( "12 4..6", token.toDebugString() );
        assertEquals ( "null 6 true", reader.toDebugString() );

        token = reader.readWhileAsToken ( i -> i <= 0xFFFF );
        assertNull ( token );
        assertEquals ( "null 6 true", reader.toDebugString() );

        // Empty String
        reader = new CodePointReader ( "" );
        assertEquals ( "null 0 true", reader.toDebugString() );
        token = reader.readWhileAsToken ( i -> i <= 0xFFFF );
        assertNull ( token );

        // One Code Point
        reader = new CodePointReader ( "😀" );
        assertEquals ( "😀 0 false", reader.toDebugString() );
        token = reader.readWhileAsToken ( i -> i <= 0xFFFF );
        assertNull ( token );
        assertEquals ( "😀 0 false", reader.toDebugString() );

        token = reader.readWhileAsToken ( i -> i >= 0xFFFF );
        assertNotNull ( token );
        assertEquals ( "😀 0..1", token.toDebugString() );
        assertEquals ( "null 1 true", reader.toDebugString() );
    }
 */
}
