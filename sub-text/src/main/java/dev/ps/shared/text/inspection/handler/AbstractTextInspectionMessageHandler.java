package dev.ps.shared.text.inspection.handler;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.text.inspection.message.TextInspectionError;
import dev.ps.shared.text.inspection.message.TextInspectionMessage;
import dev.ps.shared.text.inspection.message.TextInspectionWarning;

import java.util.function.Function;

public abstract class AbstractTextInspectionMessageHandler implements TextInspectionMessageHandler {


    protected final @NotNull Function<@NotNull TextInspectionMessage, @NotNull String> messageToStringConverter;

    protected long errorCount = 0;
    public long errorCount() { return errorCount; }

    protected long warningCount = 0;
    public long warningCount() { return warningCount; }

    protected @Nullable TextInspectionError firstError = null;
    @Override
    public TextInspectionError firstError() { return firstError; }

    protected @Nullable TextInspectionError lastError = null;
    @Override
    public TextInspectionError lastError() { return lastError; }


    protected AbstractTextInspectionMessageHandler (
        @NotNull Function<TextInspectionMessage, String> messageToStringConverter ) {

        this.messageToStringConverter = messageToStringConverter;
    }


    @Override
    public void handleMessage ( @NotNull TextInspectionMessage message ) {

        if ( message instanceof TextInspectionError error ) {
            errorCount++;
            if ( firstError == null ) {
                firstError = error;
            }
            lastError = error;

        } else if ( message instanceof TextInspectionWarning ) {
            warningCount++;
        }

        handleText ( messageToStringConverter.apply ( message ), message );
    }

    protected abstract void handleText ( @NotNull String text, @NotNull TextInspectionMessage message );

    @Override
    public boolean hasNewErrors ( @Nullable TextInspectionError initialLastError ) {
        return lastError != initialLastError;
    }
}
