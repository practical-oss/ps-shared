package dev.ps.shared.text.unicode.reader;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.text.ioresource.reader.ReaderResource;
import dev.ps.shared.text.reader.util.ParsedString;
import dev.ps.shared.text.range.LineColumn;
import dev.ps.shared.text.range.TextPosition;
import dev.ps.shared.text.unicode.CodePointConsumer;
import dev.ps.shared.text.unicode.CodePointPredicate;

import java.io.IOException;


public interface CodePointReader {

    // Current State
    @Nullable ReaderResource currentResource();
    int currentCodePoint();
    @Nullable String currentCodePointAsString();
    long currentOffset();
    long currentPosition();
    long currentLine();
    long currentColumn();
    @NotNull LineColumn currentLineColumn();
    @Nullable Long previousLine();
    @Nullable Long previousColumn();
    @Nullable LineColumn previousLineColumn();
    @NotNull TextPosition currentTextPosition();
    boolean isAtEnd();
    boolean isNotAtEnd();

    int advance() throws IOException;

    // Mark Operations
    boolean isMarkSupported();
    void setMark ( int readAheadLimit ) throws IOException;
    void goBackToMark() throws IOException;

    // TODO implement in instances
    default @Nullable CodePointReader parentReader() { return null; }
    default @Nullable TextPosition parentReaderPosition() {
        CodePointReader parentReader = parentReader();
        return parentReader != null ? parentReader.currentTextPosition() : null;
    }


    // ConsumeXXX Methods

    boolean consumeWhile (
        @NotNull CodePointPredicate predicate,
        @NotNull CodePointConsumer consumer ) throws IOException;

    int consumeWhileMatchesString (
        @NotNull String string,
        @NotNull CodePointConsumer consumer ) throws IOException;

    void consumeToPositionInclusive (
        long inclusivePosition,
        @NotNull CodePointConsumer consumer ) throws IOException;

    boolean consumeToPositionExclusive (
        long exclusivePosition,
        @NotNull CodePointConsumer consumer ) throws IOException;

    boolean consumeToOffsetExclusive (
        long offset,
        @NotNull CodePointConsumer consumer ) throws IOException;

    void consumeToLineColumnInclusive (
        @NotNull LineColumn lineColumn,
        @NotNull CodePointConsumer consumer ) throws IOException;

/*
    void consumeToLineColumnExclusive (
        @NotNull LineColumn lineColumn,
        @NotNull CodePointConsumer consumer ) throws IOException;
 */

        boolean consumeToLineColumnExclusive (
            @NotNull LineColumn lineColumn,
            @NotNull CodePointConsumer consumer ) throws IOException;

        boolean consumeLine (
            boolean includeLineBreak,
            @NotNull CodePointConsumer consumer ) throws IOException;

        boolean consumeRemaining ( @NotNull CodePointConsumer consumer ) throws IOException;


        // SkipXXX Methods

        boolean skipCodePoint ( int codePoint ) throws IOException;

        boolean skipChar ( char c ) throws IOException;

        boolean skipString ( @NotNull String string ) throws IOException;

        boolean skipWhile ( @NotNull CodePointPredicate predicate ) throws IOException;
        // boolean skipWhile ( @NotNull CharPredicate predicate ) throws IOException;

        int skipWhileMatchesString ( @NotNull String string ) throws IOException;

        boolean skipAllWhileMatchesString ( @NotNull String string ) throws IOException;

        void skipNCodePoints ( long n ) throws IOException;

        boolean skipToOffsetExclusive ( long offset ) throws IOException;

        void skipToLineColumnInclusive ( @NotNull LineColumn lineColumn ) throws IOException;

        boolean skipToLineColumnExclusive ( @NotNull LineColumn lineColumn ) throws IOException;

        boolean skipLineBreak() throws IOException;

        boolean skipSpacesAndTabs() throws IOException;

        boolean skipSpacesAndTabsAndLineBreaks() throws IOException;


        // AppendXXX Methods

        boolean appendWhile (
            @NotNull StringBuilder sb,
            @NotNull CodePointPredicate predicate ) throws IOException;

        void appendToLineColumnInclusive (
            @NotNull StringBuilder sb,
            @NotNull LineColumn lineColumn ) throws IOException;

        boolean appendToLineColumnExclusive (
            @NotNull StringBuilder sb,
            @NotNull LineColumn lineColumn ) throws IOException;

        void appendToOffsetExclusive (
            @NotNull StringBuilder sb,
            long offset ) throws IOException;

        boolean appendLine (
            @NotNull StringBuilder sb,
            boolean includeLineBreak ) throws IOException;

        boolean appendRemaining ( @NotNull StringBuilder sb ) throws IOException;


        // ReadXXX Methods

        @Nullable Integer readIf ( @NotNull CodePointPredicate predicate ) throws IOException;

        // public @Nullable Character readIf ( @NotNull CharPredicate predicate ) throws IOException {

        @Nullable String readWhile ( @NotNull CodePointPredicate predicate ) throws IOException;

        @Nullable ParsedString readWhileAsRange (
            @NotNull CodePointPredicate predicate ) throws IOException;

        @Nullable String readWhileAtCodePoint ( int cp ) throws IOException;

        @Nullable String readWhileAtChar ( char c ) throws IOException;

        @NotNull String readToLineColumnInclusive ( @NotNull LineColumn lineColumn ) throws IOException;

        @NotNull ParsedString readToLineColumnInclusiveAsRange (
            @NotNull LineColumn lineColumn ) throws IOException;

        @Nullable String readToLineColumnExclusive ( @NotNull LineColumn lineColumn ) throws IOException;

        @Nullable ParsedString readToLineColumnExclusiveAsRange (
            @NotNull LineColumn lineColumn ) throws IOException;

        @NotNull String readToOffsetExclusive ( long offset ) throws IOException;

        @Nullable String readLine ( boolean includeLineBreak ) throws IOException;

        @Nullable ParsedString readLineAsRange (
            boolean includeLineBreak ) throws IOException;

        @Nullable String readRemaining() throws IOException;

        @Nullable ParsedString readRemainingAsRange() throws IOException;

        @Nullable Integer readSpaceOrTab() throws IOException;

        default @Nullable Character readSpaceOrTabAsChar() throws IOException {
            @Nullable Integer result = readSpaceOrTab();
            return result != null ? (char) result.intValue() : null;
        }

        @Nullable String readSpacesAndTabs() throws IOException;

        @Nullable String readLineBreak() throws IOException;

        @Nullable String readSpaceOrTabOrLineBreak() throws IOException;


        // isAtXXX Methods

        boolean isAt ( @NotNull CodePointPredicate predicate );

        boolean isAtCodePoint ( int codePoint );

        default boolean isAtChar ( char c ) { return isAtCodePoint ( c ); }

        boolean isAtString ( @NotNull String string ) throws IOException;

        boolean isAtSpaceOrTabOrLineBreak();


        // Peek

        /**
         *
         * @return the next code point, or -1 if there is no next code point
         * @throws IOException
         */
    int peekNextCodePoint() throws IOException;

    @Nullable Integer peekNextCodePointOrNull() throws IOException;


    default @NotNull String toDebugString() {

        String currentCodePoint = currentCodePointAsString();
        return (currentCodePoint != null ? currentCodePoint : "null")
            + " " + currentLine() + ":" + currentColumn()
            + " " + currentOffset () + " " + isAtEnd();
    }
}
