package dev.ps.shared.text.reader.incubating;

import java.io.IOException;
import java.io.Reader;

// public class CodePointReaderWrapper implements Closeable {
@Deprecated
public class WrappingCodePointReader {

    private final Reader reader;

    public WrappingCodePointReader ( Reader reader ) {
        this.reader = reader;
    }

    public int readCodePoint() throws IOException {

        int highInt = reader.read();
        if ( highInt == -1 ) {
            return -1; // End of stream
        }
        char highChar = (char) highInt;

        if ( ! Character.isHighSurrogate ( highChar ) ) {
            return highInt;
        } else {
            int lowInt = reader.read();
            char lowChar = (char) lowInt;
            if ( lowInt != -1 && Character.isLowSurrogate ( lowChar ) ) {
                return Character.toCodePoint ( highChar, lowChar );
            } else {
                throw new IOException ( "Invalid surrogate pair." );
            }
        }
    }

    /*
    public void close() throws IOException {
        reader.close();
    }
     */
}
