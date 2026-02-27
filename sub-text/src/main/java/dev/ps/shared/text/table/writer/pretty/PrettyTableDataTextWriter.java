package dev.ps.shared.text.table.writer.pretty;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.text.table.data.TableDataProvider;
import dev.ps.shared.text.table.writer.pretty.config.PrettyTableDataTextWriterConfig;

import java.io.IOException;
import java.io.Writer;

public interface PrettyTableDataTextWriter<ROW, CELL> {

    void write (
        @NotNull TableDataProvider<ROW, CELL> data,
        @NotNull Writer writer,
        @NotNull PrettyTableDataTextWriterConfig<CELL> config ) throws IOException;
}
