package dev.ps.shared.text.reader;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.*;
import java.nio.file.*;
import java.util.function.ToIntFunction;

public class ReadFileSpeedTest {

    @TempDir Path tempDir;

    /* Conclusion:
        Loading a string into memory, and then reading the string is
        the fastest overall solution (faster than using a BufferedReader).
        Minimal difference for small to medium files, but much faster
        (up to 10 times) for large files.
        -> Use BufferedReader only for very large files.

        Restarted PC before each test
        Each test run three times

        Results:

        File size: 1kB
            string: 10.86 ms, 0.24 ms, 0.22 ms
            buffer: 10.35 ms, 0.19 ms, 0.12 ms
            b.read: 11.21 ms, 0.35 ms, 0.25 ms
            read(): 11.03 ms, 0.55 ms, 0.46 ms

        File size: 10kB
            string: 12.90 ms, 0.57 ms, 0.58 ms
            buffer: 11.52 ms, 0.27 ms, 0.26 ms
            b.read: 13.51 ms, 0.77 ms, 0.79 ms
            read(): 16.56 ms, 1.88 ms, 1.58 ms

        File size: 100kB
            string: 18.32 ms, 0.94 ms, 0.95 ms
            buffer: 15.24 ms, 0.47 ms, 0.69 ms
            b.read: 19.31 ms, 3.57 ms, 2.62 ms
            read():

        File size: 1MB
            string: 19.02 ms, 4.82 ms, 1.34 ms
            buffer:
            b.read: 26.31 ms, 11.37 ms, 7.46 ms
            read():

        File size: 10MB
            string: 36.89 ms, 15.63 ms, 12.66 ms
            buffer:
            b.read: 101.75 ms, 78.84 ms, 49.79 ms
            read():

        File size: 100MB
            string: 128.59 ms, 83.26 ms, 46.58 ms
            buffer: 165.43 ms, 204.52 ms, 82.50 ms
            b.read: 511.81 ms, 471.42 ms, 404.88 ms
            read(): 2225.17 ms, 1137.61 ms, 1097.15 ms

        File size: 1GB
            string:
            buffer:
            b.read:
            read():
     */

    @Test void test () throws IOException {

        Path filePath = tempDir.resolve ( "data.txt" );
        createFile ( filePath, 1000 );

        benchmarkReadString ( filePath );
        benchmarkReadString ( filePath );
        benchmarkReadString ( filePath );
        benchmarkReadUsingBuffer ( filePath );
        benchmarkReadUsingBuffer ( filePath );
        benchmarkReadUsingBuffer ( filePath );
        benchmarkReadBuffered ( filePath );
        benchmarkReadBuffered ( filePath );
        benchmarkReadBuffered ( filePath );
        benchmarkRead ( filePath );
        benchmarkRead ( filePath );
        benchmarkRead ( filePath );
    }

    private void benchmarkRead ( Path filePath ) {

        benchmark ( "Reader.read() one char at a time", path -> {
            try ( Reader reader = new FileReader ( path.toFile () ) ) {
                int total = 0;
                int ch;
                while ( ( ch = reader.read () ) != -1 ) {
                    total += ch;
                }
                return total;
            } catch ( IOException e ) {
                throw new UncheckedIOException ( e );
            }
        }, filePath );
    }

    private void benchmarkReadUsingBuffer ( Path filePath ) {

        benchmark ( "Reader.read() with BufferedReader", path -> {
            try ( Reader reader = new BufferedReader ( new FileReader ( path.toFile () ) ) ) {
                int total = 0;
                int ch;
                while ( ( ch = reader.read () ) != -1 ) {
                    total += ch;
                }
                return total;
            } catch ( IOException e ) {
                throw new UncheckedIOException ( e );
            }
        }, filePath );
    }

    private void benchmarkReadBuffered ( Path filePath ) {

        benchmark ( "BufferedReader.read(char[]) in chunks", path -> {
            try ( Reader reader = new BufferedReader ( new FileReader ( path.toFile () ) ) ) {
                char[] buf = new char[ 8192 ];
                int total = 0;
                int len;
                while ( ( len = reader.read ( buf ) ) != -1 ) {
                    for ( int i = 0; i < len; i++ ) {
                        total += buf[ i ];
                    }
                }
                return total;
            } catch ( IOException e ) {
                throw new UncheckedIOException ( e );
            }
        }, filePath );
    }

    private void benchmarkReadString ( Path filePath ) {

        benchmark ( "Files.readString() then iterate", path -> {
            try {
                String content = Files.readString ( path );
                int total = 0;
                for ( int i = 0; i < content.length (); i++ ) {
                    total += content.charAt ( i );
                }
                return total;
            } catch ( IOException e ) {
                throw new UncheckedIOException ( e );
            }
        }, filePath );
    }

    private static void createFile ( Path filePath, int lines ) throws IOException {

        String tenChars = "1234567890";
        String line = "";
        for ( int i = 1; i <= 100; i++ ) {
            line = line + tenChars;
        }
        StringBuilder sb = new StringBuilder ();
        for ( int i = 1; i <= lines; i++ ) {
            sb.append ( line );
        }

        Files.writeString ( filePath, sb );

        System.out.println ( "File size: " + Files.size ( filePath ) + " bytes" );
    }

    private static void benchmark ( String label, ToIntFunction<Path> function, Path filePath ) {

        long start = System.nanoTime ();
        int result = function.applyAsInt ( filePath ); // to prevent compiler from optimizing away
        long end = System.nanoTime ();
        double timeMs = ( end - start ) / 1_000_000.0;
        System.out.printf ( "%-40s: %8.2f ms (checksum=%d)%n", label, timeMs, result );
    }
}
