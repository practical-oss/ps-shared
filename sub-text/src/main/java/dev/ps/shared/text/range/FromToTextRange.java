package dev.ps.shared.text.range;

import dev.ps.shared.basics.annotations.NotNull;

public interface FromToTextRange extends TextRange {


    public static void checkStartEndValues (
        long startLine, long startColumn,
        long endLine, long endColumn ) {

        if ( endLine < startLine ) {
            throw new IllegalArgumentException ( "Invalid end line " + endLine +
                ". Must be >= startLine " + startLine + "." );
        }
        if ( endLine == startLine && endColumn < startColumn ) {
            throw new IllegalArgumentException ( "Invalid end column " + endColumn +
                ". Must be >= startColumn " + startColumn + "." );
        }
    }


    // Override @Nullable -> @NotNull

    // Start

    @Override
    @NotNull Long startLine();

    @Override
    @NotNull Long startColumn();

    @Override
    @NotNull LineColumn startLineColumn();

    @Override
    @NotNull  TextPosition startPosition();

    // End

    @Override
    @NotNull Long endLine();

    @Override
    @NotNull Long endColumn();

    @Override
    @NotNull LineColumn endLineColumn();

    @Override
    @NotNull  TextPosition endPosition();


    /* TODO? move to TextRange
    default boolean isPositionContained ( @NotNull TextPosition position ) {
        return isPositionContained ( position.line(), position.column() );
    }

    default boolean isPositionContained (
        long positionLine, long positionColumn ) {

        if ( positionLine < startLine() || positionLine > endLine() ) {
            return false;
        }

        if ( positionLine == startLine() ) {
            return positionColumn >= startColumn();
        } else if ( positionLine == endLine() ) {
            return positionColumn <= endColumn();
        } else {
            return true;
        }
    }
     */
}
