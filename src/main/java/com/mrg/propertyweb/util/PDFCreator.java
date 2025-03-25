package com.mrg.propertyweb.util;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import com.mrg.propertyweb.dataobject.DOHouse;
import com.mrg.propertyweb.dataobject.DOWorkflow;
import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.exceptions.InvalidInputException;
import java.awt.Color;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

public class PDFCreator {

    public static void main(String[] args) {
        try {
            DataUtil.MEDIA_BASE_PATH = "D:\\spk\\propertyweb";
            String reportId = "9a7c5003-7559-41aa-b98f-feb130cd7106_8c2008f4-2750-4917-a8f2-34fc4178b368";
            DOHouse house = new DOHouse();
            house.setPid("9a7c5003-7559-41aa-b98f-feb130cd7106");
            house.setPropertyId("LH03613");
            house.setRentOrSell("RENT");
            house.setAddressAssessmentNo("258");
            house.setAddressStreetName("276/9");
            house.setAddressTown("Beddagana");
            house.setPreviewImageUrl("/media?thumb=true&mediaId=b288cdbe-2cdb-4da8-b479-230690c6a306");

            ArrayList<DOWorkflow> workflowList = new ArrayList<>();

            PDFCreator c = new PDFCreator();
            c.houseReport(reportId, house, workflowList);
        } catch (CustomException e) {
            System.out.println("Error.." + e);
        }
    }

    public String formatDate(long epochTime) {
        if (epochTime == 0) {
            return "";
        }
        Date date = new Date(epochTime * 1000); // Convert seconds to milliseconds
        SimpleDateFormat dayFormat = new SimpleDateFormat("d");
        SimpleDateFormat monthYearFormat = new SimpleDateFormat("MMMM yyyy");

        int day = Integer.parseInt(dayFormat.format(date));
        String suffix = getDaySuffix(day);

        return day + suffix + " " + monthYearFormat.format(date);
    }

    private String getDaySuffix(int day) {
        if (day >= 11 && day <= 13) {
            return "th";
        }
        switch (day % 10) {
            case 1:
                return "st";
            case 2:
                return "nd";
            case 3:
                return "rd";
            default:
                return "th";
        }
    }

    private void addLogo(Document document) throws IOException {
        Path filePath = Paths.get("./src/main/resources/logo.jpg");
        // Load Image Data as Bytes
        File imageLogoFile = filePath.toFile();
        byte[] imageLogoData = Files.readAllBytes(imageLogoFile.toPath());
        Image imageLogo = Image.getInstance(imageLogoData);

        imageLogo.scaleToFit(200, 70); // Width x Height
        imageLogo.setAlignment(Image.ALIGN_CENTER);

        document.add(imageLogo);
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

            Document document = new Document(PageSize.A4, 50, 50, 50, 50);
            PdfWriter.getInstance(document, new FileOutputStream(outpuPath));
            document.open();

            addLogo(document);

            // Title 
            Font titleFont = FontFactory.getFont(FontFactory.TIMES_BOLD, 20, new Color(79, 129, 189));
            String divisionType = house.getRentOrSell().equals("RENT") ? "RENTAL DIVISION" : "SALE DIVISION";
            Paragraph title = new Paragraph(divisionType, titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            Font title2Font = FontFactory.getFont(FontFactory.TIMES_BOLD, 14, new Color(79, 129, 189));
            Paragraph title2 = new Paragraph("CONDITION REPORT AND SCHEDULE OF \nINVENTORY FOR " + house.getPropertyId(), title2Font);
            title2.setAlignment(Element.ALIGN_CENTER);
            document.add(title2);

            if (house.getPreviewImageUrl() != null && house.getPreviewImageUrl().length() > 36) {
                String mediaId = house.getPreviewImageUrl().substring(house.getPreviewImageUrl().length() - 36);
                // Load Image Data as Bytes
                //File imageFile = new File(DataUtil.MEDIA_BASE_PATH + "/" + mediaId + "/thumb/" + mediaId + ".png"); // Change to your file path
                File filePath = new File(DataUtil.MEDIA_BASE_PATH + "/" + mediaId);
                if (filePath.isDirectory()) {
                    File[] files = filePath.listFiles();
                    if (files.length > 0) {
                        File imageFile = files[0];
                        byte[] imageData = Files.readAllBytes(imageFile.toPath());
                        Image image = Image.getInstance(imageData);
                        image.scaleToFit(400, 300); // Width x Height
                        image.setAlignment(Image.ALIGN_CENTER);
                        document.add(image);
                    }

                }
            }

            // Title 
            Font addressFont = FontFactory.getFont(FontFactory.TIMES_BOLD, 16);
            String addressStr = "ADDRESS: \n" + house.getAddressAssessmentNo() + ", " + house.getAddressStreetName() + ", " + house.getAddressTown() + "";
            Paragraph address = new Paragraph(addressStr, addressFont);
            address.setAlignment(Element.ALIGN_CENTER);
            address.setSpacingBefore(10);
            document.add(address);

            String checkInPerson = "";
            String checkOutPerson = "";
            long checkInTime = 0;
            long checkOutTime = 0;
            for (DOWorkflow dOWorkflow : workflowList) {
                if (dOWorkflow.getName().equals("INVENTORY")) {
                    com.google.gson.JsonObject data = dOWorkflow.getData();
                    if (data != null) {
                        checkInPerson = data.get("checkInPerson").getAsString();
                        checkOutPerson = data.get("checkOutPerson").getAsString();
                        checkInTime = data.get("checkInTime").getAsLong();
                        checkOutTime = data.get("checkOutTime").getAsLong();
                    }
                }
            }

            Font contentFont = FontFactory.getFont(FontFactory.TIMES, 14);
            Paragraph content = new Paragraph("Date of Check-In                     :           " + formatDate(checkInTime), contentFont);
            content.add("\n\nCheck-In by                             :           " + checkInPerson);
            content.add("\n\nDate of Check-Out                  :           " + formatDate(checkOutTime));
            content.add("\n\nCheck-Out by                          :           " + checkOutPerson);
            content.setSpacingBefore(20);
            document.add(content);
            // PDF Clos
            document.close();

            System.out.println("PDF Created Successfully!");

            return outpuPath;
        } catch (Exception e) {
            System.out.println("Error.." + e);
            throw new InvalidInputException("PDF Create Error");
        }
    }
}
