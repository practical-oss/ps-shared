package dev.ps.shared.text.utilities.file;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;
import dev.ps.shared.basics.utilities.string.StringReplacer;

import java.io.IOException;
import java.nio.file.Path;

public class TextFileReplacer {

    public static @Nullable String replaceAll (
        @NotNull Path file,
        @NotNull String toReplace,
        @NotNull String replaceBy,
        @Nullable Integer expectedReplaceCount ) throws IOException {

        @Nullable String text = TextFileReaderUtil.readAllFromUTF8File ( file );
        if ( text == null ) return null;

        String newText = StringReplacer.replaceAll ( text, toReplace, replaceBy, expectedReplaceCount );
        TextFileWriterUtil.writeStringToUTF8File ( newText, file, true );
        return newText;
    }
}
