package dev.ps.shared.text.table.data;

import dev.ps.shared.basics.annotations.NotNull;

import java.util.Iterator;

public interface TableRowDataProvider<T> {

    @NotNull Iterator<T> cells();
}
