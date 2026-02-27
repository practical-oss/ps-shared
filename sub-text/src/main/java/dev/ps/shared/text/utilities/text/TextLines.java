package dev.ps.shared.text.utilities.text;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.basics.utilities.string.HTextAlign;
import dev.ps.shared.basics.utilities.string.StringAligner;
import dev.ps.shared.basics.utilities.string.StringConstants;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class TextLines {

    public static @NotNull List<String> textToLines ( @NotNull String text ) {

        // return text.lines().collect ( Collectors.toList() );

        // Javadoc String.lines():
        // "This definition of line implies that an empty string has zero lines and that
        // there is no empty line following a line terminator at the end of a string."
        // That's not what we want.

        // An empty string is a single line with an empty string (as in a text editor)
        if ( text.isEmpty() ) return List.of ( "" );

        List<String> result = text.lines().collect ( Collectors.toList() );

        // If text ends with a new line then add an empty line
        if ( text.charAt ( text.length() -1 ) == '\n' ) {
            result.add ( "" );
        }

        return result;
    }

    public static @NotNull String linesToText ( @NotNull List<String> lines, @NotNull String lineSeparator ) {

        return String.join ( lineSeparator, lines );
    }

    public static @NotNull String linesToText ( @NotNull List<String> lines ) {

        return linesToText ( lines, StringConstants.OS_LINE_BREAK );
    }

    public static @NotNull String textToTextWithMaxLineLength ( @NotNull String text, int maxLineLength ) {

        return linesToText ( textToLinesWithMaxLineLength ( text, maxLineLength ) );
    }

    public static @NotNull List<String> textToLinesWithMaxLineLength ( @NotNull String text, int maxLineLength ) {

        List<String> textLines = textToLines ( text );
        return breakLongLines ( textLines, maxLineLength );
    }

    public static @NotNull <T> List<String> valueToAlignedTextLines (
        @Nullable T value,
        @NotNull Function<T, String> valueToStringConverter,
        int width,
        HTextAlign alignment,
        @Nullable Integer maxLines ) {

        String text = value == null ? "" : valueToStringConverter.apply ( value );
        if ( text == null ) text = "";

        // TODO should use textToStreamWithMaxLineLength
        List<String> unalignedLines = textToLinesWithMaxLineLength ( text, width );
        Stream<String> stream = unalignedLines.stream();

        if ( maxLines != null ) stream = stream.limit ( maxLines );

        return stream.map (
            (line) -> StringAligner.align ( line, width, alignment )
        ).collect( Collectors.toList() );
    }

    public static @NotNull List<String> breakLongLines ( List<String> lines, int maxLineLength ) {

        List<String> result = new ArrayList<>();
        for ( String line : lines ) {
            if ( line.length() > maxLineLength ) {
                addTooLongLine ( line, result, maxLineLength );
            } else {
                result.add ( line );
            }
        }
        return result;
    }

    private static void addTooLongLine ( @NotNull String tooLongLine, @NotNull List<String> lines, int maxLineLength ) {

        assert tooLongLine.length() > maxLineLength;

        String remaining = tooLongLine;
        while ( remaining != null ) {
            if ( remaining.length() > maxLineLength ) {
                String thisLine = firstLineOfTooLongLine ( remaining, maxLineLength );
                remaining = remaining.substring ( thisLine.length() );
                lines.add ( thisLine );
            } else {
                lines.add ( remaining );
                remaining = null;
            }
        }
    }

    private static @NotNull String firstLineOfTooLongLine ( @NotNull String tooLongLine, int maxLineLength ) {

        assert tooLongLine.length() > maxLineLength;

        if ( tooLongLine.charAt ( maxLineLength ) == ' ' ) return tooLongLine.substring ( 0, maxLineLength );

        String maxLine = tooLongLine.substring ( 0, maxLineLength );

        int lastSpaceCharIndex = maxLine.lastIndexOf ( ' ' );

        if ( lastSpaceCharIndex <= 0 ) {
            return maxLine;
        } else {
            return tooLongLine.substring ( 0, lastSpaceCharIndex + 1 );
        }
    }
}
