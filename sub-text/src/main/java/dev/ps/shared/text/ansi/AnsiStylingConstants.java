package dev.ps.shared.text.ansi;

import dev.ps.shared.basics.annotations.NotNull;

public class AnsiStylingConstants {

    public static final @NotNull String BOLD = "\u001B[1m";

    public static final @NotNull String RED = "\u001B[31m";
    public static final @NotNull String GREEN = "\u001B[32m";
    public static final @NotNull String YELLOW = "\u001B[33m";
    public static final @NotNull String BLUE = "\u001B[34m";

    public static final @NotNull String BOLD_RED = "\u001B[1;31m";
    public static final @NotNull String BOLD_GREEN = "\u001B[1;32m";
    public static final @NotNull String BOLD_YELLOW = "\u001B[1;33m";
    public static final @NotNull String BOLD_BLUE = "\u001B[1;34m";

    public static final @NotNull String RESET_STYLE = "\u001B[0m";
}
