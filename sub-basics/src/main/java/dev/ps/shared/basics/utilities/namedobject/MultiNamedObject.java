package dev.ps.shared.basics.utilities.namedobject;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Stream;

public interface MultiNamedObject extends NamedObject {


    static void throwIfDuplicateName (
        @NotNull String name,
        @Nullable List<String> alternativeNames ) {

        if ( alternativeNames == null ) {
            return;
        }

        if ( alternativeNames.isEmpty() ) {
            throw new IllegalArgumentException (
                "'alternativeNames' cannot not be empty. It must be null or non-empty." );
        }

        Set<String> set = new HashSet<>();
        set.add ( name );
        alternativeNames.forEach ( alternativeName -> {
            if ( set.contains ( alternativeName ) ) {
                throw new IllegalArgumentException ( "Duplicate name error. Name '" + alternativeName + "' is defined twice." );
            } else {
                set.add ( alternativeName );
            }
        } );
    }


    @Nullable List<String> alternativeNames();

    default boolean hasAlternativeNames() {

        List<String> alternativeNames = alternativeNames();
        return alternativeNames != null && ! alternativeNames.isEmpty();
    }

    default @Nullable Stream<String> alternativeNameStream() {

        List<String> alternativeNames = alternativeNames();
        return alternativeNames != null ? alternativeNames.stream() : null;
    }

    default void forEachAlternativeName ( @NotNull Consumer<String> consumer ) {

        List<String> alternativeNames = alternativeNames();
        if ( alternativeNames != null ) {
            alternativeNames.forEach ( consumer );
        }
    }

    default @Nullable String alternativeNamesAsString ( @NotNull String separator ) {

        List<String> alternativeNames = alternativeNames();
        if ( alternativeNames == null || alternativeNames.isEmpty() ) {
            return null;
        } else {
            return String.join ( separator, alternativeNames );
        }
    }

    default @Nullable String alternativeNamesAsString() {
        return alternativeNamesAsString ( ", " );
    }


    // All Names

    default @NotNull List<String> names() {

        List<String> list = new ArrayList<>();
        list.add ( name() );
        forEachAlternativeName ( list::add );
        return list;
    }

    default @Nullable Stream<String> nameStream() {
        return names ().stream();
    }


    default void forEachName ( @NotNull Consumer<String> consumer ) {
        names ().forEach ( consumer );
    }

    default @NotNull String namesAsString ( @NotNull String separator ) {
        return String.join ( separator, names () );
    }

    default @NotNull String namesAsString () {
        return namesAsString ( ", " );
    }
}
