import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import com.lowagie.text.pdf.draw.DottedLineSeparator;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;

public class OpenPDFTOCFirstPage {
    public static void main(String[] args) {
        String pdfPath = "D:/spk/table_of_contents_first_page.pdf";

        try {
            Document document = new Document();
            PdfWriter writer = PdfWriter.getInstance(document, new FileOutputStream(pdfPath));

            document.open();

            // Create a blank TOC page (first page)
            PdfPTable tocPlaceholder = createTOCPlaceholder();
            document.add(tocPlaceholder);
            document.newPage();

            // Store TOC entries
            List<TocEntry> tocEntries = new ArrayList<>();

            // Add sections and collect page numbers
            addSection(document, writer, tocEntries, "Introduction");
            addSection(document, writer, tocEntries, "Chapter 1: Getting Started");
            addSection(document, writer, tocEntries, "Chapter 2: Advanced Topics");
            addSection(document, writer, tocEntries, "Conclusion");

            // Now go back and insert the TOC on the first page
            insertTableOfContents(writer, tocEntries);

            document.close();
            System.out.println("PDF with TOC on the first page created: " + pdfPath);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Creates a placeholder for TOC on the first page
    private static PdfPTable createTOCPlaceholder() {
        PdfPTable table = new PdfPTable(1);
        table.setWidthPercentage(100);
        table.addCell(new PdfPCell(new Paragraph("Table of Contents (Will be generated here)", new Font(Font.HELVETICA, 16, Font.BOLD))));
        return table;
    }

    // Method to add sections and record TOC entries
    private static void addSection(Document document, PdfWriter writer, List<TocEntry> tocEntries, String title) throws DocumentException {
        document.newPage();
        document.add(new Paragraph(title, new Font(Font.HELVETICA, 14, Font.BOLD)));
        document.add(new Paragraph("Content of " + title + " goes here...\n\n"));

        // Store section title and page number
        tocEntries.add(new TocEntry(title, writer.getPageNumber()));
    }

    // Inserts the TOC at the first page after all content is added
    private static void insertTableOfContents(PdfWriter writer, List<TocEntry> tocEntries) throws DocumentException {
        PdfContentByte cb = writer.getDirectContent();
        PdfTemplate template = cb.createTemplate(595, 842);  // Standard A4 size (width x height)
        ColumnText ct = new ColumnText(template);
        ct.setSimpleColumn(50, 750, 550, 820);  // Define column for TOC

        ct.addElement(new Paragraph("Table of Contents", new Font(Font.HELVETICA, 16, Font.BOLD)));
        ct.addElement(new Paragraph("\n"));

        for (TocEntry entry : tocEntries) {
            Chunk titleChunk = new Chunk(entry.title, new Font(Font.HELVETICA, 12));
            Chunk pageChunk = new Chunk("  " + entry.pageNumber, new Font(Font.HELVETICA, 12, Font.BOLD));
            Paragraph tocEntry = new Paragraph();
            tocEntry.add(titleChunk);
            tocEntry.add(new Chunk(new DottedLineSeparator())); // Dots between title and page number
            tocEntry.add(pageChunk);
            ct.addElement(tocEntry);
        }

        ct.go(); // Render TOC
        cb.addTemplate(template, 0, 0); // Position TOC at the first page
        
        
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
