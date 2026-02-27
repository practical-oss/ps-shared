package dev.ps.shared.text.ioresource.position;

import dev.ps.shared.basics.utilities.file.TempFileUtils;
import dev.ps.shared.basics.utilities.string.StringLineBreakUtil;
import dev.ps.shared.text.range.TextPositionImpl;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URL;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class ReaderResourcePositionTest {

    /* TODO?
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
     */


    @Test
    public void testToString() throws IOException {

        TextPositionImpl l1 = new TextPositionImpl (
            Path.of ( "C:\\foo\\bar\\zar.txt" ), 12, 17, null, null );
        /*
        String expected = """
            File zar.txt (C:\\foo\\bar\\zar.txt)
            Line 12, column 17
            Text line not available""";
     */
        String expected = "12:17\nFile zar.txt (C:\\foo\\bar\\zar.txt)";
        assertEquals ( expected, StringLineBreakUtil.replaceWindowsLineBreaksWithUnixNewLines ( l1.toString() ) );
        // System.out.println ( l1.toString() );

        Path tempFile = TempFileUtils.createNonEmptyTempTextFile ( "line 1\n123456\nline3\n", true );
        TextPositionImpl l2 = new TextPositionImpl (
            tempFile, 2, 5, null, l1 );
        // assertEquals ( "qwe", l2.toString() );
        System.out.println();
        System.out.println ( l2 );

        URL url = new URL ( "http://www.example.org/foo#bar" );
        TextPositionImpl l3 = new TextPositionImpl (
            url, 12345, 177, null, l2 );
        // assertEquals ( "qwe", l3.toString() );
        // System.out.println();
        // System.out.println ( l3.toString() );
    }

    @Test
    void testPath() {

        TextPositionImpl root = new TextPositionImpl ( "123", 1, 2, null, null );
        TextPositionImpl child = new TextPositionImpl ("1\n2", 2, 1, null, root );
        TextPositionImpl childChild = new TextPositionImpl ("1\n2\n33", 3, 2, null, child );

        assertEquals ( List.of ( root ), root.path() );
        assertNull ( root.parentPath() );

        assertEquals ( List.of ( root, child ), child.path() );
        assertEquals ( List.of ( root ), child.parentPath() );

        assertEquals ( List.of ( root, child, childChild ), childChild.path() );
        assertEquals ( List.of ( root, child ), childChild.parentPath() );

        // assertEquals ( "String\nLine 1, column 2\n123", toLF ( root.reversedPathAsString() ) );
        assertEquals ( "1:2\nString", toLF ( root.reversedPathAsString() ) );
        assertNull ( root.reversedParentPathAsString() );

/* TODO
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
 */
    }

    protected static String toLF ( String string ) {
        return StringLineBreakUtil.replaceWindowsLineBreaksWithUnixNewLines ( string );
    }


/*
    @Test
    public void testToLogString () throws IOException {

        TextResourcePosition l1 = new TextResourcePosition (
            12, 17, Path.of ( "C:\\foo\\bar\\zar.txt" ), null );
        assertEquals ( "\"C:\\foo\\bar\\zar.txt\",l 12,c 17", l1.toLogString () );
        // System.out.println ( l1.toLogString () );

        URL url = new URL ( "http://www.example.org/foo\"bar\"#zar" );
        TextResourcePosition l3 = new TextResourcePosition (
            12345, 177, url, l1 );
        assertEquals ( "\"http://www.example.org/foo\"\"bar\"\"#zar\",l 12345,c 177", l3.toLogString () );
        // System.out.println();
        // System.out.println ( l3.toLogString () );
    }
 */
}
