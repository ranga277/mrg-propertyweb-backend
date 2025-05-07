package com.mrg.propertyweb.util;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.List;
import com.lowagie.text.ListItem;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.ColumnText;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfPageEventHelper;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.PdfStamper;
import com.lowagie.text.pdf.PdfWriter;
import com.lowagie.text.pdf.draw.DottedLineSeparator;
import com.mrg.propertyweb.dataobject.DOApartmentProject;
import com.mrg.propertyweb.dataobject.DOApartmentUnit;
import com.mrg.propertyweb.dataobject.DOHouse;
import com.mrg.propertyweb.dataobject.DOInventoryItem;
import com.mrg.propertyweb.dataobject.DOLand;
import com.mrg.propertyweb.dataobject.DOWorkflow;
import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.exceptions.InvalidInputException;
import java.awt.Color;
import java.io.*;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class PDFCreator extends PdfPageEventHelper {

    Font FONT_BOLD_UNDERLINE_14 = FontFactory.getFont(FontFactory.TIMES, 14, Font.BOLD | Font.UNDERLINE);
    Font FONT_BOLD_20_C1 = FontFactory.getFont(FontFactory.TIMES_BOLD, 20, new Color(17, 37, 120));
    Font FONT_BOLD_14_C1 = FontFactory.getFont(FontFactory.TIMES_BOLD, 14, new Color(17, 37, 120));
    Font FONT_BOLD_16 = FontFactory.getFont(FontFactory.TIMES_BOLD, 16);
    Font FONT_13 = FontFactory.getFont(FontFactory.TIMES, 13);
    Font FONT_12 = FontFactory.getFont(FontFactory.TIMES, 12);
    Font FONT_14 = FontFactory.getFont(FontFactory.TIMES, 14);
    Font FONT_BOLD_13 = FontFactory.getFont(FontFactory.TIMES_BOLD, 13);
    Font FONT_BOLD_BLUE_16 = FontFactory.getFont(FontFactory.TIMES_BOLD, 16, Color.BLUE);
    Font FONT_BOLD_12 = FontFactory.getFont(FontFactory.TIMES_BOLD, 12);
    Font FONT_11 = FontFactory.getFont(FontFactory.TIMES, 11);

    @Override
    public void onEndPage(PdfWriter writer, Document document) {

        if (writer.getPageNumber() > 2) {
            PdfContentByte cb = writer.getDirectContent();
            Phrase footer = new Phrase(writer.getPageNumber() + " | Page", FONT_11);
            // Set line width
            cb.setLineWidth(0.01f);

            // Move to start point (left) and draw line to end point (right)
            cb.moveTo(document.leftMargin(), document.bottomMargin());
            cb.lineTo(document.right(), document.bottomMargin());
            // Draw the line
            cb.stroke();
            ColumnText.showTextAligned(cb, Element.ALIGN_RIGHT,
                    footer,
                    document.right(),
                    document.bottom() - 12,
                    0);
        }
    }

    private void addLogo(Document document, int alignment, float fitWidth, float fitHeight) throws IOException {
        File imageLogoFile = new File(DataUtil.MEDIA_BASE_PATH + "/resources/logo.jpg");
        byte[] imageLogoData = Files.readAllBytes(imageLogoFile.toPath());
        Image imageLogo = Image.getInstance(imageLogoData);
        imageLogo.scaleToFit(fitWidth, fitHeight);
        imageLogo.setAlignment(alignment);
        document.add(imageLogo);
    }

    static class TocEntry {

        String title;
        int pageNumber;

        TocEntry(String title, int pageNumber) {
            this.title = title;
            this.pageNumber = pageNumber;
        }
    }

    private static void addSection(Document document, PdfWriter writer, java.util.List<TocEntry> tocEntries, String title) throws DocumentException {
        // Record title and page number
        tocEntries.add(new TocEntry(title, writer.getPageNumber()));
    }

    public String houseReport(String reportId, DOHouse house, ArrayList<DOWorkflow> workflowList) throws CustomException {

        String outpuPath = DataUtil.MEDIA_BASE_PATH + "/reports/" + reportId + ".pdf";
        try {

            if (reportId == null) {
                throw new InvalidInputException("Invalid input reportId data");
            }
            if (reportId.isEmpty()) {
                throw new InvalidInputException("Invalid input reportId data");
            }
            if (house == null) {
                throw new InvalidInputException("Invalid input house data");
            }
            if (workflowList == null) {
                throw new InvalidInputException("Invalid input workflow data");
            }

            Document document = new Document(PageSize.A4, 75.84f, 50.0f, 50.0f, 50.0f);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            PdfWriter writer = PdfWriter.getInstance(document, baos);
            document.open();

            // Add footer page event
            writer.setPageEvent(new PDFCreator());
            document.open();

            // Store TOC entries
            java.util.List<TocEntry> tocEntries = new ArrayList<>();

            // System.out.println("------------------------Home page Start---------------------------------------------");
            addLogo(document, Image.ALIGN_CENTER, 209.28f, 56.64f);//85.44,312.96
            String divisionType = house.getRentOrSell().equals("RENT") ? "Rental Division" : "Sale Division";

            // Title 
            Paragraph titleP1 = new Paragraph(divisionType.toUpperCase(), FONT_BOLD_20_C1);
            titleP1.setAlignment(Element.ALIGN_CENTER);
            document.add(titleP1);

            // Sub Title 
            Paragraph title2P1 = new Paragraph("CONDITION REPORT AND SCHEDULE OF \nINVENTORY FOR " + house.getPropertyId(), FONT_BOLD_14_C1);
            title2P1.setAlignment(Element.ALIGN_CENTER);
            document.add(title2P1);

            //load Preview Image
            if (house.getPreviewImageUrl() != null && house.getPreviewImageUrl().length() > 36) {
                String mediaId = house.getPreviewImageUrl().substring(house.getPreviewImageUrl().length() - 36);
                File filePath = new File(DataUtil.MEDIA_BASE_PATH + "/" + mediaId);
                if (filePath.isDirectory()) {
                    File[] files = filePath.listFiles();
                    if (files.length > 0) {
                        File imageFile = files[0];
                        File previewImageFile = FileUtil.createPreviewImage(imageFile, mediaId);
                        byte[] imageData = Files.readAllBytes(previewImageFile.toPath());
                        Image image = Image.getInstance(imageData);
                        image.scaleToFit(435, 435); // Width x Height
                        image.setAlignment(Image.ALIGN_CENTER);
                        document.add(image);
                    }
                }
            }

            // Address
            String addressStr = InputValidatorUtil.fillDefaultPropertyValues(house.getAddressAssessmentNo()) + ", " + InputValidatorUtil.fillDefaultPropertyValues(house.getAddressStreetName()) + ", " + InputValidatorUtil.fillDefaultPropertyValues(house.getAddressTown()) + "";
            Paragraph address = new Paragraph("ADDRESS: \n" + addressStr, FONT_BOLD_16);
            address.setAlignment(Element.ALIGN_CENTER);
            address.setSpacingBefore(10);
            document.add(address);

            String checkInPerson = "";
            String checkOutPerson = "";
            long checkInTime = 0;
            long checkOutTime = 0;
            com.google.gson.JsonArray inventoryItems = null;
            com.google.gson.JsonObject lastPaidBills = null;
            for (DOWorkflow dOWorkflow : workflowList) {
                if (dOWorkflow.getName().equals("INVENTORY")) {
                    com.google.gson.JsonObject data = dOWorkflow.getData();
                    if (data != null) {
                        checkInPerson = data.get("checkInPerson").getAsString();
                        checkOutPerson = data.get("checkOutPerson").getAsString();
                        checkInTime = data.get("checkInTime").getAsLong();
                        checkOutTime = data.get("checkOutTime").getAsLong();
                        inventoryItems = data.getAsJsonArray("inventoryItems");
                        lastPaidBills = data.getAsJsonObject("lastPaidBills");
                    }
                    break;
                }
            }

            if (inventoryItems == null) {
                inventoryItems = new JsonArray();
            }

            Font contentFont = FontFactory.getFont(FontFactory.TIMES, 14);
            Paragraph content = new Paragraph("Date of Check-In                     :           " + DateTimeUtil.formatDate(checkInTime), contentFont);
            content.add("\n\nCheck-In by                             :           " + checkInPerson);
            content.add("\n\nDate of Check-Out                  :           " + DateTimeUtil.formatDate(checkOutTime));
            content.add("\n\nCheck-Out by                          :           " + checkOutPerson);
            content.setSpacingBefore(20f);
            document.add(content);

            // System.out.println("------------------------Home page End---------------------------------------------");
            // Insert a page break
            document.newPage();

            //Insert a Logo
            addLogo(document, Image.ALIGN_RIGHT, 209.28f, 56.64f);

            document.add(new Paragraph("Safetynet (Private) Limited - " + divisionType, FONT_BOLD_UNDERLINE_14));

            // Dear Landlord,
            Paragraph page2Dear = new Paragraph("Dear Landlord,", FONT_13);
            page2Dear.setSpacingBefore(20f);
            document.add(page2Dear);

            Chunk chunk1 = new Chunk("Please find enclosed the report produced by Safetynet (Private) Limited. Also carefully read the ");
            chunk1.setFont(FONT_13);
            Chunk chunk2 = new Chunk("Important Information for the Landlord and Tenant,");
            chunk2.setFont(FONT_BOLD_13);
            Chunk chunk3 = new Chunk(" included in this report.");
            chunk3.setFont(FONT_13);

            Phrase phrase1 = new Phrase();
            phrase1.add(chunk1);
            phrase1.add(chunk2);
            phrase1.add(chunk3);
            Paragraph page2Paragraph1 = new Paragraph();
            page2Paragraph1.add(phrase1);
            page2Paragraph1.setSpacingBefore(25f);
            page2Paragraph1.setLeading(30f);
            page2Paragraph1.setAlignment(Element.ALIGN_JUSTIFIED);
            document.add(page2Paragraph1);

            // page2 Paragraph 2,
            Paragraph page2Paragraph2 = new Paragraph("Should you have any questions or queries or require further clarification about any items/ comments noted in the report, please do not hesitate to contact us directly on 0777410444 or email rentals@bimsara.com.", FONT_13);
            page2Paragraph2.setSpacingBefore(25f);
            page2Paragraph2.setLeading(30f);
            page2Paragraph2.setAlignment(Element.ALIGN_JUSTIFIED);
            document.add(page2Paragraph2);

            // Yours faithfully,
            Paragraph page2Paragraph3 = new Paragraph("Yours faithfully,", FONT_13);
            //page2Paragraph3.setSpacingBefore(30f);
            document.add(page2Paragraph3);

            // SAFETYNET (PRIVATE) LIMITED
            Paragraph page2Paragraph4 = new Paragraph("SAFETYNET (PRIVATE) LIMITED", FONT_BOLD_13);
            page2Paragraph4.setSpacingBefore(30f);
            document.add(page2Paragraph4);

            // Sandumini Wanigasinghe, 
            Paragraph page2Paragraph5 = new Paragraph("Sandumini Wanigasinghe,", FONT_13);
            page2Paragraph5.setSpacingBefore(50f);
            document.add(page2Paragraph5);

            Paragraph page2Paragraph6 = new Paragraph(divisionType, FONT_13);
            page2Paragraph6.setSpacingBefore(30f);
            document.add(page2Paragraph6);

            File imageContactFile = new File(DataUtil.MEDIA_BASE_PATH + "/resources/contact_info.jpg");
            byte[] imageContactFileData = Files.readAllBytes(imageContactFile.toPath());
            Image imageContact = Image.getInstance(imageContactFileData);
            imageContact.scaleToFit(500.0f, 97.0f);
            imageContact.setAbsolutePosition(document.leftMargin(), document.bottomMargin());
            document.add(imageContact);

            // Remember TOC page number
            int tocPageNumber = writer.getPageNumber();

            document.newPage();

            // Create the Table of Contents title
            Paragraph page3Paragraph1 = new Paragraph("TABLE OF CONTENTS", FONT_BOLD_16);
            page3Paragraph1.setSpacingAfter(50);
            page3Paragraph1.setAlignment(Element.ALIGN_CENTER);
            document.add(page3Paragraph1);

            document.newPage();
            addSection(document, writer, tocEntries, "Important Information for the Landlord and Tenant");

            //Insert a Logo
            addLogo(document, Image.ALIGN_RIGHT, 209.28f, 56.64f);

            document.add(new Paragraph("Important Information for the Landlord and Tenant", FONT_BOLD_BLUE_16));

            // page2 Paragraph 2,
            Paragraph page4Paragraph2 = new Paragraph("The enclosed report has been compiled by Safetynet (Private) Limited. Should you have any questions or queries related to the information within this report, please do not hesitate to contact Safetynet (Private) Limited directly on 0777410444 or by emailing rentals@bimsara.com. Reports produced by Safetynet (Private) Limited includes fair and accurate descriptions of the condition and contents of the property at the time of the appointment.", FONT_13);
            page4Paragraph2.setSpacingBefore(30f);
            page4Paragraph2.setSpacingAfter(30f);
            page4Paragraph2.setLeading(20f);
            page4Paragraph2.setAlignment(Element.ALIGN_JUSTIFIED);
            document.add(page4Paragraph2);

            // Create a numbered list
            List numberedList = new List(List.ORDERED);

            ListItem item1 = new ListItem("Any disagreement with the contents of this report should be notified, by emailing to rentals@bimsara.com, Safetynet (Private) Limited for review no later than 10 working days from completion of the inspection. After this time, it will be deemed that all parties are in agreement as to the content and accuracy of the report. The signatures provided by the tenants are in agreement with the cleaning summary, inventory, meter readings and hand over or hand back of keys.", FONT_12);
            item1.setAlignment(Element.ALIGN_JUSTIFIED);
            item1.setLeading(20f);
            item1.setSpacingAfter(30f);
            numberedList.add(item1);

            ListItem item2 = new ListItem("Our staff members are submitted to an extensive internal training programme; however, they are not experts in fabrics, woods, materials, antiques, plant life, etc. nor are they qualified surveyors. The terminology used to describe the items herein should be used for identification purposes only.", FONT_12);
            item2.setAlignment(Element.ALIGN_JUSTIFIED);
            item2.setLeading(20f);
            numberedList.add(item2);

            String boldText3 = "Items left in the property for use by the tenants ";
            String text3 = "-Should a selection of un-matching items be left in the property (for instance, glasses), they will be counted and noted as such, and like for like replacements during the tenancy will not be deemed tenant cost. Should matching sets be left for the tenant's use, any damages made or items missing at the end of the tenancy will be a cost to the tenants, and a contribution made to replace the item and not the whole set. Safetynet (Private) Limited is not aware of any items have been recently purchased and as such we will only comment on their condition. New is only stated if an item is still within its packaging.";
            ListItem item3 = getNumberedListItem(boldText3, text3);
            numberedList.add(item3);

            String boldText4 = "Items stored in the property ";
            String text4 = "- (in bin bags/ boxes/ cupboards/ closets/ drawers etc) will not be inspected and no detailed comments will be made in the report with regard to their contents; however, a comment will be made to identify the bin bag/box, etc. Should the contents be required to be included in the inventory report, arrangements must be made by the managing party to position items within the rooms required for inspection by Safetynet (Private) Limited staff.";
            ListItem item4 = getNumberedListItem(boldText4, text4);
            numberedList.add(item4);

            String boldText5 = "Fire safety labels ";
            String text5 = "– where they are seen, they will be noted; however, it should not be interpreted to mean that the item complies with current fire safety regulations.";
            ListItem item5 = getNumberedListItem(boldText5, text5);
            numberedList.add(item5);

            String boldText6 = "Furniture and soft furnishings ";
            String text6 = "where physically possible (within the staffs' capability) will be moved and the area behind/beneath inspected. Where items cannot be moved it will be noted in the body of the report that the item was not moved and the area behind/beneath not inspected. However, should any damage be caused due to this test, Safetynet (Private) Limited cannot be held responsible in any way, nor will Safetynet (Private) Limited reimburse any persons for any damage caused to the property. The following items, in most cases, will not be moved by Safetynet (Private) Limited in order to avoid damage being caused to the property, and in the safety interests of our staff.\n"
                    + "\n\n"
                    + "•	Sofas and Armchairs                                                   •  Chest of Drawers\n"
                    + "•	TV’s and TV units                                                       •  Desks\n"
                    + "•	Washing machines, Dryers, Fridges, and Freezers     •  Book cases\n"
                    + "•	Kitchen tables, Dining table                                        •  Display cabinets\n"
                    + "•	Any wall mounted item                                               •  Wardrobes\n"
                    + "•	Iron or heavy wooden outside furniture                      •  Bedside tables\n"
                    + "•	Rugs or mats will be lifted or rolled out in order to check the condition of the flooring beneath them, providing that no obstructing items have been placed on top of the rug or mat.\n"
                    + "\n\n"
                    + "Although the above items have been outlined, whether or not we are able to move furniture it at the discretion of our staff, it depends on the type of furniture and our staff capability to safely move the items, without causing damage to the item, the area around it, or the staff concerned. Linen should be freshly washed and thoroughly dried for both check in and"
                    + " \n"
                    + "check out and should be left in the relevant rooms for inspection. Please be aware that if beds are made up, the linen for the bed will be stripped and inspected but the bed will not be returned to a made-up state, therefore were commend that the linen is left folded in the relevant room where it will be refolded once inspected. Items deemed by our clerk to be of little or no value will be purposefully excluded from the inventory report, for instance; magazines, books, telephone directories, perishables, house plants, cleaning products, etc.";
            ListItem item6 = getNumberedListItem(boldText6, text6);
            numberedList.add(item6);

            String boldText7 = "Manuals ";
            String text7 = "- It is recommended that copies of operating manuals for appliances are left in the property for tenant use, these will be noted in the body of our reports at both the check in and check out, and photographed at both inspections.";
            ListItem item7 = getNumberedListItem(boldText7, text7);
            numberedList.add(item7);

            String boldText8 = "Keys ";
            String text8 = "- Any keys left in the property will be noted in the body of our report, but will not form part of the signed declaration. Only keys handed to us by the landlord will form part of the signed declaration.";
            ListItem item8 = getNumberedListItem(boldText8, text8);
            numberedList.add(item8);

            String boldText9 = "Outside areas ";
            String text9 = "- Refer to your tenancy agreement to determine whether the garden is the responsibility of the tenants or landlord during the tenancy. It is expected that general garden maintenance is carried out by the tenant during the tenancy and should be in, at least, seasonal condition throughout the duration of the tenancy.";
            ListItem item9 = getNumberedListItem(boldText9, text9);
            numberedList.add(item9);

            String boldText10 = "Water Supplied Items ";
            String text10 = "– Safetynet (Private) Limited will test the flushes of all WC’s, and all taps will be turned on and off to test the water supply. However, should any damage be caused due to any of these tests, Safetynet (Private) Limited cannot be held responsible in any way, nor will Safetynet (Private) Limited reimburse any persons for any damage caused to the property.";
            ListItem item10 = getNumberedListItem(boldText10, text10);
            numberedList.add(item10);

            ListItem item11 = new ListItem("Please note that Safetynet (Private) Limited staff members are not responsible for testing the following items. Should any faults be discovered, these should be reported directly to the Landlord, and not to Safetynet (Private) Limited Management.\n\n"
                    + "•	Testing appliances.\n"
                    + "•	Testing electrical items\n"
                    + "•	Testing alarms and/ or alarm sensors.\n"
                    + "•	Inspecting the loft, attic or cellar and its contents unless requested by the landlord/tenant. To inspect this area, it must be within the physical capability of the inventory staff.", FONT_13);
            item11.setAlignment(Element.ALIGN_JUSTIFIED);
            item11.setLeading(20f);
            item11.setSpacingBefore(25f);
            numberedList.add(item11);

            String boldText12 = "Reports ";
            String text12 = "- will be emailed to the Landlord 48 hours after the inspection is carried out. Safetynet (Private) Limited will only release to the landlord in duplicate and it is the responsibility of the landlord to share the report with the tenant.";
            ListItem item12 = getNumberedListItem(boldText12, text12);
            numberedList.add(item12);

            String boldText13 = "Inventory/Check in ";
            String text13 = "- The inventory is compiled to offer a fair and accurate description of the property and its contents at the time of the appointment. It will include any dilapidation issues and the general cleanliness of the property.";
            ListItem item13 = getNumberedListItem(boldText13, text13);
            numberedList.add(item13);

            ListItem item14 = new ListItem("Please be aware that any item left not clean at check out, where it was clean at check in will be a cost to the tenants, no cleaning issues at a check out will be apportioned to Fair Wear and Tear. Please note that if the property was professionally cleaned at the check in, it should be professionally cleaned at the checkout. In order for Safetynet (Private) Limited to make note of this, copies of receipts for the professional cleaning must be available at the check in/out", FONT_12);
            item14.setLeading(20f);
            item14.setSpacingBefore(25f);
            item14.setAlignment(Element.ALIGN_JUSTIFIED);
            numberedList.add(item14);

            ListItem item15 = new ListItem("If items of furniture have been moved during the tenancy these should be moved back to their original position. Items not found it their correct original place will be chargeable to the tenant as a cost to replace or reposition; it is not the responsibility of the landlord to reposition these items.", FONT_12);
            item15.setLeading(20f);
            item15.setSpacingBefore(25f);
            item15.setAlignment(Element.ALIGN_JUSTIFIED);

            numberedList.add(item15);

            ListItem item16 = new ListItem();
            Chunk chunkBold = new Chunk("Should you wish to discuss any of these points in further detail, a member of our management team will be happy to assist. They can be contacted by telephone on 077410444, by email to rentals@bimsara.com, or in writing to:\n\n");
            chunkBold.setFont(FONT_12);
            Chunk chunk = new Chunk("Safetynet (Private) Limited,\n No. 199/58,\n Rajagiriya Road, Rajagiriya.");
            chunk.setFont(FONT_BOLD_12);
            Phrase phrase = new Phrase();
            phrase.add(chunkBold);
            phrase.add(chunk);
            item16.add(phrase);
            item16.setLeading(20f);
            item16.setSpacingBefore(25f);
            item16.setAlignment(Element.ALIGN_JUSTIFIED);
            numberedList.add(item16);

            // Add the list to the document
            document.add(numberedList);

            document.newPage();

            addSection(document, writer, tocEntries, "Pictures of Inventory Items");

            Paragraph addressParagraph = new Paragraph(addressStr, FONT_BOLD_16);
            addressParagraph.setAlignment(Element.ALIGN_CENTER);
            addressParagraph.setSpacingBefore(10);
            addressParagraph.setSpacingAfter(10);

            Paragraph picturesTitleP1 = new Paragraph("Pictures of Inventory Items", FONT_BOLD_BLUE_16);
            picturesTitleP1.setAlignment(Element.ALIGN_CENTER);
            document.add(picturesTitleP1);

            document.add(addressParagraph);

            System.out.println("-----------------inventoryItems---------------------");
            if (inventoryItems.size() > 0) {
                int mode = inventoryItems.size() % 3;
                PdfPTable table = new PdfPTable(3);
                table.setWidthPercentage(100);
                table.setSpacingBefore(10f);
                table.setSpacingAfter(10f);

                System.out.println("inventoryItems size---------------------" + inventoryItems.size());
                for (JsonElement attachedPhoto : inventoryItems) {
                    com.google.gson.JsonObject image = attachedPhoto.getAsJsonObject().getAsJsonObject("image");
                    if (image != null) {
                        String documentId = image.get("documentId").getAsString();
                        String imageId = image.get("imageId").getAsString();
                        //System.out.println("documentId---------------------" + documentId);
                        PdfPCell cell = createImageCell(documentId, imageId);
                        if (cell != null) {
                            table.addCell(cell);
                        }
                    }

                }
                if (mode > 0) {
                    for (int i = mode; i < 3; i++) {
                        PdfPCell cell = new PdfPCell(new Paragraph());
                        cell.setBorder(Rectangle.NO_BORDER);
                        table.addCell(cell);
                    }
                }

                // Add the table to the document
                document.add(table);
            } else {
                System.out.println("-----------------inventoryItems not found---------------------");
            }

            document.newPage();
            addSection(document, writer, tocEntries, "Inventory Items");

            Paragraph inventoryTitleP1 = new Paragraph("Inventory Items", FONT_BOLD_BLUE_16);
            inventoryTitleP1.setAlignment(Element.ALIGN_CENTER);
            document.add(inventoryTitleP1);

            document.add(addressParagraph);

            PdfPTable tableInventory = new PdfPTable(5);
            tableInventory.setWidthPercentage(100);

            float[] columnWidths = {2f, 4f, 1f, 2f, 2f};
            tableInventory.setWidths(columnWidths);

            tableInventory.addCell(createTextCell("Area", FONT_BOLD_12, true));
            tableInventory.addCell(createTextCell("Item Description", FONT_BOLD_12, true));
            tableInventory.addCell(createTextCell("Qty", FONT_BOLD_12, true));
            tableInventory.addCell(createTextCell("Picture Ref#", FONT_BOLD_12, true));
            tableInventory.addCell(createTextCell("Value (Rs.)", FONT_BOLD_12, true));
            HashMap<String, DOInventoryItem> items = getInventoryItemList(inventoryItems);
            ArrayList<ArrayList<DOInventoryItem>> listOfList = getInventoryListOfList(items);

            System.out.println("---------------------------------------------------------------------");
            for (ArrayList<DOInventoryItem> list : listOfList) {

                if (!list.isEmpty()) {
                    // Create a cell that spans 2 rows
                    PdfPCell mergedCell = createTextCell(list.get(0).getLocation(), FONT_11, true);
                    mergedCell.setRowspan(list.size());  // Spanning across 2 rows
                    mergedCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    mergedCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                    tableInventory.addCell(mergedCell);
                    for (DOInventoryItem inventoryItem : list) {
                        System.out.println(inventoryItem.getLocation() + " | " + inventoryItem.getName() + " | " + inventoryItem.getQuantity() + " | " + inventoryItem.getImageId());
                        tableInventory.addCell(createTextCell(inventoryItem.getName(), FONT_11, false));
                        tableInventory.addCell(createTextCell("" + inventoryItem.getQuantity(), FONT_11, true));
                        tableInventory.addCell(createTextCell(inventoryItem.getImageId(), FONT_11, true));
                        tableInventory.addCell(createTextCell(inventoryItem.getValue(), FONT_11, true));

                    }
                }

                System.out.println("---------------------------------------------------------------------");
            }

            document.add(tableInventory);

            document.newPage();

            // System.out.println("------------------------Annexure Start---------------------------------------------");
            addSection(document, writer, tocEntries, "Annexure");
            Paragraph annexureTitleP1 = new Paragraph("Annexure", FONT_BOLD_BLUE_16);
            annexureTitleP1.setAlignment(Element.ALIGN_CENTER);
            document.add(annexureTitleP1);

            if (lastPaidBills != null) {
                ArrayList<String> bills = new ArrayList<>();
                boolean water = lastPaidBills.has("water") ? lastPaidBills.get("water").getAsBoolean() : false;
                if (water) {
                    bills.add("Water");
                }
                boolean electricity = lastPaidBills.has("electricity") ? lastPaidBills.get("electricity").getAsBoolean() : false;
                if (electricity) {
                    bills.add("Electricity");
                }
                boolean slt = lastPaidBills.has("slt") ? lastPaidBills.get("slt").getAsBoolean() : false;
                if (slt) {
                    bills.add("SLT");
                }
                boolean tv = lastPaidBills.has("tv") ? lastPaidBills.get("tv").getAsBoolean() : false;
                if (tv) {
                    bills.add("TV");
                }
                if (!bills.isEmpty()) {
                    String strTest = "";
                    if (bills.size() > 1) {
                        String last = bills.remove(bills.size() - 1);
                        strTest = String.join(", ", bills);
                        strTest = strTest + " & " + last;
                    } else {
                        strTest = bills.get(0);
                    }
                    Paragraph annexureP2 = new Paragraph("Final " + strTest + " Payments done by the Landlord", FONT_14);
                    annexureP2.setAlignment(Element.ALIGN_CENTER);
                    annexureP2.setSpacingBefore(25f);
                    document.add(annexureP2);
                }

            }

            document.newPage();

            PdfPTable tableOrder = new PdfPTable(3);
            tableOrder.setWidthPercentage(100);

            float[] columnWidthsOrder = {3f, 1f, 4f};
            tableOrder.setWidths(columnWidthsOrder);

            tableOrder.addCell(createTextCellNoBorder("Handed-over in Good Order", FONT_14, false));
            tableOrder.addCell(createTextCellNoBorder(":", FONT_14, true));
            tableOrder.addCell(createTextCellNoBorder(". . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . .", FONT_11, false));
            tableOrder.addCell(createTextCellNoBorder("Received in Good Order", FONT_14, false));
            tableOrder.addCell(createTextCellNoBorder(":", FONT_14, true));
            tableOrder.addCell(createTextCellNoBorder(". . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . .", FONT_11, false));
            tableOrder.addCell(createTextCellNoBorder("Date", FONT_14, false));
            tableOrder.addCell(createTextCellNoBorder(":", FONT_14, true));
            tableOrder.addCell(createTextCellNoBorder(". . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . .", FONT_11, false));
            document.add(tableOrder);

            document.add(new Paragraph("\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n"));
            Paragraph annexureP3 = new Paragraph("- End of Report -", FONT_BOLD_16);
            annexureP3.setAlignment(Element.ALIGN_CENTER);
            document.add(annexureP3);

            // System.out.println("------------------------Annexure End---------------------------------------------");
            // PDF Clos
            document.close();

            // Second pass: Create a new PDF with TOC inserted on second page
            PdfReader reader = new PdfReader(baos.toByteArray());
            PdfStamper stamper = new PdfStamper(reader, new FileOutputStream(outpuPath));

            // Add TOC to second page
            PdfContentByte cb = stamper.getOverContent(tocPageNumber);
            ColumnText ct = new ColumnText(cb);
            ct.setSimpleColumn(document.left(), document.bottom(), document.right(), document.top() - 50);

            for (TocEntry entry : tocEntries) {
                Chunk titleChunk = new Chunk(entry.title, FONT_12);
                Chunk pageChunk = new Chunk("  " + entry.pageNumber, FONT_12);
                Paragraph tocEntry = new Paragraph();
                tocEntry.add(titleChunk);

                // Add dotted line
                DottedLineSeparator dls = new DottedLineSeparator();
                dls.setPercentage(0); // Adjust as needed for line length
                tocEntry.add(new Chunk(dls));
                tocEntry.add(pageChunk);
                ct.addElement(tocEntry);
                ct.addElement(Chunk.NEWLINE);
            }

            ct.go();
            stamper.close();
            reader.close();

            System.out.println("PDF Created Successfully!");

            return outpuPath;
        } catch (Exception e) {
            System.out.println("Error.." + e);
            throw new InvalidInputException("PDF Create Error");
        }
    }

    public String apartmentUnitReport(String reportId, DOApartmentUnit apartmentUnit, DOApartmentProject apartmentProject, ArrayList<DOWorkflow> workflowList) throws CustomException {

        String outpuPath = DataUtil.MEDIA_BASE_PATH + "/reports/" + reportId + ".pdf";
        try {

            if (reportId == null) {
                throw new InvalidInputException("Invalid input reportId data");
            }
            if (reportId.isEmpty()) {
                throw new InvalidInputException("Invalid input reportId data");
            }
            if (apartmentUnit == null) {
                throw new InvalidInputException("Invalid input apartment data");
            }
            if (workflowList == null) {
                throw new InvalidInputException("Invalid input workflow data");
            }

            Document document = new Document(PageSize.A4, 75.84f, 50.0f, 50.0f, 50.0f);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            PdfWriter writer = PdfWriter.getInstance(document, baos);
            document.open();

            // Add footer page event
            writer.setPageEvent(new PDFCreator());
            document.open();

            // Store TOC entries
            java.util.List<TocEntry> tocEntries = new ArrayList<>();

            // System.out.println("------------------------Home page Start---------------------------------------------");
            addLogo(document, Image.ALIGN_CENTER, 209.28f, 56.64f);//85.44,312.96
            String divisionType = apartmentUnit.getRentOrSell().equals("RENT") ? "Rental Division" : "Sale Division";

            // Title 
            Paragraph titleP1 = new Paragraph(divisionType.toUpperCase(), FONT_BOLD_20_C1);
            titleP1.setAlignment(Element.ALIGN_CENTER);
            document.add(titleP1);

            // Sub Title 
            Paragraph title2P1 = new Paragraph("CONDITION REPORT AND SCHEDULE OF \nINVENTORY FOR " + apartmentUnit.getPropertyId(), FONT_BOLD_14_C1);
            title2P1.setAlignment(Element.ALIGN_CENTER);
            document.add(title2P1);

            //load Preview Image
            if (apartmentUnit.getPreviewImageUrl() != null && apartmentUnit.getPreviewImageUrl().length() > 36) {
                String mediaId = apartmentUnit.getPreviewImageUrl().substring(apartmentUnit.getPreviewImageUrl().length() - 36);
                File filePath = new File(DataUtil.MEDIA_BASE_PATH + "/" + mediaId);
                if (filePath.isDirectory()) {
                    File[] files = filePath.listFiles();
                    if (files.length > 0) {
                        File imageFile = files[0];
                        File previewImageFile = FileUtil.createPreviewImage(imageFile, mediaId);
                        byte[] imageData = Files.readAllBytes(previewImageFile.toPath());
                        Image image = Image.getInstance(imageData);
                        image.scaleToFit(435, 435); // Width x Height
                        image.setAlignment(Image.ALIGN_CENTER);
                        document.add(image);
                    }
                }
            }

            // Address
            String addressStr = InputValidatorUtil.fillDefaultPropertyValues(apartmentProject.getAddress()) + "";
            Paragraph address = new Paragraph("ADDRESS: \n" + addressStr, FONT_BOLD_16);
            address.setAlignment(Element.ALIGN_CENTER);
            address.setSpacingBefore(10);
            document.add(address);

            String checkInPerson = "";
            String checkOutPerson = "";
            long checkInTime = 0;
            long checkOutTime = 0;
            com.google.gson.JsonArray inventoryItems = null;
            com.google.gson.JsonObject lastPaidBills = null;
            for (DOWorkflow dOWorkflow : workflowList) {
                if (dOWorkflow.getName().equals("INVENTORY")) {
                    com.google.gson.JsonObject data = dOWorkflow.getData();
                    if (data != null) {
                        checkInPerson = data.get("checkInPerson").getAsString();
                        checkOutPerson = data.get("checkOutPerson").getAsString();
                        checkInTime = data.get("checkInTime").getAsLong();
                        checkOutTime = data.get("checkOutTime").getAsLong();
                        inventoryItems = data.getAsJsonArray("inventoryItems");
                        lastPaidBills = data.getAsJsonObject("lastPaidBills");
                    }
                    break;
                }
            }

            if (inventoryItems == null) {
                inventoryItems = new JsonArray();
            }

            Font contentFont = FontFactory.getFont(FontFactory.TIMES, 14);
            Paragraph content = new Paragraph("Date of Check-In                     :           " + DateTimeUtil.formatDate(checkInTime), contentFont);
            content.add("\n\nCheck-In by                             :           " + checkInPerson);
            content.add("\n\nDate of Check-Out                  :           " + DateTimeUtil.formatDate(checkOutTime));
            content.add("\n\nCheck-Out by                          :           " + checkOutPerson);
            content.setSpacingBefore(20f);
            document.add(content);

            // System.out.println("------------------------Home page End---------------------------------------------");
            // Insert a page break
            document.newPage();

            //Insert a Logo
            addLogo(document, Image.ALIGN_RIGHT, 209.28f, 56.64f);

            document.add(new Paragraph("Safetynet (Private) Limited - " + divisionType, FONT_BOLD_UNDERLINE_14));

            // Dear Landlord,
            Paragraph page2Dear = new Paragraph("Dear Landlord,", FONT_13);
            page2Dear.setSpacingBefore(20f);
            document.add(page2Dear);

            Chunk chunk1 = new Chunk("Please find enclosed the report produced by Safetynet (Private) Limited. Also carefully read the ");
            chunk1.setFont(FONT_13);
            Chunk chunk2 = new Chunk("Important Information for the Landlord and Tenant,");
            chunk2.setFont(FONT_BOLD_13);
            Chunk chunk3 = new Chunk(" included in this report.");
            chunk3.setFont(FONT_13);

            Phrase phrase1 = new Phrase();
            phrase1.add(chunk1);
            phrase1.add(chunk2);
            phrase1.add(chunk3);
            Paragraph page2Paragraph1 = new Paragraph();
            page2Paragraph1.add(phrase1);
            page2Paragraph1.setSpacingBefore(25f);
            page2Paragraph1.setLeading(30f);
            page2Paragraph1.setAlignment(Element.ALIGN_JUSTIFIED);
            document.add(page2Paragraph1);

            // page2 Paragraph 2,
            Paragraph page2Paragraph2 = new Paragraph("Should you have any questions or queries or require further clarification about any items/ comments noted in the report, please do not hesitate to contact us directly on 0777410444 or email rentals@bimsara.com.", FONT_13);
            page2Paragraph2.setSpacingBefore(25f);
            page2Paragraph2.setLeading(30f);
            page2Paragraph2.setAlignment(Element.ALIGN_JUSTIFIED);
            document.add(page2Paragraph2);

            // Yours faithfully,
            Paragraph page2Paragraph3 = new Paragraph("Yours faithfully,", FONT_13);
            //page2Paragraph3.setSpacingBefore(30f);
            document.add(page2Paragraph3);

            // SAFETYNET (PRIVATE) LIMITED
            Paragraph page2Paragraph4 = new Paragraph("SAFETYNET (PRIVATE) LIMITED", FONT_BOLD_13);
            page2Paragraph4.setSpacingBefore(30f);
            document.add(page2Paragraph4);

            // Sandumini Wanigasinghe, 
            Paragraph page2Paragraph5 = new Paragraph("Sandumini Wanigasinghe,", FONT_13);
            page2Paragraph5.setSpacingBefore(50f);
            document.add(page2Paragraph5);

            Paragraph page2Paragraph6 = new Paragraph(divisionType, FONT_13);
            page2Paragraph6.setSpacingBefore(30f);
            document.add(page2Paragraph6);

            File imageContactFile = new File(DataUtil.MEDIA_BASE_PATH + "/resources/contact_info.jpg");
            byte[] imageContactFileData = Files.readAllBytes(imageContactFile.toPath());
            Image imageContact = Image.getInstance(imageContactFileData);
            imageContact.scaleToFit(500.0f, 97.0f);
            imageContact.setAbsolutePosition(document.leftMargin(), document.bottomMargin());
            document.add(imageContact);

            // Remember TOC page number
            int tocPageNumber = writer.getPageNumber();

            document.newPage();

            // Create the Table of Contents title
            Paragraph page3Paragraph1 = new Paragraph("TABLE OF CONTENTS", FONT_BOLD_16);
            page3Paragraph1.setSpacingAfter(50);
            page3Paragraph1.setAlignment(Element.ALIGN_CENTER);
            document.add(page3Paragraph1);

            document.newPage();
            addSection(document, writer, tocEntries, "Important Information for the Landlord and Tenant");

            //Insert a Logo
            addLogo(document, Image.ALIGN_RIGHT, 209.28f, 56.64f);

            document.add(new Paragraph("Important Information for the Landlord and Tenant", FONT_BOLD_BLUE_16));

            // page2 Paragraph 2,
            Paragraph page4Paragraph2 = new Paragraph("The enclosed report has been compiled by Safetynet (Private) Limited. Should you have any questions or queries related to the information within this report, please do not hesitate to contact Safetynet (Private) Limited directly on 0777410444 or by emailing rentals@bimsara.com. Reports produced by Safetynet (Private) Limited includes fair and accurate descriptions of the condition and contents of the property at the time of the appointment.", FONT_13);
            page4Paragraph2.setSpacingBefore(30f);
            page4Paragraph2.setSpacingAfter(30f);
            page4Paragraph2.setLeading(20f);
            page4Paragraph2.setAlignment(Element.ALIGN_JUSTIFIED);
            document.add(page4Paragraph2);

            // Create a numbered list
            List numberedList = new List(List.ORDERED);

            ListItem item1 = new ListItem("Any disagreement with the contents of this report should be notified, by emailing to rentals@bimsara.com, Safetynet (Private) Limited for review no later than 10 working days from completion of the inspection. After this time, it will be deemed that all parties are in agreement as to the content and accuracy of the report. The signatures provided by the tenants are in agreement with the cleaning summary, inventory, meter readings and hand over or hand back of keys.", FONT_12);
            item1.setAlignment(Element.ALIGN_JUSTIFIED);
            item1.setLeading(20f);
            item1.setSpacingAfter(30f);
            numberedList.add(item1);

            ListItem item2 = new ListItem("Our staff members are submitted to an extensive internal training programme; however, they are not experts in fabrics, woods, materials, antiques, plant life, etc. nor are they qualified surveyors. The terminology used to describe the items herein should be used for identification purposes only.", FONT_12);
            item2.setAlignment(Element.ALIGN_JUSTIFIED);
            item2.setLeading(20f);
            numberedList.add(item2);

            String boldText3 = "Items left in the property for use by the tenants ";
            String text3 = "-Should a selection of un-matching items be left in the property (for instance, glasses), they will be counted and noted as such, and like for like replacements during the tenancy will not be deemed tenant cost. Should matching sets be left for the tenant's use, any damages made or items missing at the end of the tenancy will be a cost to the tenants, and a contribution made to replace the item and not the whole set. Safetynet (Private) Limited is not aware of any items have been recently purchased and as such we will only comment on their condition. New is only stated if an item is still within its packaging.";
            ListItem item3 = getNumberedListItem(boldText3, text3);
            numberedList.add(item3);

            String boldText4 = "Items stored in the property ";
            String text4 = "- (in bin bags/ boxes/ cupboards/ closets/ drawers etc) will not be inspected and no detailed comments will be made in the report with regard to their contents; however, a comment will be made to identify the bin bag/box, etc. Should the contents be required to be included in the inventory report, arrangements must be made by the managing party to position items within the rooms required for inspection by Safetynet (Private) Limited staff.";
            ListItem item4 = getNumberedListItem(boldText4, text4);
            numberedList.add(item4);

            String boldText5 = "Fire safety labels ";
            String text5 = "– where they are seen, they will be noted; however, it should not be interpreted to mean that the item complies with current fire safety regulations.";
            ListItem item5 = getNumberedListItem(boldText5, text5);
            numberedList.add(item5);

            String boldText6 = "Furniture and soft furnishings ";
            String text6 = "where physically possible (within the staffs' capability) will be moved and the area behind/beneath inspected. Where items cannot be moved it will be noted in the body of the report that the item was not moved and the area behind/beneath not inspected. However, should any damage be caused due to this test, Safetynet (Private) Limited cannot be held responsible in any way, nor will Safetynet (Private) Limited reimburse any persons for any damage caused to the property. The following items, in most cases, will not be moved by Safetynet (Private) Limited in order to avoid damage being caused to the property, and in the safety interests of our staff.\n"
                    + "\n\n"
                    + "•	Sofas and Armchairs                                                   •  Chest of Drawers\n"
                    + "•	TV’s and TV units                                                       •  Desks\n"
                    + "•	Washing machines, Dryers, Fridges, and Freezers     •  Book cases\n"
                    + "•	Kitchen tables, Dining table                                        •  Display cabinets\n"
                    + "•	Any wall mounted item                                               •  Wardrobes\n"
                    + "•	Iron or heavy wooden outside furniture                      •  Bedside tables\n"
                    + "•	Rugs or mats will be lifted or rolled out in order to check the condition of the flooring beneath them, providing that no obstructing items have been placed on top of the rug or mat.\n"
                    + "\n\n"
                    + "Although the above items have been outlined, whether or not we are able to move furniture it at the discretion of our staff, it depends on the type of furniture and our staff capability to safely move the items, without causing damage to the item, the area around it, or the staff concerned. Linen should be freshly washed and thoroughly dried for both check in and"
                    + " \n"
                    + "check out and should be left in the relevant rooms for inspection. Please be aware that if beds are made up, the linen for the bed will be stripped and inspected but the bed will not be returned to a made-up state, therefore were commend that the linen is left folded in the relevant room where it will be refolded once inspected. Items deemed by our clerk to be of little or no value will be purposefully excluded from the inventory report, for instance; magazines, books, telephone directories, perishables, house plants, cleaning products, etc.";
            ListItem item6 = getNumberedListItem(boldText6, text6);
            numberedList.add(item6);

            String boldText7 = "Manuals ";
            String text7 = "- It is recommended that copies of operating manuals for appliances are left in the property for tenant use, these will be noted in the body of our reports at both the check in and check out, and photographed at both inspections.";
            ListItem item7 = getNumberedListItem(boldText7, text7);
            numberedList.add(item7);

            String boldText8 = "Keys ";
            String text8 = "- Any keys left in the property will be noted in the body of our report, but will not form part of the signed declaration. Only keys handed to us by the landlord will form part of the signed declaration.";
            ListItem item8 = getNumberedListItem(boldText8, text8);
            numberedList.add(item8);

            String boldText9 = "Outside areas ";
            String text9 = "- Refer to your tenancy agreement to determine whether the garden is the responsibility of the tenants or landlord during the tenancy. It is expected that general garden maintenance is carried out by the tenant during the tenancy and should be in, at least, seasonal condition throughout the duration of the tenancy.";
            ListItem item9 = getNumberedListItem(boldText9, text9);
            numberedList.add(item9);

            String boldText10 = "Water Supplied Items ";
            String text10 = "– Safetynet (Private) Limited will test the flushes of all WC’s, and all taps will be turned on and off to test the water supply. However, should any damage be caused due to any of these tests, Safetynet (Private) Limited cannot be held responsible in any way, nor will Safetynet (Private) Limited reimburse any persons for any damage caused to the property.";
            ListItem item10 = getNumberedListItem(boldText10, text10);
            numberedList.add(item10);

            ListItem item11 = new ListItem("Please note that Safetynet (Private) Limited staff members are not responsible for testing the following items. Should any faults be discovered, these should be reported directly to the Landlord, and not to Safetynet (Private) Limited Management.\n\n"
                    + "•	Testing appliances.\n"
                    + "•	Testing electrical items\n"
                    + "•	Testing alarms and/ or alarm sensors.\n"
                    + "•	Inspecting the loft, attic or cellar and its contents unless requested by the landlord/tenant. To inspect this area, it must be within the physical capability of the inventory staff.", FONT_13);
            item11.setAlignment(Element.ALIGN_JUSTIFIED);
            item11.setLeading(20f);
            item11.setSpacingBefore(25f);
            numberedList.add(item11);

            String boldText12 = "Reports ";
            String text12 = "- will be emailed to the Landlord 48 hours after the inspection is carried out. Safetynet (Private) Limited will only release to the landlord in duplicate and it is the responsibility of the landlord to share the report with the tenant.";
            ListItem item12 = getNumberedListItem(boldText12, text12);
            numberedList.add(item12);

            String boldText13 = "Inventory/Check in ";
            String text13 = "- The inventory is compiled to offer a fair and accurate description of the property and its contents at the time of the appointment. It will include any dilapidation issues and the general cleanliness of the property.";
            ListItem item13 = getNumberedListItem(boldText13, text13);
            numberedList.add(item13);

            ListItem item14 = new ListItem("Please be aware that any item left not clean at check out, where it was clean at check in will be a cost to the tenants, no cleaning issues at a check out will be apportioned to Fair Wear and Tear. Please note that if the property was professionally cleaned at the check in, it should be professionally cleaned at the checkout. In order for Safetynet (Private) Limited to make note of this, copies of receipts for the professional cleaning must be available at the check in/out", FONT_12);
            item14.setLeading(20f);
            item14.setSpacingBefore(25f);
            item14.setAlignment(Element.ALIGN_JUSTIFIED);
            numberedList.add(item14);

            ListItem item15 = new ListItem("If items of furniture have been moved during the tenancy these should be moved back to their original position. Items not found it their correct original place will be chargeable to the tenant as a cost to replace or reposition; it is not the responsibility of the landlord to reposition these items.", FONT_12);
            item15.setLeading(20f);
            item15.setSpacingBefore(25f);
            item15.setAlignment(Element.ALIGN_JUSTIFIED);

            numberedList.add(item15);

            ListItem item16 = new ListItem();
            Chunk chunkBold = new Chunk("Should you wish to discuss any of these points in further detail, a member of our management team will be happy to assist. They can be contacted by telephone on 077410444, by email to rentals@bimsara.com, or in writing to:\n\n");
            chunkBold.setFont(FONT_12);
            Chunk chunk = new Chunk("Safetynet (Private) Limited,\n No. 199/58,\n Rajagiriya Road, Rajagiriya.");
            chunk.setFont(FONT_BOLD_12);
            Phrase phrase = new Phrase();
            phrase.add(chunkBold);
            phrase.add(chunk);
            item16.add(phrase);
            item16.setLeading(20f);
            item16.setSpacingBefore(25f);
            item16.setAlignment(Element.ALIGN_JUSTIFIED);
            numberedList.add(item16);

            // Add the list to the document
            document.add(numberedList);

            document.newPage();

            addSection(document, writer, tocEntries, "Pictures of Inventory Items");

            Paragraph addressParagraph = new Paragraph(addressStr, FONT_BOLD_16);
            addressParagraph.setAlignment(Element.ALIGN_CENTER);
            addressParagraph.setSpacingBefore(10);
            addressParagraph.setSpacingAfter(10);

            Paragraph picturesTitleP1 = new Paragraph("Pictures of Inventory Items", FONT_BOLD_BLUE_16);
            picturesTitleP1.setAlignment(Element.ALIGN_CENTER);
            document.add(picturesTitleP1);

            document.add(addressParagraph);

            System.out.println("-----------------inventoryItems---------------------");
            if (inventoryItems.size() > 0) {
                int mode = inventoryItems.size() % 3;
                PdfPTable table = new PdfPTable(3);
                table.setWidthPercentage(100);
                table.setSpacingBefore(10f);
                table.setSpacingAfter(10f);

                System.out.println("inventoryItems size---------------------" + inventoryItems.size());
                for (JsonElement attachedPhoto : inventoryItems) {
                    com.google.gson.JsonObject image = attachedPhoto.getAsJsonObject().getAsJsonObject("image");
                    if (image != null) {
                        String documentId = image.get("documentId").getAsString();
                        String imageId = image.get("imageId").getAsString();
                        //System.out.println("documentId---------------------" + documentId);
                        PdfPCell cell = createImageCell(documentId, imageId);
                        if (cell != null) {
                            table.addCell(cell);
                        }
                    }

                }
                if (mode > 0) {
                    for (int i = mode; i < 3; i++) {
                        PdfPCell cell = new PdfPCell(new Paragraph());
                        cell.setBorder(Rectangle.NO_BORDER);
                        table.addCell(cell);
                    }
                }

                // Add the table to the document
                document.add(table);
            } else {
                System.out.println("-----------------inventoryItems not found---------------------");
            }

            document.newPage();
            addSection(document, writer, tocEntries, "Inventory Items");

            Paragraph inventoryTitleP1 = new Paragraph("Inventory Items", FONT_BOLD_BLUE_16);
            inventoryTitleP1.setAlignment(Element.ALIGN_CENTER);
            document.add(inventoryTitleP1);

            document.add(addressParagraph);

            PdfPTable tableInventory = new PdfPTable(5);
            tableInventory.setWidthPercentage(100);

            float[] columnWidths = {2f, 4f, 1f, 2f, 2f};
            tableInventory.setWidths(columnWidths);

            tableInventory.addCell(createTextCell("Area", FONT_BOLD_12, true));
            tableInventory.addCell(createTextCell("Item Description", FONT_BOLD_12, true));
            tableInventory.addCell(createTextCell("Qty", FONT_BOLD_12, true));
            tableInventory.addCell(createTextCell("Picture Ref#", FONT_BOLD_12, true));
            tableInventory.addCell(createTextCell("Value (Rs.)", FONT_BOLD_12, true));
            HashMap<String, DOInventoryItem> items = getInventoryItemList(inventoryItems);
            ArrayList<ArrayList<DOInventoryItem>> listOfList = getInventoryListOfList(items);

            System.out.println("---------------------------------------------------------------------");
            for (ArrayList<DOInventoryItem> list : listOfList) {

                if (!list.isEmpty()) {
                    // Create a cell that spans 2 rows
                    PdfPCell mergedCell = createTextCell(list.get(0).getLocation(), FONT_11, true);
                    mergedCell.setRowspan(list.size());  // Spanning across 2 rows
                    mergedCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    mergedCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                    tableInventory.addCell(mergedCell);
                    for (DOInventoryItem inventoryItem : list) {
                        System.out.println(inventoryItem.getLocation() + " | " + inventoryItem.getName() + " | " + inventoryItem.getQuantity() + " | " + inventoryItem.getImageId());
                        tableInventory.addCell(createTextCell(inventoryItem.getName(), FONT_11, false));
                        tableInventory.addCell(createTextCell("" + inventoryItem.getQuantity(), FONT_11, true));
                        tableInventory.addCell(createTextCell(inventoryItem.getImageId(), FONT_11, true));
                        tableInventory.addCell(createTextCell(inventoryItem.getValue(), FONT_11, true));

                    }
                }

                System.out.println("---------------------------------------------------------------------");
            }

            document.add(tableInventory);

            document.newPage();

            // System.out.println("------------------------Annexure Start---------------------------------------------");
            addSection(document, writer, tocEntries, "Annexure");
            Paragraph annexureTitleP1 = new Paragraph("Annexure", FONT_BOLD_BLUE_16);
            annexureTitleP1.setAlignment(Element.ALIGN_CENTER);
            document.add(annexureTitleP1);

            if (lastPaidBills != null) {
                ArrayList<String> bills = new ArrayList<>();
                boolean water = lastPaidBills.has("water") ? lastPaidBills.get("water").getAsBoolean() : false;
                if (water) {
                    bills.add("Water");
                }
                boolean electricity = lastPaidBills.has("electricity") ? lastPaidBills.get("electricity").getAsBoolean() : false;
                if (electricity) {
                    bills.add("Electricity");
                }
                boolean slt = lastPaidBills.has("slt") ? lastPaidBills.get("slt").getAsBoolean() : false;
                if (slt) {
                    bills.add("SLT");
                }
                boolean tv = lastPaidBills.has("tv") ? lastPaidBills.get("tv").getAsBoolean() : false;
                if (tv) {
                    bills.add("TV");
                }
                if (!bills.isEmpty()) {
                    String strTest = "";
                    if (bills.size() > 1) {
                        String last = bills.remove(bills.size() - 1);
                        strTest = String.join(", ", bills);
                        strTest = strTest + " & " + last;
                    } else {
                        strTest = bills.get(0);
                    }
                    Paragraph annexureP2 = new Paragraph("Final " + strTest + " Payments done by the Landlord", FONT_14);
                    annexureP2.setAlignment(Element.ALIGN_CENTER);
                    annexureP2.setSpacingBefore(25f);
                    document.add(annexureP2);
                }

            }

            document.newPage();

            PdfPTable tableOrder = new PdfPTable(3);
            tableOrder.setWidthPercentage(100);

            float[] columnWidthsOrder = {3f, 1f, 4f};
            tableOrder.setWidths(columnWidthsOrder);

            tableOrder.addCell(createTextCellNoBorder("Handed-over in Good Order", FONT_14, false));
            tableOrder.addCell(createTextCellNoBorder(":", FONT_14, true));
            tableOrder.addCell(createTextCellNoBorder(". . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . .", FONT_11, false));
            tableOrder.addCell(createTextCellNoBorder("Received in Good Order", FONT_14, false));
            tableOrder.addCell(createTextCellNoBorder(":", FONT_14, true));
            tableOrder.addCell(createTextCellNoBorder(". . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . .", FONT_11, false));
            tableOrder.addCell(createTextCellNoBorder("Date", FONT_14, false));
            tableOrder.addCell(createTextCellNoBorder(":", FONT_14, true));
            tableOrder.addCell(createTextCellNoBorder(". . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . .", FONT_11, false));
            document.add(tableOrder);

            document.add(new Paragraph("\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n"));
            Paragraph annexureP3 = new Paragraph("- End of Report -", FONT_BOLD_16);
            annexureP3.setAlignment(Element.ALIGN_CENTER);
            document.add(annexureP3);

            // System.out.println("------------------------Annexure End---------------------------------------------");
            // PDF Clos
            document.close();

            // Second pass: Create a new PDF with TOC inserted on second page
            PdfReader reader = new PdfReader(baos.toByteArray());
            PdfStamper stamper = new PdfStamper(reader, new FileOutputStream(outpuPath));

            // Add TOC to second page
            PdfContentByte cb = stamper.getOverContent(tocPageNumber);
            ColumnText ct = new ColumnText(cb);
            ct.setSimpleColumn(document.left(), document.bottom(), document.right(), document.top() - 50);

            for (TocEntry entry : tocEntries) {
                Chunk titleChunk = new Chunk(entry.title, FONT_12);
                Chunk pageChunk = new Chunk("  " + entry.pageNumber, FONT_12);
                Paragraph tocEntry = new Paragraph();
                tocEntry.add(titleChunk);

                // Add dotted line
                DottedLineSeparator dls = new DottedLineSeparator();
                dls.setPercentage(0); // Adjust as needed for line length
                tocEntry.add(new Chunk(dls));
                tocEntry.add(pageChunk);
                ct.addElement(tocEntry);
                ct.addElement(Chunk.NEWLINE);
            }

            ct.go();
            stamper.close();
            reader.close();

            System.out.println("PDF Created Successfully!");

            return outpuPath;
        } catch (Exception e) {
            System.out.println("Error.." + e);
            throw new InvalidInputException("PDF Create Error");
        }
    }

    public String landReport(String reportId, DOLand land, ArrayList<DOWorkflow> workflowList) throws CustomException {

        String outpuPath = DataUtil.MEDIA_BASE_PATH + "/reports/" + reportId + ".pdf";
        try {

            if (reportId == null) {
                throw new InvalidInputException("Invalid input reportId data");
            }
            if (reportId.isEmpty()) {
                throw new InvalidInputException("Invalid input reportId data");
            }
            if (land == null) {
                throw new InvalidInputException("Invalid input land data");
            }
            if (workflowList == null) {
                throw new InvalidInputException("Invalid input workflow data");
            }

            Document document = new Document(PageSize.A4, 75.84f, 50.0f, 50.0f, 50.0f);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            PdfWriter writer = PdfWriter.getInstance(document, baos);
            document.open();

            // Add footer page event
            writer.setPageEvent(new PDFCreator());
            document.open();

            // Store TOC entries
            java.util.List<TocEntry> tocEntries = new ArrayList<>();

            // System.out.println("------------------------Home page Start---------------------------------------------");
            addLogo(document, Image.ALIGN_CENTER, 209.28f, 56.64f);//85.44,312.96
            String divisionType = land.getRentOrSell().equals("RENT") ? "Rental Division" : "Sale Division";

            // Title 
            Paragraph titleP1 = new Paragraph(divisionType.toUpperCase(), FONT_BOLD_20_C1);
            titleP1.setAlignment(Element.ALIGN_CENTER);
            document.add(titleP1);

            // Sub Title 
            Paragraph title2P1 = new Paragraph("CONDITION REPORT AND SCHEDULE OF \nINVENTORY FOR " + land.getPropertyId(), FONT_BOLD_14_C1);
            title2P1.setAlignment(Element.ALIGN_CENTER);
            document.add(title2P1);

            //load Preview Image
            if (land.getPreviewImageUrl() != null && land.getPreviewImageUrl().length() > 36) {
                String mediaId = land.getPreviewImageUrl().substring(land.getPreviewImageUrl().length() - 36);
                File filePath = new File(DataUtil.MEDIA_BASE_PATH + "/" + mediaId);
                if (filePath.isDirectory()) {
                    File[] files = filePath.listFiles();
                    if (files.length > 0) {
                        File imageFile = files[0];
                        File previewImageFile = FileUtil.createPreviewImage(imageFile, mediaId);
                        byte[] imageData = Files.readAllBytes(previewImageFile.toPath());
                        Image image = Image.getInstance(imageData);
                        image.scaleToFit(435, 435); // Width x Height
                        image.setAlignment(Image.ALIGN_CENTER);
                        document.add(image);
                    }
                }
            }

            // Address
            String addressStr = InputValidatorUtil.fillDefaultPropertyValues(land.getAddressAssessmentNo()) + ", " + InputValidatorUtil.fillDefaultPropertyValues(land.getAddressStreetName()) + ", " + InputValidatorUtil.fillDefaultPropertyValues(land.getAddressTown()) + "";
            Paragraph address = new Paragraph("ADDRESS: \n" + addressStr, FONT_BOLD_16);
            address.setAlignment(Element.ALIGN_CENTER);
            address.setSpacingBefore(10);
            document.add(address);

            String checkInPerson = "";
            String checkOutPerson = "";
            long checkInTime = 0;
            long checkOutTime = 0;
            com.google.gson.JsonArray inventoryItems = null;
            com.google.gson.JsonObject lastPaidBills = null;
            for (DOWorkflow dOWorkflow : workflowList) {
                if (dOWorkflow.getName().equals("INVENTORY")) {
                    com.google.gson.JsonObject data = dOWorkflow.getData();
                    if (data != null) {
                        checkInPerson = data.get("checkInPerson").getAsString();
                        checkOutPerson = data.get("checkOutPerson").getAsString();
                        checkInTime = data.get("checkInTime").getAsLong();
                        checkOutTime = data.get("checkOutTime").getAsLong();
                        inventoryItems = data.getAsJsonArray("inventoryItems");
                        lastPaidBills = data.getAsJsonObject("lastPaidBills");
                    }
                    break;
                }
            }

            if (inventoryItems == null) {
                inventoryItems = new JsonArray();
            }

            Font contentFont = FontFactory.getFont(FontFactory.TIMES, 14);
            Paragraph content = new Paragraph("Date of Check-In                     :           " + DateTimeUtil.formatDate(checkInTime), contentFont);
            content.add("\n\nCheck-In by                             :           " + checkInPerson);
            content.add("\n\nDate of Check-Out                  :           " + DateTimeUtil.formatDate(checkOutTime));
            content.add("\n\nCheck-Out by                          :           " + checkOutPerson);
            content.setSpacingBefore(20f);
            document.add(content);

            // System.out.println("------------------------Home page End---------------------------------------------");
            // Insert a page break
            document.newPage();

            //Insert a Logo
            addLogo(document, Image.ALIGN_RIGHT, 209.28f, 56.64f);

            document.add(new Paragraph("Safetynet (Private) Limited - " + divisionType, FONT_BOLD_UNDERLINE_14));

            // Dear Landlord,
            Paragraph page2Dear = new Paragraph("Dear Landlord,", FONT_13);
            page2Dear.setSpacingBefore(20f);
            document.add(page2Dear);

            Chunk chunk1 = new Chunk("Please find enclosed the report produced by Safetynet (Private) Limited. Also carefully read the ");
            chunk1.setFont(FONT_13);
            Chunk chunk2 = new Chunk("Important Information for the Landlord and Tenant,");
            chunk2.setFont(FONT_BOLD_13);
            Chunk chunk3 = new Chunk(" included in this report.");
            chunk3.setFont(FONT_13);

            Phrase phrase1 = new Phrase();
            phrase1.add(chunk1);
            phrase1.add(chunk2);
            phrase1.add(chunk3);
            Paragraph page2Paragraph1 = new Paragraph();
            page2Paragraph1.add(phrase1);
            page2Paragraph1.setSpacingBefore(25f);
            page2Paragraph1.setLeading(30f);
            page2Paragraph1.setAlignment(Element.ALIGN_JUSTIFIED);
            document.add(page2Paragraph1);

            // page2 Paragraph 2,
            Paragraph page2Paragraph2 = new Paragraph("Should you have any questions or queries or require further clarification about any items/ comments noted in the report, please do not hesitate to contact us directly on 0777410444 or email rentals@bimsara.com.", FONT_13);
            page2Paragraph2.setSpacingBefore(25f);
            page2Paragraph2.setLeading(30f);
            page2Paragraph2.setAlignment(Element.ALIGN_JUSTIFIED);
            document.add(page2Paragraph2);

            // Yours faithfully,
            Paragraph page2Paragraph3 = new Paragraph("Yours faithfully,", FONT_13);
            //page2Paragraph3.setSpacingBefore(30f);
            document.add(page2Paragraph3);

            // SAFETYNET (PRIVATE) LIMITED
            Paragraph page2Paragraph4 = new Paragraph("SAFETYNET (PRIVATE) LIMITED", FONT_BOLD_13);
            page2Paragraph4.setSpacingBefore(30f);
            document.add(page2Paragraph4);

            // Sandumini Wanigasinghe, 
            Paragraph page2Paragraph5 = new Paragraph("Sandumini Wanigasinghe,", FONT_13);
            page2Paragraph5.setSpacingBefore(50f);
            document.add(page2Paragraph5);

            Paragraph page2Paragraph6 = new Paragraph(divisionType, FONT_13);
            page2Paragraph6.setSpacingBefore(30f);
            document.add(page2Paragraph6);

            File imageContactFile = new File(DataUtil.MEDIA_BASE_PATH + "/resources/contact_info.jpg");
            byte[] imageContactFileData = Files.readAllBytes(imageContactFile.toPath());
            Image imageContact = Image.getInstance(imageContactFileData);
            imageContact.scaleToFit(500.0f, 97.0f);
            imageContact.setAbsolutePosition(document.leftMargin(), document.bottomMargin());
            document.add(imageContact);

            // Remember TOC page number
            int tocPageNumber = writer.getPageNumber();

            document.newPage();

            // Create the Table of Contents title
            Paragraph page3Paragraph1 = new Paragraph("TABLE OF CONTENTS", FONT_BOLD_16);
            page3Paragraph1.setSpacingAfter(50);
            page3Paragraph1.setAlignment(Element.ALIGN_CENTER);
            document.add(page3Paragraph1);

            document.newPage();
            addSection(document, writer, tocEntries, "Important Information for the Landlord and Tenant");

            //Insert a Logo
            addLogo(document, Image.ALIGN_RIGHT, 209.28f, 56.64f);

            document.add(new Paragraph("Important Information for the Landlord and Tenant", FONT_BOLD_BLUE_16));

            // page2 Paragraph 2,
            Paragraph page4Paragraph2 = new Paragraph("The enclosed report has been compiled by Safetynet (Private) Limited. Should you have any questions or queries related to the information within this report, please do not hesitate to contact Safetynet (Private) Limited directly on 0777410444 or by emailing rentals@bimsara.com. Reports produced by Safetynet (Private) Limited includes fair and accurate descriptions of the condition and contents of the property at the time of the appointment.", FONT_13);
            page4Paragraph2.setSpacingBefore(30f);
            page4Paragraph2.setSpacingAfter(30f);
            page4Paragraph2.setLeading(20f);
            page4Paragraph2.setAlignment(Element.ALIGN_JUSTIFIED);
            document.add(page4Paragraph2);

            // Create a numbered list
            List numberedList = new List(List.ORDERED);

            ListItem item1 = new ListItem("Any disagreement with the contents of this report should be notified, by emailing to rentals@bimsara.com, Safetynet (Private) Limited for review no later than 10 working days from completion of the inspection. After this time, it will be deemed that all parties are in agreement as to the content and accuracy of the report. The signatures provided by the tenants are in agreement with the cleaning summary, inventory, meter readings and hand over or hand back of keys.", FONT_12);
            item1.setAlignment(Element.ALIGN_JUSTIFIED);
            item1.setLeading(20f);
            item1.setSpacingAfter(30f);
            numberedList.add(item1);

            ListItem item2 = new ListItem("Our staff members are submitted to an extensive internal training programme; however, they are not experts in fabrics, woods, materials, antiques, plant life, etc. nor are they qualified surveyors. The terminology used to describe the items herein should be used for identification purposes only.", FONT_12);
            item2.setAlignment(Element.ALIGN_JUSTIFIED);
            item2.setLeading(20f);
            numberedList.add(item2);

            String boldText3 = "Items left in the property for use by the tenants ";
            String text3 = "-Should a selection of un-matching items be left in the property (for instance, glasses), they will be counted and noted as such, and like for like replacements during the tenancy will not be deemed tenant cost. Should matching sets be left for the tenant's use, any damages made or items missing at the end of the tenancy will be a cost to the tenants, and a contribution made to replace the item and not the whole set. Safetynet (Private) Limited is not aware of any items have been recently purchased and as such we will only comment on their condition. New is only stated if an item is still within its packaging.";
            ListItem item3 = getNumberedListItem(boldText3, text3);
            numberedList.add(item3);

            String boldText4 = "Items stored in the property ";
            String text4 = "- (in bin bags/ boxes/ cupboards/ closets/ drawers etc) will not be inspected and no detailed comments will be made in the report with regard to their contents; however, a comment will be made to identify the bin bag/box, etc. Should the contents be required to be included in the inventory report, arrangements must be made by the managing party to position items within the rooms required for inspection by Safetynet (Private) Limited staff.";
            ListItem item4 = getNumberedListItem(boldText4, text4);
            numberedList.add(item4);

            String boldText5 = "Fire safety labels ";
            String text5 = "– where they are seen, they will be noted; however, it should not be interpreted to mean that the item complies with current fire safety regulations.";
            ListItem item5 = getNumberedListItem(boldText5, text5);
            numberedList.add(item5);

            String boldText6 = "Furniture and soft furnishings ";
            String text6 = "where physically possible (within the staffs' capability) will be moved and the area behind/beneath inspected. Where items cannot be moved it will be noted in the body of the report that the item was not moved and the area behind/beneath not inspected. However, should any damage be caused due to this test, Safetynet (Private) Limited cannot be held responsible in any way, nor will Safetynet (Private) Limited reimburse any persons for any damage caused to the property. The following items, in most cases, will not be moved by Safetynet (Private) Limited in order to avoid damage being caused to the property, and in the safety interests of our staff.\n"
                    + "\n\n"
                    + "•	Sofas and Armchairs                                                   •  Chest of Drawers\n"
                    + "•	TV’s and TV units                                                       •  Desks\n"
                    + "•	Washing machines, Dryers, Fridges, and Freezers     •  Book cases\n"
                    + "•	Kitchen tables, Dining table                                        •  Display cabinets\n"
                    + "•	Any wall mounted item                                               •  Wardrobes\n"
                    + "•	Iron or heavy wooden outside furniture                      •  Bedside tables\n"
                    + "•	Rugs or mats will be lifted or rolled out in order to check the condition of the flooring beneath them, providing that no obstructing items have been placed on top of the rug or mat.\n"
                    + "\n\n"
                    + "Although the above items have been outlined, whether or not we are able to move furniture it at the discretion of our staff, it depends on the type of furniture and our staff capability to safely move the items, without causing damage to the item, the area around it, or the staff concerned. Linen should be freshly washed and thoroughly dried for both check in and"
                    + " \n"
                    + "check out and should be left in the relevant rooms for inspection. Please be aware that if beds are made up, the linen for the bed will be stripped and inspected but the bed will not be returned to a made-up state, therefore were commend that the linen is left folded in the relevant room where it will be refolded once inspected. Items deemed by our clerk to be of little or no value will be purposefully excluded from the inventory report, for instance; magazines, books, telephone directories, perishables, house plants, cleaning products, etc.";
            ListItem item6 = getNumberedListItem(boldText6, text6);
            numberedList.add(item6);

            String boldText7 = "Manuals ";
            String text7 = "- It is recommended that copies of operating manuals for appliances are left in the property for tenant use, these will be noted in the body of our reports at both the check in and check out, and photographed at both inspections.";
            ListItem item7 = getNumberedListItem(boldText7, text7);
            numberedList.add(item7);

            String boldText8 = "Keys ";
            String text8 = "- Any keys left in the property will be noted in the body of our report, but will not form part of the signed declaration. Only keys handed to us by the landlord will form part of the signed declaration.";
            ListItem item8 = getNumberedListItem(boldText8, text8);
            numberedList.add(item8);

            String boldText9 = "Outside areas ";
            String text9 = "- Refer to your tenancy agreement to determine whether the garden is the responsibility of the tenants or landlord during the tenancy. It is expected that general garden maintenance is carried out by the tenant during the tenancy and should be in, at least, seasonal condition throughout the duration of the tenancy.";
            ListItem item9 = getNumberedListItem(boldText9, text9);
            numberedList.add(item9);

            String boldText10 = "Water Supplied Items ";
            String text10 = "– Safetynet (Private) Limited will test the flushes of all WC’s, and all taps will be turned on and off to test the water supply. However, should any damage be caused due to any of these tests, Safetynet (Private) Limited cannot be held responsible in any way, nor will Safetynet (Private) Limited reimburse any persons for any damage caused to the property.";
            ListItem item10 = getNumberedListItem(boldText10, text10);
            numberedList.add(item10);

            ListItem item11 = new ListItem("Please note that Safetynet (Private) Limited staff members are not responsible for testing the following items. Should any faults be discovered, these should be reported directly to the Landlord, and not to Safetynet (Private) Limited Management.\n\n"
                    + "•	Testing appliances.\n"
                    + "•	Testing electrical items\n"
                    + "•	Testing alarms and/ or alarm sensors.\n"
                    + "•	Inspecting the loft, attic or cellar and its contents unless requested by the landlord/tenant. To inspect this area, it must be within the physical capability of the inventory staff.", FONT_13);
            item11.setAlignment(Element.ALIGN_JUSTIFIED);
            item11.setLeading(20f);
            item11.setSpacingBefore(25f);
            numberedList.add(item11);

            String boldText12 = "Reports ";
            String text12 = "- will be emailed to the Landlord 48 hours after the inspection is carried out. Safetynet (Private) Limited will only release to the landlord in duplicate and it is the responsibility of the landlord to share the report with the tenant.";
            ListItem item12 = getNumberedListItem(boldText12, text12);
            numberedList.add(item12);

            String boldText13 = "Inventory/Check in ";
            String text13 = "- The inventory is compiled to offer a fair and accurate description of the property and its contents at the time of the appointment. It will include any dilapidation issues and the general cleanliness of the property.";
            ListItem item13 = getNumberedListItem(boldText13, text13);
            numberedList.add(item13);

            ListItem item14 = new ListItem("Please be aware that any item left not clean at check out, where it was clean at check in will be a cost to the tenants, no cleaning issues at a check out will be apportioned to Fair Wear and Tear. Please note that if the property was professionally cleaned at the check in, it should be professionally cleaned at the checkout. In order for Safetynet (Private) Limited to make note of this, copies of receipts for the professional cleaning must be available at the check in/out", FONT_12);
            item14.setLeading(20f);
            item14.setSpacingBefore(25f);
            item14.setAlignment(Element.ALIGN_JUSTIFIED);
            numberedList.add(item14);

            ListItem item15 = new ListItem("If items of furniture have been moved during the tenancy these should be moved back to their original position. Items not found it their correct original place will be chargeable to the tenant as a cost to replace or reposition; it is not the responsibility of the landlord to reposition these items.", FONT_12);
            item15.setLeading(20f);
            item15.setSpacingBefore(25f);
            item15.setAlignment(Element.ALIGN_JUSTIFIED);

            numberedList.add(item15);

            ListItem item16 = new ListItem();
            Chunk chunkBold = new Chunk("Should you wish to discuss any of these points in further detail, a member of our management team will be happy to assist. They can be contacted by telephone on 077410444, by email to rentals@bimsara.com, or in writing to:\n\n");
            chunkBold.setFont(FONT_12);
            Chunk chunk = new Chunk("Safetynet (Private) Limited,\n No. 199/58,\n Rajagiriya Road, Rajagiriya.");
            chunk.setFont(FONT_BOLD_12);
            Phrase phrase = new Phrase();
            phrase.add(chunkBold);
            phrase.add(chunk);
            item16.add(phrase);
            item16.setLeading(20f);
            item16.setSpacingBefore(25f);
            item16.setAlignment(Element.ALIGN_JUSTIFIED);
            numberedList.add(item16);

            // Add the list to the document
            document.add(numberedList);

            document.newPage();

            addSection(document, writer, tocEntries, "Pictures of Inventory Items");

            Paragraph addressParagraph = new Paragraph(addressStr, FONT_BOLD_16);
            addressParagraph.setAlignment(Element.ALIGN_CENTER);
            addressParagraph.setSpacingBefore(10);
            addressParagraph.setSpacingAfter(10);

            Paragraph picturesTitleP1 = new Paragraph("Pictures of Inventory Items", FONT_BOLD_BLUE_16);
            picturesTitleP1.setAlignment(Element.ALIGN_CENTER);
            document.add(picturesTitleP1);

            document.add(addressParagraph);

            System.out.println("-----------------inventoryItems---------------------");
            if (inventoryItems.size() > 0) {
                int mode = inventoryItems.size() % 3;
                PdfPTable table = new PdfPTable(3);
                table.setWidthPercentage(100);
                table.setSpacingBefore(10f);
                table.setSpacingAfter(10f);

                System.out.println("inventoryItems size---------------------" + inventoryItems.size());
                for (JsonElement attachedPhoto : inventoryItems) {
                    com.google.gson.JsonObject image = attachedPhoto.getAsJsonObject().getAsJsonObject("image");
                    if (image != null) {
                        String documentId = image.get("documentId").getAsString();
                        String imageId = image.get("imageId").getAsString();
                        //System.out.println("documentId---------------------" + documentId);
                        PdfPCell cell = createImageCell(documentId, imageId);
                        if (cell != null) {
                            table.addCell(cell);
                        }
                    }

                }
                if (mode > 0) {
                    for (int i = mode; i < 3; i++) {
                        PdfPCell cell = new PdfPCell(new Paragraph());
                        cell.setBorder(Rectangle.NO_BORDER);
                        table.addCell(cell);
                    }
                }

                // Add the table to the document
                document.add(table);
            } else {
                System.out.println("-----------------inventoryItems not found---------------------");
            }

            document.newPage();
            addSection(document, writer, tocEntries, "Inventory Items");

            Paragraph inventoryTitleP1 = new Paragraph("Inventory Items", FONT_BOLD_BLUE_16);
            inventoryTitleP1.setAlignment(Element.ALIGN_CENTER);
            document.add(inventoryTitleP1);

            document.add(addressParagraph);

            PdfPTable tableInventory = new PdfPTable(5);
            tableInventory.setWidthPercentage(100);

            float[] columnWidths = {2f, 4f, 1f, 2f, 2f};
            tableInventory.setWidths(columnWidths);

            tableInventory.addCell(createTextCell("Area", FONT_BOLD_12, true));
            tableInventory.addCell(createTextCell("Item Description", FONT_BOLD_12, true));
            tableInventory.addCell(createTextCell("Qty", FONT_BOLD_12, true));
            tableInventory.addCell(createTextCell("Picture Ref#", FONT_BOLD_12, true));
            tableInventory.addCell(createTextCell("Value (Rs.)", FONT_BOLD_12, true));
            HashMap<String, DOInventoryItem> items = getInventoryItemList(inventoryItems);
            ArrayList<ArrayList<DOInventoryItem>> listOfList = getInventoryListOfList(items);

            System.out.println("---------------------------------------------------------------------");
            for (ArrayList<DOInventoryItem> list : listOfList) {

                if (!list.isEmpty()) {
                    // Create a cell that spans 2 rows
                    PdfPCell mergedCell = createTextCell(list.get(0).getLocation(), FONT_11, true);
                    mergedCell.setRowspan(list.size());  // Spanning across 2 rows
                    mergedCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    mergedCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                    tableInventory.addCell(mergedCell);
                    for (DOInventoryItem inventoryItem : list) {
                        System.out.println(inventoryItem.getLocation() + " | " + inventoryItem.getName() + " | " + inventoryItem.getQuantity() + " | " + inventoryItem.getImageId());
                        tableInventory.addCell(createTextCell(inventoryItem.getName(), FONT_11, false));
                        tableInventory.addCell(createTextCell("" + inventoryItem.getQuantity(), FONT_11, true));
                        tableInventory.addCell(createTextCell(inventoryItem.getImageId(), FONT_11, true));
                        tableInventory.addCell(createTextCell(inventoryItem.getValue(), FONT_11, true));

                    }
                }

                System.out.println("---------------------------------------------------------------------");
            }

            document.add(tableInventory);

            document.newPage();

            // System.out.println("------------------------Annexure Start---------------------------------------------");
            addSection(document, writer, tocEntries, "Annexure");
            Paragraph annexureTitleP1 = new Paragraph("Annexure", FONT_BOLD_BLUE_16);
            annexureTitleP1.setAlignment(Element.ALIGN_CENTER);
            document.add(annexureTitleP1);

            if (lastPaidBills != null) {
                ArrayList<String> bills = new ArrayList<>();
                boolean water = lastPaidBills.has("water") ? lastPaidBills.get("water").getAsBoolean() : false;
                if (water) {
                    bills.add("Water");
                }
                boolean electricity = lastPaidBills.has("electricity") ? lastPaidBills.get("electricity").getAsBoolean() : false;
                if (electricity) {
                    bills.add("Electricity");
                }
                boolean slt = lastPaidBills.has("slt") ? lastPaidBills.get("slt").getAsBoolean() : false;
                if (slt) {
                    bills.add("SLT");
                }
                boolean tv = lastPaidBills.has("tv") ? lastPaidBills.get("tv").getAsBoolean() : false;
                if (tv) {
                    bills.add("TV");
                }
                if (!bills.isEmpty()) {
                    String strTest = "";
                    if (bills.size() > 1) {
                        String last = bills.remove(bills.size() - 1);
                        strTest = String.join(", ", bills);
                        strTest = strTest + " & " + last;
                    } else {
                        strTest = bills.get(0);
                    }
                    Paragraph annexureP2 = new Paragraph("Final " + strTest + " Payments done by the Landlord", FONT_14);
                    annexureP2.setAlignment(Element.ALIGN_CENTER);
                    annexureP2.setSpacingBefore(25f);
                    document.add(annexureP2);
                }

            }

            document.newPage();

            PdfPTable tableOrder = new PdfPTable(3);
            tableOrder.setWidthPercentage(100);

            float[] columnWidthsOrder = {3f, 1f, 4f};
            tableOrder.setWidths(columnWidthsOrder);

            tableOrder.addCell(createTextCellNoBorder("Handed-over in Good Order", FONT_14, false));
            tableOrder.addCell(createTextCellNoBorder(":", FONT_14, true));
            tableOrder.addCell(createTextCellNoBorder(". . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . .", FONT_11, false));
            tableOrder.addCell(createTextCellNoBorder("Received in Good Order", FONT_14, false));
            tableOrder.addCell(createTextCellNoBorder(":", FONT_14, true));
            tableOrder.addCell(createTextCellNoBorder(". . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . .", FONT_11, false));
            tableOrder.addCell(createTextCellNoBorder("Date", FONT_14, false));
            tableOrder.addCell(createTextCellNoBorder(":", FONT_14, true));
            tableOrder.addCell(createTextCellNoBorder(". . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . .", FONT_11, false));
            document.add(tableOrder);

            document.add(new Paragraph("\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n"));
            Paragraph annexureP3 = new Paragraph("- End of Report -", FONT_BOLD_16);
            annexureP3.setAlignment(Element.ALIGN_CENTER);
            document.add(annexureP3);

            // System.out.println("------------------------Annexure End---------------------------------------------");
            // PDF Clos
            document.close();

            // Second pass: Create a new PDF with TOC inserted on second page
            PdfReader reader = new PdfReader(baos.toByteArray());
            PdfStamper stamper = new PdfStamper(reader, new FileOutputStream(outpuPath));

            // Add TOC to second page
            PdfContentByte cb = stamper.getOverContent(tocPageNumber);
            ColumnText ct = new ColumnText(cb);
            ct.setSimpleColumn(document.left(), document.bottom(), document.right(), document.top() - 50);

            for (TocEntry entry : tocEntries) {
                Chunk titleChunk = new Chunk(entry.title, FONT_12);
                Chunk pageChunk = new Chunk("  " + entry.pageNumber, FONT_12);
                Paragraph tocEntry = new Paragraph();
                tocEntry.add(titleChunk);

                // Add dotted line
                DottedLineSeparator dls = new DottedLineSeparator();
                dls.setPercentage(0); // Adjust as needed for line length
                tocEntry.add(new Chunk(dls));
                tocEntry.add(pageChunk);
                ct.addElement(tocEntry);
                ct.addElement(Chunk.NEWLINE);
            }

            ct.go();
            stamper.close();
            reader.close();

            System.out.println("PDF Created Successfully!");

            return outpuPath;
        } catch (Exception e) {
            System.out.println("Error.." + e);
            throw new InvalidInputException("PDF Create Error");
        }
    }

    private ListItem getNumberedListItem(String boldText, String text) {
        ListItem item = new ListItem();
        Chunk chunkBold = new Chunk(boldText);
        chunkBold.setFont(FONT_BOLD_12);
        Chunk chunk = new Chunk(text);
        chunk.setFont(FONT_12);
        Phrase phrase = new Phrase();
        phrase.add(chunkBold);
        phrase.add(chunk);
        item.add(phrase);
        item.setSpacingBefore(25f);
        item.setLeading(20f);
        item.setAlignment(Element.ALIGN_JUSTIFIED);
        return item;
    }

    // Helper method to create a PdfPCell containing an image
    private static PdfPCell createImageCell(String documentId, String imageId) {
        PdfPCell cell = null;
        try {
            //documentId = "d1";
            File imageFile = new File(DataUtil.MEDIA_BASE_PATH + "/" + documentId + "/thumb/" + documentId + ".png");
            if (imageFile.isFile()) {
                PdfPTable tableCell = new PdfPTable(1);
                byte[] imageData = Files.readAllBytes(imageFile.toPath());
                Image img = Image.getInstance(imageData);
                img.scaleToFit(100, 100); // Resize image to fit
                PdfPCell cellImage = new PdfPCell(img, true);
                cellImage.setBorder(Rectangle.NO_BORDER);
                tableCell.addCell(cellImage);
                Paragraph pImageId = new Paragraph(imageId, FontFactory.getFont(FontFactory.TIMES_BOLD, 13));
                pImageId.setAlignment(Element.ALIGN_CENTER);
                PdfPCell imageIdCell = new PdfPCell(pImageId);
                imageIdCell.setPadding(10);
                imageIdCell.setHorizontalAlignment(cell.ALIGN_CENTER);
                imageIdCell.setBorder(Rectangle.NO_BORDER);
                tableCell.addCell(imageIdCell);

                cell = new PdfPCell(tableCell);
                //cell.setBorder(Rectangle.BOX); // Add border
                cell.setBorder(Rectangle.NO_BORDER);
                cell.setPadding(10); // Add padding
            } else {
                System.out.println("img not fount");
                cell = new PdfPCell(new Paragraph());
                cell.setBorder(Rectangle.NO_BORDER);

            }

            return cell;
        } catch (Exception e) {
            e.printStackTrace();
            return new PdfPCell(new Paragraph("Image not found")); // If image is missing
        }
    }
    // Helper method to create a PdfPCell without a border

    private static PdfPCell createTextCell(String text, Font font, boolean center) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        if (center) {
            cell.setHorizontalAlignment(cell.ALIGN_CENTER);
        }
        cell.setPadding(5);
        return cell;
    }

    private HashMap<String, DOInventoryItem> getInventoryItemList(com.google.gson.JsonArray inventoryItems) {
        HashMap<String, DOInventoryItem> items = new LinkedHashMap<>();

        if (inventoryItems != null) {
            for (JsonElement jsonElement : inventoryItems) {

                com.google.gson.JsonObject inventoryItem = jsonElement.getAsJsonObject();
                String location = inventoryItem.has("location") ? inventoryItem.get("location").getAsString() : "-";
                String name = inventoryItem.has("name") ? inventoryItem.get("name").getAsString() : "-";
                int quantity = 0;
                try {
                    quantity = inventoryItem.has("quantity") ? inventoryItem.get("quantity").getAsInt() : 0;
                } catch (Exception e) {
                    System.out.println(name);
                }
                String imageId = "";
                com.google.gson.JsonObject image = inventoryItem.getAsJsonObject("image");
                if (image != null) {
                    imageId = image.has("imageId") ? image.get("imageId").getAsString() : "-";
                }
                String value = inventoryItem.has("value") ? inventoryItem.get("value").getAsString() : "-";
                String key = location.trim() + "#" + name.trim();
                //System.out.println("key : " + key);
                if (items.containsKey(key)) {
                    DOInventoryItem item = items.get(key);
                    item.add(quantity, imageId);
                } else {
                    DOInventoryItem item = new DOInventoryItem(location, name, quantity, imageId, value);
                    items.put(key, item);
                }
            }
        }

        return items;

    }

    private ArrayList<ArrayList<DOInventoryItem>> getInventoryListOfList(HashMap<String, DOInventoryItem> items) {
        ArrayList<ArrayList<DOInventoryItem>> listOfList = new ArrayList<>();
        String area = "";
        ArrayList<DOInventoryItem> dataList = new ArrayList<>();
        for (Map.Entry<String, DOInventoryItem> entry : items.entrySet()) {
            //String key = entry.getKey();
            DOInventoryItem value = entry.getValue();
            String location = value.getLocation();
            if (!area.isEmpty() && !location.equals(area)) {
                listOfList.add(dataList);
                dataList = new ArrayList<>();
                area = "";
            }
            area = location;
            dataList.add(value);

        }

        if (!dataList.isEmpty()) {
            listOfList.add(dataList);
        }
        return listOfList;
    }

    private static PdfPCell createTextCellNoBorder(String text, Font font, boolean center) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        if (center) {
            cell.setHorizontalAlignment(cell.ALIGN_CENTER);
        }
        //cell.setPadding(10);
        cell.setPaddingBottom(30);
        cell.setPaddingTop(30);
        cell.setBorder(Rectangle.NO_BORDER);
        return cell;
    }
}
