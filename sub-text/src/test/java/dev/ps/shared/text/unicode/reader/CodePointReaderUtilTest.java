package dev.ps.shared.text.unicode.reader;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.text.ioresource.reader.ReaderResource;
import dev.ps.shared.text.ioresource.reader.StringReaderResource;
import dev.ps.shared.text.range.CodePointOffsetsUtil;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class CodePointReaderUtilTest {

    @ParameterizedTest
    @CsvSource ({
        "12345, 1, 4, '1:2..1:4 234'",
        "12345, 0, 5, '1:1..1:5 12345'",
        "'l1\nl2', 0, 5, '1:1..2:2 l1\nl2'"
        /* TODO
        "12345, 1, 4, '1:2..1:4 234 [12345]'",
        "12345, 0, 5, '1:1..1:5 12345 [12345]'",
        "'l1\nl2', 0, 5, 1:1..2:2 'asd'"
         */
        // "'12\\t\n\\[\\]', 0, 9, 1:1..2:4 '12\\t\n\\[\\] [12\\t\n\\[\\]]'"
    })
    void readRangeInfo (
        @NotNull String text,
        long inclusiveStartOffset,
        long exclusiveEndOffset,
        @NotNull String expectedResult ) throws IOException {

        ReaderResource readerResource = new StringReaderResource ( text );

        CodePointOffsetsUtil.RangeInfo rangeInfo = CodePointOffsetsUtil.readRangeInfo (
            readerResource, inclusiveStartOffset, exclusiveEndOffset );
        assertEquals ( expectedResult, rangeInfo.toDebugString() );
    }

/*
    @Test
    void readRangeInfo_ () throws IOException {

        ReaderResource readerResource = new StringReaderResource ( "12345" );

        CodePointOffsetsUtil.RangeInfo rangeInfo = CodePointOffsetsUtil.readRangeInfo (
            readerResource, 1, 4 );
        assertEquals ( "1:2..1:4 234 [12345]", rangeInfo.toDebugString() );

        rangeInfo = CodePointOffsetsUtil.readRangeInfo (
            readerResource, 0, 5 );
        assertEquals ( "1:1..1:5 12345 [12345]", rangeInfo.toDebugString() );

        readerResource = new StringReaderResource ( "12\\t\n\\[\\]" );
        rangeInfo = CodePointOffsetsUtil.readRangeInfo (
            readerResource, 0, 9 );
        assertEquals ( "1:1..2:4 12\\t\n\\[\\] [12\\t\n\\[\\]]", rangeInfo.toDebugString() );

        // TODO more tests

    }

 */
}
