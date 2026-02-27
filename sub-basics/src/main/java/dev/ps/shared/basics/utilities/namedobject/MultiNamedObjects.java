package dev.ps.shared.basics.utilities.namedobject;

import dev.ps.shared.basics.annotations.NotNull;

import java.util.*;

public class MultiNamedObjects<T extends MultiNamedObject>
    extends AbstractNamedObjects<T> {


    protected MultiNamedObjects (
        @NotNull List<T> list,
        @NotNull Map<String, T> allNamesMap ) {

        super ( list, allNamesMap );

        if ( list.isEmpty() ) {
            throw new IllegalArgumentException ( "List cannot be empty." );
        }
    }

    public MultiNamedObjects ( @NotNull List<T> list ) {
        this ( list, createAllNamesMap ( list ) );
    }

    /*
    public MultiNamedObjects ( @NotNull T... ts ) {
        this ( List.of ( ts ) );
    }
     */


    private static <T extends MultiNamedObject> @NotNull Map<String, T> createAllNamesMap (
        @NotNull List<T> list ) {

        Map<String, T> allNamesMap = new HashMap<>();
        for ( T t : list ) {
            for ( String name : t.names () ) {
                if ( ! allNamesMap.containsKey ( name ) ) {
                    allNamesMap.put ( name, t );
                } else {
                    throw new IllegalArgumentException ( "An object with name or alternative name '" + name + "' already exists." );
                }
            }
        }
        return allNamesMap;
    }
}
