package dev.ps.shared.text.ioresource.position;

/*
import dev.pp.core.basics.utilities.string.StringLineBreakUtil;
import dev.pp.core.text.location.position.TextPositionImpl;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
 */

public class TextPositionImplTest {

    /*
    @Test
    void testCreationAndAccessors() {
        TextPositionImpl pos = new TextPositionImpl ( 10, 20 );
        assertEquals (10, pos.startLine () );
        assertEquals (20, pos.startColumn () );
    }

    @Test
    void testValidation() {
        assertThrows ( IllegalArgumentException.class, () -> new TextPositionImpl ( 0, 5 ) );
        assertThrows ( IllegalArgumentException.class, () -> new TextPositionImpl ( 5, 0 ) );
    }

    @Test
    void testEquality() {
        TextPositionImpl p1 = new TextPositionImpl (1, 1);
        TextPositionImpl p2 = new TextPositionImpl (1, 1);
        TextPositionImpl p3 = new TextPositionImpl (2, 1);
        assertEquals ( p1, p2 );
        assertNotEquals ( p1, p3 );
    }

    @Test
    void testComparison() {
        TextPositionImpl p1 = new TextPositionImpl (1, 1);
        TextPositionImpl p2 = new TextPositionImpl (1, 2);
        TextPositionImpl p3 = new TextPositionImpl (2, 1);

        assertTrue(p1.compareTo(p1) == 0);
        assertTrue(p1.compareTo(p2) < 0);
        assertTrue(p2.compareTo(p1) > 0);
        assertTrue(p1.compareTo(p3) < 0);
    }
     */

    /*
    @Test
    void testIsWithin() {
        TextPositionImpl start = new TextPositionImpl (2, 5);
        TextPositionImpl end = new TextPositionImpl (4, 10);

        TextPositionImpl mid = new TextPositionImpl (3, 1);
        TextPositionImpl before = new TextPositionImpl (2, 4);
        TextPositionImpl after = new TextPositionImpl (5, 1);

        assertTrue(mid.isWithin(start, end));
        assertFalse(before.isWithin(start, end));
        assertFalse(after.isWithin(start, end));
    }

    @Test
    void testToString() {
        assertEquals ( "Line 1, column 10", new TextPositionImpl (1, 10).toString() );
    }
     */

/*
    @Test
    void testPath() {

        TextPositionImpl root = new TextPositionImpl (1, 10);
        TextPositionImpl child = new TextPositionImpl (2, 20, null, root );
        TextPositionImpl childChild = new TextPositionImpl (3, 30, null, child );

        assertEquals ( List.of ( root ), root.path() );
        assertNull ( root.parentPath() );

        assertEquals ( List.of ( root, child ), child.path() );
        assertEquals ( List.of ( root ), child.parentPath() );

        assertEquals ( List.of ( root, child, childChild ), childChild.path() );
        assertEquals ( List.of ( root, child ), childChild.parentPath() );

        assertEquals ( "Line 1, column 10", root.reversedPathAsString() );
        assertNull ( root.reversedParentPathAsString() );

        assertEquals ( """
            Line 2, column 20
            >
            Line 1, column 10""", toLF ( child.reversedPathAsString() ) );

        assertEquals ( "Line 1, column 10", child.reversedParentPathAsString() );

        assertEquals ( """
            Line 3, column 30
            >
            Line 2, column 20
            >
            Line 1, column 10""", toLF ( childChild.reversedPathAsString() ) );

        assertEquals ( """
            Line 2, column 20
            >
            Line 1, column 10""", toLF ( childChild.reversedParentPathAsString() ) );
    }

    protected static String toLF ( String string ) {
        return StringLineBreakUtil.replaceWindowsLineBreaksWithUnixNewLines ( string );
    }
*/
}
