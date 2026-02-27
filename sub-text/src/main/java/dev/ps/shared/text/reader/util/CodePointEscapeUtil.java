package dev.ps.shared.text.reader.util;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.text.inspection.InvalidTextException;
import dev.ps.shared.text.ioresource.reader.StringReaderResource;
import dev.ps.shared.text.range.TextPosition;
import dev.ps.shared.text.unicode.reader.CodePointReader;
import dev.ps.shared.text.unicode.reader.InMemoryCodePointReader;

import java.io.IOException;
import java.io.StringReader;
import java.util.Map;
import java.util.Set;

import static dev.ps.shared.text.unicode.UnicodeUtil.NON_CHARACTER_CODE_POINT;

/*
 * Escape sequences of the format \{letter} are supported.
 * Unicode escape sequences of the format \\uhhhh, u\{hhhhhh} and \\u{h hh hh hhhhhh} are also supported.
 */

// TODO write tests (see CharEscapeUtilTest)

public class CodePointEscapeUtil {


    static final char ESCAPE_CHARACTER = '\\';
    static final char UNICODE_ESCAPE_LETTER = 'u';
    static final char UNICODE_ESCAPE_OPENING_BRACKET = '{';
    static final char UNICODE_ESCAPE_CLOSING_BRACKET = '}';
    static final int UNICODE_MAX_HEX_VALUE = 0x10FFFF;
    static final @NotNull String ESCAPE_ERROR_ID = "INVALID_CHARACTER_ESCAPE_SEQUENCE";
    static final @NotNull String INVALID_CHAR_ERROR_ID = "INVALID_CHARACTER";


    public static @NotNull String unescapeText (
        @NotNull String text,
        @Nullable Map<@NotNull Integer, @NotNull Integer> escapeMap,
        @Nullable Set<Character> endChars,
        @Nullable Set<Character> invalidChars,
        boolean allowUnicodeEscapes ) throws IOException, InvalidTextException {

        /*
        try ( StringReader stringReader = new StringReader ( text ) ) {
            CharReader charReader = CharReaderImpl.createAndAdvance (
                stringReader, new StringReaderResource ( text ), null, null );
            return unescapeText ( charReader, escapeMap, endChars, invalidChars, allowUnicodeEscapes );
            // if ( charReader.isNotAtEnd() ) {
            //     throw new TextErrorException (
            //         "No more text allowed.",
            //         ERROR_ID,
            //         charReader.currentCharToken() );
            // }
        }
         */

        CodePointReader cpReader = new InMemoryCodePointReader ( new StringReaderResource ( text ) );
        return unescapeText ( cpReader, escapeMap, endChars, invalidChars, allowUnicodeEscapes );
    }

    public static @NotNull String unescapeText (
        @NotNull CodePointReader cpReader,
        @Nullable Map<@NotNull Integer, @NotNull Integer> escapeMap,
        @Nullable Set<Character> endChars,
        @Nullable Set<Character> invalidChars,
        boolean allowUnicodeEscapes ) throws IOException, InvalidTextException {

        StringBuilder result = new StringBuilder();
        unescapeTextAndAppend ( cpReader, escapeMap, endChars, invalidChars, allowUnicodeEscapes, result );
        return result.toString();
    }

    public static void unescapeTextAndAppend (
        @NotNull CodePointReader cpReader,
        @Nullable Map<@NotNull Integer, @NotNull Integer> escapeMap,
        @Nullable Set<Character> endChars,
        @Nullable Set<Character> invalidChars,
        boolean allowUnicodeEscapes,
        @NotNull StringBuilder stringBuilder ) throws IOException, InvalidTextException {

        while ( cpReader.isNotAtEnd() ) {

            int currentCodePoint = cpReader.currentCodePoint();
            char currentChar = currentCodePoint < 0xFFFF ? (char) currentCodePoint : NON_CHARACTER_CODE_POINT;

            if ( endChars != null && endChars.contains ( currentChar ) ) {
                return;
            }

            if ( invalidChars != null && invalidChars.contains ( currentChar ) ) {
                throw new InvalidTextException (
                    "Invalid character. Character '" + currentCodePoint + "' is not allowed.",
                    INVALID_CHAR_ERROR_ID,
                    cpReader.currentTextPosition() );
            }

            if ( currentCodePoint == ESCAPE_CHARACTER ) {
                unescapeSequenceAndAppend ( cpReader, escapeMap, allowUnicodeEscapes, stringBuilder );
            } else {
                stringBuilder.appendCodePoint ( currentCodePoint );
                /* TODO?
                if ( ! normalizeLineBreaksToLinefeed ||
                    currentCodePoint != CharConstants.WINDOWS_LINE_BREAK_START ) {
                    appendable.append ( currentCodePoint );
                }
                 */
                cpReader.advance();
            }
        }
    }

    public static @NotNull String unescapeSequence (
        @NotNull String escapeSequence,
        @Nullable Map<@NotNull Integer, @NotNull Integer> escapeMap,
        boolean allowUnicodeEscapes ) throws IOException, InvalidTextException {

        try ( StringReader stringReader = new StringReader ( escapeSequence ) ) {
            CodePointReader cpReader = new InMemoryCodePointReader ( new StringReaderResource ( escapeSequence ) );
            String result = unescapeSequence ( cpReader, escapeMap, allowUnicodeEscapes  );
            if ( cpReader.isNotAtEnd() ) {
                throw new InvalidTextException (
                    "No more text allowed.",
                    INVALID_CHAR_ERROR_ID,
                    cpReader.currentTextPosition() );
            }
            return result;
        }
    }

    public static @NotNull String unescapeSequence (
        @NotNull CodePointReader cpReader,
        @Nullable Map<@NotNull Integer, @NotNull Integer> escapeMap,
        boolean allowUnicodeEscapes ) throws IOException, InvalidTextException {

        StringBuilder result = new StringBuilder();
        unescapeSequenceAndAppend ( cpReader, escapeMap, allowUnicodeEscapes, result );
        return result.toString();
    }

    public static void unescapeSequenceAndAppend (
        @NotNull CodePointReader cpReader,
        @Nullable Map<@NotNull Integer, @NotNull Integer> escapeMap,
        boolean allowUnicodeEscapes,
        @NotNull StringBuilder stringBuilder ) throws IOException, InvalidTextException {

        // must be positioned at the escape character \
        if ( ! cpReader.skipChar ( ESCAPE_CHARACTER ) ) {
            throw new InvalidTextException (
                "Not positioned at '" + ESCAPE_CHARACTER + "'.",
                ESCAPE_ERROR_ID,
                cpReader.currentTextPosition() );
        }

        if ( cpReader.isAtEnd() ) {
            throw new InvalidTextException (
                "Expecting another character after the escape character '" + ESCAPE_CHARACTER +
                    "' at the end of the document.",
                "MISSING_ESCAPED_CHARACTER",
                cpReader.currentTextPosition() );
        }

        final int codePointAfterEscapeCharacter = cpReader.currentCodePoint();

        if ( codePointAfterEscapeCharacter == UNICODE_ESCAPE_LETTER ) {
            if ( allowUnicodeEscapes ) {
                appendUnicodeEscapeSequences ( cpReader, stringBuilder );
            } else {
                throw new InvalidTextException (
                    "Unicode escape sequences are not allowed in this context.",
                    "UNICODE_ESCAPES_INVALID",
                    cpReader.currentTextPosition() );
            }
            return;
        }

        @Nullable Integer replacement = escapeMap == null ? null : escapeMap.get ( codePointAfterEscapeCharacter );
        if ( replacement != null ) {
            stringBuilder.appendCodePoint ( replacement );
            cpReader.advance();
        } else {
            throw new InvalidTextException (
                "Invalid character escape sequence \"" + ESCAPE_CHARACTER + codePointAfterEscapeCharacter + "\".",
                ESCAPE_ERROR_ID,
                cpReader.currentTextPosition() );
        }
    }

    private static void appendUnicodeEscapeSequences (
        @NotNull CodePointReader cpReader,
        @NotNull StringBuilder stringBuilder ) throws IOException, InvalidTextException {

        // now positioned at the u of \\uhhhh or \\u{hhhhhh}
        cpReader.advance();

        if ( ! cpReader.isAtChar ( UNICODE_ESCAPE_OPENING_BRACKET ) ) {
            appendSimpleUnicodeEscapeSequence ( cpReader, stringBuilder );
        } else {
            appendBracketedUnicodeEscapeSequences ( cpReader, stringBuilder );
        }
    }

    private static void appendSimpleUnicodeEscapeSequence (
        @NotNull CodePointReader cpReader,
        @NotNull StringBuilder stringBuilder ) throws IOException, InvalidTextException {

        // now positioned at the first h of \\uhhhh
        TextPosition firstHLocation = cpReader.currentTextPosition();

        StringBuilder hexDigits = new StringBuilder();
        for ( int i = 1; i <= 4; i++ ) {
            appendOneHexDigit ( cpReader, hexDigits );
        }
        appendHexDigits ( hexDigits, stringBuilder, firstHLocation );
    }

    private static void appendBracketedUnicodeEscapeSequences (
        @NotNull CodePointReader cpReader,
        @NotNull StringBuilder stringBuilder ) throws IOException, InvalidTextException {

        // now positioned at the { of \\u{hhhhhh} or \\u{ hhhhhh hh h }
        TextPosition openingBracketLocation = cpReader.currentTextPosition();
        cpReader.advance();

        cpReader.skipSpacesAndTabsAndLineBreaks ();

        while ( true ) {
            if ( cpReader.isAtEnd() ) {
                throw new InvalidTextException (
                    "Missing '" + UNICODE_ESCAPE_CLOSING_BRACKET + "' to close the Unicode escape sequence.",
                    ESCAPE_ERROR_ID,
                    // new TextToken ( UNICODE_ESCAPE_OPENING_BRACKET, openingBracketLocation ) );
                    openingBracketLocation );
            }
            appendOneBracketedUnicodeEscapeSequence ( cpReader, stringBuilder );
            cpReader.skipSpacesAndTabsAndLineBreaks ();
            if ( cpReader.skipChar ( UNICODE_ESCAPE_CLOSING_BRACKET ) ) {
                return;
            }
        }
    }

    private static void appendOneBracketedUnicodeEscapeSequence (
        @NotNull CodePointReader cpReader,
        @NotNull StringBuilder stringBuilder ) throws IOException, InvalidTextException {

        // now positioned at the first h of any h sequence in \\u{hhhhhh hh h }
        TextPosition firstHLocation = cpReader.currentTextPosition();

        StringBuilder hexDigits = new StringBuilder();
        while ( cpReader.isNotAtEnd() &&
            ! cpReader.isAtChar ( UNICODE_ESCAPE_CLOSING_BRACKET ) &&
            ! cpReader.isAtSpaceOrTabOrLineBreak () ) {

            if ( hexDigits.length () >= 6 ) {
                throw new InvalidTextException (
                    "Expecting not more than 6 hex digits to define a Unicode escape sequence.",
                    ESCAPE_ERROR_ID,
                    cpReader.currentTextPosition() );
            }

            appendOneHexDigit ( cpReader, hexDigits );
        }

        if ( ! hexDigits.isEmpty() ) {
            appendHexDigits ( hexDigits, stringBuilder, firstHLocation );
        } else {
            throw new InvalidTextException (
                "Expecting a valid sequence of hexadecimal characters (e.g. 1a0f).",
                ESCAPE_ERROR_ID,
                cpReader.currentTextPosition() );
        }
    }

    private static void appendOneHexDigit (
        @NotNull CodePointReader cpReader,
        @NotNull StringBuilder hexDigits ) throws IOException, InvalidTextException {

        int currentCodePoint = cpReader.currentCodePoint();
        if ( isHexDigit ( currentCodePoint ) ) {
            hexDigits.appendCodePoint ( currentCodePoint );
            cpReader.advance();
        } else {
            throw new InvalidTextException (
                "Invalid hexadecimal character '" + currentCodePoint + "'. Only 0..9, a..f, and A..F are allowed.",
                ESCAPE_ERROR_ID,
                cpReader.currentTextPosition() );
        }
    }

    private static boolean isHexDigit ( int cp ) {

        return ( cp >= '0' && cp <= '9' )
            || ( cp >= 'a' && cp <= 'f' )
            || ( cp >= 'A' && cp <= 'F' );
    }

    private static void appendHexDigits (
        @NotNull StringBuilder hexDigits,
        @NotNull StringBuilder stringBuilder,
        @NotNull TextPosition firstHLocation ) throws InvalidTextException {

        int codePoint = Integer.parseInt ( hexDigits.toString(), 16 );
        if ( codePoint <= UNICODE_MAX_HEX_VALUE ) {
            // StringBuilder sb = new StringBuilder();
            stringBuilder.appendCodePoint ( codePoint );
            // appendable.append ( sb );
        } else {
            throw new InvalidTextException (
                "Invalid Unicode escape sequence '" + hexDigits + "'. A Unicode escape sequence cannot be greater than 10FFF.",
                ESCAPE_ERROR_ID,
                firstHLocation );
        }
    }
}
