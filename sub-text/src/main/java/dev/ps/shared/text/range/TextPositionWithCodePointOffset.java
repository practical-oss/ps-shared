package dev.ps.shared.text.range;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.text.ioresource.reader.ReaderResource;

import java.io.IOException;
import java.io.UncheckedIOException;

public class TextPositionWithCodePointOffset implements TextPosition {


    protected final @NotNull ReaderResource readerResource;
    @Override
    public @NotNull ReaderResource readerResource() { return readerResource; }

    protected final long offset;
    public long offset() { return offset; }

    protected final @Nullable TextRange parentLocation;
    public @Nullable TextRange parentSpan () { return parentLocation; }


    protected CodePointOffsetsUtil.@Nullable RangeInfo cachedRangeInfo = null;

    protected CodePointOffsetsUtil.@NotNull RangeInfo rangeInfo() throws IOException {

        if ( cachedRangeInfo == null ) {
            cachedRangeInfo = CodePointOffsetsUtil.readRangeInfo (
                readerResource, offset (), offset () + 1 );
        }
        return cachedRangeInfo;
    }

    protected CodePointOffsetsUtil.@NotNull RangeInfo rangeInfoOrThrow() {

        try {
            return rangeInfo ();
        } catch ( IOException e ) {
            throw new UncheckedIOException ( e );
        }
    }


    public TextPositionWithCodePointOffset (
        @NotNull ReaderResource readerResource,
        long offset,
        @Nullable TextRange parentLocation ) {

        CodePointOffsetsUtil.checkOffsetGE0 ( offset, "offset" );

        this.readerResource = readerResource;
        this.offset = offset;
        this.parentLocation = parentLocation;
    }

    public TextPositionWithCodePointOffset (
        @NotNull ReaderResource readerResource,
        long offset ) {

        this ( readerResource, offset, null );
    }


    // Start

    @Override
    public @NotNull Long startLine() {
        return rangeInfoOrThrow().startLine();
    }

    @Override
    public @NotNull Long startColumn() {
        return rangeInfoOrThrow().startColumn();
    }

    @Override
    public @NotNull LineColumn startLineColumn() {
        return new LineColumn ( startLine(), startColumn() );
    }

    @Override
    public @NotNull TextPosition startPosition() {
        return this;
    }

    @Override
    public @Nullable String readStartTextLine () throws IOException {
        return rangeInfo().firstLine();
    }


    // End

    @Override
    public @NotNull Long endLine() {
        return rangeInfoOrThrow().endLine();
    }

    @Override
    public @NotNull Long endColumn() {
        return rangeInfoOrThrow().endColumn ();
    }

    @Override
    public @NotNull LineColumn endLineColumn() {
        return new LineColumn ( endLine(), endColumn() );
    }

    @Override
    public @NotNull TextPosition endPosition() {
        return this;
    }

    @Override
    public @Nullable String readEndTextLine () throws IOException {
        return rangeInfo().lastLine();
    }


    @Override
    public @Nullable String readSpan () throws IOException {
        return rangeInfo().textRange ();
    }


    // Overridden Methods of TextPosition

    @Override
    public @Nullable Integer codePoint() throws IOException {

        String textSegment = rangeInfo().textRange ();
        return textSegment != null
            ? textSegment.codePoints().iterator().next()
            : null;
    }


    // TODO?: equals, hashcode

    @Override
    public @NotNull String toString() {
        return "Code point offset " + offset + " in " + readerResource.name();
    }
}
