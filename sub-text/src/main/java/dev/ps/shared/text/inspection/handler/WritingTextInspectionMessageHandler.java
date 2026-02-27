package dev.ps.shared.text.inspection.handler;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.basics.utilities.os.OSIO;
import dev.ps.shared.text.inspection.message.TextInspectionMessage;
import dev.ps.shared.text.inspection.message.TextInspectionMessageUtil;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.util.function.Function;

public class WritingTextInspectionMessageHandler extends AbstractTextInspectionMessageHandler {


    private final @NotNull Writer writer;
    public @NotNull Writer writer() { return writer; }

    private final @Nullable String messageSeparator;


    public WritingTextInspectionMessageHandler (
        @NotNull Writer writer,
        @NotNull Function<TextInspectionMessage, String> inspectionToStringConverter,
        @Nullable String messageSeparator ) {

        super ( inspectionToStringConverter );

        this.writer = writer;
        this.messageSeparator = messageSeparator;
    }

    public static @NotNull WritingTextInspectionMessageHandler ofWriteFormToStderr (
        @Nullable String messageSeparator ) {

        return new WritingTextInspectionMessageHandler (
            OSIO.standardErrorUTF8Writer ( true ),
            // TODO useAnsiEscapes
            message -> TextInspectionMessageUtil.messageToPrettyString ( message, true ),
            messageSeparator );
    }


    @Override
    public void handleText ( @NotNull String text, @NotNull TextInspectionMessage message ) {

        try {
            writer.write ( text );
            if ( messageSeparator != null ) {
                writer.write ( messageSeparator );
            }
            writer.flush();
        } catch ( IOException e ) {
            throw new UncheckedIOException ( e );
        }
    }
}
