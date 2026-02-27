package dev.ps.shared.text.inspection.handler;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.text.inspection.message.TextInspectionMessage;

public class DoNothingTextInspectionMessageHandler extends AbstractTextInspectionMessageHandler {


    public DoNothingTextInspectionMessageHandler() {
        super ( message -> "" );
    }


    @Override
    public void handleText ( @NotNull String text, @NotNull TextInspectionMessage message ) {
        // do nothing
    }
}
