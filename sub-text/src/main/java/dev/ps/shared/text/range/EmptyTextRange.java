package dev.ps.shared.text.range;

import dev.ps.shared.basics.annotations.NotNull;

public interface EmptyTextRange extends TextRange {

    // Override @Nullable -> @NotNull

    @Override
    @NotNull Long startLine();

    @Override
    @NotNull Long startColumn();

    @Override
    @NotNull LineColumn startLineColumn();
}
