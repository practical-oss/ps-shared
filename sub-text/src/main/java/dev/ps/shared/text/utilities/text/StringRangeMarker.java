package dev.ps.shared.text.utilities.text;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;

// TODO move to other package
public class StringRangeMarker {


    public static @NotNull String markCodePointRangeByPositions (
        final @NotNull String string,
        final @Nullable Integer startPosition, // starts at 1
        final @Nullable Integer endPosition, // starts at 1
        final @Nullable String startMarker,
        final @Nullable String endMarker ) {

        return markCodePointRange (
            string,
            startPosition != null ? startPosition - 1 : null,
            endPosition,
            startMarker, endMarker );
    }

    public static @NotNull String markCodePointRange (
        final @NotNull String string,
        final @Nullable Integer inclusiveStartOffset,
        final @Nullable Integer exclusiveEndOffset,
        final @Nullable String startMarker,
        final @Nullable String endMarker ) {

        int[] codePoints = string.codePoints().toArray();
        return markCodePointRange (
            codePoints,
            inclusiveStartOffset != null ? inclusiveStartOffset : 0,
            exclusiveEndOffset != null ? exclusiveEndOffset : codePoints.length,
            startMarker, endMarker );
    }

    static @NotNull String markCodePointRange (
        final int[] codePoints,
        final int inclusiveStartOffset,
        final int exclusiveEndOffset,
        final @Nullable String startMarker,
        final @Nullable String endMarker ) {

        int codePointsCount = codePoints.length;

        assert inclusiveStartOffset >= 0;
        assert inclusiveStartOffset < codePointsCount;

        assert exclusiveEndOffset >= 1;
        assert exclusiveEndOffset <= codePointsCount;

        assert exclusiveEndOffset > inclusiveStartOffset;


        StringBuilder sb = new StringBuilder();

        if ( inclusiveStartOffset >= 1 ) {
            for ( int i = 0; i < inclusiveStartOffset; i++ ) {
                sb.appendCodePoint ( codePoints[i] );
            }
        }

        if ( startMarker != null ) {
            sb.append ( startMarker );
        }

        for ( int i = inclusiveStartOffset; i < exclusiveEndOffset; i++ ) {
            sb.appendCodePoint ( codePoints[i] );
        }

        if ( endMarker != null ) {
            sb.append ( endMarker );
        }

        if ( exclusiveEndOffset < codePointsCount ) {
            for ( int i = exclusiveEndOffset; i < codePointsCount; i++ ) {
                sb.appendCodePoint ( codePoints[ i ] );
            }
        }

        return sb.toString();
    }
}
