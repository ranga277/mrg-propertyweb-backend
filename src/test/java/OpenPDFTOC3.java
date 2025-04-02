import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import com.lowagie.text.pdf.draw.DottedLineSeparator;
import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;

public class OpenPDFTOC3 {

    public static void main(String[] args) {
        String pdfPath = "D:/spk/table_of_contents.pdf";

        try {
            // First pass: Create the content and collect TOC entries
            Document document = new Document();
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            PdfWriter writer = PdfWriter.getInstance(document, baos);
            document.open();

            // Store TOC entries
            List<TocEntry> tocEntries = new ArrayList<>();

            // Create cover page (first page)
            Paragraph title = new Paragraph("Document Title", new Font(Font.HELVETICA, 24, Font.BOLD));
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);
            
            Paragraph subtitle = new Paragraph("Your Name\nDate: April 2025", new Font(Font.HELVETICA, 14));
            subtitle.setAlignment(Element.ALIGN_CENTER);
            subtitle.setSpacingBefore(50);
            document.add(subtitle);
            
            // Move to second page for TOC
            document.newPage();
            
            // Add TOC header on second page (placeholder)
            document.add(new Paragraph("Table of Contents", new Font(Font.HELVETICA, 16, Font.BOLD)));
            document.add(Chunk.NEWLINE);
            document.add(Chunk.NEWLINE);
            
            // Remember TOC page number
            int tocPageNumber = writer.getPageNumber();
            
            // Move to third page for content
            document.newPage();

            // Add content and record TOC entries
            addSection(document, writer, tocEntries, "Introduction");
            addSection(document, writer, tocEntries, "Chapter 1: Getting Started");
            addSection(document, writer, tocEntries, "Chapter 2: Advanced Topics");
            addSection(document, writer, tocEntries, "Conclusion");

            document.close();

            // Second pass: Create a new PDF with TOC inserted on second page
            PdfReader reader = new PdfReader(baos.toByteArray());
            PdfStamper stamper = new PdfStamper(reader, new FileOutputStream(pdfPath));
            
            // Add TOC to second page
            PdfContentByte cb = stamper.getOverContent(tocPageNumber);
            ColumnText ct = new ColumnText(cb);
            ct.setSimpleColumn(30, 30, document.right() - 30, document.top() - 50);
            
            for (TocEntry entry : tocEntries) {
                // Create TOC entry with manual spacing
                Paragraph p = new Paragraph();
                p.add(new Chunk(entry.title + " "));
                
                // Add dotted line
                DottedLineSeparator dls = new DottedLineSeparator();
                dls.setPercentage(70); // Adjust as needed for line length
                dls.setGap(3f);
                p.add(new Chunk(dls));
                
                // Add page number with some spacing
                p.add(new Chunk(" " + entry.pageNumber, new Font(Font.HELVETICA, 12, Font.BOLD)));
                
                ct.addElement(p);
                ct.addElement(Chunk.NEWLINE);
            }
            
            ct.go();
            stamper.close();
            reader.close();
            
            System.out.println("PDF with Table of Contents created: " + pdfPath);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Method to add sections and record TOC entries
    private static void addSection(Document document, PdfWriter writer, List<TocEntry> tocEntries, String title) throws DocumentException {
        document.add(new Paragraph(title, new Font(Font.HELVETICA, 14, Font.BOLD)));
        document.add(new Paragraph("Content of " + title + " goes here...\n\n"));

        // Record title and page number
        tocEntries.add(new TocEntry(title, writer.getPageNumber()));
        
        document.newPage(); // Move to next page for next section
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