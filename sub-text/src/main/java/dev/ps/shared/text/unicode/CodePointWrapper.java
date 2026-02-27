package dev.ps.shared.text.unicode;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.utilities.string.StringTruncator;

public record CodePointWrapper (
    int codePoint ) {


    public CodePointWrapper {
        if ( ! Character.isValidCodePoint ( codePoint ) ) {
            throw new IllegalArgumentException ( "Invalid Unicode code point: " + codePoint );
        }
    }

    public CodePointWrapper ( char ch ) {

        this ( (int) ch );

        if ( Character.isSurrogate ( ch ) ) {
            throw new IllegalArgumentException ( "Surrogate characters are not allowed as standalone input: " + ch );
        }
    }

    public CodePointWrapper ( @NotNull SurrogatesPair surrogates ) {
        this ( Character.toCodePoint ( surrogates.high(), surrogates.low() ) );
    }

    public CodePointWrapper ( char highSurrogate, char lowSurrogate ) {
        this ( new SurrogatesPair ( highSurrogate, lowSurrogate ) );
    }

    public static CodePointWrapper of ( @NotNull String string ) {

        int[] codePoints = string.codePoints().toArray();
        if ( codePoints.length != 1 ) {
            throw new IllegalArgumentException (
                "Input string must contain exactly one code point, but it contains " + codePoints.length + " code points: " + StringTruncator.truncateWithEllipses ( string ) );
        }
        return new CodePointWrapper ( codePoints[0] );
    }

    public static CodePointWrapper of ( @NotNull String string, int index ) {

        int[] codePoints = string.codePoints().toArray();
        return new CodePointWrapper ( codePoints[index] );
    }


    public char toChar() {
        if ( codePoint > 0xFFFF ) {
            throw new IllegalStateException ( "Code point " + toDebugString() + " is greater than U+FFFF and can therefore not be represented as a single char." );
        }
        return (char) codePoint;
    }

    public char[] toChars() {
        return Character.toChars ( codePoint );
    }

    public SurrogatesPair toSurrogates() {
        if ( ! Character.isSupplementaryCodePoint ( codePoint ) ) {
            throw new IllegalStateException ( "Code point " + toDebugString() + " is not in the supplementary range and does not require surrogates." );
        }
        char[] surrogates = Character.toChars ( codePoint );
        return new SurrogatesPair ( surrogates[0], surrogates[1] );
    }

    @Override
    public @NotNull String toString() {
        return new String ( toChars() );
    }

    public String toHexString() {
        return String.format ( "U+%04X", codePoint );
    }

    public String toDebugString() {
        return toString() + " (" + toHexString() + ")";
    }
}
