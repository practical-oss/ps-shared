package dev.ps.shared.basics.utilities.namedobject;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;

import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Stream;

public abstract class AbstractNamedObjects<T extends NamedObject> {


    protected final @NotNull List<T> list;
    public @NotNull List<T> list() { return Collections.unmodifiableList ( list ); }

    protected final @NotNull Map<String, T> map;
    public @NotNull Map<String, T> map() { return Collections.unmodifiableMap ( map ); }


    protected AbstractNamedObjects (
        @NotNull List<T> list,
        @NotNull Map<String, T> map ) {

        this.list = list;
        this.map = map;
    }


    // Queries

    public boolean isEmpty() { return list.isEmpty(); }

    public int count() { return list.size(); }

    public boolean contains ( @NotNull String name ) {
        return map.containsKey ( name );
    }

    public @NotNull T get ( @NotNull String name ) {

        if ( contains ( name ) ) {
            return map.get ( name );
        } else {
            throw inexistentNameException ( name );
        }
    }

    public @Nullable T getOrNull ( @NotNull String name ) {
        return map.get ( name );
    }

    public @NotNull T getOrDefault ( @NotNull String name, @NotNull T defaultValue ) {

        if ( contains ( name ) ) {
            return map.get ( name );
        } else {
            return defaultValue;
        }
    }

    public @NotNull T getAtIndex ( int index ) {
        return list.get ( index );
    }

    public int indexOf ( @NotNull String name ) {

        for ( int i = 0; i < list.size(); i++ ) {
            if ( list.get(i).name().equals ( name ) ) {
                return i;
            }
        }
        throw inexistentNameException ( name );
    }


    // Collections

    public Stream<T> stream ( boolean sortByName ) {

        if ( sortByName ) {
            return list.stream().sorted ( Comparator.comparing ( T::name ) );
        } else {
            return list.stream();
        }
    }

    public void forEach ( Consumer<? super T> consumer ) {
        list.forEach ( consumer );
    }

    public void forEachReversed ( Consumer<? super T> consumer ) {
        for ( int i = list.size() - 1; i >= 0; i-- ) {
            consumer.accept ( list.get ( i ) );
        }
    }

    /*
    public @NotNull List<T> listSortedByName() {

        return list
            .stream()
            .sorted ( Comparator.comparing ( T::name ) )
            .toList();
    }
    */


    // Names

    public @NotNull Stream<String> nameStream ( boolean sortByName ) {

        Stream<String> stream = map.keySet().stream();
        if ( sortByName ) {
            return stream.sorted();
        } else {
            return stream;
        }
    }

    public @NotNull Set<String> names() {
        return Collections.unmodifiableSet ( map.keySet() );
    }

    public @NotNull List<String> sortedNames() {
        return nameStream ( true ).toList();
    }

    public @NotNull String sortedNamesAsString() {
        return sortedNamesAsString ( ", " );
    }

    public @NotNull String sortedNamesAsString ( @NotNull String separator ) {
        return String.join ( separator, sortedNames() );
    }


    protected IllegalArgumentException inexistentNameException ( @NotNull String name ) {
        return new IllegalArgumentException ( "Object '" + name +
            "' doesn't exist. The following objects exist: " + sortedNamesAsString() );
    }


    @Override
    public @NotNull String toString() {
        return map.toString();
    }
}
