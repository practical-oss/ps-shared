package dev.ps.shared.text.table.data.impls;

import dev.ps.shared.text.range.TextPositionImpl;
import dev.ps.shared.text.table.data.TableDataColumn;
import dev.ps.shared.text.table.data.TableDataProviderUtilities;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class List_TableDataProviderTest {

    @Test
    void test() {

        List<TextPositionImpl> rows = new ArrayList<> ();
        rows.add ( new TextPositionImpl (
            Path.of ( "foo.txt"), 1, 2, null, null ) );
        rows.add ( new TextPositionImpl (
            Path.of ( "bar.txt"), 11, 22, null, null ) );

        List<TableDataColumn<TextPositionImpl, String>> columns = new ArrayList<>();
        columns.add ( TableDataProviderUtilities.createTableDataColumn (
            "File", (textLocation) -> textLocation.resourceAsFilePath ().toString() ) );
        columns.add ( TableDataProviderUtilities.createTableDataColumn (
            "Line", (textLocation) -> String.valueOf ( textLocation.startLine () ) ) );
        columns.add ( TableDataProviderUtilities.createTableDataColumn (
            "Column", (textLocation) -> String.valueOf ( textLocation.startColumn () ) ) );


        List_TableDataProvider<TextPositionImpl, String> provider = new List_TableDataProvider<> ( rows, columns );
        assertEquals ( "foo.txt, 1, 2 / bar.txt, 11, 22",
            TableDataProviderUtilities.dataToString ( provider, " / ", ", " ) );
    }
}
