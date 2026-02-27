package dev.ps.shared.text.range;

import dev.ps.shared.basics.annotations.NotNull;

public interface ToTextRange extends TextRange {

    // Override @Nullable -> @NotNull

    @Override
    @NotNull Long endLine();

    @Override
    @NotNull Long endColumn();

    @Override
    @NotNull LineColumn endLineColumn();
}
