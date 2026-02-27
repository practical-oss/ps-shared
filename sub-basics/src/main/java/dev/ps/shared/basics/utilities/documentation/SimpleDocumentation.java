package dev.ps.shared.basics.utilities.documentation;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;

import java.util.Objects;

public class SimpleDocumentation {


    final @NotNull String title;
    final @Nullable String description;
    final @Nullable String examples;


    public SimpleDocumentation ( @NotNull String title, @Nullable String description, @Nullable String examples ) {
        Objects.requireNonNull ( title );

        this.title = title;
        this.description = description;
        this.examples = examples;
    }


    public @NotNull String title() { return title; }

    public @Nullable String description() { return description; }

    public @Nullable String examples() { return examples; }


    @Override public @NotNull String toString() { return title; }
}
