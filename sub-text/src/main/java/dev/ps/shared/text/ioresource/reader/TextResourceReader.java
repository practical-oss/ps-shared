package dev.ps.shared.text.ioresource.reader;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.text.utilities.file.TextFileReaderUtil;
import dev.ps.shared.basics.utilities.os.OSIO;
import dev.ps.shared.text.ioresource.IOResource;

import java.io.*;
import java.nio.file.Path;

@Deprecated
// public class TextResourceReader implements Closeable {
public class TextResourceReader implements AutoCloseable {


    // In a CLI application, it is common to use the hyphen (-)
    // to specify that input should be read from STDIN
    public static @NotNull String STDIN_CLI_ARGUMENT_VALUE = "-";
    public static @NotNull String STDIN_CLI_ARGUMENT_VALUE_ALTERNATIVE = "STDIN";


    private final @NotNull Reader reader;
    @NotNull public Reader getReader() { return reader; }

    private final @Nullable IOResource textResource;
    @Nullable public IOResource getTextResource () { return textResource; }

    private final boolean isStdinReader;
    public boolean isStdinReader() { return isStdinReader; }


    TextResourceReader (
        @NotNull Reader reader,
        @Nullable IOResource textResource,
        boolean isStdinReader ) {

        this.reader = reader;
        this.textResource = textResource;
        this.isStdinReader = isStdinReader;
    }

    public TextResourceReader ( @NotNull Path filePath ) throws IOException {
        this (
            TextFileReaderUtil.createUTF8FileReader ( filePath ),
            new FileReaderResource ( filePath ),
            false );
    }

    public TextResourceReader ( @NotNull String string ) {
        this (
            new StringReader ( string ),
            new StringReaderResource ( string ),
            false );
    }

    public static @NotNull TextResourceReader STDIN_READER = new TextResourceReader (
        OSIO.standardInputUTF8Reader ( true ),
        StdinReaderResource.INSTANCE,
        true );

    public static @NotNull TextResourceReader createUTF8FileOrStdinReader ( @Nullable Path filePath ) throws IOException {

        if ( isStdinFilePath ( filePath ) ) {
            return STDIN_READER;
        } else {
            return new TextResourceReader ( filePath );
        }
    }

    public static @NotNull TextResourceReader createForOptionalFilePathOrStdin (
        @Nullable Path filePath ) throws IOException {

        if ( filePath == null ) {
            return STDIN_READER;
        } else {
            return new TextResourceReader ( filePath );
        }
    }


    public static boolean isStdinFilePath ( @Nullable Path filePath ) {

        if ( filePath == null ) return true;

        String s = filePath.toString();
        return s.equals ( STDIN_CLI_ARGUMENT_VALUE ) ||
            s.equals ( STDIN_CLI_ARGUMENT_VALUE_ALTERNATIVE );

    }

    public @Nullable Path resourceAsFilePath() {
        return textResource == null ? null : textResource.resourceAsFilePath ();
    }

    public @Nullable String resourceName() {
        return textResource == null ? null : textResource.name ();
    }

    public void close() throws IOException {

        // don't close STDIN
        if ( ! isStdinReader ) {
            reader.close ();
        }
    }

    public @NotNull ReaderResource toReaderResource() {

        return new ReaderResource () {
            @NotNull @Override public Reader newReader () throws IOException {
                return reader;
            }

            @NotNull @Override public String name() {
                return textResource == null ? "Unknown" : textResource.name();
            }

            @Nullable @Override public Object resource () {
                return textResource == null ? null : textResource.resource();
            }

            public @Nullable Path resourceAsFilePath() {
                return textResource == null ? null : textResource.resourceAsFilePath();
            }
        };
    }

    @Override
    public String toString() { return textResource == null ? "TextResourceReader" : textResource.toString(); }
}
