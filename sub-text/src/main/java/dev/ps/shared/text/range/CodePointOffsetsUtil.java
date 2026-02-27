package dev.ps.shared.text.range;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.text.ioresource.reader.ReaderResource;
import dev.ps.shared.text.unicode.reader.CodePointReader;
import dev.ps.shared.text.unicode.reader.StreamingCodePointReader;

import java.io.IOException;
import java.io.Reader;
import java.util.List;

public class CodePointOffsetsUtil {


    public record RangeInfo (
        long startLine,
        long startColumn,
        long endLine,
        long endColumn,
        @NotNull List<@Nullable String> lines,
        @Nullable String textRange) {

        public RangeInfo {
            // TODO message
            if ( startLine < 1 ) {
                throw new IllegalStateException ( "" );
            }
            if ( startColumn < 1 ) {
                throw new IllegalStateException ( "" );
            }
            if ( endLine < 1 ) {
                throw new IllegalStateException ( "" );
            }
            if ( endColumn < 1 ) {
                throw new IllegalStateException ( "" );
            }
            if ( lines.isEmpty() ) {
                throw new IllegalStateException ( "" );
            }
            if ( textRange != null && textRange.isEmpty() ) {
                throw new IllegalStateException ( "" );
            }
        }

        public @Nullable String firstLine() {
            return lines.get ( 0 );
        }

        public @Nullable String lastLine() {
            return lines.get ( lines.size() - 1 );
        }

        public @NotNull String toDebugString() {
            return startLine + ":" + startColumn +
                ".." + endLine + ":" + endColumn +
                " " + textRange;
                // TODO
                // " " + lines;
        }
    }

    public static void checkOffsetGE0 ( long offset, @NotNull String name ) {

        if ( offset < 0 ) {
            throw new IllegalArgumentException (
                "Illegal " + name + " " + offset + ". Must be >= 0." );
        }
    }

    public static @NotNull RangeInfo readRangeInfo (
        @NotNull ReaderResource readerResource,
        long inclusiveStartOffset,
        long exclusiveEndOffset ) throws IOException {

        /* TODO needed?
        checkOffsetGE0 ( inclusiveStartOffset, "inclusiveStartOffset" );

        if ( exclusiveEndOffset < inclusiveStartOffset ) {
            throw new IllegalStateException (
                "'exclusiveEndOffset' (" + exclusiveEndOffset + ") must be >= " +
                    "'inclusiveStartOffset' (" + inclusiveStartOffset + ")." );
        }
         */

        long startLine;
        long startColumn;
        @Nullable String rangeText;
        long endLine;
        long endColumn;

        try ( Reader reader = readerResource.newReader() ) {
            CodePointReader codePointReader = new StreamingCodePointReader ( reader, readerResource );

            codePointReader.skipToOffsetExclusive ( inclusiveStartOffset );
            startLine = codePointReader.currentLine();
            startColumn = codePointReader.currentColumn();
            rangeText = codePointReader.isNotAtEnd()
                ? codePointReader.readToOffsetExclusive ( exclusiveEndOffset )
                : null;
            @Nullable LineColumn previousLineColumn = codePointReader.previousLineColumn();
            assert previousLineColumn != null;
            endLine = previousLineColumn.line();
            endColumn = previousLineColumn.column();
            /* TODO?
            rangeText = codePointReader.readToOffsetInclusive ( exclusiveEndOffset - 1 );
            endLine = codePointReader.currentLine();
            endColumn = codePointReader.currentColumn();
             */
        }

        @NotNull List<@Nullable String> lines = List.of ( "ERROR" );
        // TODO @NotNull List<@Nullable String> lines = CodePointReaderUtil.readLinesFromTo ( startLine, endLine );

        return new RangeInfo (
            startLine, startColumn,
            endLine, endColumn,
            lines, rangeText );
    }

/*
    public static @NotNull RangeInfo readRangeInfo (
        @NotNull ReaderResource readerResource,
        long inclusiveStartOffset,
        long exclusiveEndOffset ) throws IOException {

        if ( exclusiveEndOffset < inclusiveStartOffset ) {
            throw new IllegalStateException (
                "'exclusiveEndOffset' (" + exclusiveEndOffset + ") must be >= " +
                "'inclusiveStartOffset' (" + inclusiveStartOffset + ")." );
        }

        CodePointReader codePointReader = new InMemoryCodePointReader ( readerResource );
        boolean findingStartInfo = true;
        long currentLineNumber = 1;
        long startLineNumber = -1;
        long startColumnNumber = -1;
        long endLineNumber = -1;
        long endColumnNumber = -1;
        List<@Nullable String> lines = new ArrayList<>();
        StringBuilder textRange = new StringBuilder();

        while ( codePointReader.isNotAtEnd() ) {
            long currentLineStartPosition = codePointReader.currentCodePointOffset ();
            String currentLine = codePointReader.readLine ( true );
            // DebugUtils.writeNameValue ( "currentLine", currentLine );
            long currentLineEndPosition = codePointReader.currentCodePointOffset ();
            // DebugUtils.writeNameValue ( "currentLineEndPosition", currentLineEndPosition );

            if ( findingStartInfo ) {
                if ( inclusiveStartOffset <= currentLineEndPosition ) {
                    // We are on the start line
                    startLineNumber = currentLineNumber;
                    startColumnNumber = inclusiveStartOffset - currentLineStartPosition + 1;
                    // TODO remove line break
                    lines.add ( currentLine );
                    int startIndex = (int) startColumnNumber - 1;
                    if ( exclusiveEndOffset <= currentLineEndPosition ) {
                        int endIndex = startIndex + (int) (exclusiveEndOffset - inclusiveStartOffset);
                        textRange.append ( currentLine.substring ( startIndex, endIndex ) );
                    } else{
                        textRange.append ( currentLine.substring ( startIndex ) );
                    }
                    findingStartInfo = false;
                }
            }

            if ( ! findingStartInfo ) {
                if ( exclusiveEndOffset <= currentLineEndPosition ) {
                    // We are on the end line
                    endLineNumber = currentLineNumber;
                    endColumnNumber = exclusiveEndOffset - currentLineStartPosition;
                    if ( endLineNumber != startLineNumber ) {
                        // TODO remove line break
                        lines.add ( currentLine );
                        textRange.append ( currentLine.substring ( 0, (int) endColumnNumber ) );
                    }
                } else {
                    lines.add ( currentLine );
                    textRange.append ( currentLine );
                }
            }

            if ( endLineNumber >= 1 ) {
                break;
            }

            currentLineNumber++;
        }

        if ( endLineNumber == -1 ) {
            throw new IllegalStateException (
                "Illegal range (" + inclusiveStartOffset + ".." + exclusiveEndOffset + ") for resource " + readerResource.name() );
        }

        assert startLineNumber >= 1 : "Invalid startLine " + startLineNumber;
        assert startColumnNumber >= 1 : "Invalid startColumn " + startColumnNumber;;
        assert endLineNumber >= 1 : "Invalid endLine " + endLineNumber;
        assert endColumnNumber >= 1 : "Invalid endColumn " + endColumnNumber;
        assert endLineNumber >= startLineNumber : "endLine >= startLine violated";
        assert ! lines.isEmpty();

        return new RangeInfo (
            startLineNumber, startColumnNumber,
            endLineNumber, endColumnNumber,
            lines, textRange.isEmpty() ? null : textRange.toString() );
    }
 */
}
