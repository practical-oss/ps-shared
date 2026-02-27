package dev.ps.shared.text.reader.incubating;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.StringReader;

import static org.junit.jupiter.api.Assertions.*;

class ChainableTextReaderTest {

    @Test
    void testSingleReader() throws IOException {

        try ( ChainableTextReader chainedReader = new ChainableTextReader (
            new StringReader ( "123" ) ) ) {
            assertEquals ( "123", chainedReader.readRemaining() );
        }

        try ( ChainableTextReader chainedReader = new ChainableTextReader (
            new StringReader ( "1" ) ) ) {
            assertEquals ( "1", chainedReader.readRemaining() );
        }

        try ( ChainableTextReader chainedReader = new ChainableTextReader (
            new StringReader ( "" ) ) ) {
            assertNull ( chainedReader.readRemaining() );
        }

        try ( ChainableTextReader chainedReader = new ChainableTextReader (
            new StringReader ( "1🙂3" ) ) ) {
            assertEquals ( "1🙂3", chainedReader.readRemaining() );
        }

        try ( ChainableTextReader chainedReader = new ChainableTextReader (
            new StringReader ( "🙂" ) ) ) {
            assertEquals ( "🙂", chainedReader.readRemaining() );
        }
    }

    @Test
    void testMultipleReaders() throws IOException {

        try ( ChainableTextReader chainedReader = new ChainableTextReader (
            new StringReader ( "123" ),
            new StringReader ( "4" ),
            new StringReader ( "" ),
            new StringReader ( "56🙂" ) ) ) {
            assertEquals ( "123456🙂", chainedReader.readRemaining() );
        }

        try ( ChainableTextReader chainedReader = new ChainableTextReader (
            new StringReader ( "123" ),
            new StringReader ( "4" ),
            new StringReader ( "" ),
            new StringReader ( "56🙂" ) ) ) {

            char[] chars = new char[10];

            assertEquals ( 3, chainedReader.read ( chars, 0, 10 ) );
            assertEquals ( "123", new String ( chars, 0, 3 ) );

            assertEquals ( 1, chainedReader.read ( chars, 0, 10 ) );
            assertEquals ( "4", new String ( chars, 0, 1 ) );

            // assertEquals ( 0, chainedReader.read ( chars, 0, 10 ) );
            // assertEquals ( "", new String ( chars, 0, 0 ) );

            assertEquals ( 4, chainedReader.read ( chars, 0, 10 ) );
            assertEquals ( "56🙂", new String ( chars, 0, 4 ) );
        }
    }

    @Test
    void testAppendReader() throws IOException {

        try ( ChainableTextReader chainedReader = new ChainableTextReader (
            new StringReader ( "123" ) ) ) {
            chainedReader.appendStringReader ( "4" );
            chainedReader.appendStringReader ( "" );
            chainedReader.appendStringReader ( "56🙂" );
            assertEquals ( "123456🙂", chainedReader.readRemaining() );
        }

        try ( ChainableTextReader chainedReader = new ChainableTextReader (
            new StringReader ( "123" ) ) ) {
            chainedReader.read();
            chainedReader.read();
            chainedReader.appendStringReader ( "4" );
            chainedReader.appendStringReader ( "" );
            assertEquals ( "34", chainedReader.readRemaining() );
        }
    }

    @Test
    void testInsertReader() throws IOException {

        try ( ChainableTextReader chainedReader = new ChainableTextReader (
            new StringReader ( "45" ) ) ) {
            chainedReader.insertStringReader ( "3" );
            chainedReader.insertStringReader ( "" );
            chainedReader.insertStringReader ( "12" );
            assertEquals ( "12345", chainedReader.readRemaining() );
        }

        try ( ChainableTextReader chainedReader = new ChainableTextReader (
            new StringReader ( "123" ) ) ) {
            chainedReader.read();
            chainedReader.read();
            chainedReader.insertStringReader ( "4" );
            chainedReader.insertStringReader ( "56" );
            assertEquals ( "5643", chainedReader.readRemaining() );
        }
    }

    @Test
    void testSkip() throws IOException {

        try ( ChainableTextReader chainedReader = new ChainableTextReader (
            new StringReader ( "123" ),
            new StringReader ( "4" ),
            new StringReader ( "" ),
            new StringReader ( "56🙂" ) ) ) {
            assertEquals ( 2, chainedReader.skip ( 2 ) );
            assertEquals ( '3', chainedReader.read() );
            assertEquals ( 2, chainedReader.skip ( 2 ) );
            assertEquals ( '6', chainedReader.read() );
            assertEquals ( 2, chainedReader.skip ( 3 ) );
            assertEquals ( 0, chainedReader.skip ( 2 ) );
        }
    }
}
