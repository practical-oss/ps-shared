package dev.ps.shared.text.inspection.handler;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.text.inspection.message.TextInspectionMessage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CollectingTextInspectionMessageHandler extends AbstractTextInspectionMessageHandler {


    private final @NotNull List<TextInspectionMessage> messages = new ArrayList<>();
    public List<TextInspectionMessage> messages() {
        return Collections.unmodifiableList ( messages );
    }


    public CollectingTextInspectionMessageHandler() {
        super ( message -> "" );
    }


    @Override
    public void handleText ( @NotNull String text, @NotNull TextInspectionMessage message ) {
        messages.add ( message );
    }



    // queries

/* TODO
    public @Nullable List<TextError> errorsAndWarnings() {

        if ( hasErrors() || hasWarnings() ) {
            List<TextErrorOrWarningOld> list = new ArrayList<>();
            list.addAll ( errors );
            list.addAll ( warnings );
            return list;
        } else {
            return null;
        }
    }

    public @Nullable List<TextErrorOld> errors() {

        if ( hasErrors() ) {
            return Collections.unmodifiableList ( errors );
        } else {
            return null;
        }
    }

    public @Nullable List<TextWarningOld> warnings() {

        if ( hasWarnings() ) {
            return Collections.unmodifiableList ( warnings );
        } else {
            return null;
        }
    }


    public TextErrorOrWarningOld firstErrorOrWarning() {

        if ( hasErrors() ) {
            return errors.get ( 0 );
        } else if ( hasWarnings() ) {
            return warnings.get ( 0 );
        } else {
            return null;
        }
    }

    @Override
    public TextErrorOld firstError() {

        if ( hasErrors() ) {
            return errors.get ( 0 );
        } else {
            return null;
        }
    }

    public TextWarningOld firstWarning() {

        if ( hasWarnings() ) {
            return warnings.get ( 0 );
        } else {
            return null;
        }
    }



    public boolean hasErrorsOrWarnings() { return hasErrors() || hasWarnings(); }

    public boolean hasErrors() { return ! errors.isEmpty(); }

    public boolean hasWarnings() { return ! warnings.isEmpty(); }


    public int errorOrWarningCount() { return errorCount() + warningCount(); }

    public int errorCount() { return errors.size(); }

    public int warningCount() { return warnings.size(); }
*/
}
