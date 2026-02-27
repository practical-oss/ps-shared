package dev.ps.shared.text.unicode.reader;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.text.ioresource.reader.ReaderResource;
import dev.ps.shared.text.reader.util.ParsedString;
import dev.ps.shared.text.range.*;
import dev.ps.shared.text.unicode.CodePointChecks;
import dev.ps.shared.text.unicode.CodePointConsumer;
import dev.ps.shared.text.unicode.CodePointPredicate;

import java.io.IOException;
import java.util.Iterator;
import java.util.Objects;


public abstract class AbstractCodePointReader implements CodePointReader {


    private interface ThrowableStringSupplier {
        @Nullable String get() throws IOException;
    }


    protected static final int CARRIAGE_RETURN = '\r';
    protected static final int LINE_FEED = '\n';


    /*
    public abstract @NotNull ReaderResource readerResource();

    public abstract int currentCodePoint();
    public abstract long currentCodePointOffset();
    public abstract boolean isAtEnd();
    public abstract boolean isNotAtEnd();

    abstract int advance() throws IOException;

    public abstract boolean isMarkSupported();
    public abstract void mark ( int readAheadLimit ) throws IOException;
    public abstract void goBackToMark() throws IOException;
     */


    @Override
    public @Nullable String currentCodePointAsString() {
        int currentCodePoint = currentCodePoint();
        return currentCodePoint != -1 ? Character.toString ( currentCodePoint ) : null;
    }

    @Override
    public @NotNull LineColumn currentLineColumn() {
        return new LineColumn ( currentLine(), currentColumn() );
    }

    @Override
    public @NotNull TextPosition currentTextPosition() {
        // return new CodePointOffsetTextPosition ( currentResource(), currentCodePointOffset() );
        // return new TextPositionImpl ( currentResource(), currentLine(), currentColumn(), currentCodePoint(), null );
        ReaderResource readerResource = currentResource();
        CodePointReader parentReader = parentReader();
        TextRange parentPosition = parentReader != null ? parentReader.currentTextPosition() : null;
        return readerResource != null
            ? new TextPositionWithCodePointOffset ( readerResource, currentOffset(), parentPosition )
            : new TextPositionImpl ( readerResource, currentLine(), currentColumn(), currentCodePoint(), parentPosition );
    }

    public static void checkGoBackToMarkPrecondition ( boolean isMarked ) {

        if ( ! isMarked ) {
            throw new IllegalStateException (
                "Reader has not been marked by calling 'mark'. Therefore 'goBackToMark' cannot be called." );
        }
    }


    // ConsumeXXX Methods

    @Override
    public boolean consumeWhile (
        @NotNull CodePointPredicate predicate,
        @NotNull CodePointConsumer consumer ) throws IOException {

        long initialCodePointOffset = currentOffset ();
        while ( isNotAtEnd() ) {
            int currentCodePoint = currentCodePoint();
            if ( ! predicate.accept ( currentCodePoint ) ) break;
            consumer.consume ( currentCodePoint() );
            advance();
        }
        return currentOffset () > initialCodePointOffset;
    }


    @Override
    public int consumeWhileMatchesString (
        @NotNull String string,
        @NotNull CodePointConsumer consumer ) throws IOException {

        Iterator<Integer> cpIterator = string.codePoints().iterator();
        int count = 0;
        while ( cpIterator.hasNext() ) {
            int cp = cpIterator.next();
            if ( currentCodePoint() != cp ) {
                break;
            }
            consumer.consume ( cp );
            count++;
            advance();
        }
        return count;
    }

    @Override
    public void consumeToPositionInclusive (
        long inclusivePosition,
        @NotNull CodePointConsumer consumer ) throws IOException {

        if ( inclusivePosition < currentPosition() ) {
            throw new IllegalArgumentException (
                "Invalid inclusive position " + inclusivePosition +
                    ". Position must be >= current position " + currentPosition() + "." );
        }

        while ( isNotAtEnd() && currentPosition() <= inclusivePosition ) {
            consumer.consume ( currentCodePoint() );
            advance();
        }

        if ( isAtEnd() && inclusivePosition >= currentPosition() ) {
            throw new IllegalArgumentException (
                "Invalid inclusive position " + inclusivePosition +
                    ". Position must be <= end position " + (currentPosition() - 1) + "." );
        }
    }

    @Override
    public boolean consumeToPositionExclusive (
        long exclusivePosition,
        @NotNull CodePointConsumer consumer ) throws IOException {

        if ( exclusivePosition == currentPosition() ) {
            return false;
        } else {
            consumeToPositionInclusive ( exclusivePosition - 1, consumer );
            return true;
        }
    }

/*
    @Override
    public void consumeToOffsetExclusive (
        long offset,
        @NotNull CodePointConsumer consumer ) throws IOException {

        CodePointOffsetsUtil.checkOffsetGE0 ( offset, "offset" );

        while ( isNotAtEnd() && currentOffset () < offset ) {
            consumer.consume ( currentCodePoint() );
            advance();
        }

        if ( isAtEnd() && offset > currentOffset () ) {
            throw new IllegalArgumentException (
                "Invalid exclusive offset '" + offset +
                    "'. Offset must be <= end offset + 1 '" + currentOffset () + "." );
        }
    }
 */


    @Override
    public boolean consumeToOffsetExclusive (
        long offset,
        @NotNull CodePointConsumer consumer ) throws IOException {

        return consumeToPositionExclusive ( offset + 1, consumer );
    }

    @Override
    public void consumeToLineColumnInclusive (
        @NotNull LineColumn inclusiveEndLineColumn,
        @NotNull CodePointConsumer consumer ) throws IOException {

        if ( inclusiveEndLineColumn.isBefore ( currentLineColumn() ) ) {
            throw new IllegalArgumentException (
                "Invalid inclusive end line-column " + inclusiveEndLineColumn.toDebugString() +
                    ". Line-column must be >= current line-column " + currentLineColumn().toDebugString() + "." );
        }

        while ( isNotAtEnd() && currentLineColumn().isBeforeOrEqual ( inclusiveEndLineColumn ) ) {
            consumer.consume ( currentCodePoint() );
            advance();
        }

        if ( isAtEnd() && inclusiveEndLineColumn.isAfterOrEqual ( currentLineColumn() ) ) {
            throw new IllegalArgumentException (
                "Invalid inclusive end line-column " + inclusiveEndLineColumn.toDebugString() +
                    ". Line-column must be <= end line-column " + (previousLineColumn().toDebugString() ) + "." );
        }
    }

/*
    @Override
    public void consumeToLineColumnInclusive (
        @NotNull LineColumn endPosition,
        @NotNull CodePointConsumer consumer ) throws IOException {

        if ( currentLineColumn().isAfter ( endPosition ) ) {
            throw new IllegalArgumentException (
                "Invalid inclusive endPosition '" + endPosition.toDebugString() +
                "'. Position must be <= current endPosition '" + currentLineColumn().toDebugString() + "'." );
        }

        while ( isNotAtEnd() && currentLineColumn().isBeforeOrEqual ( endPosition ) ) {
            consumer.consume ( currentCodePoint() );
            advance();
        }

        if ( isAtEnd() && endPosition.isAfterOrEqual ( currentLineColumn() ) ) {
            throw new IllegalArgumentException (
                "Invalid inclusive endPosition '" + endPosition.toDebugString() +
                    "'. Position must be < end endPosition + 1 '" + currentLineColumn().toDebugString() + "'." );
        }
    }
 */

    @Override
    public boolean consumeToLineColumnExclusive (
        @NotNull LineColumn exclusiveEndLineColumn,
        @NotNull CodePointConsumer consumer ) throws IOException {

        if ( exclusiveEndLineColumn.equals ( currentLineColumn() ) ) {
            return false;
        }

        if ( exclusiveEndLineColumn.isBefore ( currentLineColumn () ) ) {
            throw new IllegalArgumentException (
                "Invalid exclusive end line-column " + exclusiveEndLineColumn.toDebugString () +
                    ". Line-column must be >= current line-column " + currentLineColumn ().toDebugString () + "." );
        }

        while ( isNotAtEnd () && currentLineColumn ().isBefore ( exclusiveEndLineColumn ) ) {
            consumer.consume ( currentCodePoint () );
            advance ();
        }

        if ( isAtEnd () && exclusiveEndLineColumn.isAfter ( currentLineColumn () ) ) {
            throw new IllegalArgumentException (
                "Invalid exclusive end line-column " + exclusiveEndLineColumn.toDebugString () +
                    ". Line-column must be <= end line-column " + ( currentLineColumn ().toDebugString () ) + "." );
        }

        return true;
    }

/*
    @Override
    public void consumeToLineColumnExclusive (
        @NotNull LineColumn endPosition,
        @NotNull CodePointConsumer consumer ) throws IOException {

        if ( currentLineColumn().isAfterOrEqual ( endPosition ) ) {
            throw new IllegalArgumentException (
                "Invalid exclusive endPosition '" + endPosition.toDebugString() +
                    "'. Position must be < current endPosition '" + currentLineColumn().toDebugString() + "'." );
        }

        while ( isNotAtEnd() && currentLineColumn().isBefore ( endPosition ) ) {
            consumer.consume ( currentCodePoint() );
            advance();
        }

        if ( isAtEnd() && endPosition.isAfter ( currentLineColumn() ) ) {
            throw new IllegalArgumentException (
                "Invalid exclusive endPosition '" + endPosition.toDebugString() +
                    "'. Position must be <= end endPosition + 1 '" + currentLineColumn().toDebugString() + "'." );
        }
    }
 */

    @Override
    public boolean consumeLine (
        boolean includeLineBreak,
        @NotNull CodePointConsumer consumer ) throws IOException {

        boolean consumed = consumeWhile (
            CodePointChecks::isNotLineBreakCodePoint, consumer );

        if ( includeLineBreak ) {
            if ( skipCodePoint ( CARRIAGE_RETURN ) ) {
                consumer.consume ( CARRIAGE_RETURN );
            }
            if ( skipCodePoint ( LINE_FEED ) ) {
                consumer.consume ( LINE_FEED );
                consumed = true;
            }
        }

        return consumed;
    }

    @Override
    public boolean consumeRemaining ( @NotNull CodePointConsumer consumer ) throws IOException {

        boolean codePointConsumed = isNotAtEnd();
        while ( isNotAtEnd() ) {
            consumer.consume ( currentCodePoint() );
            advance();
        }
        return codePointConsumed;
    }


    // SkipXXX Methods

    @Override
    public boolean skipCodePoint ( int codePoint ) throws IOException {

        if ( currentCodePoint() == codePoint ) {
            advance();
            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean skipChar ( char c ) throws IOException {
        return skipCodePoint ( c );
    }

    @Override
    public boolean skipString ( @NotNull String string ) throws IOException {

        if ( isAtString ( string ) ) {
            skipNCodePoints ( string.codePointCount ( 0, string.length() ) );
            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean skipWhile ( @NotNull CodePointPredicate predicate ) throws IOException {
        return consumeWhile ( predicate, c -> {} );
    }

    @Override
    public int skipWhileMatchesString ( @NotNull String string ) throws IOException {
        return consumeWhileMatchesString ( string, cp -> {} );
    }

    @Override
    public boolean skipAllWhileMatchesString ( @NotNull String string ) throws IOException {
        return skipWhileMatchesString ( string ) == string.codePointCount ( 0, string.length() );
    }

    @Override
    public void skipNCodePoints ( long n ) throws IOException {

        if ( n < 0 ) throw new IllegalArgumentException ( "n cannot be < 0, but is " + n + "." );

        for ( long i = 1; i <= n; i++ ) {
            if ( isNotAtEnd() ) {
                advance();
            } else {
                throw new IllegalArgumentException (
                    "Cannot skip " + n + " code points, because the end of input has been reached after " + i + " skips."  );
            }
        }
    }

    @Override
    public boolean skipToOffsetExclusive ( long offset ) throws IOException {
        return consumeToOffsetExclusive ( offset, cp -> {} );
    }

    @Override
    public void skipToLineColumnInclusive ( @NotNull LineColumn lineColumn ) throws IOException {
        consumeToLineColumnInclusive ( lineColumn, cp -> {} );
    }

    @Override
    public boolean skipToLineColumnExclusive ( @NotNull LineColumn lineColumn ) throws IOException {
        return consumeToLineColumnExclusive ( lineColumn, cp -> {} );
    }

    @Override
    public boolean skipLineBreak() throws IOException {

        if ( skipCodePoint ( LINE_FEED ) ) {
            return true;
        } else if ( skipCodePoint ( CARRIAGE_RETURN ) ) {
            skipCodePoint ( LINE_FEED );
            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean skipSpacesAndTabs() throws IOException {
        return skipWhile ( CodePointChecks::isSpaceOrTab );
    }

    @Override
    public boolean skipSpacesAndTabsAndLineBreaks() throws IOException {
        return skipWhile ( CodePointChecks::isSpaceOrTabOrLineBreak );
    }


    // AppendXXX Methods

    @Override
    public boolean appendWhile (
        @NotNull StringBuilder sb,
        @NotNull CodePointPredicate predicate ) throws IOException {

        return consumeWhile ( predicate, sb::appendCodePoint );
    }

    @Override
    public void appendToLineColumnInclusive (
        @NotNull StringBuilder sb,
        @NotNull LineColumn lineColumn ) throws IOException {

        consumeToLineColumnInclusive ( lineColumn, sb::appendCodePoint );
    }

    @Override
    public boolean appendToLineColumnExclusive (
        @NotNull StringBuilder sb,
        @NotNull LineColumn lineColumn ) throws IOException {

        return consumeToLineColumnExclusive ( lineColumn, sb::appendCodePoint );
    }

    @Override
    public void appendToOffsetExclusive (
        @NotNull StringBuilder sb,
        long offset ) throws IOException {
        consumeToOffsetExclusive ( offset, sb::appendCodePoint );
    }

    @Override
    public boolean appendLine (
        @NotNull StringBuilder sb,
        boolean includeLineBreak ) throws IOException {

        return consumeLine ( includeLineBreak, sb::appendCodePoint );
    }

    @Override
    public boolean appendRemaining ( @NotNull StringBuilder sb ) throws IOException {
        return consumeRemaining ( sb::appendCodePoint );
    }


    // ReadXXX Methods

    @Override
    public @Nullable Integer readIf ( @NotNull CodePointPredicate predicate ) throws IOException {

        int currentCodePoint = currentCodePoint();
        if ( predicate.accept ( currentCodePoint ) ) {
            advance();
            return currentCodePoint;
        } else {
            return null;
        }
    }

    @Override
    public@Nullable String readWhile ( @NotNull CodePointPredicate predicate ) throws IOException {

        StringBuilder sb = new StringBuilder();
        appendWhile ( sb, predicate );
        return sb.isEmpty() ? null : sb.toString();
    }

    @Override
    public @Nullable ParsedString<FromToTextRange> readWhileAsRange (
        @NotNull CodePointPredicate predicate ) throws IOException {

        return readNullableParsedString ( () -> readWhile ( predicate ) );
    }

    @Override
    public @Nullable String readWhileAtCodePoint ( int cp ) throws IOException {
        return readWhile ( currentCP -> currentCP == cp );
    }

    @Override
    public @Nullable String readWhileAtChar ( char c ) throws IOException {
        return readWhileAtCodePoint ( c );
    }

    /*
    public@Nullable ParsedCodePointOffsetsTextRange readWhileAsSegment (
        @NotNull CodePointPredicate predicate ) throws IOException {

        return readAsSegment ( () -> readWhile ( predicate ) );
    }
     */

    @Override
    public @NotNull String readToLineColumnInclusive ( @NotNull LineColumn lineColumn ) throws IOException {

        StringBuilder sb = new StringBuilder();
        appendToLineColumnInclusive ( sb, lineColumn );
        assert ! sb.isEmpty();
        return sb.toString();
    }

    @Override
    public @NotNull ParsedString<FromToTextRange> readToLineColumnInclusiveAsRange (
        @NotNull LineColumn lineColumn ) throws IOException {

        return readNonNullParsedString ( () -> readToLineColumnInclusive ( lineColumn ) );
    }

    @Override
    public @Nullable String readToLineColumnExclusive ( @NotNull LineColumn lineColumn ) throws IOException {

        StringBuilder sb = new StringBuilder();
        appendToLineColumnExclusive ( sb, lineColumn );
        return sb.isEmpty() ? null : sb.toString();
    }

    @Override
    public @Nullable ParsedString<FromToTextRange> readToLineColumnExclusiveAsRange (
        @NotNull LineColumn lineColumn ) throws IOException {

        return readNullableParsedString ( () -> readToLineColumnExclusive ( lineColumn ) );
    }

    @Override
    public @NotNull String readToOffsetExclusive ( long offset ) throws IOException {

        StringBuilder sb = new StringBuilder();
        appendToOffsetExclusive ( sb, offset );
        // TODO
        return sb.isEmpty() ? null : sb.toString();
    }


    @Override
    public @Nullable String readLine ( boolean includeLineBreak ) throws IOException {

        StringBuilder sb = new StringBuilder();
        appendLine ( sb, includeLineBreak );
        return sb.isEmpty() ? null : sb.toString();
    }

    @Override
    public@Nullable ParsedString<FromToTextRange> readLineAsRange (
        boolean includeLineBreak ) throws IOException {

        return readNullableParsedString ( () -> readLine ( includeLineBreak ) );

        /*
        if ( includeLineBreak ) {
            return readParsedString ( () -> readLine ( true ) );
        } else {
            NonEmptyParsedString result = readWhileAsRange (
                codePoint -> codePoint != LINE_FEED &&  codePoint != CARRIAGE_RETURN );
            skipLineBreak();
            return result;
        }
         */
    }

    /*
    public@Nullable ParsedCodePointOffsetsTextRange readLineAsSegment (
        boolean includeLineBreak ) throws IOException {

        if ( includeLineBreak ) {
            return readAsSegment ( () -> readLine ( true ) );
        } else {
            ParsedCodePointOffsetsTextRange result = readWhileAsRange (
                codePoint -> codePoint != LINE_FEED &&  codePoint != CARRIAGE_RETURN );
            skipLineBreak();
            return result;
        }
    }
     */

    @Override
    public @Nullable String readRemaining() throws IOException {

        StringBuilder sb = new StringBuilder();
        appendRemaining ( sb );
        return sb.isEmpty() ? null : sb.toString();
    }

    @Override
    public@Nullable ParsedString<FromToTextRange> readRemainingAsRange() throws IOException {
        return readNullableParsedString ( this::readRemaining );
    }

    @Override
    public @Nullable Integer readSpaceOrTab() throws IOException {
        return readIf ( CodePointChecks::isSpaceOrTab );
    }

    @Override
    public @Nullable String readSpacesAndTabs() throws IOException {
        return readWhile ( CodePointChecks::isSpaceOrTab );
    }

    @Override
    public @Nullable String readLineBreak() throws IOException {

        StringBuilder sb = new StringBuilder();
        if ( currentCodePoint() == '\r' ) {
            sb.append ( '\r' );
            advance();
        }
        if ( currentCodePoint() == '\n' ) {
            sb.append ( '\n' );
            advance();
        }
        return sb.isEmpty() ? null : sb.toString();
    }

    @Override
    public @Nullable String readSpaceOrTabOrLineBreak() throws IOException {

        @Nullable Character spaceOrTab = readSpaceOrTabAsChar();
        if ( spaceOrTab != null ) {
            return String.valueOf ( spaceOrTab );
        } else {
            return readLineBreak();
        }
    }

    /*
    public@Nullable ParsedCodePointOffsetsTextRange readRemainingAsSegment() throws IOException {
        return readAsSegment ( this::readRemaining );
    }
     */

    /*
    private @Nullable ParsedCodePointOffsetsTextRange readAsSegment (
        @NotNull ThrowableStringSupplier readStringSupplier ) throws IOException {

        long startPosition = currentCodePointOffset();
        String segment = readStringSupplier.get();
        return segment != null
            // TODO null
            ? new ParsedCodePointOffsetsTextRange ( segment, readerResource(), startPosition, currentCodePointOffset (), null )
            : null;
    }
     */


    // isAtXXX Methods

    @Override
    public boolean isAt ( @NotNull CodePointPredicate predicate ) {
        return predicate.accept ( currentCodePoint() );
    }

    @Override
    public boolean isAtCodePoint ( int codePoint ) {
        return currentCodePoint() == codePoint;
    }

    @Override
    public boolean isAtString ( @NotNull String string ) throws IOException {

        if ( string.isEmpty() ) {
            throw new IllegalArgumentException ( "'string' cannot be empty." );
        }

        // fast return if current character doesn't match
        if ( currentCodePoint() != string.codePointAt ( 0 ) ) return false;

        setMark ( string.length() );

        Iterator<Integer> codePoints = string.codePoints().iterator();
        codePoints.next(); // skip first (tested already)
        boolean result = true;
        while ( codePoints.hasNext() ) {
            int currentCodePoint = advance();
            if ( currentCodePoint == -1 ) {
                result = false;
                break;
            }
            if ( currentCodePoint() != codePoints.next() ) {
                result = false;
                break;
            }
        }

        goBackToMark();

        return result;
    }

    @Override
    public boolean isAtSpaceOrTabOrLineBreak() {
        return isAt ( CodePointChecks::isSpaceOrTabOrLineBreak );
    }


    /*
    public @NotNull String toDebugString() {

        String currentCodePoint = currentCodePointAsString();
        return (currentCodePoint != null ? currentCodePoint : "null")
            + " " + currentCodePointOffset () + " " + isAtEnd();
    }
     */

    // Peek

    @Override
    public int peekNextCodePoint() throws IOException {

        if ( isAtEnd() ) {
            return -1;
        }

        setMark ( 1 );
        int nextCodePoint = advance();
        goBackToMark();

        return nextCodePoint;
    }

    @Override
    public @Nullable Integer peekNextCodePointOrNull() throws IOException {
        int nextCodePoint = peekNextCodePoint();
        return nextCodePoint != -1 ? nextCodePoint : null;
    }

    private @NotNull ParsedString<FromToTextRange> readNonNullParsedString (
        @NotNull ThrowableStringSupplier readStringSupplier ) throws IOException {

        @Nullable ParsedString<FromToTextRange> result = readNullableParsedString ( readStringSupplier );
        Objects.requireNonNull ( result );
        return result;
    }

    private @Nullable ParsedString<FromToTextRange> readNullableParsedString (
        @NotNull ThrowableStringSupplier readStringSupplier ) throws IOException {

        /*
        ReaderResource readerResource = currentResource();
        if ( readerResource != null ) {
            long startOffset = currentCodePointOffset();
            String string = readStringSupplier.get();
            return string != null
                ? new NonEmptyParsedString ( string, new CodePointOffsetsTextSlice (
                readerResource, startOffset, currentCodePointOffset(), null ) )
                : null;
        } else {
         */
            long startLine = currentLine();
            long startColumn = currentColumn();

            @Nullable String string = readStringSupplier.get();

            if ( string != null ) {
                @Nullable LineColumn previousLineColumn = previousLineColumn();
                assert previousLineColumn != null;
                return new ParsedString<> ( string, new FromToTextRangeImpl (
                    currentResource(), startLine, startColumn,
                    previousLineColumn.line(), previousLineColumn.column(), null ) );
            } else {
                return null;
            }
        // }
    }
}
