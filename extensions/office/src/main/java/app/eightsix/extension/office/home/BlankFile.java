package app.eightsix.extension.office.home;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/** The smallest files that Word and Excel can open. */
final class BlankFile {
    private static final String XML = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>";
    private static final String TYPES = "http://schemas.openxmlformats.org/package/2006/content-types";
    private static final String LINKS = "http://schemas.openxmlformats.org/package/2006/relationships";
    private static final String OFFICE = "http://schemas.openxmlformats.org/officeDocument/2006/relationships";
    private static final String WORD = "http://schemas.openxmlformats.org/wordprocessingml/2006/main";
    private static final String SHEET = "http://schemas.openxmlformats.org/spreadsheetml/2006/main";
    private static final String FORMAT = "application/vnd.openxmlformats-officedocument.";

    /** One empty page of A4. */
    static final List<String[]> DOCUMENT = List.of(
            types(type("/word/document.xml", "wordprocessingml.document.main+xml")
                    + type("/word/styles.xml", "wordprocessingml.styles+xml")),
            links("_rels/.rels", link(1, "officeDocument", "word/document.xml")),
            links("word/_rels/document.xml.rels", link(1, "styles", "styles.xml")),
            part("word/document.xml", "<w:document xmlns:w=\"" + WORD + "\"><w:body><w:p/><w:sectPr>"
                    + "<w:pgSz w:w=\"11906\" w:h=\"16838\"/>"
                    + "<w:pgMar w:top=\"1440\" w:right=\"1440\" w:bottom=\"1440\" w:left=\"1440\" w:header=\"720\""
                    + " w:footer=\"720\" w:gutter=\"0\"/></w:sectPr></w:body></w:document>"),
            part("word/styles.xml", "<w:styles xmlns:w=\"" + WORD + "\"><w:docDefaults><w:rPrDefault><w:rPr>"
                    + "<w:rFonts w:ascii=\"Arial\" w:hAnsi=\"Arial\" w:eastAsia=\"Arial\" w:cs=\"Arial\"/>"
                    + "<w:sz w:val=\"22\"/><w:szCs w:val=\"22\"/></w:rPr></w:rPrDefault><w:pPrDefault><w:pPr>"
                    + "<w:spacing w:line=\"276\" w:lineRule=\"auto\"/></w:pPr></w:pPrDefault></w:docDefaults>"
                    + style("Normal", "Normal", 22, 0, "w:default=\"1\"")
                    + style("Title", "Title", 52, 60, "")
                    + style("Heading1", "heading 1", 40, 120, "")
                    + style("Heading2", "heading 2", 32, 120, "")
                    + style("Heading3", "heading 3", 28, 80, "")
                    + "</w:styles>")
    );

    /** One empty sheet. */
    static final List<String[]> SPREADSHEET = List.of(
            types(type("/xl/workbook.xml", "spreadsheetml.sheet.main+xml")
                    + type("/xl/worksheets/sheet1.xml", "spreadsheetml.worksheet+xml")),
            links("_rels/.rels", link(1, "officeDocument", "xl/workbook.xml")),
            links("xl/_rels/workbook.xml.rels", link(1, "worksheet", "worksheets/sheet1.xml")),
            part("xl/workbook.xml", "<workbook xmlns=\"" + SHEET + "\" xmlns:r=\"" + OFFICE + "\"><sheets>"
                    + "<sheet name=\"Sheet1\" sheetId=\"1\" r:id=\"rId1\"/></sheets></workbook>"),
            part("xl/worksheets/sheet1.xml", "<worksheet xmlns=\"" + SHEET + "\"><sheetData/></worksheet>")
    );

    private BlankFile() {
    }

    static void write(FileKind kind, OutputStream output) throws IOException {
        try (ZipOutputStream file = new ZipOutputStream(output)) {
            for (String[] part : kind.parts()) {
                file.putNextEntry(new ZipEntry(part[0]));
                file.write(part[1].getBytes(StandardCharsets.UTF_8));
                file.closeEntry();
            }
        }
    }

    private static String[] part(String path, String content) {
        return new String[]{path, XML + content};
    }

    private static String[] types(String parts) {
        return part("[Content_Types].xml", "<Types xmlns=\"" + TYPES + "\">"
                + "<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>"
                + "<Default Extension=\"xml\" ContentType=\"application/xml\"/>" + parts + "</Types>");
    }

    private static String type(String path, String type) {
        return "<Override PartName=\"" + path + "\" ContentType=\"" + FORMAT + type + "\"/>";
    }

    private static String[] links(String path, String links) {
        return part(path, "<Relationships xmlns=\"" + LINKS + "\">" + links + "</Relationships>");
    }

    private static String link(int id, String type, String target) {
        return "<Relationship Id=\"rId" + id + "\" Type=\"" + OFFICE + "/" + type + "\" Target=\"" + target + "\"/>";
    }

    private static String style(String id, String name, int halfPoints, int spaceAfter, String attributes) {
        return "<w:style w:type=\"paragraph\" w:styleId=\"" + id + "\" " + attributes + "><w:name w:val=\"" + name
                + "\"/>" + (id.equals("Normal") ? "" : "<w:basedOn w:val=\"Normal\"/><w:next w:val=\"Normal\"/>")
                + "<w:qFormat/><w:pPr><w:spacing w:after=\"" + spaceAfter + "\"/></w:pPr><w:rPr><w:sz w:val=\""
                + halfPoints + "\"/><w:szCs w:val=\"" + halfPoints + "\"/></w:rPr></w:style>";
    }
}
