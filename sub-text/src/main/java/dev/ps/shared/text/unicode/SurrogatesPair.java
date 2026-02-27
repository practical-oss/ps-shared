package dev.ps.shared.text.unicode;

public record SurrogatesPair (
    char high,
    char low) {

    public SurrogatesPair {

        if ( ! Character.isHighSurrogate ( high ) ) {
            throw new IllegalArgumentException ( "Invalid high surrogate char: " + high );
        }

        if ( ! Character.isLowSurrogate ( low ) ) {
            throw new IllegalArgumentException ( "Invalid low surrogate char: " + low );
        }
    }

    public CodePointWrapper toCodePoint() {
        return new CodePointWrapper ( this );
    }
}
