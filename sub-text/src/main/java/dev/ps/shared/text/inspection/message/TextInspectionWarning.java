package dev.ps.shared.text.inspection.message;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.text.range.TextRange;

public class TextInspectionWarning extends TextInspectionMessage {

    public TextInspectionWarning (
        @NotNull String message,
        @Nullable String id,
        @Nullable TextRange textLocation ) {

        super ( message, id, textLocation );
    }


    public @NotNull String label() { return "Warning"; }
}
