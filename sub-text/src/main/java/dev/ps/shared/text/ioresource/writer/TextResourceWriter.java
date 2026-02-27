package dev.ps.shared.text.ioresource.writer;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.text.ioresource.reader.FileReaderResource;
import dev.ps.shared.text.ioresource.IOResource;
import dev.ps.shared.text.utilities.file.TextFileWriterUtil;
import dev.ps.shared.basics.utilities.os.OSIO;

import java.io.*;
import java.nio.file.Path;

@Deprecated
public class TextResourceWriter implements Closeable {


    // In a CLI application, the standard way to specify that output should be
    // written to STDOUT is by not providing a specific output file argument,
    // as most CLI tools default to STDOUT when no output file is given.
    // However, when an argument is required to explicitly denote STDOUT,
    // the hyphen (-) is commonly used, just as it is for STDIN.
    public static @NotNull String STDOUT_CLI_ARGUMENT_VALUE = "-";
    public static @NotNull String STDOUT_CLI_ARGUMENT_VALUE_ALTERNATIVE = "STDOUT";


    private final @NotNull Writer writer;
    @NotNull public Writer getWriter() { return writer; }

    private final @Nullable IOResource textResource;
    @Nullable public IOResource getTextResource() { return textResource; }

    private final boolean isStdoutWriter;
    public boolean isStdoutWriter() { return isStdoutWriter; }

    private final boolean isStderrWriter;
    public boolean isStderrWriter() { return isStderrWriter; }


    TextResourceWriter (
        @NotNull Writer writer,
        @Nullable IOResource textResource,
        boolean isStdoutWriter,
        boolean isStderrWriter ) {

        assert ! ( isStdoutWriter && isStderrWriter );

        this.writer = writer;
        this.textResource = textResource;
        this.isStdoutWriter = isStdoutWriter;
        this.isStderrWriter = isStderrWriter;
    }

    public TextResourceWriter (
        @NotNull Writer writer,
        @Nullable IOResource textResource ) {

        this ( writer, textResource, false, false );
    }

    public TextResourceWriter (
        @NotNull Path filePath,
        boolean createDirIfNotExists ) throws IOException {

        this (
            TextFileWriterUtil.createUTF8FileWriter ( filePath, createDirIfNotExists ),
            new FileReaderResource ( filePath ) );
    }

    /*
    public static @NotNull TextResourceWriter forString() {
        return new TextResourceWriter ( new StringWriter(), new String_TextResource ( "" ) );
    }
     */

    public static @NotNull TextResourceWriter STDOUT_WRITER = new TextResourceWriter (
        OSIO.standardOutputUTF8Writer ( true ),
        StdoutWriterResource.INSTANCE,
        true, false );

    public static @NotNull TextResourceWriter STDERR_WRITER = new TextResourceWriter (
        OSIO.standardErrorUTF8Writer ( true ),
        StderrWriterResource.INSTANCE,
        false,true );

    public static @NotNull TextResourceWriter createUTF8FileOrStdoutWriter (
        @Nullable Path filePath,
        boolean createDirIfNotExists ) throws IOException {

        if ( isStdoutFilePath ( filePath ) ) {
            return TextResourceWriter.STDOUT_WRITER;
        } else {
            return new TextResourceWriter ( filePath, createDirIfNotExists );
        }
    }

    public static @NotNull TextResourceWriter createForOptionalFilePathOrStdout (
        @Nullable Path filePath,
        boolean createDirIfNotExists ) throws IOException {

        if ( filePath == null ) {
            return STDOUT_WRITER;
        } else {
            return new TextResourceWriter ( filePath, createDirIfNotExists );
        }
    }


    public static boolean isStdoutFilePath ( @Nullable Path filePath ) {

        if ( filePath == null ) return true;

        String s = filePath.toString();
        return s.equals ( STDOUT_CLI_ARGUMENT_VALUE ) ||
            s.equals ( STDOUT_CLI_ARGUMENT_VALUE_ALTERNATIVE );
    }


    public @Nullable Path getResourceAsFilePath() {
        return textResource == null ? null : textResource.resourceAsFilePath ();
    }

    public boolean isStdoutOrStderrWriter() { return isStdoutWriter || isStderrWriter; }

    public void close() throws IOException {

        // don't close STDOUT and STDERR
        if ( ! isStdoutWriter && ! isStderrWriter ) {
            writer.close();
        } else {
            writer.flush();;
        }
    }

    public @NotNull WriterResource toWriterResource() {

        return new WriterResource () {
            @NotNull @Override public Writer newWriter() throws IOException {
                return writer;
            }

            @NotNull @Override public String name() {
                return textResource == null ? "Unknown" : textResource.name();
            }

            @Nullable @Override public Object resource() {
                return textResource == null ? null : textResource.resource();
            }

            public @Nullable Path resourceAsFilePath() {
                return textResource == null ? null : textResource.resourceAsFilePath();
            }
        };
    }

    @Override
    public String toString() { return textResource == null ? "TextResourceWriter" : textResource.toString(); }
}
