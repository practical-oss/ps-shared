package dev.ps.shared.text.inspection.message;

import dev.ps.shared.basics.utilities.string.StringLineBreakUtil;
import dev.ps.shared.text.ioresource.reader.StringReaderResource;
import dev.ps.shared.text.range.TextPositionImpl;
import org.junit.jupiter.api.Test;

class TextInspectionMessageUtilTest {

    @Test
    void messageToPrettyString () {

        TextPositionImpl rootPosition = new TextPositionImpl (
            new StringReaderResource ( "1234" ), 1, 3, '3', null );
        TextInspectionError error = new TextInspectionError (
            "Error message 1", "ID1", rootPosition );
        // TODO messageToFormString() produces trailing spaces at each line
        String expected = """
            Label      Error
            Message    Error message 1
            Text       1234
                         ^
            Position   Line 1, column 3
            Resource   String
            Message id ID1
            """;
        // assertEquals ( expected, toLF ( TextInspectionMessageUtil.messageToFormString ( error ) ) );
        // assertEquals ( "", TextInspectionMessageUtil.messageToFormString ( error ) );

        TextPositionImpl childPosition = new TextPositionImpl (
            new StringReaderResource ( "abcd" ), 1, 1, 'a', rootPosition );
        TextPositionImpl childChildPosition = new TextPositionImpl (
            new StringReaderResource ( "ABCD" ), 1, 4, 'D', childPosition );
        error = new TextInspectionError ( "Error message 2", "ID2", childChildPosition );
        // assertEquals ( "", TextInspectionMessageUtil.messageToFormString ( error ) );
    }

    private static String toLF ( String string ) {
        return StringLineBreakUtil.replaceWindowsLineBreaksWithUnixNewLines ( string );
    }
}
