package dev.ps.shared.text.ioresource;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;

import java.nio.file.Path;

/* TODO?
public interface IOResource<T> {
    @Nullable T resource();
 */

// TODO abstract calls with name and resource fields?
public interface IOResource {

    @NotNull String name();

    default @NotNull String displayName() {
        return name();
    }

    @Nullable Object resource();

    default @Nullable Path resourceAsFilePath() {
        return null;
    }

    default boolean isFileResource() {
        return resourceAsFilePath() != null;
    }
}
