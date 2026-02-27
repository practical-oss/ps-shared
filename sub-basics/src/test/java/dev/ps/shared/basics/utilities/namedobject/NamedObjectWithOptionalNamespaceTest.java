package dev.ps.shared.basics.utilities.namedobject;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class NamedObjectWithOptionalNamespaceTest {

    private record NamedObject ( String name ) implements NamedObjectWithOptionalNamespace {}

    @Test
    void test() {

        // Without namespace
        NamedObjectWithOptionalNamespace object = new NamedObject ( "foo" );
        assertEquals ( "foo", object.name() );
        assertEquals ( "foo", object.localName() );
        assertFalse ( object.hasNamespace() );
        assertNull ( object.namespace() );
        assertEquals ( List.of ( "foo" ), object.nameElements() );
        assertNull ( object.namespaceElements() );


        // With namespace

        object = new NamedObject ( "ns.n" );
        assertEquals ( "ns.n", object.name() );
        assertEquals ( "n", object.localName() );
        assertTrue ( object.hasNamespace() );
        assertEquals ( "ns", object.namespace() );
        assertEquals ( List.of ( "ns", "n" ), object.nameElements() );
        assertEquals ( List.of ( "ns" ), object.namespaceElements() );

        object = new NamedObject ( "path.to.a.name" );
        assertEquals ( "path.to.a.name", object.name() );
        assertEquals ( "name", object.localName() );
        assertTrue ( object.hasNamespace() );
        assertEquals ( "path.to.a", object.namespace() );
        assertEquals ( List.of ( "path", "to", "a", "name" ), object.nameElements() );
        assertEquals ( List.of ( "path", "to", "a" ), object.namespaceElements() );

        // Valid/invalid name
        assertDoesNotThrow ( () -> NamedObjectWithOptionalNamespace.checkName ( "foo" ) );
        assertThrows ( IllegalArgumentException.class, () -> NamedObjectWithOptionalNamespace.checkName ( "" ) );
        assertThrows ( IllegalArgumentException.class, () -> NamedObjectWithOptionalNamespace.checkName ( ".foo" ) );
        assertThrows ( IllegalArgumentException.class, () -> NamedObjectWithOptionalNamespace.checkName ( "foo." ) );
        assertThrows ( IllegalArgumentException.class, () -> NamedObjectWithOptionalNamespace.checkName ( "foo..bar" ) );
    }
}
