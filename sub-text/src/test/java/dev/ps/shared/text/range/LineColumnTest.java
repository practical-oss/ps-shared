package dev.ps.shared.text.range;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LineColumnTest {

    @Test
    void testComparisons() {

        LineColumn lc_3_4 = new LineColumn ( 3, 4 );
        LineColumn lc_5_6 = new LineColumn ( 5, 6 );

        assertTrue ( lc_3_4.compareTo ( lc_5_6 ) < 0 );
        assertTrue ( lc_5_6.compareTo ( lc_3_4 ) > 0 );
        assertEquals ( 0, lc_3_4.compareTo ( new LineColumn ( 3, 4 ) ) );

        assertTrue ( lc_3_4.equals ( new LineColumn ( 3, 4 ) ) );
        assertFalse ( lc_3_4.equals ( lc_5_6 ) );

        assertTrue ( lc_3_4.isBefore ( lc_5_6 ) );
        assertTrue ( lc_3_4.isBeforeOrEqual ( lc_5_6 ) );
        assertTrue ( lc_5_6.isAfter ( lc_3_4 ) );
        assertTrue ( lc_5_6.isAfterOrEqual ( lc_3_4 ) );
    }

    @Test
    void isWithin() {

        LineColumn lc_3_4 = new LineColumn ( 3, 4 );
        LineColumn lc_5_6 = new LineColumn ( 5, 6 );

        assertTrue ( new LineColumn ( 3, 4 ).isWithin ( lc_3_4, lc_5_6 ) );
        assertTrue ( new LineColumn ( 4, 1 ).isWithin ( lc_3_4, lc_5_6 ) );
        assertTrue ( new LineColumn ( 5, 6 ).isWithin ( lc_3_4, lc_5_6 ) );

        assertFalse ( new LineColumn ( 3, 3 ).isWithin ( lc_3_4, lc_5_6 ) );
        assertFalse ( new LineColumn ( 5, 7 ).isWithin ( lc_3_4, lc_5_6 ) );
    }
}
