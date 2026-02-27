package dev.ps.shared.basics.utilities.file;

import dev.ps.shared.basics.annotations.NotNull;

import java.io.IOException;
import java.nio.file.Path;

public interface PathConsumer {

    void consume ( @NotNull Path file ) throws IOException;
}
