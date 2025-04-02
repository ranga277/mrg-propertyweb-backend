
import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import com.lowagie.text.pdf.draw.DottedLineSeparator;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;

public class OpenPDFTOC {

    public static void main(String[] args) {
        String pdfPath = "D:/spk/table_of_contents.pdf";

        try {
            Document document = new Document();
            PdfWriter writer = PdfWriter.getInstance(document, new FileOutputStream(pdfPath));
            document.open();

            // Store TOC entries
            List<TocEntry> tocEntries = new ArrayList<>();

            // Placeholder for TOC page
            document.add(new Paragraph("Table of Contents", new Font(Font.HELVETICA, 16, Font.BOLD)));
            document.add(new Paragraph("\n\n(TOC will be generated here)\n\n"));
            document.newPage();
            insertTableOfContents(writer, document, tocEntries);

            // Add content and record TOC entries
            addSection(document, writer, tocEntries, "Introduction");
            addSection(document, writer, tocEntries, "Chapter 1: Getting Started");
            addSection(document, writer, tocEntries, "Chapter 2: Advanced Topics");
            addSection(document, writer, tocEntries, "Conclusion");

            // Insert the TOC at the beginning
            insertTableOfContents(writer, document, tocEntries);

            document.close();
            System.out.println("PDF with Table of Contents created: " + pdfPath);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Method to add sections and record TOC entries
    private static void addSection(Document document, PdfWriter writer, List<TocEntry> tocEntries, String title) throws DocumentException {
        document.newPage();
        document.add(new Paragraph(title, new Font(Font.HELVETICA, 14, Font.BOLD)));
        document.add(new Paragraph("Content of " + title + " goes here...\n\n"));

        // Record title and page number
        tocEntries.add(new TocEntry(title, writer.getPageNumber()));
    }

    // Method to insert TOC at the beginning
    private static void insertTableOfContents(PdfWriter writer, Document document, List<TocEntry> tocEntries) throws DocumentException {
        PdfContentByte cb = writer.getDirectContent();
        ColumnText ct = new ColumnText(cb);
        ct.setSimpleColumn(document.left(), document.bottom(), document.right(), document.top() - 50);

        ct.addElement(new Paragraph("Table of Contents", new Font(Font.HELVETICA, 16, Font.BOLD)));
        ct.addElement(new Paragraph("\n"));

        for (TocEntry entry : tocEntries) {
            Chunk titleChunk = new Chunk(entry.title, new Font(Font.HELVETICA, 12));
            Chunk pageChunk = new Chunk("  " + entry.pageNumber, new Font(Font.HELVETICA, 12, Font.BOLD));
            Paragraph tocEntry = new Paragraph();
            tocEntry.add(titleChunk);
            tocEntry.add(new Chunk(new DottedLineSeparator())); // Add dots between title and page number
            tocEntry.add(pageChunk);
            ct.addElement(tocEntry);
        }

        ct.go(); // Render TOC

    }

    // Helper class to store TOC entries
    static class TocEntry {

        String title;
        int pageNumber;

        TocEntry(String title, int pageNumber) {
            this.title = title;
            this.pageNumber = pageNumber;
        }
    }
}
