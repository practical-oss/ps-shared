package dev.ps.shared.text.reader.util;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.text.inspection.InvalidTextException;
import dev.ps.shared.text.reader.CharReader;
import dev.ps.shared.text.ioresource.reader.StringReaderResource;
import dev.ps.shared.text.unicode.reader.CodePointReader;
import dev.ps.shared.text.unicode.reader.InMemoryCodePointReader;

import java.io.IOException;

public class RawStringLiteralUtil {

    public static final char RAW_STRING_OUTER_DELIMITER = '~';
    public static final char RAW_STRING_INNER_DELIMITER = '|';

    private static final @NotNull String ERROR_ID = "INVALID_RAW_STRING_LITERAL";

    public static @NotNull String literalToString (
        @NotNull String rawStringLiteral,
        boolean ignoreTrailingText ) throws IOException, InvalidTextException {

        // try ( StringReader stringReader = new StringReader ( rawStringLiteral ) ) {
            /*
            CharReader charReader = CharReaderImpl.createAndAdvance (
                stringReader, new StringReaderResource ( rawStringLiteral ) );
            String result = readLiteral ( charReader );
             */
            CodePointReader cpReader = new InMemoryCodePointReader (
                new StringReaderResource ( rawStringLiteral ) );
            String result = readLiteral ( cpReader );
            if ( ! ignoreTrailingText && cpReader.isNotAtEnd() ) {
                throw new InvalidTextException (
                    "No more text allowed.",
                    ERROR_ID,
                    cpReader.currentTextPosition() );
            }
            return result;
        // }
    }

    // TODO? return @Nullable
    public static @NotNull String readLiteral (
        @NotNull CodePointReader cpReader ) throws IOException, InvalidTextException {

        StringBuilder result = new StringBuilder();
        appendLiteral ( result, cpReader );
        return result.toString();
    }

    @Deprecated
    public static @NotNull String readLiteral (
        @NotNull CharReader charReader ) throws IOException, InvalidTextException {

        StringBuilder result = new StringBuilder();
        appendLiteral ( result, charReader );
        return result.toString();
    }

    public static void appendLiteral (
        @NotNull StringBuilder stringBuilder,
        @NotNull CodePointReader cpReader ) throws IOException, InvalidTextException {

        String outerDelimiter = cpReader.readWhileAtChar ( RAW_STRING_OUTER_DELIMITER );
        if ( outerDelimiter == null ) {
            throw new InvalidTextException (
                "Expecting " + RAW_STRING_OUTER_DELIMITER + " to start a raw string literal",
                ERROR_ID,
                cpReader.currentTextPosition() );
        }

        String endDelimiter;
        if ( cpReader.skipChar ( RAW_STRING_INNER_DELIMITER ) ) {
            // ~|...|~ syntax
            endDelimiter = RAW_STRING_INNER_DELIMITER + outerDelimiter;
        } else {
            if ( outerDelimiter.length() == 1 ) {
                // ~...~ syntax
                endDelimiter = outerDelimiter;
            } else{
                throw new InvalidTextException (
                    "Expecting " + RAW_STRING_INNER_DELIMITER + " to delimit the raw string literal",
                    ERROR_ID,
                    cpReader.currentTextPosition() );
            }
        }


        while ( true ) {

            if ( cpReader.isAtEnd() ) {
                throw new InvalidTextException (
                    "Expecting " + endDelimiter + " to end the raw string literal",
                    ERROR_ID,
                    cpReader.currentTextPosition() );
            }

            if ( cpReader.skipString ( endDelimiter ) ) {
                return;
            } else {
                stringBuilder.appendCodePoint ( cpReader.currentCodePoint() );
                /* TODO?
                char currentChar = cpReader.currentChar();
                // normalize all line breaks to \n
                if ( currentChar != CharConstants.WINDOWS_LINE_BREAK_START ) {
                    stringBuilder.append ( currentChar );
                }
                 */
                cpReader.advance();
            }
        }
    }


    @Deprecated
    public static void appendLiteral (
        @NotNull Appendable appendable,
        @NotNull CharReader charReader ) throws IOException, InvalidTextException {

        String outerDelimiter = charReader.readWhileAtChar ( RAW_STRING_OUTER_DELIMITER );
        if ( outerDelimiter == null ) {
            throw new InvalidTextException (
                "Expecting " + RAW_STRING_OUTER_DELIMITER + " to start a raw string literal",
                ERROR_ID,
                charReader.currentPosition () );
        }

        String endDelimiter;
        if ( charReader.skipChar ( RAW_STRING_INNER_DELIMITER ) ) {
            // ~|...|~ syntax
            endDelimiter = RAW_STRING_INNER_DELIMITER + outerDelimiter;
        } else {
            if ( outerDelimiter.length() == 1 ) {
                // ~...~ syntax
                endDelimiter = outerDelimiter;
            } else{
                throw new InvalidTextException (
                    "Expecting " + RAW_STRING_INNER_DELIMITER + " to delimit the raw string literal",
                    ERROR_ID,
                    charReader.currentPosition () );
            }
        }


        while ( true ) {

            if ( charReader.isAtEnd() ) {
                throw new InvalidTextException (
                    "Expecting " + endDelimiter + " to end the raw string literal",
                    ERROR_ID,
                    charReader.currentPosition () );
            }

            if ( charReader.skipString ( endDelimiter ) ) {
                return;
            } else {
                appendable.append ( charReader.currentChar() );
                /* TODO?
                char currentChar = charReader.currentChar();
                // normalize all line breaks to \n
                if ( currentChar != CharConstants.WINDOWS_LINE_BREAK_START ) {
                    appendable.append ( currentChar );
                }
                 */
                charReader.advance();
            }
        }
    }
}
