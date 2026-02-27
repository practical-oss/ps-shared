package dev.ps.shared.basics.utilities.namedobject;

import dev.ps.shared.basics.annotations.NotNull;

import java.util.*;

public class NamedObjects<T extends NamedObject> extends AbstractNamedObjects<T> {


    protected NamedObjects (
        @NotNull List<T> list,
        @NotNull Map<String, T> map ) {

        super ( list, map );

        if ( list.isEmpty () ) {
            throw new IllegalArgumentException ( "List must not be empty" );
        }
    }

    public NamedObjects ( @NotNull Map<String, T> map ) {
        this ( map.values().stream().toList(), map );
    }

    public NamedObjects ( @NotNull List<T> list ) {
        this ( list, createMap ( list ) );
    }

    /*
    public NamedObjects ( @NotNull T... ts ) {
        this ( List.of ( ts ) );
    }
     */


    private static <T extends NamedObject> @NotNull Map<String, T> createMap (
        @NotNull List<T> list ) {

        Map<String, T> map = new HashMap<>();
        for ( T t : list ) {
            String name = t.name();
            if ( ! map.containsKey ( name ) ) {
                map.put ( name, t );
            } else {
                throw new IllegalArgumentException ( "An object with name '" + name + "' already exists." );
            }
        }
        return map;
    }
}
