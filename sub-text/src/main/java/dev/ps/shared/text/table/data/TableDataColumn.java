package dev.ps.shared.text.table.data;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;

import java.util.function.Function;

public interface TableDataColumn<ROW, CELL> {

    @NotNull Function<ROW, CELL> rowToCellConverter();

    default @Nullable String getHeader() { return null; }

    default @Nullable String getFooter() { return null; }

    default boolean hasHeader() {

        @Nullable String header = getHeader();
        return header != null && ! header.isEmpty();
    }

    default boolean hasFooter() {

        @Nullable String footer = getFooter();
        return footer != null && ! footer.isEmpty();
    }

    default CELL getCellForRow ( ROW row ) { return rowToCellConverter().apply ( row ); }

    // default @NotNull Function<ROW, Object> rowToCellDetailConverter() { return null; }
}
