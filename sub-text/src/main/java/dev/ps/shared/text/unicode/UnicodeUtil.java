package dev.ps.shared.text.unicode;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.utilities.DebugUtils;
import dev.ps.shared.text.reader.incubating.WrappingCodePointReader;

import java.io.Reader;
import java.io.IOException;
import java.util.function.IntSupplier;
import java.util.stream.IntStream;

public class UnicodeUtil {

    public static final char NON_CHARACTER_CODE_POINT = 0xFFFF;

    public static @NotNull IntStream readerToCodePointsStream ( @NotNull WrappingCodePointReader reader ) throws IOException {

        IntSupplier intSupplier = () -> {
            try {
                return reader.readCodePoint();
            } catch ( IOException e ) {
                // executed
                DebugUtils.writeNameValue ( "e", e );
                throw new RuntimeException ( e );
            }
        };

        try {
            return IntStream
                .generate ( intSupplier )
                .takeWhile ( codePoint -> codePoint != -1 );
        } catch ( RuntimeException re ) {
            // not executed
            DebugUtils.writeNameValue ( "re", re );
            DebugUtils.writeNameValue ( "re.getCause()", re.getCause() );
            if ( re.getCause() instanceof IOException ioe ) {
                throw ioe;
            } else {
                throw re;
            }
        }
    }

    /**
     * Converts a Reader into a stream of Unicode code points.
     *
     * @param reader the Reader to read from
     * @return a Stream of Unicode code points
     * @throws IOException if an I/O error occurs
     */
    public static @NotNull IntStream readerToCodePointsStream_ ( Reader reader ) throws IOException {

        IntSupplier intSupplier = () -> {
            try {
                int highInt = reader.read ();
                if ( highInt == -1 ) {
                    return -1; // End of stream
                }
                char highChar = (char) highInt;
                if ( ! Character.isHighSurrogate ( highChar ) ) {
                    return highInt;
                } else {
                    int lowInt = reader.read ();
                    char lowChar = (char) lowInt;
                    if ( lowInt != -1 && Character.isLowSurrogate ( lowChar ) ) {
                        return Character.toCodePoint ( highChar, lowChar );
                    } else {
                        throw new IOException ( "Invalid surrogate pair." );
                    }
                }
            } catch ( IOException e ) {
                throw new RuntimeException ( e );
            }
        };

        try {
            return IntStream
                .generate ( intSupplier )
                .takeWhile ( codePoint -> codePoint != -1 );
        } catch ( RuntimeException re ) {
            if ( re.getCause() instanceof IOException ioe ) {
                throw ioe;
            } else {
                throw re;
            }
        }
    }
}
