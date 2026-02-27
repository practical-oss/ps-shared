package dev.ps.shared.text.reader.util;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.text.range.LineColumn;
import dev.ps.shared.text.unicode.reader.CodePointReader;
import dev.ps.shared.text.unicode.reader.StreamingCodePointReader;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;

public class CodePointReaderUtil {


    // All

    public static @Nullable String readAll ( @NotNull Reader reader )
        throws IOException {

        String result = readAllEmptyable ( reader );
        return result.isEmpty() ? null : result;
    }

    private static @NotNull String readAllEmptyable ( @NotNull Reader reader ) throws IOException {

        // reader = readerToBufferedReader ( reader );
        int charArraySize = 8 * 1024;
        char[] charArray = new char [ charArraySize ];
        StringBuilder sb = new StringBuilder();
        int numCharsRead;
        while ( (numCharsRead = reader.read ( charArray, 0, charArraySize )) != -1 ) {
            sb.append ( charArray, 0, numCharsRead );
        }
        return sb.toString();
    }


    // Line

    public static @Nullable String readLine (
        @NotNull Reader reader,
        long lineNumber ) throws IOException {

        @NotNull String string = readEmptyableLine ( reader, lineNumber );
        return string.isEmpty() ? null : string;
    }

    private static @NotNull String readEmptyableLine (
        @NotNull Reader reader,
        long lineNumber ) throws IOException {

        return readEmptyableLine ( readerToBufferedReader ( reader ), lineNumber );
    }

    private static @NotNull String readEmptyableLine (
        @NotNull BufferedReader reader, long lineNumber ) throws IOException {

        assert lineNumber >= 1 : "line = " + lineNumber + " is invalid. It must be >= 1";

        String currentLine;
        int currentLineNumber = 0;

        // Note: readLine() does not distinguish between "line" and "line\n"
        // Only one line is read

        while ( (currentLine = reader.readLine()) != null ) { // empty string for empty line
            currentLineNumber ++;
            if ( currentLineNumber == lineNumber ) {
                return currentLine;
            }
        }

        if ( currentLineNumber == 0 ) {
            currentLineNumber = 1;
        }

        // DebugUtils.writeNameValue ( "currentLineNumber", currentLineNumber );

        // readLine() returns 'null' when the last line is empty
        if ( currentLineNumber == lineNumber ) return "";

        throw new IllegalArgumentException ( "line = " + lineNumber + " is invalid because line must be <= number of lines (" + currentLineNumber + ")." );
    }


    // Position

    public static @NotNull String readPositionAsString (
        @NotNull Reader reader,
        @NotNull LineColumn position ) throws IOException {

        return Character.toString ( readPositionAsCodePoint ( reader, position ) );
    }

    public static int readPositionAsCodePoint (
        @NotNull Reader reader,
        @NotNull LineColumn position ) throws IOException {

        CodePointReader cpReader = new StreamingCodePointReader ( reader );

        if ( position.isAfter ( LineColumn.LINE_1_COLUMN_1 ) ) {
            cpReader.skipToLineColumnExclusive ( position );
        }

        if ( cpReader.isAtEnd() ) {
            throw new IllegalArgumentException ( "Invalid position " + position.toDebugString() +
                "Position is at or after the end of input at position " + cpReader.currentLineColumn().toDebugString() );
        }

        return cpReader.currentCodePoint();
    }


    // Span

    /*
    public static void skipToPositionInclusive (
        @NotNull Reader reader,
        @NotNull LineColumn position ) throws IOException {

        CodePointScanner scanner = new StreamingCodePointScanner ( reader );
        scanner.skipToPositionInclusive ( position );
    }

    public static void skipToPositionExclusive (
        @NotNull Reader reader,
        @NotNull LineColumn position ) throws IOException {

        CodePointScanner scanner = new StreamingCodePointScanner ( reader );
        scanner.skipToPositionExclusive ( position );
    }
     */

    public static @NotNull String readFromTo (
        @NotNull Reader reader,
        @NotNull LineColumn startPosition,
        @NotNull LineColumn endPosition ) throws IOException {

        return readFromTo ( reader, startPosition, endPosition, false );
    }

    public static @NotNull String readFromTo (
        @NotNull Reader reader,
        @NotNull LineColumn startPosition,
        // boolean startPositionIsExclusive,
        @NotNull LineColumn endPosition,
        boolean endPositionIsExclusive ) throws IOException {

        if ( ! endPositionIsExclusive && endPosition.isBefore ( startPosition ) ||
            endPositionIsExclusive && endPosition.isBeforeOrEqual ( startPosition ) ) {
            throw new IllegalArgumentException ( "Invalid start or end position. End position (" +
                endPosition.toDebugString() + ") must be " + (endPositionIsExclusive ? ">" : ">=") + " start position (" + startPosition + ")." );
        }

        CodePointReader cpReader = new StreamingCodePointReader ( reader );

        if ( startPosition.isAfter ( LineColumn.LINE_1_COLUMN_1 ) ) {
            cpReader.skipToLineColumnExclusive ( startPosition );
        }

        if ( ! endPositionIsExclusive ) {
            return cpReader.readToLineColumnInclusive ( endPosition );
        } else {
            return cpReader.readToLineColumnExclusive ( endPosition );
        }
    }

/*
    private static @NotNull String readRange (
        @NotNull Reader reader,
        @NotNull TextLineColumn startPosition,
        boolean startPositionIsExclusive,
        @NotNull TextLineColumn endPosition,
        boolean endPositionIsExclusive ) throws IOException {

        WrappingCodePointReader codePointReader = new WrappingCodePointReader ( reader );
        StringBuilder sb = new StringBuilder();
        int currentLine = 1;
        int currentColumn = 1;
        int codePoint;

        // In this loop assume that the start and end positions in range are inclusive
        while ( (codePoint = codePointReader.readCodePoint()) != -1 ) {

            boolean withinRange = InclusiveRangeUtils.isPositionWithin (
                new TextLineColumn ( currentLine, currentColumn ), startPosition, endPosition );
            if ( withinRange ) {
                sb.appendCodePoint ( codePoint );
            }

            if ( codePoint == '\n' ) {
                currentLine++;
                currentColumn = 1;
            } else {
                currentColumn++;
            }

            if ( currentLine > endPosition.getLine() ) {
                break;
            }
        }

        TextLineColumn lastPositionPlus1 = new TextLineColumn ( currentLine, currentColumn );
        if ( ! endPositionIsExclusive ) {
            if ( endPosition.isEqualOrAfter ( lastPositionPlus1 ) ) {
                throw new IllegalArgumentException ( "Range end (" + endPosition + ") must be before " + lastPositionPlus1 + "." );
            }
        } else {
            if ( endPosition.isAfter ( lastPositionPlus1 ) ) {
                throw new IllegalArgumentException ( "Range end (" + endPosition + ") must be equal or before " + lastPositionPlus1 + "." );
            }
        }

        if ( startPositionIsExclusive ) {
            if ( ! sb.isEmpty() ) {
                boolean isHighSurrogate = Character.isHighSurrogate ( sb.charAt ( 0 ) );
                sb.deleteCharAt ( 0 );
                if ( isHighSurrogate ) {
                    sb.deleteCharAt ( 0 );
                }
            } else {
                throw new IllegalArgumentException ( "Range start is exclusive but the first character is not within the range." );
            }
        }

        if ( endPositionIsExclusive && ! endPosition.equals ( lastPositionPlus1 ) ) {
            if ( ! sb.isEmpty() ) {
                boolean isLowSurrogate = Character.isLowSurrogate ( sb.charAt ( sb.length() - 1 ) );
                sb.deleteCharAt ( sb.length() - 1 );
                if ( isLowSurrogate ) {
                    sb.deleteCharAt ( sb.length () - 1 );
                }
            } else {
                throw new IllegalArgumentException ( "Range end is exclusive but the last character is not within the range." );
            }
        }

        if ( sb.isEmpty() ) {
            throw new IllegalArgumentException ( "Invalid range. The following range is empty: " +
                new TextRangeImpl ( startPosition, startPositionIsExclusive, endPosition, endPositionIsExclusive, "" ) );
        }

        return sb.toString();
    }
 */

    private static @NotNull BufferedReader readerToBufferedReader ( @NotNull Reader reader ) {

        if ( reader instanceof BufferedReader br ) {
            return br;
        } else {
            return new BufferedReader ( reader );
        }
    }
}
