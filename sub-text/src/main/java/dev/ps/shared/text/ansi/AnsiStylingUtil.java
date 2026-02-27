package dev.ps.shared.text.ansi;

import dev.ps.shared.basics.annotations.Nullable;

public class AnsiStylingUtil {

/*
private static boolean detectAnsiSupport() {
        // 1. Explicit opt-out via env
        if (System.getenv("NO_COLOR") != null) {
            return false;
        }

        // 2. Explicit opt-out via Java property
        if ("true".equalsIgnoreCase(System.getProperty("noColor"))) {
            return false;
        }

        // 3. No console (redirected output)
        if (System.console() == null) {
            return false;
        }

        // 4. Windows: assume ANSI on Win10+, otherwise need Jansi
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("win")) {
            return true;
        }

        // 5. Unix-like: check TERM
        String term = System.getenv("TERM");
        return term != null && !term.equals("dumb");
    }

 */

    public static boolean useAnsiStyling (
        @Nullable Boolean commandLineValue,
        @Nullable String javaPropertyNoColorName ) {

        if ( commandLineValue != null ) {
            return commandLineValue;
        }

        String envValue = System.getenv ( "NO_COLOR" );
        if ( envValue != null ) {
            if ( envValue.isBlank() ) {
                return false;
            } else {
                return ! envValue.equalsIgnoreCase ( "true" );
            }
        }

        if ( javaPropertyNoColorName != null ) {
            String propertyValue = System.getProperty ( javaPropertyNoColorName );
            if ( propertyValue != null ) {
                if ( propertyValue.isBlank() ) {
                    return false;
                } else {
                    return ! propertyValue.equalsIgnoreCase ( "true" );
                }
            }
        }

        if ( System.console() == null ) {
            return false;
        }

        String term = System.getenv ("TERM" );
        return term != null && ! term.equals ( "dumb" );
    }
}
