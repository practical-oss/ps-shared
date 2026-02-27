package dev.ps.shared.text.reader.incubating;

@Deprecated
class TextReader_extReaderTest {

/*
    // TODO delete
    private void toDelete() throws Exception {
        LineNumberReader lineNumberReader = new LineNumberReader ( null );
        StringReader sr = new StringReader ( "123" );
        FileReader fr = new FileReader ( "123" );
    }

    private TextReader_extReader createReader ( @NotNull String string ) {
        return new TextReader_extReader ( new StringReader ( string ) );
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

        TextReader_extReader reader = createReader ( createLines ( 1_000_000 ) );
        BufferedReader bufferedReader = new BufferedReader (
            new StringReader ( createLines ( 1_000_000 ) ) );
        Stopwatch stopwatch = new Stopwatch ();
        measureReadTime ( "BufferedReader", bufferedReader, stopwatch );
        measureReadTime ( "TextReader", reader, stopwatch );

        stopwatch.createReport();
    }

    @Test
    void iteration() throws IOException {

        try ( TextReader_extReader reader = new TextReader_extReader ( new StringReaderResource ( "abc" ), null ) ) {

            // at start
            assertThrows ( RuntimeException.class, reader::currentChar );
            assertThrows ( RuntimeException.class, reader::currentCodePoint );
            assertThrows ( RuntimeException.class, reader::currentLine );
            assertThrows ( RuntimeException.class, reader::currentColumn );
            assertThrows ( RuntimeException.class, reader::currentCharOffset );
            assertThrows ( RuntimeException.class, reader::currentPosition );
            assertThrows ( RuntimeException.class, reader::currentResourcePosition );
            assertTrue ( reader.isAtStart () );
            assertFalse ( reader.isAtChar () );
            assertFalse ( reader.isAtEnd () );
            assertNull ( reader.isEmptyReader () );

            // a
            assertEquals ( 'a', reader.read () );
            assertEquals ( 'a', reader.currentChar () );
            assertEquals ( 'a', reader.currentCodePoint () );
            assertEquals ( 1, reader.currentLine () );
            assertEquals ( 1, reader.currentColumn () );
            assertEquals ( 0, reader.currentCharOffset () );
            assertEquals ( "1:1,a", reader.currentPosition ().toDebugString () );
            assertEquals ( "1:1,a", reader.currentResourcePosition ().toDebugString () );
            assertFalse ( reader.isAtStart () );
            assertTrue ( reader.isAtChar () );
            assertFalse ( reader.isAtEnd () );
            assertFalse ( reader.isEmptyReader () );

            // b
            assertEquals ( 'b', reader.read () );
            assertEquals ( 'b', reader.currentChar () );
            assertEquals ( 'b', reader.currentCodePoint () );
            assertEquals ( 1, reader.currentLine () );
            assertEquals ( 2, reader.currentColumn () );
            assertEquals ( 1, reader.currentCharOffset () );
            assertEquals ( "1:2,b", reader.currentPosition ().toDebugString () );
            assertEquals ( "1:2,b", reader.currentResourcePosition ().toDebugString () );
            assertFalse ( reader.isAtStart () );
            assertTrue ( reader.isAtChar () );
            assertFalse ( reader.isAtEnd () );
            assertFalse ( reader.isEmptyReader () );

            // c
            assertEquals ( 'c', reader.read () );
            assertEquals ( 'c', reader.currentChar () );
            assertEquals ( 'c', reader.currentCodePoint () );
            assertEquals ( 1, reader.currentLine () );
            assertEquals ( 3, reader.currentColumn () );
            assertEquals ( 2, reader.currentCharOffset () );
            assertEquals ( "1:3,c", reader.currentPosition ().toDebugString () );
            assertEquals ( "1:3,c", reader.currentResourcePosition ().toDebugString () );
            assertFalse ( reader.isAtStart () );
            assertTrue ( reader.isAtChar () );
            assertFalse ( reader.isAtEnd () );
            assertFalse ( reader.isEmptyReader () );

            // at end
            assertEquals ( -1, reader.read () );
            assertEquals ( 'c', reader.currentChar () );
            assertEquals ( 'c', reader.currentCodePoint () );
            assertEquals ( 1, reader.currentLine () );
            assertEquals ( 3, reader.currentColumn () );
            assertEquals ( 2, reader.currentCharOffset () );
            assertEquals ( "1:3,c", reader.currentPosition ().toDebugString () );
            assertEquals ( "1:3,c", reader.currentResourcePosition ().toDebugString () );
            assertFalse ( reader.isAtStart () );
            assertFalse ( reader.isAtChar () );
            assertTrue ( reader.isAtEnd () );
            assertFalse ( reader.isEmptyReader () );

            // at end
            assertEquals ( -1, reader.read () );
            assertEquals ( 'c', reader.currentChar () );
            assertEquals ( 'c', reader.currentCodePoint () );
            assertEquals ( 1, reader.currentLine () );
            assertEquals ( 3, reader.currentColumn () );
            assertEquals ( 2, reader.currentCharOffset () );
            assertEquals ( "1:3,c", reader.currentPosition ().toDebugString () );
            assertEquals ( "1:3,c", reader.currentResourcePosition ().toDebugString () );
            assertFalse ( reader.isAtStart () );
            assertFalse ( reader.isAtChar () );
            assertTrue ( reader.isAtEnd () );
            assertFalse ( reader.isEmptyReader () );
        }
    }

    @Test
    void emptyText() throws IOException {

        try ( TextReader_extReader reader = new TextReader_extReader ( new StringReaderResource ( "" ), null ) ) {

            assertThrows ( RuntimeException.class, reader::currentChar );
            assertThrows ( RuntimeException.class, reader::currentCodePoint );
            assertThrows ( RuntimeException.class, reader::currentLine );
            assertThrows ( RuntimeException.class, reader::currentColumn );
            assertThrows ( RuntimeException.class, reader::currentPosition );
            assertThrows ( RuntimeException.class, reader::currentResourcePosition );
            assertTrue ( reader.isAtStart() );
            assertFalse ( reader.isAtChar() );
            assertFalse ( reader.isAtEnd() );
            assertNull ( reader.isEmptyReader() );

            assertEquals ( -1, reader.read () );
            assertThrows ( RuntimeException.class, reader::currentChar );
            assertThrows ( RuntimeException.class, reader::currentCodePoint );
            assertThrows ( RuntimeException.class, reader::currentLine );
            assertThrows ( RuntimeException.class, reader::currentColumn );
            assertThrows ( RuntimeException.class, reader::currentPosition );
            assertThrows ( RuntimeException.class, reader::currentResourcePosition );
            assertFalse ( reader.isAtStart() );
            assertFalse ( reader.isAtChar() );
            assertTrue ( reader.isAtEnd() );
            assertTrue ( reader.isEmptyReader() );

            assertEquals ( -1, reader.read () );
            assertThrows ( RuntimeException.class, reader::currentChar );
            assertThrows ( RuntimeException.class, reader::currentCodePoint );
            assertThrows ( RuntimeException.class, reader::currentLine );
            assertThrows ( RuntimeException.class, reader::currentColumn );
            assertThrows ( RuntimeException.class, reader::currentPosition );
            assertThrows ( RuntimeException.class, reader::currentResourcePosition );
            assertFalse ( reader.isAtStart() );
            assertFalse ( reader.isAtChar() );
            assertTrue ( reader.isAtEnd() );
            assertTrue ( reader.isEmptyReader() );
        }
    }

    @Test
    void currentState() throws IOException {

        TextReader_extReader reader = createReader ("12\n45\r\n8\n\nA" );

        assertEquals ( '1', (char) reader.read() );
        assertEquals ( "1:1,1", reader.currentStateAsString() );

        assertEquals ( '2', (char) reader.read() );
        assertEquals ( "1:2,2", reader.currentStateAsString() );

        assertEquals ( '\n', (char) reader.read() );
        assertEquals ( "1:3,\n", reader.currentStateAsString() );

        assertEquals ( '4', (char) reader.read() );
        assertEquals ( "2:1,4", reader.currentStateAsString() );

        assertEquals ( '5', (char) reader.read() );
        assertEquals ( "2:2,5", reader.currentStateAsString() );

        assertEquals ( '\r', (char) reader.read() );
        assertEquals ( "2:3,\r", reader.currentStateAsString() );

        assertEquals ( '\n', (char) reader.read() );
        assertEquals ( "2:4,\n", reader.currentStateAsString() );

        assertEquals ( '8', (char) reader.read() );
        assertEquals ( "3:1,8", reader.currentStateAsString() );

        assertEquals ( '\n', (char) reader.read() );
        assertEquals ( "3:2,\n", reader.currentStateAsString() );

        assertEquals ( '\n', (char) reader.read() );
        assertEquals ( "4:1,\n", reader.currentStateAsString() );

        assertEquals ( 'A', (char) reader.read() );
        assertEquals ( "5:1,A", reader.currentStateAsString() );

        assertEquals ( -1, reader.read() );
        // assertEquals ( "5:2,\u0000", reader.currentStateAsString() );
        assertEquals ( "5:1,A", reader.currentStateAsString() );

        reader = createReader ("12\n45\r\n8\n\nA" );
        char[] chars = new char[3];
        assertEquals ( 3, reader.read ( chars, 0, 3 ) );
        assertEquals ( "12\n", new String ( chars ) );
        assertEquals ( "1:3,\n", reader.currentStateAsString() );

        reader = createReader ("12\n45\r\n8\n\nA" );
        chars = new char[20];
        assertEquals ( 11, reader.read ( chars, 0, 20 ) );
        assertEquals ( "12\n45\r\n8\n\nA", new String ( chars, 0, 11 ) );
        assertEquals ( "5:1,A", reader.currentStateAsString() );
    }

 */
}
