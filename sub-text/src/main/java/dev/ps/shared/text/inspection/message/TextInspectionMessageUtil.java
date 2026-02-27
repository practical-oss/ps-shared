package dev.ps.shared.text.inspection.message;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.basics.utilities.string.HTextAlign;
import dev.ps.shared.text.ansi.AnsiStylingConstants;
import dev.ps.shared.text.ioresource.reader.ReaderResource;
import dev.ps.shared.text.range.LineColumn;
import dev.ps.shared.text.range.TextRange;
import dev.ps.shared.text.utilities.text.TextMarker;
import dev.ps.shared.text.table.data.impls.FormField;
import dev.ps.shared.text.table.data.impls.FormFields;
import dev.ps.shared.text.table.data.impls.FormFields_TableDataProvider;
import dev.ps.shared.text.table.writer.pretty.PrettyTableDataTextWriterImpl;
import dev.ps.shared.text.table.writer.pretty.config.PrettyTableDataTextWriterColumnConfig;
import dev.ps.shared.text.table.writer.pretty.config.PrettyTableDataTextWriterConfig;

import java.io.IOException;
import java.io.StringWriter;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.util.List;

public class TextInspectionMessageUtil {


    private static final int DEFAULT_LABEL_WIDTH = 10;
    private static final int DEFAULT_VALUE_WIDTH = 108;


    public static @NotNull String messageToPrettyString (
        @NotNull TextInspectionMessage message,
        boolean useAnsiEscapes ) {

        StringWriter sw = new StringWriter();
        try {
            writeMessage ( message, sw, useAnsiEscapes );
        } catch ( IOException e ) {
            throw new UncheckedIOException ( e );
        }
        return sw.toString();
    }

    private static void writeMessage (
        @NotNull TextInspectionMessage message,
        @NotNull Writer writer,
        boolean useAnsiEscapes ) throws IOException {

        FormFields<String> formFields = createFormFields ( message, useAnsiEscapes );

        FormFields_TableDataProvider<String> data = new FormFields_TableDataProvider<> ( formFields );

        PrettyTableDataTextWriterConfig<String> config = new PrettyTableDataTextWriterConfig<> (
            List.of (
                new PrettyTableDataTextWriterColumnConfig<> ( DEFAULT_LABEL_WIDTH, HTextAlign.LEFT, null ),
                new PrettyTableDataTextWriterColumnConfig<> ( DEFAULT_VALUE_WIDTH, HTextAlign.LEFT, null ) )
        );

        new PrettyTableDataTextWriterImpl<FormField<String>, String>().write (
            data, writer, config );
    }

    private static FormFields<String> createFormFields (
        @NotNull TextInspectionMessage message,
        boolean useAnsiEscapes ) throws IOException {

        FormFields<String> formFields = new FormFields<String>();

        String ansiColor = ansiColor ( message );

        String label = message.label();
        if ( useAnsiEscapes && ansiColor != null ) {
            label = ansiColor + label + AnsiStylingConstants.RESET_STYLE;
        }
        formFields.add ( "Label", label );

        formFields.add ( "Message", message.message() );

        @Nullable TextRange location = message.location();
        if ( location != null ) {

            /*
            @Nullable String startLine = location.startTextLine ();
            if ( startLine != null ) {
                if ( useAnsiEscapes && ansiColor != null ) {
                    startLine = TextMarker.styleRangeInTextLine (
                        startLine, location, ansiColor, true );
                } else {
                    // TODO remove indent
                }

                formFields.add ( "Text", startLine );
            }
             */

            formFields.addIfNonNullValue ( "Line",
                TextMarker.styleFirstLineOfLocation (
                    location, useAnsiEscapes ? ansiColor : null, true ) );

            LineColumn startLineColumn = location.startLineColumn();
            LineColumn endLineColumn = location.endLineColumn();
            if ( startLineColumn != null && endLineColumn != null ) {
                formFields.add ( "Range", startLineColumn.toDebugString () +
                    " .. " + endLineColumn.toDebugString () );
            } else if ( startLineColumn != null ) {
                formFields.add ( "Position", startLineColumn.toString() );
            }

            ReaderResource readerResource = location.readerResource();
            if ( readerResource != null ) {
                formFields.add ( "Resource", readerResource.displayName() );
            }

            formFields.addIfNonNullValue ( "Trace", location.reversedParentPathAsString() );
        }

        String id = message.id();
        if ( id != null ) {
            // formFields.add ( message.label() + " id", id );
            formFields.add ( "Message id", id );
        }

        return formFields;
    }

    private static @Nullable String ansiColor ( @NotNull TextInspectionMessage message ) {

        if ( message instanceof TextInspectionError ) {
            return AnsiStylingConstants.BOLD_RED;
        } else if ( message instanceof TextInspectionWarning ) {
            return AnsiStylingConstants.BOLD_YELLOW;
        } else if ( message instanceof TextInspectionInfo ) {
            return AnsiStylingConstants.BOLD_BLUE;
        } else {
            return null;
        }
    }
}
