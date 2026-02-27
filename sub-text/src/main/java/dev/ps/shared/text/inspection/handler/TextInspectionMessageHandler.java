package dev.ps.shared.text.inspection.handler;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.text.inspection.message.TextInspectionError;
import dev.ps.shared.text.inspection.message.TextInspectionInfo;
import dev.ps.shared.text.inspection.message.TextInspectionMessage;
import dev.ps.shared.text.inspection.message.TextInspectionWarning;
import dev.ps.shared.text.range.TextRange;

public interface TextInspectionMessageHandler {


    public static @NotNull TextInspectionMessageHandler newDefaultHandler() {
        return WritingTextInspectionMessageHandler.ofWriteFormToStderr ( "\n" );
    }


    void handleMessage ( @NotNull TextInspectionMessage message );

    default void handleInfo (
        @NotNull String message,
        @Nullable String id,
        @Nullable TextRange textLocation ) {

        handleMessage ( new TextInspectionInfo ( message, id, textLocation ) );
    }

    default void handleWarning (
        @NotNull String message,
        @Nullable String id,
        @Nullable TextRange textLocation ) {

        handleMessage ( new TextInspectionWarning ( message, id, textLocation ) );
    }

    default void handleError (
        @NotNull String message,
        @Nullable String id,
        @Nullable TextRange textLocation ) {

        handleMessage ( new TextInspectionError ( message, id, textLocation ) );
    }

    long errorCount();

    long warningCount();

    @Nullable TextInspectionError firstError();

    @Nullable TextInspectionError lastError();

    boolean hasNewErrors ( @Nullable TextInspectionError initialLastError );

    default boolean hasNoNewErrors ( @Nullable TextInspectionError initialLastError ) {
        return ! hasNewErrors ( initialLastError );
    }
}
