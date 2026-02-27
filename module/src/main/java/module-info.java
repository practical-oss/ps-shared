module dev.ps.shared {

    requires java.logging;
    requires java.desktop; // needed for pp-gui

    exports dev.ps.shared.basics.annotations;
    exports dev.ps.shared.basics.utilities;
    exports dev.ps.shared.basics.utilities.character;
    exports dev.ps.shared.basics.utilities.directory;
    exports dev.ps.shared.basics.utilities.documentation;
    exports dev.ps.shared.basics.utilities.file;
    exports dev.ps.shared.basics.utilities.json;
    exports dev.ps.shared.basics.utilities.namedobject;
    exports dev.ps.shared.basics.utilities.networking.socket;
    exports dev.ps.shared.basics.utilities.os;
    exports dev.ps.shared.basics.utilities.os.process;
    exports dev.ps.shared.basics.utilities.string;

    exports dev.ps.shared.gui;

    exports dev.ps.shared.scriptingbase.env;

    exports dev.ps.shared.text.ansi;
    exports dev.ps.shared.text.inspection;
    exports dev.ps.shared.text.inspection.handler;
    exports dev.ps.shared.text.inspection.message;
    exports dev.ps.shared.text.ioresource;
    exports dev.ps.shared.text.ioresource.reader;
    exports dev.ps.shared.text.ioresource.writer;
    exports dev.ps.shared.text.range;
    exports dev.ps.shared.text.reader;
    exports dev.ps.shared.text.reader.stack;
    exports dev.ps.shared.text.reader.util;
    exports dev.ps.shared.text.table.data;
    exports dev.ps.shared.text.table.data.impls;
    exports dev.ps.shared.text.table.writer.pretty;
    exports dev.ps.shared.text.table.writer.pretty.config;
    exports dev.ps.shared.text.table.writer.pretty.utilities;
    exports dev.ps.shared.text.unicode;
    exports dev.ps.shared.text.unicode.reader;
    exports dev.ps.shared.text.utilities.html;
    exports dev.ps.shared.text.utilities.json;
    exports dev.ps.shared.text.utilities.file;
    exports dev.ps.shared.text.utilities.text;
    exports dev.ps.shared.text.writer;
}
