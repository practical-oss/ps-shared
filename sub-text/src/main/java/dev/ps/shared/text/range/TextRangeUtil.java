package dev.ps.shared.text.range;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.text.unicode.reader.CodePointReader;

public class TextRangeUtil {

    public static @NotNull FromToTextRange createFromToTextRange (
        @NotNull TextPosition startPosition,
        @NotNull CodePointReader codePointReader ) {

        // TODO codePointReader.currentResource() might have changed between start and end (e.g. due to ins_file extension in PDML)

        if ( startPosition instanceof TextPositionWithCodePointOffset startOffsetPosition ) {
            return new FromToTextRangeWithCodePointOffsets (
                startOffsetPosition.readerResource,
                startOffsetPosition.offset,
                codePointReader.currentOffset(),
                startOffsetPosition.parentLocation );

        } else if ( startPosition instanceof TextPositionImpl startlineColumnPosition ) {
            LineColumn previousLineColumn = codePointReader.previousLineColumn();
            assert previousLineColumn != null;
            return new FromToTextRangeImpl (
                startlineColumnPosition.readerResource(),
                startlineColumnPosition.line(), startlineColumnPosition.column(),
                previousLineColumn.line(), previousLineColumn.column(),
                startlineColumnPosition.parentSpan() );

        } else {
            throw new RuntimeException ( "Unexpected type of TextPosition: " + startPosition.getClass() );
        }
    }
}
