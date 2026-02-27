package dev.ps.shared.text.reader.util;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.text.inspection.InvalidTextException;
import dev.ps.shared.text.reader.CharReader;
import dev.ps.shared.text.reader.CharReaderImpl;
import dev.ps.shared.text.ioresource.reader.StringReaderResource;

import java.io.IOException;
import java.io.StringReader;
import java.util.Map;
import java.util.Set;

public class UnquotedStringLiteralUtil {

    public static final @NotNull Map<Character,Character> DEFAULT_ESCAPE_MAP =
        Map.of (
            '\\', '\\',
            's', ' ',
            't', '\t',
            'r', '\r',
            'n', '\n',
            ',', ',',
            ';', ';',
            ':', ':'
            // '"', '\"',
        );
    public static final @NotNull Set<Character> DEFAULT_END_CHARS = Set.of ( ' ', '\t', '\r', '\n', ',', ';', ':' );

    private static final @NotNull String ERROR_ID = "INVALID_UNQUOTED_STRING_LITERAL";


    public static @NotNull String literalToString (
        @NotNull String unquotedStringLiteral,
        @NotNull Map<Character,Character> escapeMap,
        @Nullable Set<Character> endChars,
        boolean ignoreTrailingText ) throws IOException, InvalidTextException {

        try ( StringReader stringReader = new StringReader ( unquotedStringLiteral ) ) {
            CharReader charReader = CharReaderImpl.createAndAdvance (
                stringReader, new StringReaderResource ( unquotedStringLiteral ), null, null );
            String result = readLiteral ( charReader, escapeMap, endChars );
            if ( ! ignoreTrailingText && charReader.isNotAtEnd() ) {
                throw new InvalidTextException (
                    "No more text allowed.",
                    ERROR_ID,
                    charReader.currentPosition () );
            }
            return result;
        }
    }

    public static @NotNull String readLiteral (
        @NotNull CharReader charReader,
        @NotNull Map<Character,Character> escapeMap,
        @Nullable Set<Character> endChars ) throws IOException, InvalidTextException {

        StringBuilder result = new StringBuilder();
        appendLiteral ( result, charReader, escapeMap, endChars );
        return result.toString();
    }

    public static void appendLiteral (
        @NotNull Appendable appendable,
        @NotNull CharReader charReader,
        @NotNull Map<Character,Character> escapeMap,
        @Nullable Set<Character> endChars ) throws IOException, InvalidTextException {

        CharEscapeUtil.unescapeTextAndAppend (
            charReader, escapeMap, endChars, null,true, appendable );
    }
}
