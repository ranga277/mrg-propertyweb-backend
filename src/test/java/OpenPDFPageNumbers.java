
import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import java.io.FileOutputStream;

class PageNumberFooter extends PdfPageEventHelper {

    Font footerFont = new Font(Font.HELVETICA, 10, Font.COURIER);

    @Override
    public void onEndPage(PdfWriter writer, Document document) {

        if (writer.getPageNumber() < 2) {
            PdfContentByte cb = writer.getDirectContent();
            Phrase footer = new Phrase(writer.getPageNumber() + "| Page", footerFont);
            // Set line width
            cb.setLineWidth(0.1f);

            // Move to start point (left) and draw line to end point (right)
            cb.moveTo(document.leftMargin(), document.bottomMargin());  // Start (X, Y)
            cb.lineTo(document.right() - document.leftMargin(), document.bottomMargin());  // End (X, Y)
            // Draw the line
            cb.stroke();
            ColumnText.showTextAligned(cb, Element.ALIGN_RIGHT,
                    footer,
                    document.right(), // Center horizontally
                    document.bottom() - 10, // Position 10 units below bottom
                    0);
        }

    }
}

public class OpenPDFPageNumbers {

    public static void main(String[] args) {
        String pdfPath = "D:/spk/page_number_footer.pdf";

        try {
            Document document = new Document();
            PdfWriter writer = PdfWriter.getInstance(document, new FileOutputStream(pdfPath));

            // Add footer page event
            writer.setPageEvent(new PageNumberFooter());

            document.open();

            // Add sample content
            for (int i = 1; i <= 5; i++) {
                document.add(new Paragraph("Page " + i + " content..."));
                document.newPage(); // Add a new page
            }

            document.close();
            System.out.println("PDF with page numbers created: " + pdfPath);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
