package dev.ps.shared.basics.utilities.namedobject;

import dev.ps.shared.basics.annotations.NotNull;

public abstract class MultiNamedObjectsBuilder<M,R,T extends MultiNamedObject>
    extends AbstractNamedObjectsBuilder<M,R,T> {

    protected MultiNamedObjectsBuilder() { super(); }


    // Append

    @Override
    public @NotNull M append ( @NotNull T t ) {

        super.append ( t );

        t.forEachAlternativeName ( alternativeName -> {
            if ( map.containsKey ( alternativeName ) ) {
                throw new IllegalArgumentException ( "An object with name '" + alternativeName + "' already exists." );
            }
            map.put ( alternativeName, t );
        });

        return methodResultObject;
    }


    // Remove

    @Override
    public @NotNull M remove ( @NotNull String name ) {

        T t = getOrNull ( name );
        super.remove ( name );
        assert t != null;
        t.forEachAlternativeName ( map::remove );
        return methodResultObject;
    }


    // Replace

    @Override
    public @NotNull M replace ( @NotNull String name, @NotNull T t ) {

        super.replace ( name, t );
        t.forEachAlternativeName ( altName -> map.put ( altName, t ) );
        return methodResultObject;
    }
}
