package dev.ps.shared.text.range.range.todelete;

/*
import dev.pp.core.basics.annotations.NotNull;
import dev.pp.core.basics.annotations.Nullable;
import dev.pp.core.text.ioresource.position.TextLineColumn;
import dev.pp.core.text.ioresource.reader.ReaderResource;
import dev.pp.core.text.reader.util.ReaderUtils;

import java.io.IOException;
import java.io.Reader;
 */

@Deprecated // not used
public class LazyTextResourceRange{}

/*
public class LazyTextResourceRange
    extends AbstractTextPositionOrRange
    implements NonEmptyTextRange {


    private final @NotNull ReaderResource readerResource;

    private final @NotNull TextLineColumn endPosition;
    private final boolean endPositionIsExclusive;

    private @Nullable String text;


    public LazyTextResourceRange (
        @NotNull ReaderResource readerResource,
        @NotNull TextLineColumn startPosition,
        boolean startPositionIsExclusive,
        @NotNull TextLineColumn endPosition,
        boolean endPositionIsExclusive ) {

        super ( startPosition, startPositionIsExclusive );
        this.readerResource = readerResource;
        this.endPosition = endPosition;
        this.endPositionIsExclusive = endPositionIsExclusive;
    }


    // TextPositionOrRange methods

    @Override
    public @NotNull ReaderResource readerResource() { return readerResource; }

    @Override
    public @NotNull TextLineColumn endLineColumn () { return endPosition; }

    // @Override public boolean endPositionIsExclusive() { return endPositionIsExclusive; }

    @Override
    public @NotNull String textRange () throws IOException {

        if ( text == null ) {
            readText();
        }
        return text;
    }


    public @NotNull String readText() throws IOException {

        try ( Reader reader = readerResource.newReader() ) {
            text = ReaderUtils.readRange ( reader, this );
            return text;
        }
    }
}
 */
