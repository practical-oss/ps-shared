package dev.ps.shared.basics.utilities.os;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;

import java.io.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

public class OSIO {


    private static class NonClosingInputStreamReader extends InputStreamReader {

        public NonClosingInputStreamReader ( InputStream in, Charset charset ) {
            super ( in, charset );
        }

        @Override
        public void close() {
            // Do nothing, useful to keep System.in open
        }
    }

    private static class NonClosingOutputStreamWriter extends OutputStreamWriter {

        public NonClosingOutputStreamWriter ( OutputStream out, Charset charset ) {
            super ( out, charset );
        }

        @Override
        public void close() {
            // Do nothing, useful to keep System.out and System.err open
        }
    }


    // STDIN

    public static @NotNull BufferedReader standardInputUTF8Reader (
        boolean keepStdinOpen ) {

        return standardInputReader ( StandardCharsets.UTF_8, keepStdinOpen );
    }

    public static @NotNull BufferedReader standardInputReader (
        @NotNull Charset charset,
        boolean keepStdinOpen ) {

        InputStreamReader isr = keepStdinOpen ?
            new NonClosingInputStreamReader ( System.in, charset ) :
            new InputStreamReader ( System.in, charset );
        return new BufferedReader( isr );
    }


    // STDOUT

    public static @NotNull BufferedWriter standardOutputUTF8Writer (
        boolean keepStdoutOpen ) {

        return standardOutputWriter ( StandardCharsets.UTF_8, keepStdoutOpen );
    }

    public static @NotNull BufferedWriter standardOutputWriter (
        @NotNull Charset charset,
        boolean keepStdoutOpen ) {

        OutputStreamWriter osw = keepStdoutOpen ?
            new NonClosingOutputStreamWriter ( System.out, charset ) :
            new OutputStreamWriter ( System.out, charset );
        return new BufferedWriter ( osw );
    }


    // STDERR

    public static @NotNull BufferedWriter standardErrorUTF8Writer (
        boolean keepStderrOpen ) {

        return standardErrorWriter ( StandardCharsets.UTF_8, keepStderrOpen );
    }

    public static @NotNull BufferedWriter standardErrorWriter (
        @NotNull Charset charset,
        boolean keepStderrOpen ) {

        OutputStreamWriter osw = keepStderrOpen ?
            new NonClosingOutputStreamWriter ( System.err, charset ) :
            new OutputStreamWriter ( System.err, charset );
        return new BufferedWriter ( osw );
    }


    // Capture

    public static @Nullable String captureStderr (
        @NotNull Runnable runnable) {

        PrintStream initialStdErr = System.err;
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        System.setErr ( new PrintStream ( outputStream ) );

        runnable.run();

        String stdErrOutput = outputStream.toString ( StandardCharsets.UTF_8 );
        System.setErr ( initialStdErr );
        return (stdErrOutput == null || stdErrOutput.isEmpty()) ? null : stdErrOutput;
    }

    public static @Nullable String captureStdout (
        @NotNull Runnable runnable) {

        PrintStream initialStdOut = System.out;
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        System.setOut ( new PrintStream ( outputStream ) );

        runnable.run();

        String stdOutOutput = outputStream.toString ( StandardCharsets.UTF_8 );
        System.setOut ( initialStdOut );
        return (stdOutOutput == null || stdOutOutput.isEmpty()) ? null : stdOutOutput;
    }
}
