package dev.ps.shared.text.inspection;

// Not allowed in Java
// public class InvalidDataException <T> extends Exception {

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.text.inspection.message.TextInspectionError;
import dev.ps.shared.text.range.TextRange;

public class InvalidDataException extends Exception {


    protected final @Nullable String id;
    public @Nullable String id() { return id; }

    protected final @Nullable TextRange location;
    public @Nullable TextRange location() { return location; }

    protected final @Nullable Object invalidData;
    public @Nullable Object invalidData() { return invalidData; }


    public InvalidDataException (
        @NotNull String message,
        @Nullable String id,
        @Nullable TextRange location,
        @Nullable Object invalidData,
        @Nullable Throwable cause ) {

        super ( message, cause );

        this.id = id;
        this.location = location;
        this.invalidData = invalidData;
    }


    public @NotNull TextInspectionError toTextInspectionError() {
        return new TextInspectionError ( getMessage(), id, location );
    }

    @Override
    public @NotNull String toString() {
        return toTextInspectionError().toString();
    }
}
