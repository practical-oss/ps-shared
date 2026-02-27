package dev.ps.shared.text.range.range.todelete;

/*
import dev.pp.core.basics.annotations.NotNull;
import dev.pp.core.text.ioresource.position.TextLineColumn;
 */

@Deprecated // not used
public class InclusiveRangeUtils {}

/*
public class InclusiveRangeUtils {

    public static boolean isPositionWithin (
        @NotNull TextLineColumn position,
        @NotNull TextLineColumn startPosition,
        @NotNull TextLineColumn endPosition ) {

        return position.isWithin ( startPosition, endPosition );
    }

    public static boolean isPositionWithinRange (
        @NotNull TextLineColumn position,
        @NotNull TextRange range ) {

        return isPositionWithin ( position, range.startLineColumn (), range.endLineColumn () );
    }

    public static boolean isLineColumnWithinRange (
        long line,
        long column,
        @NotNull TextRange range ) {

        // TODO make faster
        return isPositionWithinRange ( new TextLineColumn ( line, column ), range );
    }
}
 */
