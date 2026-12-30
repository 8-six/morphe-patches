package app.eightsix.extension.office.home;

import android.graphics.Path;

import java.util.Arrays;
import java.util.List;

/** The files that the app edits on the phone. It sends all other types to Google to convert them. */
enum FileKind {
    DOCUMENT(
            "Documents", "Document.docx",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.template",
            "application/msword",
            "application/vnd.msword",
            "application/vnd.ms-word.document.macroenabled.12",
            "application/vnd.ms-word.template.macroenabled.12"
    ),
    SPREADSHEET(
            "Spreadsheets", "Spreadsheet.xlsx",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.template",
            "application/vnd.ms-excel",
            "application/x-msexcel",
            "application/vnd.ms-excel.sheet.macroenabled.12",
            "application/vnd.ms-excel.template.macroenabled.12",
            "application/vnd.ms-excel.addin.macroenabled.12",
            "text/csv",
            "text/comma-separated-values",
            "text/tsv",
            "text/tab-separated-values"
    );

    final String title;
    final String newFileName;
    /** The first one is the type of a new file. */
    final String[] types;

    FileKind(String title, String newFileName, String... types) {
        this.title = title;
        this.newFileName = newFileName;
        this.types = types;
    }

    /** Returns the kind of the app that contains the extension. */
    static FileKind ofApp() {
        try {
            Class.forName("com.google.android.apps.docs.editors.ritz.RitzActivity");
            return SPREADSHEET;
        } catch (ClassNotFoundException exception) {
            return DOCUMENT;
        }
    }

    boolean accepts(String type) {
        return Arrays.asList(types).contains(type);
    }

    /** The parts of a new file, each as a path and its content. */
    List<String[]> parts() {
        return this == DOCUMENT ? BlankFile.DOCUMENT : BlankFile.SPREADSHEET;
    }

    /** A page with lines, or a page with cells. */
    Path icon() {
        Path path = new Path();
        path.addRoundRect(4, 3, 20, 21, 3, 3, Path.Direction.CW);
        if (this == DOCUMENT) {
            line(path, 8, 8, 16, 8);
            line(path, 8, 12, 16, 12);
            line(path, 8, 16, 13, 16);
        } else {
            line(path, 4, 9, 20, 9);
            line(path, 4, 15, 20, 15);
            line(path, 11, 9, 11, 21);
        }
        return path;
    }

    private static void line(Path path, float startX, float startY, float endX, float endY) {
        path.moveTo(startX, startY);
        path.lineTo(endX, endY);
    }
}
