package dev.ps.shared.text.reader.util;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.basics.utilities.character.CharConstants;
import dev.ps.shared.basics.utilities.string.StringBuilderUtils;
import dev.ps.shared.basics.utilities.string.StringLineBreakUtil;
import dev.ps.shared.text.inspection.InvalidTextException;
import dev.ps.shared.text.range.TextPosition;
import dev.ps.shared.text.reader.CharReader;
import dev.ps.shared.text.ioresource.reader.StringReaderResource;
import dev.ps.shared.text.unicode.reader.CodePointReader;
import dev.ps.shared.text.unicode.reader.InMemoryCodePointReader;
import dev.ps.shared.text.utilities.text.TextIndent;

import java.io.IOException;
import java.util.Map;

public class MultilineStringLiteralUtil {

    public static final char DELIMITER_CHAR = '"';
    public static final int MIN_DELIMITER_CHARS = 3;
    public static final @NotNull String MIN_DELIMITER =
        String.valueOf ( DELIMITER_CHAR ).repeat ( MIN_DELIMITER_CHARS );

    public static final @NotNull Map<Character,Character> DEFAULT_ESCAPE_MAP =
        Map.of (
            '\\', '\\',
            't', '\t',
            'r', '\r',
            'n', '\n'
        );
    public static final char ALLOW_ESCAPE_SEQUENCES_FLAG = 'e';
    private static final @NotNull String ERROR_ID = "INVALID_MULTILINE_STRING_LITERAL";

    public static @NotNull String literalToString (
        @NotNull String multilineStringLiteral,
        // TODO? Map<Integer,Integer>
        @Nullable Map<Character,Character> escapeMap,
        boolean ignoreTrailingText ) throws IOException, InvalidTextException {

        /*
        try ( StringReader stringReader = new StringReader ( multilineStringLiteral ) ) {
            CharReader charReader = CharReaderImpl.createAndAdvance (
                stringReader, new StringReaderResource ( multilineStringLiteral ), null, null );
            String result = readLiteral ( charReader, escapeMap );
            if ( ! ignoreTrailingText && charReader.isNotAtEnd() ) {
                throw new InvalidTextException (
                    "No more text allowed.",
                    ERROR_ID,
                    charReader.currentPosition () );
            }
            return result;
        }
         */

        CodePointReader cpReader = new InMemoryCodePointReader ( new StringReaderResource ( multilineStringLiteral ) );
        String result = readLiteral ( cpReader, escapeMap );
        if ( ! ignoreTrailingText && cpReader.isNotAtEnd() ) {
            throw new InvalidTextException (
                "No more text allowed.",
                ERROR_ID,
                cpReader.currentTextPosition() );
        }
        return result;
    }

    public static @NotNull String readLiteral (
        @NotNull CodePointReader cpReader,
        // TODO? Map<Integer,Integer>
        @Nullable Map<Character,Character> escapeMap ) throws IOException, InvalidTextException {

        StringBuilder result = new StringBuilder();
        appendLiteral ( result, cpReader, escapeMap );
        return result.toString();
    }

    @Deprecated
    public static @NotNull String readLiteral (
        @NotNull CharReader charReader,
        @Nullable Map<Character,Character> escapeMap ) throws IOException, InvalidTextException {

        StringBuilder result = new StringBuilder();
        appendLiteral ( result, charReader, escapeMap );
        return result.toString();
    }

    public static void appendLiteral (
        @NotNull StringBuilder stringBuilder,
        @NotNull CodePointReader cpReader,
        // TODO? Map<Integer,Integer>
        @Nullable Map<Character, Character> escapeMap ) throws IOException, InvalidTextException {

        // @Nullable ReaderResourcePosition startLocation = cpReader.currentLocation();
        @Nullable TextPosition startPosition = cpReader.currentTextPosition();

        // read """
        String delimiter = cpReader.readWhileAtChar ( DELIMITER_CHAR );
        if ( delimiter == null || delimiter.length() < MIN_DELIMITER_CHARS ) {
            throw new InvalidTextException (
                "Expecting " + MIN_DELIMITER + " to start a multiline string literal",
                ERROR_ID,
                cpReader.currentTextPosition() );
        }

        // @Nullable TextToken startPosition = new TextToken ( delimiter, startLocation );

        // e.g. """e
        boolean allowEscapeSequences = cpReader.skipChar ( ALLOW_ESCAPE_SEQUENCES_FLAG );

        cpReader.skipSpacesAndTabs();
        if ( ! cpReader.skipLineBreak() ) {
            throw new InvalidTextException (
                "Expecting end of line, but invalid character '" + cpReader.currentCodePointAsString() + "' encountered.",
                ERROR_ID,
                cpReader.currentTextPosition() );
        }

        // Now positioned right after the start delimiter line (= start of content)
        StringBuilder contentBuilder = new StringBuilder();
        Integer firstNonIndentIndex = null;
        while ( true ) {

            if ( cpReader.isAtEnd() ) throw new InvalidTextException (
                "Missing " + delimiter + " on a separate subsequent line to end the multiline string literal.",
                ERROR_ID,
                startPosition );

            String indent = cpReader.readSpacesAndTabs();
            if ( cpReader.skipString ( delimiter ) ) {
                if ( indent != null ) {
                    firstNonIndentIndex = indent.length();
                }
                break;
            }

            StringBuilderUtils.appendIfNotNull ( contentBuilder, indent );
            StringBuilderUtils.appendIfNotNull (
                contentBuilder, cpReader.readLine ( false ) );
            if ( cpReader.skipLineBreak() ) {
                // normalize line breaks to \n (\r\n -> \n)
                contentBuilder.append ( CharConstants.UNIX_NEW_LINE );
            }
        }

        // Now positioned right after the end delimiter

        // end delimiter can be longer than start delimiter
        // cpReader.readWhileAtChar ( DELIMITER_CHAR );
        if ( cpReader.isAtChar ( DELIMITER_CHAR ) ) {
            throw new InvalidTextException (
                "End delimiter must match start delimiter " + delimiter + ". More than " + delimiter.length() + " characters are not allowed.",
                ERROR_ID,
                cpReader.currentTextPosition() );
        }

        if ( contentBuilder.isEmpty() ) {
            // TODO? throw, because empty string not allowed? Maybe add param.
            return;
        }

        @Nullable String result = contentBuilder.toString();
        if ( firstNonIndentIndex != null ) {

            int smallestNonIndentIndex = TextIndent.getSmallestNonIndentIndex (
                result, true );
            if ( smallestNonIndentIndex < firstNonIndentIndex ) {
                throw new InvalidTextException (
                    "The indent of any line cannot be smaller than the indent of the end delimiter line.",
                    ERROR_ID,
                    // startPosition );
                    startPosition );
            }

            result = TextIndent.removeIndent ( result, firstNonIndentIndex );
        }
        if ( result != null ) {
            // Remove line break before end delimiter
            result = StringLineBreakUtil.removeOptionalLineBreakAtEnd ( result );
        }
        if ( result == null ) {
            // TODO? throw, because empty string not allowed? Maybe add param.
            return;
        }
        if ( allowEscapeSequences ) {
            result = CharEscapeUtil.unescapeText ( result, escapeMap, null, null, true );
        }
        stringBuilder.append ( result );
    }

    @Deprecated
    public static void appendLiteral (
        @NotNull Appendable appendable,
        @NotNull CharReader charReader,
        @Nullable Map<Character, Character> escapeMap ) throws IOException, InvalidTextException {

        // @Nullable ReaderResourcePosition startLocation = charReader.currentLocation();
        @Nullable TextPosition startPosition = charReader.currentPosition ();

        // read """
        String delimiter = charReader.readWhileAtChar ( DELIMITER_CHAR );
        if ( delimiter == null || delimiter.length() < MIN_DELIMITER_CHARS ) {
            throw new InvalidTextException (
                "Expecting " + MIN_DELIMITER + " to start a multiline string literal",
                ERROR_ID,
                charReader.currentPosition () );
        }

        // @Nullable TextToken startPosition = new TextToken ( delimiter, startLocation );

        // e.g. """e
        boolean allowEscapeSequences = charReader.skipChar ( ALLOW_ESCAPE_SEQUENCES_FLAG );

        charReader.skipSpacesAndTabs();
        if ( ! charReader.skipLineBreak() ) {
            throw new InvalidTextException (
                "Expecting end of line, but invalid character '" + charReader.currentChar() + "' encountered.",
                ERROR_ID,
                charReader.currentPosition () );
        }

        // Now positioned right after the start delimiter line (= start of content)
        StringBuilder contentBuilder = new StringBuilder();
        Integer firstNonIndentIndex = null;
        while ( true ) {

            if ( charReader.isAtEnd() ) throw new InvalidTextException (
                "Missing " + delimiter + " on a separate subsequent line to end the multiline string literal.",
                ERROR_ID,
                startPosition );

            String indent = charReader.readSpacesAndTabs();
            if ( charReader.skipString ( delimiter ) ) {
                if ( indent != null ) {
                    firstNonIndentIndex = indent.length();
                }
                break;
            }

            StringBuilderUtils.appendIfNotNull ( contentBuilder, indent );
            StringBuilderUtils.appendIfNotNull (
                contentBuilder, charReader.readRemainingLine ( false ) );
            if ( charReader.skipLineBreak() ) {
                // normalize line breaks to \n (\r\n -> \n)
                contentBuilder.append ( CharConstants.UNIX_NEW_LINE );
            }
        }

        // Now positioned right after the end delimiter

        // end delimiter can be longer than start delimiter
        // charReader.readWhileAtChar ( DELIMITER_CHAR );
        if ( charReader.isAtChar ( DELIMITER_CHAR ) ) {
            throw new InvalidTextException (
                "End delimiter must match start delimiter " + delimiter + ". More than " + delimiter.length() + " characters are not allowed.",
                ERROR_ID,
                charReader.currentPosition () );
        }

        if ( contentBuilder.isEmpty() ) {
            // TODO? throw, because empty string not allowed? Maybe add param.
            return;
        }

        @Nullable String result = contentBuilder.toString();
        if ( firstNonIndentIndex != null ) {

            int smallestNonIndentIndex = TextIndent.getSmallestNonIndentIndex (
                result, true );
            if ( smallestNonIndentIndex < firstNonIndentIndex ) {
                throw new InvalidTextException (
                    "The indent of any line cannot be smaller than the indent of the end delimiter line.",
                    ERROR_ID,
                    // startPosition );
                    startPosition );
            }

            result = TextIndent.removeIndent ( result, firstNonIndentIndex );
        }
        if ( result != null ) {
            // Remove line break before end delimiter
            result = StringLineBreakUtil.removeOptionalLineBreakAtEnd ( result );
        }
        if ( result == null ) {
            // TODO? throw, because empty string not allowed? Maybe add param.
            return;
        }
        if ( allowEscapeSequences ) {
            result = CharEscapeUtil.unescapeText ( result, escapeMap, null, null, true );
        }
        appendable.append ( result );
    }
}
