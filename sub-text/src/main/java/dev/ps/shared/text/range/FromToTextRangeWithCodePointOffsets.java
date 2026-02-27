package dev.ps.shared.text.range;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.text.ioresource.reader.ReaderResource;

import java.io.IOException;
import java.io.UncheckedIOException;

public class FromToTextRangeWithCodePointOffsets
    extends TextPositionWithCodePointOffset
    implements FromToTextRange {


    public long inclusiveStartOffset() { return offset; }

    protected final long exclusiveEndOffset;
    public long exclusiveEndOffset() { return exclusiveEndOffset; }

    @Override
    protected CodePointOffsetsUtil.@NotNull RangeInfo rangeInfo() throws IOException {

        if ( cachedRangeInfo == null ) {
            cachedRangeInfo = CodePointOffsetsUtil.readRangeInfo (
                readerResource, inclusiveStartOffset(), exclusiveEndOffset );
        }
        return cachedRangeInfo;
    }


    public FromToTextRangeWithCodePointOffsets (
        @NotNull ReaderResource readerResource,
        long inclusiveStartOffset,
        long exclusiveEndOffset,
        @Nullable TextRange parentPosition ) {

        super ( readerResource, inclusiveStartOffset, parentPosition );

        CodePointOffsetsUtil.checkOffsetGE0 ( exclusiveEndOffset, "exclusiveEndOffset" );

        if ( exclusiveEndOffset < inclusiveStartOffset ) {
            throw new IllegalArgumentException ( "'exclusiveEndOffset' (" + exclusiveEndOffset +
                ") must be >= 'inclusiveStartOffset' (" + inclusiveStartOffset + ")." );
        }

        this.exclusiveEndOffset = exclusiveEndOffset;
    }

    public FromToTextRangeWithCodePointOffsets (
        @NotNull ReaderResource readerResource,
        long inclusiveStartOffset,
        long exclusiveEndOffset ) {

        this ( readerResource, inclusiveStartOffset, exclusiveEndOffset, null );
    }


    @Override
    public @NotNull Long endLine() {
        return rangeInfoOrThrow().endLine();
    }

    @Override
    public @NotNull Long endColumn() {
        return rangeInfoOrThrow().endColumn();
    }

    @Override
    public @NotNull LineColumn endLineColumn() {
        return new LineColumn ( endLine(), endColumn() );
    }

    @Override
    public @NotNull TextPosition endPosition() { return new TextPositionImpl (
        readerResource, endLine(), endColumn(), null, parentLocation );
    }

    @Override
    public @Nullable String readEndTextLine () throws IOException {
        return rangeInfo().lastLine();
    }

    @Override
    public @NotNull Boolean startLineEqualsEndLine () {
        return startLine().equals ( endLine() );
    }

    /*
    public @Nullable List<@Nullable String> textLines() throws IOException {
        return rangeInfo().lines();
    }
     */


    // TODO?: equals, hashcode


    public @NotNull String toOffsetsDebugString() {

        try {
            String textSegment = this.readSpan ();
            return offset + ".." + exclusiveEndOffset + ", " +
                startLine() + ":" + startColumn() +
                ".." + endLine() + ":" + endColumn() +
                ", " + ( textSegment != null ? textSegment : "null" );
        } catch ( IOException e ) {
            throw new UncheckedIOException ( e );
        }
    }

    @Override
    public @NotNull String toString() {
        return "Code point range " + offset + " (inclusive) to " +
            exclusiveEndOffset + " (exclusive) in " + readerResource.name();
    }
}
