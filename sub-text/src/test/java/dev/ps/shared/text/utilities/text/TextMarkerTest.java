package dev.ps.shared.text.utilities.text;

class TextMarkerTest {

    /*
    // TODO remove
    @Test
    public void insertInlineMarker() {

        assertEquals ( " M 12345", TextMarker.insertInlineMarker ( "12345", 1, " M " ) );
        assertEquals ( "1 M 2345", TextMarker.insertInlineMarker ( "12345", 2, " M " ) );
        assertEquals ( "1234 M 5", TextMarker.insertInlineMarker ( "12345", 5, " M " ) );
        assertEquals ( "12345 M ", TextMarker.insertInlineMarker ( "12345", 6, " M " ) );
        assertEquals ( " M ", TextMarker.insertInlineMarker ( "", 1, " M " ) );
    }

    @ParameterizedTest
    @CsvSource ( {
        "12345, 1, ' M ', ' M 12345'",
        "12345, 1 , ==>, ==>12345",
        "12345, 2 , ==>, 1==>2345",
        "12345, 5 , ==>, 1234==>5",
        "12345, 6 , ==>, 12345==>" } )
    void insertInlineMarker ( String line, int position, String marker, String expected ) {
        assertEquals ( expected, TextMarker.insertInlineMarker ( line, position, marker ) );
    }
     */

    /*
    @Test
    public void createMarkerLineForTextLine() {

        assertEquals ( " ^^", TextMarker.createMarkerLineForTextLine ( "12345", 1, '^', 2 ) );

        assertEquals ( "^",    TextMarker.createMarkerLineForTextLine ( "123", 0, '^', 1 ) );
        assertEquals ( "^^",   TextMarker.createMarkerLineForTextLine ( "123", 0, '^', 2 ) );
        assertEquals ( "^^^",  TextMarker.createMarkerLineForTextLine ( "123", 0, '^', 3 ) );
        assertEquals ( "^^^^", TextMarker.createMarkerLineForTextLine ( "123", 0, '^', 4 ) );
        assertEquals ( "^^^^", TextMarker.createMarkerLineForTextLine ( "123", 0, '^', 5 ) );

        assertEquals ( "   ^", TextMarker.createMarkerLineForTextLine ( "123", 3, '^', 1 ) );
        assertEquals ( "   ^", TextMarker.createMarkerLineForTextLine ( "123", 3, '^', 3 ) );

        assertEquals ( "^", TextMarker.createMarkerLineForTextLine ( "", 0, '^', 1 ) );

        assertThrows ( AssertionError.class, () -> TextMarker.createMarkerLineForTextLine ( "123", 4, '^', 2 ) );
    }
     */

    /*
    @Test
    public void appendMarkerLineToTextLine() {

        String expected = "12345" + StringConstants.OS_LINE_BREAK +
                          " ^^";
        assertEquals ( expected, TextMarker.appendMarkerLineToTextLine ( "12345", 1, '^', 2 ) );
    }
     */

    /*
    @Test
    public void breakSingleTextLineAndInsertMarkerLine() {

        // empty line

        String expected = "" + StringConstants.OS_LINE_BREAK +
                          "^";
        assertEquals ( expected, TextMarker.breakSingleTextLineAndInsertMarkerLine (
            "", 0, '^', 1, false, null ) );

        // single line

        expected = "012345" + StringConstants.OS_LINE_BREAK +
                          "  ^^^";
        assertEquals ( expected, TextMarker.breakSingleTextLineAndInsertMarkerLine (
            "012345", 2, '^', 3, false, null ) );

        expected = "012345" + StringConstants.OS_LINE_BREAK +
                   "^^";
        assertEquals ( expected, TextMarker.breakSingleTextLineAndInsertMarkerLine (
            "012345", 0, '^', 2, false, null ) );

        expected = "012345" + StringConstants.OS_LINE_BREAK +
                   "     ^^";
        assertEquals ( expected, TextMarker.breakSingleTextLineAndInsertMarkerLine (
            "012345", 5, '^', 3, false, null ) );

        expected = "012345" + StringConstants.OS_LINE_BREAK +
                   "      ^";
        assertEquals ( expected, TextMarker.breakSingleTextLineAndInsertMarkerLine (
            "012345", 6, '^', 3, false, null ) );


        // remove indent

        expected = "345" + StringConstants.OS_LINE_BREAK +
                   "^";
        assertEquals ( expected, TextMarker.breakSingleTextLineAndInsertMarkerLine (
            "   345", 3, '^', 1, true, null ) );

        expected = "123" + StringConstants.OS_LINE_BREAK +
                   "^";
        assertEquals ( expected, TextMarker.breakSingleTextLineAndInsertMarkerLine (
            " 123", 1, '^', 1, true, null ) );

        expected = "012" + StringConstants.OS_LINE_BREAK +
                   " ^";
        assertEquals ( expected, TextMarker.breakSingleTextLineAndInsertMarkerLine (
            "012", 1, '^', 1, true, null ) );

        expected = "345" + StringConstants.OS_LINE_BREAK +
                   "   ^";
        assertEquals ( expected, TextMarker.breakSingleTextLineAndInsertMarkerLine (
            "   345", 6, '^', 1, true, null ) );

        expected = "   " + StringConstants.OS_LINE_BREAK +
                   " ^";
        assertEquals ( expected, TextMarker.breakSingleTextLineAndInsertMarkerLine (
            "   ", 1, '^', 1, true, null ) );

        expected = "   345" + StringConstants.OS_LINE_BREAK +
                   " ^";
        assertEquals ( expected, TextMarker.breakSingleTextLineAndInsertMarkerLine (
            "   345", 1, '^', 1, true, null ) );


        // multiple lines

        expected = "012 " + StringConstants.OS_LINE_BREAK +
                   "^^" + StringConstants.OS_LINE_BREAK +
                   "456";
        assertEquals ( expected, TextMarker.breakSingleTextLineAndInsertMarkerLine (
            "012 456", 0, '^', 2, true, 4 ) );

        expected = "012 " + StringConstants.OS_LINE_BREAK +
                   " ^^" + StringConstants.OS_LINE_BREAK +
                   "456";
        assertEquals ( expected, TextMarker.breakSingleTextLineAndInsertMarkerLine (
            "012 456", 1, '^', 2, true, 4 ) );

        expected = "012 " + StringConstants.OS_LINE_BREAK +
                   "  ^^" + StringConstants.OS_LINE_BREAK +
                   "456";
        assertEquals ( expected, TextMarker.breakSingleTextLineAndInsertMarkerLine (
            "012 456", 2, '^', 2, true, 4 ) );

        expected = "012 " + StringConstants.OS_LINE_BREAK +
                   "   ^^" + StringConstants.OS_LINE_BREAK +
                   "456";
        assertEquals ( expected, TextMarker.breakSingleTextLineAndInsertMarkerLine (
            "012 456", 3, '^', 2, true, 4 ) );

        expected = "012 " + StringConstants.OS_LINE_BREAK +
                   "456" + StringConstants.OS_LINE_BREAK +
                   "^^";
        assertEquals ( expected, TextMarker.breakSingleTextLineAndInsertMarkerLine (
            "012 456", 4, '^', 2, true, 4 ) );

        expected = "012 " + StringConstants.OS_LINE_BREAK +
                   "456" + StringConstants.OS_LINE_BREAK +
                   " ^^";
        assertEquals ( expected, TextMarker.breakSingleTextLineAndInsertMarkerLine (
            "012 456", 5, '^', 2, true, 4 ) );

        expected = "012 " + StringConstants.OS_LINE_BREAK +
                   "456" + StringConstants.OS_LINE_BREAK +
                   "  ^^";
        assertEquals ( expected, TextMarker.breakSingleTextLineAndInsertMarkerLine (
            "012 456", 6, '^', 2, true, 4 ) );

        expected = "012 " + StringConstants.OS_LINE_BREAK +
                   "456" + StringConstants.OS_LINE_BREAK +
                   "   ^";
        assertEquals ( expected, TextMarker.breakSingleTextLineAndInsertMarkerLine (
            "012 456", 7, '^', 2, true, 4 ) );

        String textLine = "012 456 89012 45 789012345";
        expected = "012 456" + StringConstants.OS_LINE_BREAK +
                   " 89012 " + StringConstants.OS_LINE_BREAK +
                   "45 " + StringConstants.OS_LINE_BREAK +
                   "7890123" + StringConstants.OS_LINE_BREAK +
                   "    ^^" + StringConstants.OS_LINE_BREAK +
                   "45";
        assertEquals ( expected, TextMarker.breakSingleTextLineAndInsertMarkerLine (
            textLine, 21, '^', 2, true, 7 ) );
    }
     */
}
