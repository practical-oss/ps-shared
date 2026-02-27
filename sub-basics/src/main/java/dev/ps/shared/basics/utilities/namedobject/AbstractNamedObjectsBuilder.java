package dev.ps.shared.basics.utilities.namedobject;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;

import java.util.*;

public abstract class AbstractNamedObjectsBuilder<M,R,T extends NamedObject>
    extends AbstractNamedObjects<T> {


    protected @NotNull M methodResultObject = null;


    public AbstractNamedObjectsBuilder() {
        super ( new ArrayList<>(), new HashMap<>() );
    }


    // Append

    public @NotNull M append ( @NotNull T t ) {

        String name = t.name();
        if ( map.containsKey ( name ) ) {
            throw new IllegalArgumentException ( "An object with name '" + name + "' already exists." );
        }
        list.add ( t );
        map.put ( name, t );
        return methodResultObject;
    }

    public @NotNull M appendIfNotContained ( @NotNull T t ) {

        if ( ! map.containsKey ( t.name() ) ) {
            append ( t );
        }
        return methodResultObject;
    }

    public @NotNull M appendOrReplace ( @NotNull T t ) {

        if ( ! map.containsKey ( t.name() ) ) {
            append ( t );
        } else {
            replace ( t );
        }
        return methodResultObject;
    }

    public @NotNull M append (
        @NotNull T t,
        @NotNull DuplicateKeyPolicy duplicateKeyPolicy ) {

        return switch ( duplicateKeyPolicy ) {
            case ERROR -> append ( t );
            case OVERWRITE -> appendOrReplace ( t );
            case IGNORE -> appendIfNotContained ( t );
        };
    }


    // AppendAll

    public @NotNull M appendAll ( @NotNull Iterable<? extends T> iterable ) {

        for ( T t : iterable ) {
            append ( t );
        }
        return methodResultObject;
    }

    public @NotNull M appendAll (
        @NotNull Iterable<? extends T> iterable,
        @NotNull DuplicateKeyPolicy duplicateKeyPolicy ) {

        for ( T t : iterable ) {
            append ( t, duplicateKeyPolicy );
        }
        return methodResultObject;
    }


    // Remove

    public @NotNull M remove ( @NotNull String name ) {

        checkExists ( name );

        list.remove ( indexOf ( name ) );
        map.remove ( name );

        return methodResultObject;
    }

    public @NotNull M removeIfContained ( @NotNull String name ) {

        if ( contains ( name ) ) {
            remove ( name );
        }
        return methodResultObject;
    }


    // Replace

    public @NotNull M replace ( @NotNull String name, @NotNull T t ) {

        checkExists ( name );

        int index = indexOf ( name );
        remove ( name );
        list.add ( index, t );
        map.put ( t.name(), t );

        return methodResultObject;
    }

    public @NotNull M replaceIfContained ( @NotNull String name, @NotNull T t ) {

        if ( contains ( name ) ) {
            replace ( name, t );
        }
        return methodResultObject;
    }

    public @NotNull M replace ( @NotNull T t ) {
        return replace ( t.name(), t );
    }

    public @NotNull M replaceIfContained ( @NotNull T t ) {
        return replaceIfContained ( t.name(), t );
    }


    private void checkExists ( @NotNull String name ) {
        if ( ! map.containsKey ( name ) ) {
            throw inexistentNameException ( name );
        }
    }


    public @NotNull R build() {

        @Nullable R result = buildOrNull();
        if ( result != null ) {
            return result;
        } else {
            throw new RuntimeException ( "No objects have been appended. The list is empty." );
        }
    }

    public abstract @Nullable R buildOrNull();
}
