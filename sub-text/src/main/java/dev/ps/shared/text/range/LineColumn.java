package dev.ps.shared.text.range;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;

import java.util.Objects;

public record LineColumn (
    long line,
    long column ) implements Comparable<LineColumn> {


    public static final @Nullable LineColumn LINE_1_COLUMN_1 = new LineColumn ( 1, 1 );

    public static void checkLineColumnGE1 ( long line, long column ) {

        if ( line <= 0 ) {
            throw new IllegalArgumentException ( "Invalid line " + line + ". Must be >= 1." );
        }
        if ( column <= 0 ) {
            throw new IllegalArgumentException ( "Invalid column " + column + ". Must be >= 1." );
        }
    }


    public LineColumn {
        checkLineColumnGE1 ( line, column );
    }


    // Comparisons

    public boolean isBefore ( @NotNull LineColumn other ) {
        return this.compareTo ( other ) < 0;
    }

    public boolean isBeforeOrEqual ( @NotNull LineColumn other ) {
        return this.compareTo ( other ) <= 0;
    }

    public boolean isAfter ( @NotNull LineColumn other ) {
        return this.compareTo ( other ) > 0;
    }

    public boolean isAfterOrEqual ( @NotNull LineColumn other ) {
        return this.compareTo ( other ) >= 0;
    }

    public boolean isWithin ( @NotNull LineColumn start, @NotNull LineColumn end ) {
        if ( end.isBefore ( start ) ) {
            throw new IllegalArgumentException ( "End (" + end + ") cannot be before start (" + start + ")." );
        }

        // return ( this.compareTo ( start ) >= 0 && this.compareTo ( end ) <= 0);
        return isAfterOrEqual ( start ) && isBeforeOrEqual ( end );
    }



    @Override
    public boolean equals ( Object other ) {

        if ( this == other ) return true;

        if ( ! ( other instanceof LineColumn other_ ) ) return false;

        return line == other_.line && column == other_.column;
    }

    @Override
    public int hashCode() {
        return Objects.hash ( line, column );
    }

    @Override
    public int compareTo ( @NotNull LineColumn other ) {

        int lineCompare = Long.compare ( this.line, other.line );
        if ( lineCompare != 0 ) {
            return lineCompare;
        } else {
            return Long.compare ( this.column, other.column );
        }
    }

    @Override
    public @NotNull String toString() {
        return "Line " + line + ", column " + column;
    }

    public @NotNull String toDebugString() {
        return line + ":" + column;
    }
}
