package dev.ps.shared.basics.utilities.documentation;

import dev.ps.shared.basics.annotations.Nullable;

import java.util.function.Supplier;

public interface DocumentedObject {

    @Nullable Supplier<SimpleDocumentation> documentationSupplier();

    default @Nullable SimpleDocumentation documentation() {
        var docSupplier = documentationSupplier();
        return docSupplier != null ? docSupplier.get() : null;
    }

    default @Nullable String docTitle() {
        var doc = documentation();
        return doc != null ? doc.title () : null;
    }

    default @Nullable String docDescription() {
        var doc = documentation();
        return doc != null ? doc.description () : null;
    }

    default @Nullable String docExamples() {
        var doc = documentation();
        return doc != null ? doc.examples () : null;
    }
}
