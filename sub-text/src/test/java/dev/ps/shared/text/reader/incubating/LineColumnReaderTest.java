package dev.ps.shared.text.reader.incubating;

@Deprecated
class LineColumnReaderTest {


/*
    // TODO delete
    private void toDelete() throws Exception {
        LineNumberReader lineNumberReader = new LineNumberReader ( null );
        StringReader sr = new StringReader ( "123" );
        FileReader fr = new FileReader ( "123" );
    }

    private LineColumnReader createReader ( @NotNull String string ) {
        return new LineColumnReader ( new StringReader ( string ) );
    }

    String createLines ( int numLines ) {

        StringBuilder sb = new StringBuilder();
        for ( int line = 1; line <= numLines; line++ ) {
            for ( int i = 1; i <= 10; i++ ) {
                sb.append ( "1234567890" );
            }
            sb.append ( "\n" );
        }
        return sb.toString();
    }

    void measureReadTime (
        @NotNull String taskName,
        @NotNull Reader reader,
        @NotNull Stopwatch stopwatch ) throws IOException {

        for ( int i = 1; i <= 1; i++ ) {
            stopwatch.measureTime ( taskName, () -> {
                try {
                    while ( reader.read () != -1 ) {
                    }
                    ;
                } catch ( IOException e ) {
                    e.printStackTrace ();
                }
            } );
        }
    }

    @Test
    void readTime() throws IOException {

        LineColumnReader reader = createReader ( createLines ( 1_000_000 ) );
        BufferedReader bufferedReader = new BufferedReader (
            new StringReader ( createLines ( 1_000_000 ) ) );
        Stopwatch stopwatch = new Stopwatch ();
        measureReadTime ( "BufferedReader", bufferedReader, stopwatch );
        measureReadTime ( "TextReader", reader, stopwatch );

        stopwatch.createReport();
    }

    @Test
    void iteration() throws IOException {

        try ( LineColumnReader reader = new LineColumnReader ( new StringReaderResource ( "abc" ), null ) ) {

            // at start
            assertThrows ( RuntimeException.class, reader::currentChar );
            assertThrows ( RuntimeException.class, reader::currentCodePoint );
            assertThrows ( RuntimeException.class, reader::currentLine );
            assertThrows ( RuntimeException.class, reader::currentColumn );
            assertThrows ( RuntimeException.class, reader::currentCharOffset );
            assertThrows ( RuntimeException.class, reader::currentPosition );
            assertThrows ( RuntimeException.class, reader::currentResourcePosition );
            Assertions.assertTrue ( reader.isAtStart () );
            Assertions.assertFalse ( reader.isAtChar () );
            Assertions.assertFalse ( reader.isAtEnd () );
            assertNull ( reader.isEmptyReader () );

            // a
            Assertions.assertEquals ( 'a', reader.read () );
            Assertions.assertEquals ( 'a', reader.currentChar () );
            Assertions.assertEquals ( 'a', reader.currentCodePoint () );
            Assertions.assertEquals ( 1, reader.currentLine () );
            Assertions.assertEquals ( 1, reader.currentColumn () );
            Assertions.assertEquals ( 0, reader.currentCharOffset () );
            Assertions.assertEquals ( "1:1,a", reader.currentPosition ().toDebugString () );
            Assertions.assertEquals ( "1:1,a", reader.currentResourcePosition ().toDebugString () );
            Assertions.assertFalse ( reader.isAtStart () );
            Assertions.assertTrue ( reader.isAtChar () );
            Assertions.assertFalse ( reader.isAtEnd () );
            Assertions.assertFalse ( reader.isEmptyReader () );

            // b
            Assertions.assertEquals ( 'b', reader.read () );
            Assertions.assertEquals ( 'b', reader.currentChar () );
            Assertions.assertEquals ( 'b', reader.currentCodePoint () );
            Assertions.assertEquals ( 1, reader.currentLine () );
            Assertions.assertEquals ( 2, reader.currentColumn () );
            Assertions.assertEquals ( 1, reader.currentCharOffset () );
            Assertions.assertEquals ( "1:2,b", reader.currentPosition ().toDebugString () );
            Assertions.assertEquals ( "1:2,b", reader.currentResourcePosition ().toDebugString () );
            Assertions.assertFalse ( reader.isAtStart () );
            Assertions.assertTrue ( reader.isAtChar () );
            Assertions.assertFalse ( reader.isAtEnd () );
            Assertions.assertFalse ( reader.isEmptyReader () );

            // c
            Assertions.assertEquals ( 'c', reader.read () );
            Assertions.assertEquals ( 'c', reader.currentChar () );
            Assertions.assertEquals ( 'c', reader.currentCodePoint () );
            Assertions.assertEquals ( 1, reader.currentLine () );
            Assertions.assertEquals ( 3, reader.currentColumn () );
            Assertions.assertEquals ( 2, reader.currentCharOffset () );
            Assertions.assertEquals ( "1:3,c", reader.currentPosition ().toDebugString () );
            Assertions.assertEquals ( "1:3,c", reader.currentResourcePosition ().toDebugString () );
            Assertions.assertFalse ( reader.isAtStart () );
            Assertions.assertTrue ( reader.isAtChar () );
            Assertions.assertFalse ( reader.isAtEnd () );
            Assertions.assertFalse ( reader.isEmptyReader () );

            // at end
            Assertions.assertEquals ( -1, reader.read () );
            Assertions.assertEquals ( 'c', reader.currentChar () );
            Assertions.assertEquals ( 'c', reader.currentCodePoint () );
            Assertions.assertEquals ( 1, reader.currentLine () );
            Assertions.assertEquals ( 3, reader.currentColumn () );
            Assertions.assertEquals ( 2, reader.currentCharOffset () );
            Assertions.assertEquals ( "1:3,c", reader.currentPosition ().toDebugString () );
            Assertions.assertEquals ( "1:3,c", reader.currentResourcePosition ().toDebugString () );
            Assertions.assertFalse ( reader.isAtStart () );
            Assertions.assertFalse ( reader.isAtChar () );
            Assertions.assertTrue ( reader.isAtEnd () );
            Assertions.assertFalse ( reader.isEmptyReader () );

            // at end
            Assertions.assertEquals ( -1, reader.read () );
            Assertions.assertEquals ( 'c', reader.currentChar () );
            Assertions.assertEquals ( 'c', reader.currentCodePoint () );
            Assertions.assertEquals ( 1, reader.currentLine () );
            Assertions.assertEquals ( 3, reader.currentColumn () );
            Assertions.assertEquals ( 2, reader.currentCharOffset () );
            Assertions.assertEquals ( "1:3,c", reader.currentPosition ().toDebugString () );
            Assertions.assertEquals ( "1:3,c", reader.currentResourcePosition ().toDebugString () );
            Assertions.assertFalse ( reader.isAtStart () );
            Assertions.assertFalse ( reader.isAtChar () );
            Assertions.assertTrue ( reader.isAtEnd () );
            Assertions.assertFalse ( reader.isEmptyReader () );
        }
    }

    @Test
    void emptyText() throws IOException {

        try ( LineColumnReader reader = new LineColumnReader ( new StringReaderResource ( "" ), null ) ) {

            assertThrows ( RuntimeException.class, reader::currentChar );
            assertThrows ( RuntimeException.class, reader::currentCodePoint );
            assertThrows ( RuntimeException.class, reader::currentLine );
            assertThrows ( RuntimeException.class, reader::currentColumn );
            assertThrows ( RuntimeException.class, reader::currentPosition );
            assertThrows ( RuntimeException.class, reader::currentResourcePosition );
            Assertions.assertTrue ( reader.isAtStart() );
            Assertions.assertFalse ( reader.isAtChar() );
            Assertions.assertFalse ( reader.isAtEnd() );
            assertNull ( reader.isEmptyReader() );

            Assertions.assertEquals ( -1, reader.read () );
            assertThrows ( RuntimeException.class, reader::currentChar );
            assertThrows ( RuntimeException.class, reader::currentCodePoint );
            assertThrows ( RuntimeException.class, reader::currentLine );
            assertThrows ( RuntimeException.class, reader::currentColumn );
            assertThrows ( RuntimeException.class, reader::currentPosition );
            assertThrows ( RuntimeException.class, reader::currentResourcePosition );
            Assertions.assertFalse ( reader.isAtStart() );
            Assertions.assertFalse ( reader.isAtChar() );
            Assertions.assertTrue ( reader.isAtEnd() );
            Assertions.assertTrue ( reader.isEmptyReader() );

            Assertions.assertEquals ( -1, reader.read () );
            assertThrows ( RuntimeException.class, reader::currentChar );
            assertThrows ( RuntimeException.class, reader::currentCodePoint );
            assertThrows ( RuntimeException.class, reader::currentLine );
            assertThrows ( RuntimeException.class, reader::currentColumn );
            assertThrows ( RuntimeException.class, reader::currentPosition );
            assertThrows ( RuntimeException.class, reader::currentResourcePosition );
            Assertions.assertFalse ( reader.isAtStart() );
            Assertions.assertFalse ( reader.isAtChar() );
            Assertions.assertTrue ( reader.isAtEnd() );
            Assertions.assertTrue ( reader.isEmptyReader() );
        }
    }

    @Test
    void currentState() throws IOException {

        try ( LineColumnReader reader = createReader ( "12\n45\r\n8\n\nA" ) ) {

            assertEquals ( '1', (char) reader.read () );
            Assertions.assertEquals ( "1:1,1", reader.currentStateAsString () );

            assertEquals ( '2', (char) reader.read () );
            Assertions.assertEquals ( "1:2,2", reader.currentStateAsString () );

            assertEquals ( '\n', (char) reader.read () );
            Assertions.assertEquals ( "1:3,\n", reader.currentStateAsString () );

            assertEquals ( '4', (char) reader.read () );
            Assertions.assertEquals ( "2:1,4", reader.currentStateAsString () );

            assertEquals ( '5', (char) reader.read () );
            Assertions.assertEquals ( "2:2,5", reader.currentStateAsString () );

            assertEquals ( '\r', (char) reader.read () );
            Assertions.assertEquals ( "2:3,\r", reader.currentStateAsString () );

            assertEquals ( '\n', (char) reader.read () );
            Assertions.assertEquals ( "2:4,\n", reader.currentStateAsString () );

            assertEquals ( '8', (char) reader.read () );
            Assertions.assertEquals ( "3:1,8", reader.currentStateAsString () );

            assertEquals ( '\n', (char) reader.read () );
            Assertions.assertEquals ( "3:2,\n", reader.currentStateAsString () );

            assertEquals ( '\n', (char) reader.read () );
            Assertions.assertEquals ( "4:1,\n", reader.currentStateAsString () );

            assertEquals ( 'A', (char) reader.read () );
            Assertions.assertEquals ( "5:1,A", reader.currentStateAsString () );

            Assertions.assertEquals ( -1, reader.read () );
            // assertEquals ( "5:2,\u0000", reader.currentStateAsString() );
            Assertions.assertEquals ( "5:1,A", reader.currentStateAsString () );
        }

        try ( LineColumnReader reader = createReader ( "12\n4" ) ) {
            char[] chars = new char[3];
            Assertions.assertEquals ( 3, reader.read ( chars, 0, 3 ) );
            assertEquals ( "12\n", new String ( chars ) );
            Assertions.assertEquals ( "1:3,\n", reader.currentStateAsString () );
        }

        try ( LineColumnReader reader = createReader ( "12\n45\r\n8\n\nA" ) ) {
            char[] chars = new char[20];
            Assertions.assertEquals ( 11, reader.read ( chars, 0, 20 ) );
            assertEquals ( "12\n45\r\n8\n\nA", new String ( chars, 0, 11 ) );
            Assertions.assertEquals ( "5:1,A", reader.currentStateAsString () );
        }
    }


    // Reader Methods

    @Test
    void readOneChar() throws IOException {

        try ( LineColumnReader reader = createReader ( "a\nc" ) ) {

            Assertions.assertEquals ( 'a', reader.read () );
            Assertions.assertEquals ( 'a', reader.currentChar () );
            Assertions.assertEquals ( 'a', reader.currentCodePoint () );
            Assertions.assertEquals ( 1, reader.currentLine () );
            Assertions.assertEquals ( 1, reader.currentColumn () );
            Assertions.assertEquals ( 0, reader.currentCharOffset () );
            Assertions.assertEquals ( "1:1,a", reader.currentPosition ().toDebugString () );
            // Assertions.assertEquals ( "1:1,a", reader.currentResourcePosition ().toDebugString () );
            Assertions.assertFalse ( reader.isAtStart () );
            Assertions.assertTrue ( reader.isAtChar () );
            Assertions.assertFalse ( reader.isAtEnd () );
            Assertions.assertFalse ( reader.isEmptyReader () );

            // \n
            Assertions.assertEquals ( '\n', reader.read () );
            Assertions.assertEquals ( '\n', reader.currentChar () );
            Assertions.assertEquals ( '\n', reader.currentCodePoint () );
            Assertions.assertEquals ( 1, reader.currentLine () );
            Assertions.assertEquals ( 2, reader.currentColumn () );
            Assertions.assertEquals ( 1, reader.currentCharOffset () );
            Assertions.assertEquals ( "1:2,\n", reader.currentPosition ().toDebugString () );
            // Assertions.assertEquals ( "1:2,\n", reader.currentResourcePosition ().toDebugString () );
            Assertions.assertFalse ( reader.isAtStart () );
            Assertions.assertTrue ( reader.isAtChar () );
            Assertions.assertFalse ( reader.isAtEnd () );
            Assertions.assertFalse ( reader.isEmptyReader () );

            // c
            Assertions.assertEquals ( 'c', reader.read () );
            Assertions.assertEquals ( 'c', reader.currentChar () );
            Assertions.assertEquals ( 'c', reader.currentCodePoint () );
            Assertions.assertEquals ( 2, reader.currentLine () );
            Assertions.assertEquals ( 1, reader.currentColumn () );
            Assertions.assertEquals ( 2, reader.currentCharOffset () );
            Assertions.assertEquals ( "2:1,c", reader.currentPosition ().toDebugString () );
            // Assertions.assertEquals ( "2:1,c", reader.currentResourcePosition ().toDebugString () );
            Assertions.assertFalse ( reader.isAtStart () );
            Assertions.assertTrue ( reader.isAtChar () );
            Assertions.assertFalse ( reader.isAtEnd () );
            Assertions.assertFalse ( reader.isEmptyReader () );

            // at end
            Assertions.assertEquals ( -1, reader.read () );
            Assertions.assertEquals ( 'c', reader.currentChar () );
            Assertions.assertEquals ( 'c', reader.currentCodePoint () );
            Assertions.assertEquals ( 2, reader.currentLine () );
            Assertions.assertEquals ( 1, reader.currentColumn () );
            Assertions.assertEquals ( 2, reader.currentCharOffset () );
            Assertions.assertEquals ( "2:1,c", reader.currentPosition ().toDebugString () );
            // Assertions.assertEquals ( "2:1,c", reader.currentResourcePosition ().toDebugString () );
            Assertions.assertFalse ( reader.isAtStart () );
            Assertions.assertFalse ( reader.isAtChar () );
            Assertions.assertTrue ( reader.isAtEnd () );
            Assertions.assertFalse ( reader.isEmptyReader () );
        }
    }

    @Test
    void readFullCharArray() throws IOException {

        try ( LineColumnReader reader = createReader ( "1234|abcd|56" ) ) {

            // 1234|abcd|12
            // 123456789012
            char[] charArray = new char[ 4 ];
            assertEquals ( 4, reader.read ( charArray ) );
            assertArrayEquals ( new char[]{'1', '2', '3', '4'}, charArray );
            assertEquals ( "1:4,4", reader.currentStateAsString () );

            assertEquals ( '|', reader.read () );
            assertEquals ( "1:5,|", reader.currentStateAsString () );

            assertEquals ( 4, reader.read ( charArray ) );
            assertArrayEquals ( new char[]{'a', 'b', 'c', 'd'}, charArray );
            assertEquals ( "1:9,d", reader.currentStateAsString () );

            assertEquals ( '|', reader.read () );
            assertEquals ( "1:10,|", reader.currentStateAsString () );

            assertEquals ( 2, reader.read ( charArray ) );
            assertArrayEquals ( new char[]{'5', '6', 'c', 'd'}, charArray );
            assertEquals ( "1:12,6", reader.currentStateAsString () );
        }

        // Buffer smaller than text
        try ( LineColumnReader reader = createReader ( "1234" ) ) {
            char[] charArray = new char[ 3 ];
            assertEquals ( 3, reader.read ( charArray ) );
            assertArrayEquals ( new char[]{'1', '2', '3'}, charArray );
            assertEquals ( "1:3,3", reader.currentStateAsString() );
        }

        // Buffer size = text size
        try ( LineColumnReader reader = createReader ( "1234" ) ) {
            char[] charArray = new char[ 4 ];
            assertEquals ( 4, reader.read ( charArray ) );
            assertArrayEquals ( new char[]{'1', '2', '3', '4'}, charArray );
            assertEquals ( "1:4,4", reader.currentStateAsString() );
            assertFalse ( reader.isAtEnd() );
        }

        // Buffer bigger than text
        try ( LineColumnReader reader = createReader ( "1234" ) ) {
            char[] charArray = new char[ 5 ];
            Arrays.fill ( charArray, '?' );
            assertEquals ( 4, reader.read ( charArray ) );
            assertArrayEquals ( new char[]{'1', '2', '3', '4', '?'}, charArray );
            assertEquals ( "1:4,4", reader.currentStateAsString() );
            assertFalse ( reader.isAtEnd() );
        }

        // String composed of one character
        try ( LineColumnReader reader = createReader ( "1" ) ) {
            char[] charArray = new char[ 3 ];
            Arrays.fill ( charArray, '?' );
            assertEquals ( 1, reader.read ( charArray ) );
            assertArrayEquals ( new char[]{'1', '?', '?'}, charArray );
            assertEquals ( "1:1,1", reader.currentStateAsString() );
            assertFalse ( reader.isAtEnd() );
        }

        // Empty string
        try ( LineColumnReader reader = createReader ( "" ) ) {
            char[] charArray = new char[ 3 ];
            Arrays.fill ( charArray, '?' );
            assertEquals ( -1, reader.read ( charArray ) );
            assertArrayEquals ( new char[]{'?', '?', '?'}, charArray );
            assertEquals ( "1:0,\u0000", reader.currentStateAsString() );
            assertTrue ( reader.isAtEnd() );
            assertTrue ( reader.isEmptyReader() );
        }

        // Empty array (length == 0)
        try ( LineColumnReader reader = createReader ( "abc" ) ) {
            char[] charArray = new char[0];
            assertEquals ( 0, reader.read ( charArray ) );
            assertEquals ( 'a', reader.read() );
            assertEquals ( "1:1,a", reader.currentStateAsString() );
        }
    }

    @Test
    void readPartialCharArray() throws IOException {
        // TODO
    }

    @Test
    void readCharBuffer() throws IOException {
        // TODO
    }

    @Test
    void skip() throws IOException {

        try ( Reader reader = new StringReader ( "123456" ) ) {
            long result = reader.skip ( 3 );
            assertEquals ( 3, result );
            assertEquals ( '4', reader.read() );

            result = reader.skip ( 3 );
            assertEquals ( 2, result );
            assertEquals ( -1, reader.read() );
        }

        try ( Reader reader = createReader ( "123456" ) ) {
            long result = reader.skip ( 3 );
            assertEquals ( 3, result );
            assertEquals ( '4', reader.read() );

            result = reader.skip ( 3 );
            assertEquals ( 2, result );
            assertEquals ( -1, reader.read() );
        }

        try ( LineColumnReader reader = new LineColumnReader (
            new StringReaderResource ( "Line 1\nLine 2" ), null ) ) {
            //                          1234567 123456
            long result = reader.skip ( 3 );
            assertEquals ( 3, result );
            Assertions.assertEquals ( 'n', reader.currentChar() );
            Assertions.assertEquals ( 1, reader.currentLine() );
            Assertions.assertEquals ( 3, reader.currentColumn() );

            result = reader.skip ( 6 );
            assertEquals ( 6, result );
            Assertions.assertEquals ( 'i', reader.currentChar() );
            Assertions.assertEquals ( 2, reader.currentLine() );
            Assertions.assertEquals ( 2, reader.currentColumn() );

            result = reader.skip ( 6 );
            assertEquals ( 4, result );
            Assertions.assertEquals ( '2', reader.currentChar() );
            Assertions.assertEquals ( 2, reader.currentLine() );
            assertEquals ( 6, reader.currentColumn() );
        }
    }

    @Test
    void markAndReset() throws IOException {
        // TODO
    }


    // BufferedReader Methods

    @Test
    void readLine() throws IOException {
        // TODO
    }

    @Test
    void readLines() throws IOException {
        // TODO
    }
 */
}
