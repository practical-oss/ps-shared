package dev.ps.shared.basics.utilities.namedobject;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;

import java.util.Arrays;
import java.util.List;

public interface NamedObjectWithOptionalNamespace extends NamedObject {

    static final char NAMESPACE_SEPARATOR = '.';
    static final @NotNull String DOUBLE_NAMESPACE_SEPARATOR = "..";
    static final @NotNull String NAMESPACE_SEPARATOR_PATTERN = "\\.";

    public static void checkName ( @NotNull String name ) throws IllegalArgumentException {

        if ( name.isEmpty() ) {
            throw new IllegalArgumentException (
                "Invalid name. A name cannot be empty." );
        }

        if ( name.charAt ( 0 ) == NAMESPACE_SEPARATOR ) {
            throw new IllegalArgumentException ( "Invalid name '" + name +
                "'. A name cannot start with '" + NAMESPACE_SEPARATOR + "'." );
        }

        if ( name.charAt ( name.length() - 1 ) == NAMESPACE_SEPARATOR ) {
            throw new IllegalArgumentException ( "Invalid name '" + name +
                "'. A name cannot end with '" + NAMESPACE_SEPARATOR + "'." );
        }

        if ( name.contains ( DOUBLE_NAMESPACE_SEPARATOR ) ) {
            throw new IllegalArgumentException ( "Invalid name '" + name +
                "'. A name cannot contain '" + DOUBLE_NAMESPACE_SEPARATOR + "'." );
        }
    }

    default @NotNull String localName() {
        int separatorIndex = separatorIndex();
        return separatorIndex == -1 ? name() : name().substring ( separatorIndex + 1 );
    }

    default boolean hasNamespace() {
        return separatorIndex() != -1;
    }

    default @Nullable String namespace() {
        int separatorIndex = separatorIndex();
        return separatorIndex == -1 ? null : name().substring ( 0, separatorIndex );
    }

    default @NotNull List<@NotNull String> nameElements() {
        return split ( name() );
    }

    default @Nullable List<@NotNull String> namespaceElements() {
        String namespace = namespace();
        return namespace != null ? split ( namespace ) : null;
    }

    private int separatorIndex() {
        return name().lastIndexOf ( NAMESPACE_SEPARATOR );
    }

    private @NotNull List<@NotNull String> split ( @NotNull String string ) {
        return Arrays.asList ( string.split ( NAMESPACE_SEPARATOR_PATTERN ) );
    }
}
