package dev.ps.shared.text.unicode;

import dev.ps.shared.basics.utilities.character.CharConstants;

public class CodePointChecks {

    public static boolean isSpaceOrTab ( int cp ) {
        return cp == ' '
            || cp == '\t';
    }

    public static boolean isNotSpaceOrTab ( int cp ) { return ! isSpaceOrTab ( cp ); }

    public static boolean isLineBreakCodePoint ( int cp ) {
        return cp == '\n'
            || cp == '\r';
    }

    public static boolean isNotLineBreakCodePoint ( int cp ) { return ! isLineBreakCodePoint ( cp ); }

    public static boolean isUnixNewLine ( int cp ) {
        return cp == CharConstants.UNIX_NEW_LINE;
    }

    public static boolean isWindowsLineBreakStart ( int cp ) {
        return cp == CharConstants.WINDOWS_LINE_BREAK_START;
    }

    public static boolean isSpaceOrTabOrLineBreak ( int cp ) {
        return cp == ' '
            || cp == '\n'
            || cp == '\r'
            || cp == '\t';
    }
}
