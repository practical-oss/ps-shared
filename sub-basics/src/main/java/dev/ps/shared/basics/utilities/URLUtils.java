package dev.ps.shared.basics.utilities;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;

import java.io.*;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

public class URLUtils {

    public static @NotNull URL createForPath ( @NotNull Path path ) {
        try {
            return path.toUri().toURL();
        } catch ( MalformedURLException e ) {
            throw new RuntimeException ( e );
        }
    }

    public static @NotNull Reader createUTF8URLReader (
        @NotNull URL URL,
        boolean wrapInBufferedReader ) throws IOException {

        InputStreamReader reader = new InputStreamReader ( URL.openStream(), StandardCharsets.UTF_8 );
        return wrapInBufferedReader ? new BufferedReader ( reader ) : reader;
    }

    public static @NotNull BufferedReader createUTF8URLReader ( @NotNull URL URL ) throws IOException {
        return (BufferedReader) createUTF8URLReader ( URL, true );
    }

    public static @NotNull BufferedReader createUTF8URLReader ( @NotNull String URLString ) throws IOException {
        return createUTF8URLReader ( new URL ( URLString ) );
    }

    public static @Nullable String readUTF8Text ( @NotNull URL url ) throws IOException {

        try ( InputStream inputStream = url.openStream();
            Reader reader = new InputStreamReader ( inputStream, StandardCharsets.UTF_8 ) ) {

            int charArraySize = 8 * 1024;
            char[] charArray = new char [ charArraySize ];
            StringBuilder sb = new StringBuilder();
            int numCharsRead;
            while ( (numCharsRead = reader.read ( charArray, 0, charArraySize )) != -1 ) {
                sb.append ( charArray, 0, numCharsRead );
            }
            return sb.isEmpty() ? null : sb.toString();
        }
    }

    public static @Nullable String readUTF8Text ( @NotNull String URLString ) throws IOException {
        return readUTF8Text ( new URL ( URLString ) );
    }
}
