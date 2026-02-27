package dev.ps.shared.text.range;

import dev.ps.shared.text.ioresource.reader.ReaderResource;
import dev.ps.shared.text.ioresource.reader.StringReaderResource;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CodePointOffsetsTextRangeTest {

    // TODO add more tests

    @Test
    void test() {
        ReaderResource readerResource = new StringReaderResource ( "abc456def" );
        FromToTextRangeWithCodePointOffsets range = new FromToTextRangeWithCodePointOffsets (
            readerResource, 3, 6, null );
        assertEquals ( "3..6, 1:4..1:6, 456", range.toOffsetsDebugString () );
    }
}
