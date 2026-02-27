package dev.ps.shared.text.inspection;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.text.inspection.message.TextInspectionError;
import dev.ps.shared.text.range.TextRange;
import dev.ps.shared.text.reader.util.TextToken;

public class InvalidTextException extends InvalidDataException {


    public InvalidTextException (
        @NotNull String message,
        @Nullable String id,
        @Nullable TextRange textLocation,
        @Nullable Object invalidData,
        @Nullable Throwable cause ) {

        super ( message, id, textLocation, invalidData, cause );
    }

    public InvalidTextException (
        @NotNull String message,
        @Nullable String id,
        @Nullable TextRange textLocation,
        @Nullable Object invalidData ) {

        this ( message, id, textLocation, invalidData, null );
    }

    public InvalidTextException (
        @NotNull String message,
        @Nullable String id,
        @Nullable TextRange textLocation,
        @Nullable Throwable cause ) {

        super ( message, id, textLocation, null, cause );
    }

    public InvalidTextException (
        @NotNull String message,
        @Nullable String id,
        @Nullable TextRange textLocation ) {

        super ( message, id, textLocation, null, null );
    }

    public InvalidTextException (
        @NotNull TextInspectionError textInspectionError,
        @Nullable Throwable cause ) {

        this ( textInspectionError.message (),
            textInspectionError.id (),
            textInspectionError.location (),
            cause );
    }

    public InvalidTextException (
        @NotNull TextInspectionError textInspectionError ) {

        this ( textInspectionError, null );
    }

    @Deprecated
    public InvalidTextException (
        @NotNull String message,
        @Nullable String errorId,
        @Nullable TextToken invalidTextToken ) {

        this ( message, errorId, invalidTextToken != null ? invalidTextToken.getLocation () : null, null );
    }


    /*
    @Override
    public @Nullable String getInvalidData() {

        try {
            return textLocation != null ? textLocation.text() : null;
        } catch ( Exception e ) {
            return null;
        }
    }
     */
}
