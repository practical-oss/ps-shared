package dev.ps.shared.text.utilities.text;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.text.ansi.AnsiStylingConstants;
import dev.ps.shared.text.range.TextRange;

import java.io.IOException;

public class TextMarker {


    // public static char DEFAULT_MARKER_IN_MARKER_LINE = '^';

    public static @Nullable String styleFirstLineOfLocation (
        final @NotNull TextRange textLocation,
        final @Nullable String ansiStyle,
        final boolean removeIndent ) throws IOException {

        @Nullable String startTextLine = textLocation.readStartTextLine ();
        if ( startTextLine == null ) {
            return null;
        }

        @Nullable Long startColumn_ = textLocation.startColumn();
        @Nullable Long endColumn_ = textLocation.endColumn();

        if ( endColumn_ != null) {
            @Nullable Boolean isOneLine = textLocation.startLineEqualsEndLine ();
            if ( isOneLine != null && ! isOneLine ) {
                endColumn_ = null;
            }
        }

        int startColumn = startColumn_ != null
            ? Math.toIntExact ( startColumn_ )
            : 1;
        int endColumn = endColumn_ != null
            ? Math.toIntExact ( endColumn_ )
            : Math.toIntExact ( startTextLine.codePoints().count() );

        if ( removeIndent ) {
            @Nullable IndentRemoved indentRemoved = removeIndent ( startTextLine, startColumn, endColumn );
            if ( indentRemoved == null ) {
                return null;
            }
            startTextLine = indentRemoved.newTextLine;
            startColumn = indentRemoved.newStartColumn;
            endColumn = indentRemoved.newEndColumn;
        }

        if ( startColumn == startTextLine.length() + 1 ) {
            startTextLine = startTextLine + "✖";
        }

        return StringRangeMarker.markCodePointRangeByPositions (
            startTextLine, startColumn, endColumn, ansiStyle,
            ansiStyle != null ? AnsiStylingConstants.RESET_STYLE : null );
    }

    private record IndentRemoved (
        @NotNull String newTextLine,
        int newStartColumn,
        int newEndColumn ) {}

    private static @Nullable IndentRemoved removeIndent (
        @NotNull String textLine,
        int startColumn,
        int endColumn ) {

        @Nullable String newTextLine = TextIndent.removeLeadingIndent ( textLine );
        if ( newTextLine == null ) {
            return null;
        }

        int removedCount = textLine.length() - newTextLine.length();

        if ( startColumn < removedCount || endColumn < removedCount ) {
            // start or end column is within indent
            return new IndentRemoved ( textLine, startColumn, endColumn );
        }

        return new IndentRemoved ( newTextLine,
            startColumn - removedCount,
            endColumn - removedCount );
    }

/*
    private record IndentRemoved_ (
        @NotNull String newTextLine,
        @Nullable Long newStartColumn,
        @Nullable Long newEndColumn ) {}

    private static @Nullable IndentRemoved_ removeIndent (
        @NotNull String textLine,
        @Nullable Long startColumn,
        @Nullable Long endColumn ) {

        @Nullable String newTextLine = TextIndent.removeLeadingIndent ( textLine );
        if ( newTextLine == null ) {
            return null;
        } else {
            int removedCount = textLine.length() - newTextLine.length();

            if ( startColumn != null && startColumn < removedCount ||
                endColumn != null && endColumn < removedCount ) {
                // start or end column is within indent
                return new IndentRemoved_ ( textLine, startColumn, endColumn );
            }

            @Nullable Long newStartColumn = startColumn != null
                ? startColumn - removedCount : null;

            @Nullable Long newEndColumn = endColumn != null
                ? endColumn - removedCount : null;

            return new IndentRemoved_ ( newTextLine, newStartColumn, newEndColumn );
        }
    }
 */

/*
    public static @NotNull String styleRangeInTextLine (
        final @NotNull String textLine,
        final @NotNull TextLocation textLocation,
        final @NotNull String ansiStyle,
        final boolean removeIndent ) {

        long startColumn = textLocation.startColumn ();
        long endColumn;
        if ( textLocation instanceof TextRange textRange ) {
            if ( textRange.startLine() == textRange.endLine() ) {
                endColumn = textRange.endColumn();
            } else {
                endColumn = textLine.codePoints().count();
            }
        } else {
            endColumn = startColumn;
        }

        return insertRangeMarkersInTextLine (
            textLine, (int) startColumn, (int) endColumn, ansiStyle, ANSI_RESET_STYLE, removeIndent );
    }
 */

    /*
    public static @NotNull String markRangeAsBoldInTextLine (
        final @NotNull String textLine,
        final int startCodePointColumn,
        final int endCodePointColumn ) {

        return insertRangeMarkersInTextLine (
            textLine, startCodePointColumn, endCodePointColumn, ANSI_BOLD, ANSI_RESET_STYLE );
    }
     */

    private static @NotNull String insertRangeMarkersInTextLine (
        final @NotNull String textLine,
        final int startCodePointColumn,
        final int endCodePointColumn,
        final @NotNull String startMarker,
        final @NotNull String endMarker,
        final boolean removeIndent ) {

        String textLine_ = textLine;
        int startCodePointColumn_ = startCodePointColumn;
        int endCodePointColumn_ = endCodePointColumn;

        if ( removeIndent ) {
            textLine_ = TextIndent.removeLeadingIndent ( textLine_ );
            if ( textLine_ == null ) {
                textLine_ = textLine;
            } else {
                int removedCount = textLine.length() - textLine_.length();
                if ( startCodePointColumn < removedCount ) {
                    textLine_ = textLine;
                } else {
                    startCodePointColumn_ = startCodePointColumn - removedCount;
                    endCodePointColumn_ = endCodePointColumn - removedCount;
                }
            }
        }

        return insertRangeMarkersInTextLine (
        textLine_, startCodePointColumn_, endCodePointColumn_, startMarker, endMarker );
    }

    private static @NotNull String insertRangeMarkersInTextLine (
        final @NotNull String textLine,
        final int startCodePointColumn,
        final int endCodePointColumn,
        final @NotNull String startMarker,
        final @NotNull String endMarker ) {

        assert startCodePointColumn >= 1;
        assert endCodePointColumn >= 1;
        assert endCodePointColumn >= startCodePointColumn;

        int[] codePointsArray = textLine.codePoints().toArray();
        int codePointsCount = codePointsArray.length;

        assert startCodePointColumn <= codePointsCount + 1;
        assert endCodePointColumn <= codePointsCount + 1;
        // assert markerPosition <= string.length() + 1;

        if ( startCodePointColumn == codePointsCount + 1 ) {
            // The range starts after the last code point in the line
            return textLine;
        }

        StringBuilder sb = new StringBuilder();

        if ( startCodePointColumn > 1 ) {
            for ( int i = 0; i < startCodePointColumn - 1; i++ ) {
                sb.appendCodePoint ( codePointsArray[i] );
            }
        }

        sb.append ( startMarker );

        for ( int i = startCodePointColumn - 1; i < endCodePointColumn; i++ ) {
            sb.appendCodePoint ( codePointsArray[i] );
        }

        sb.append ( endMarker );

        if ( endCodePointColumn < codePointsCount ) {
            for ( int i = endCodePointColumn; i < codePointsCount; i++ ) {
                sb.appendCodePoint ( codePointsArray[ i ] );
            }
        }

        return sb.toString();
    }

    /*
    @Deprecated // only used in TextLocation
    public static @NotNull String insertInlineMarker (
        final @NotNull String string,
        final int markerPosition,
        final @NotNull String marker ) {

        assert markerPosition >= 1;
        assert markerPosition <= string.length() + 1;

        if ( markerPosition <= 1 ) {
            return marker + string;
        } else if ( markerPosition > string.length() ) {
            return string + marker;
        } else {
            return string.substring ( 0, markerPosition - 1 ) +
                marker +
                string.substring ( markerPosition - 1 );
        }
    }
     */

    /*
    @Deprecated
    static @NotNull String breakSingleTextLineAndInsertMarkerLine (
        final @NotNull String textLine,
        final int markerIndex,
        final char markerChar,
        final int markerLength,
        final boolean removeIndent,
        final @Nullable Integer maxCharsInLine ) {

        String textLine_ = textLine;
        int markerIndex_ = markerIndex;
        if ( removeIndent ) {
            textLine_ = TextIndent.removeLeadingIndent ( textLine_ );
            if ( textLine_ == null ) {
                textLine_ = textLine;
            } else {
                int removedCount = textLine.length() - textLine_.length();
                if ( markerIndex < removedCount ) {
                    textLine_ = textLine;
                } else {
                    markerIndex_ = markerIndex - removedCount;
                }
            }
        }

        List<String> textLines;
        int lineIndexContainingMarkerStart = -1;
        int markerIndexInLine = -1;
        if ( maxCharsInLine == null ) {
            textLines = new ArrayList<>();
            textLines.add ( textLine_ );
            lineIndexContainingMarkerStart = 0;
            markerIndexInLine = markerIndex_;
        } else {
            textLines = TextLines.textToLinesWithMaxLineLength ( textLine_, maxCharsInLine );

            if ( markerIndex_ >= textLine_.length() ) {
                int lastLineIndex = textLines.size() - 1;
                lineIndexContainingMarkerStart = lastLineIndex;
                String lastLine = textLines.get ( lastLineIndex );
                markerIndexInLine = lastLine.length();

            } else {
                int currentLineStartIndex = 0;
                // for ( String line : textLines ) {
                for ( int currentLineIndex = 0; currentLineIndex < textLines.size(); currentLineIndex++ ) {
                    String currentLine = textLines.get ( currentLineIndex );
                    int currentLineLength = currentLine.length();
                    int currentLineEndIndex = currentLineStartIndex + currentLineLength - 1;

                    if ( markerIndex_ >= currentLineStartIndex && markerIndex_ <= currentLineEndIndex ) {
                        lineIndexContainingMarkerStart = currentLineIndex;
                        markerIndexInLine = markerIndex_ - currentLineStartIndex;
                        break;
                    }
                    currentLineStartIndex = currentLineStartIndex + currentLineLength;
                }
            }
        }

        assert lineIndexContainingMarkerStart >= 0;
        assert markerIndexInLine >= 0;

        String lineContainingMarkerStart = textLines.get ( lineIndexContainingMarkerStart );
        String markerLine = createMarkerLineForTextLine ( lineContainingMarkerStart, markerIndexInLine, markerChar, markerLength );

        if ( lineIndexContainingMarkerStart == textLines.size() - 1 ) {
            textLines.add ( markerLine );
        } else {
            textLines.add ( lineIndexContainingMarkerStart + 1, markerLine );
        }

        return TextLines.linesToText ( textLines );
    }
     */

    /*
    static @NotNull String appendMarkerLineToTextLine (
        final @NotNull String textLine,
        final int markerIndex,
        final char markerChar,
        final int markerLength ) {

        String makerLine = createMarkerLineForTextLine ( textLine, markerIndex, markerChar, markerLength );

        return textLine + StringConstants.OS_LINE_BREAK + makerLine;
    }
     */

    /*
    static @NotNull String createMarkerLineForTextLine (
        final @NotNull String textLine,
        final int markerIndex,
        final char markerChar,
        final int markerLength ) {

        assert markerIndex >= 0;
        assert markerIndex <= textLine.length();

        StringBuilder markerLine = new StringBuilder();
        markerLine.append ( " ".repeat ( markerIndex ) );

        int markerLength_ = markerLength;
        int maxMarkerLength = textLine.length() - markerIndex + 1;
        if ( markerLength_ > maxMarkerLength ) markerLength_ = maxMarkerLength;
        if ( markerLength_ < 1 ) markerLength_ = 1;

        markerLine.append ( String.valueOf ( markerChar ).repeat ( markerLength_ ) );

        return markerLine.toString();
    }
     */
}
