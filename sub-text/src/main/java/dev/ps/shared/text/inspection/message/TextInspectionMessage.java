package dev.ps.shared.text.inspection.message;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.text.ioresource.reader.ReaderResource;
import dev.ps.shared.text.range.TextRange;

public abstract class TextInspectionMessage {


    protected final @NotNull String message;
    public @NotNull String message() { return message; }

    protected final @Nullable String id;
    public @Nullable String id() { return id; }

    private final @Nullable TextRange location;
    public @Nullable TextRange location() { return location; }


    public TextInspectionMessage (
        @NotNull String message,
        @Nullable String id,
        @Nullable TextRange location ) {

        this.message = message;
        this.id = id;
        this.location = location;
    }


    public abstract @NotNull String label();

    @Override
    public @NotNull String toString() {

        StringBuilder sb = new StringBuilder();

        sb.append ( label() );
        sb.append ( ": " );
        sb.append ( message );

        if ( id != null ) {
            sb.append ( " [" );
            sb.append ( id );
            sb.append ( "]" );
        }

        if ( location != null ) {
            sb.append ( '\n' );
            sb.append ( location.startLineColumn() );
            ReaderResource readerResource = location.readerResource();
            if ( readerResource != null ) {
                sb.append ( "; " );
                sb.append ( readerResource.name() );
            }
        }

        return sb.toString();
    }
}
