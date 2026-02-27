package dev.ps.shared.text.reader;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.basics.utilities.character.CharChecks;
import dev.ps.shared.basics.utilities.character.CharConsumer;
import dev.ps.shared.basics.utilities.character.CharPredicate;
import dev.ps.shared.basics.utilities.string.StringBuilderUtils;

import java.io.IOException;

public abstract class AbstractCharReader implements CharReader {

/*
    protected boolean checkHasChar() {

        if ( hasChar() ) {
            return true;
        } else {
            throw new NoSuchElementException (
                "There are no more characters to read at position" + StringConstants.OS_LINE_BREAK + currentLocation() );
        }
    }

    public @NotNull TextToken currentCharToken() {
        return new TextToken ( String.valueOf ( currentChar() ), currentPosition() );
    }
*/

    @Override
    public @Nullable String advanceWhile ( @NotNull CharPredicate predicate ) throws IOException {

        StringBuilder sb = new StringBuilder();
        if ( appendWhile ( predicate, sb ) ) {
            return sb.toString();
        } else {
            return null;
        }
    }


    // Consume

    @Override
    public void consumeCurrentChar ( @NotNull CharConsumer consumer ) throws IOException {

        consumer.consume ( currentChar() );
        advance();
    }

    @Override
    public boolean consumeCurrentCharIf ( @NotNull CharPredicate predicate, @NotNull CharConsumer consumer )
        throws IOException {

        if ( ! predicate.accept ( currentChar() ) ) return false;
        consumeCurrentChar ( consumer );
        return true;
    }

    @Override
    public boolean consumeWhile ( @NotNull CharPredicate predicate, @NotNull CharConsumer consumer )
        throws IOException {

        boolean charFound = false;
        while ( isNotAtEnd() ) {
            if ( ! predicate.accept ( currentChar() ) ) return charFound;
            consumer.consume ( currentChar() );
            charFound = true;
            advance();
        }
        return charFound;
    }

    @Override
    public boolean consumeWhileNotAtCharOrEnd ( char ch, @NotNull CharConsumer consumer ) throws IOException {
        return consumeWhile ( c -> c != ch, consumer );
    }

    @Override
    public boolean consumeWhileNotAtStringOrEnd ( @NotNull String string, @NotNull CharConsumer consumer ) throws IOException {

        char firstChar = string.charAt ( 0 );
        boolean charFound = false;
        while ( true ) {
            if ( consumeWhileNotAtCharOrEnd ( firstChar, consumer ) ) charFound = true;
            if ( isAtEnd() || isAtString ( string ) ) {
                return charFound;
            }
            consumer.consume ( currentChar() );
            advance();
        }
    }

    @Override
    public boolean consumeRemaining ( @NotNull CharConsumer consumer ) throws IOException {

        boolean charFound = isNotAtEnd();
        while ( isNotAtEnd() ) {
            consumer.consume ( currentChar() );
            advance();
        }
        return charFound;
    }


    // Append

    @Override
    public void appendCurrentCharAndAdvance ( @NotNull StringBuilder sb ) throws IOException {

        sb.append ( currentChar() );
        advance();
    }

    @Override
    public boolean appendCurrentCharIfAndAdvance ( @NotNull CharPredicate predicate, @NotNull StringBuilder sb )
        throws IOException {

        return consumeCurrentCharIf ( predicate, sb::append );
    }

    @Override
    public boolean appendWhile ( @NotNull CharPredicate predicate, @NotNull StringBuilder sb )
        throws IOException {

        return consumeWhile ( predicate, sb::append );
    }

    @Override
    public boolean appendWhileNotAtCharOrEnd ( char ch, @NotNull StringBuilder sb ) throws IOException {
        return consumeWhileNotAtCharOrEnd ( ch, sb::append );
    }

    @Override
    public boolean appendWhileNotAtStringOrEnd ( @NotNull String string, @NotNull StringBuilder sb ) throws IOException {
        return consumeWhileNotAtStringOrEnd ( string, sb::append );
    }

    @Override
    public boolean appendRemaining ( @NotNull StringBuilder sb ) throws IOException {
        return consumeRemaining ( sb::append );
    }


    // Read

    @Override
    public @Nullable Character readIf ( @NotNull CharPredicate predicate ) throws IOException {

        char currentChar = currentChar();
        if ( predicate.accept ( currentChar ) ) {
            advance();
            return currentChar;
        } else {
            return null;
        }
    }

    @Override
    public @Nullable String readWhile ( @NotNull CharPredicate predicate ) throws IOException {

        StringBuilder sb = new StringBuilder();
        appendWhile ( predicate, sb );
        return sb.isEmpty() ? null : sb.toString();
    }

    @Override
    public @Nullable String readWhileAtChar ( char c ) throws IOException {
        return readWhile ( currentChar -> currentChar == c );
    }

    @Override
    public @Nullable String readWhileCharsMatch ( @NotNull String chars ) throws IOException {

        StringBuilder sb = new StringBuilder();

        for ( int i = 0; i < chars.length(); i++ ) {
            char c = chars.charAt(i);

            if ( currentChar() == c ) {
                sb.append ( c );
                advance();
            } else {
                break;
            }
        }

        return sb.isEmpty() ? null : sb.toString();
    }

    @Override
    public @Nullable String readWhileNotAtCharOrEnd ( char ch ) throws IOException {

        StringBuilder sb = new StringBuilder();
        appendWhileNotAtCharOrEnd ( ch, sb );
        return sb.isEmpty() ? null : sb.toString();
    }

    @Override
    public @Nullable String readWhileNotAtStringOrEnd ( @NotNull String string ) throws IOException {

        StringBuilder sb = new StringBuilder();
        appendWhileNotAtStringOrEnd ( string, sb );
        return sb.isEmpty() ? null : sb.toString();
    }

    @Override
    public @Nullable String readMaxNChars ( long n ) throws IOException {

        StringBuilder sb = new StringBuilder();
        for ( long i = 1; i <= n; i++ ) {
            if ( isAtEnd() ) break;
            appendCurrentCharAndAdvance ( sb );
        }
        return sb.isEmpty() ? null : sb.toString();
    }

    @Override
    public @Nullable String readRemainingLine ( boolean includeLineBreak ) throws IOException {

        StringBuilder sb = new StringBuilder();
        appendWhile ( CharChecks::isNotLineBreakChar, sb );
        if ( includeLineBreak ) {
            String lineBreak = readLineBreak();
            if ( lineBreak != null ) sb.append ( lineBreak );
        }
        return sb.isEmpty() ? null : sb.toString();
    }

    @Override
    public @Nullable String readLine() throws IOException {

        StringBuilder sb = new StringBuilder();
        appendWhile ( CharChecks::isNotLineBreakChar, sb );
        skipLineBreak();
        return sb.isEmpty() ? null : sb.toString();
    }

    @Override
    public @Nullable String readLineBreak() throws IOException {

        StringBuilder sb = new StringBuilder();
        if ( currentChar() == '\r' ) {
            sb.append ( '\r' );
            advance();
        }
        if ( currentChar() == '\n' ) {
            sb.append ( '\n' );
            advance();
        }
        return sb.isEmpty() ? null : sb.toString();
    }

    @Override
    public @Nullable Character readSpaceOrTab() throws IOException {
        return readIf ( CharChecks::isSpaceOrTab );
    }

    @Override
    public @Nullable String readSpacesAndTabs() throws IOException {
        return readWhile ( CharChecks::isSpaceOrTab );
    }

    @Override
    public @Nullable String readSpaceOrTabOrLineBreak() throws IOException {

        @Nullable Character spaceOrTab = readSpaceOrTab();
        if ( spaceOrTab != null ) {
            return String.valueOf ( spaceOrTab );
        } else {
            return readLineBreak();
        }
    }

    @Override
    public @Nullable String readSpacesAndTabsAndLineBreaks() throws IOException {
        return readWhile ( CharChecks::isSpaceOrTabOrLineBreak );
    }

    @Override
    public @Nullable String readRemaining() throws IOException {

        StringBuilder sb = new StringBuilder();
        appendRemaining ( sb );
        return sb.isEmpty() ? null : sb.toString();
    }

    @Override
    public @Nullable String readUntilEndOfLine ( boolean includeLineBreak ) throws IOException {

        StringBuilder sb = new StringBuilder();
        appendWhile ( CharChecks::isNotLineBreakChar, sb );
        if ( includeLineBreak ) {
            StringBuilderUtils.appendIfNotNull ( sb, readLineBreak() );
        }
        return sb.isEmpty() ? null : sb.toString();
    }


    // IsAt

    @Override
    public boolean isAt ( @NotNull CharPredicate predicate ) {
        return predicate.accept ( currentChar() );
    }

    @Override
    public boolean isAtChar ( char c ) {
        return currentChar() == c;
    }

    @Override
    public boolean isAtLineBreak() {
        return isAt ( CharChecks::isLineBreakChar );
    }

    @Override
    public boolean isAtSpaceOrTabOrLineBreak() {
        return isAt ( CharChecks::isSpaceOrTabOrLineBreak );
    }


    // Skip

    @Override
    public boolean skipChar ( char c ) throws IOException {

        if ( currentChar() == c ) {
            advance();
            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean skipString ( @NotNull String string ) throws IOException {

        if ( isAtString ( string ) ) {
            skipNChars ( string.length() );
            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean skipIf ( @NotNull CharPredicate predicate ) throws IOException {
        return consumeCurrentCharIf ( predicate, c -> {} );
    }

    @Override
    public boolean skipWhile ( @NotNull CharPredicate predicate ) throws IOException {
        return consumeWhile ( predicate, c -> {} );
    }

    @Override
    public boolean skipAllWhileCharsMatch ( @NotNull String chars ) throws IOException {

        for ( int i = 0; i < chars.length(); i++ ) {
            char c = chars.charAt(i);

            if ( currentChar() == c ) {
                advance();
            } else {
                return false;
            }
        }

        return true;
    }

    @Override
    public void skipNChars ( long n ) throws IOException {

        if ( n < 0 ) throw new IllegalArgumentException ( "n cannot be < 0, but is " + n + "." );

        for ( long i = 1; i <= n; i++ ) {
            if ( isNotAtEnd() ) {
                advance();
            } else {
                throw new IllegalArgumentException (
                    "Cannot skip " + n + " characters, because the end of input has been reached after " + i + " skips."  );
            }
        }
    }

    @Override
    public boolean skipLineBreak() throws IOException {

        skipChar ( '\r');
        return skipChar ( '\n');
    }

    @Override
    public boolean skipLineBreaks() throws IOException {
        return skipWhile ( CharChecks::isLineBreakChar );
    }

    @Override
    public boolean skipSpaceOrTab() throws IOException {
        return skipIf ( CharChecks::isSpaceOrTab );
    }

    @Override
    public boolean skipSpacesAndTabs() throws IOException {
        return skipWhile ( CharChecks::isSpaceOrTab );
    }

    @Override
    public boolean skipSpaceOrTabOrLineBreak() throws IOException {

        if ( skipSpaceOrTab() ) return true;
        return skipLineBreak();
    }

    @Override
    public boolean skipSpacesAndTabsAndLineBreaks() throws IOException {
        return skipWhile ( CharChecks::isSpaceOrTabOrLineBreak );
    }

    @Override
    public boolean skipUntilEndOfLine ( boolean includeLineBreak ) throws IOException {

        boolean skipped = skipWhile ( CharChecks::isNotLineBreakChar );
        if ( includeLineBreak ) {
            if ( skipLineBreak() ) skipped = true;
        }
        return skipped;
    }


    // State

    @Override
    public void stateToOSOut ( @Nullable String label ) {

        System.out.println();
        if ( label != null ) System.out.println ( label );
        System.out.println ( stateToString() );
    }
}
