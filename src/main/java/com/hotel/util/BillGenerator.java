package com.hotel.util;

import com.hotel.model.Customer;
import com.hotel.model.Room;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

import java.io.FileOutputStream;
import java.time.format.DateTimeFormatter;


public class BillGenerator {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd-MMM-yyyy");

    public static String generateBill(Customer c, Room room) throws Exception {
        String filename = "bill_" + c.getName().replaceAll("\\s+", "_")
                          + "_Room" + c.getRoomNumber() + ".pdf";

        Document doc = new Document(PageSize.A4, 50, 50, 60, 50);
        PdfWriter writer = PdfWriter.getInstance(doc, new FileOutputStream(filename));
        doc.open();

        // ---- Fonts
        Font titleFont   = new Font(Font.FontFamily.HELVETICA, 22, Font.BOLD,   new BaseColor(0x1A, 0x1A, 0x2E));
        Font headerFont  = new Font(Font.FontFamily.HELVETICA, 11, Font.BOLD,   BaseColor.WHITE);
        Font normalFont  = new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL, BaseColor.DARK_GRAY);
        Font boldFont    = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD,   BaseColor.DARK_GRAY);
        Font totalFont   = new Font(Font.FontFamily.HELVETICA, 13, Font.BOLD,   new BaseColor(0x0F, 0x3D, 0x1E));

    
        Paragraph hotelName = new Paragraph("🏨  GRAND HORIZON HOTEL", titleFont);
        hotelName.setAlignment(Element.ALIGN_CENTER);
        doc.add(hotelName);

        Paragraph sub = new Paragraph("Premium Hospitality | MG Road, Udupi - 576101 | +91 98765 43210", normalFont);
        sub.setAlignment(Element.ALIGN_CENTER);
        doc.add(sub);

        doc.add(new Paragraph(" "));
        addLine(doc);
        doc.add(new Paragraph(" "));

        // ---- Invoice Title
        Paragraph inv = new Paragraph("INVOICE / BILL OF CHARGES", boldFont);
        inv.setAlignment(Element.ALIGN_CENTER);
        doc.add(inv);
        doc.add(new Paragraph(" "));

        // ---- Customer & Room info table
        PdfPTable info = new PdfPTable(2);
        info.setWidthPercentage(100);
        info.setSpacingBefore(6f);

        addInfoCell(info, "Guest Name",   c.getName(),             boldFont, normalFont);
        addInfoCell(info, "Room Number",  "#" + c.getRoomNumber(), boldFont, normalFont);
        addInfoCell(info, "Phone",        c.getPhone(),            boldFont, normalFont);
        addInfoCell(info, "Room Type",    room.getType(),          boldFont, normalFont);
        addInfoCell(info, "Email",        c.getEmail(),            boldFont, normalFont);
        addInfoCell(info, "Amenities",    room.getAmenities(),     boldFont, normalFont);
        addInfoCell(info, "ID Proof",     c.getIdProof(),          boldFont, normalFont);
        addInfoCell(info, "Price/Night",  "₹" + String.format("%.2f", room.getPricePerNight()), boldFont, normalFont);
        addInfoCell(info, "Check-In",     c.getCheckIn().format(FMT),  boldFont, normalFont);
        addInfoCell(info, "Check-Out",    c.getCheckOut().format(FMT), boldFont, normalFont);
        addInfoCell(info, "No. of Nights", String.valueOf(c.getNights()), boldFont, normalFont);
        addInfoCell(info, "Discount",     c.getDiscountType() + " (" + (int)c.getDiscountPct() + "%)", boldFont, normalFont);

        doc.add(info);
        doc.add(new Paragraph(" "));

        // ---- Charges breakdown table
        PdfPTable charges = new PdfPTable(new float[]{4, 2, 2, 2});
        charges.setWidthPercentage(100);
        charges.setSpacingBefore(10f);

        // header row
        BaseColor headerBg = new BaseColor(0x1A, 0x1A, 0x2E);
        for (String h : new String[]{"Description", "Nights", "Rate (₹)", "Amount (₹)"}) {
            PdfPCell cell = new PdfPCell(new Phrase(h, headerFont));
            cell.setBackgroundColor(headerBg);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setPadding(6);
            charges.addCell(cell);
        }

        // data row
        double base = c.getNights() * room.getPricePerNight();
        addChargeRow(charges, "Room Charges (" + room.getType() + ")",
                String.valueOf(c.getNights()),
                String.format("%.2f", room.getPricePerNight()),
                String.format("%.2f", base), normalFont);

        if (c.getDiscountPct() > 0) {
            double disc = base * c.getDiscountPct() / 100.0;
            addChargeRow(charges, "Discount (" + c.getDiscountType() + " " + (int)c.getDiscountPct() + "%)",
                    "-", "-", String.format("-%.2f", disc), normalFont);
        }

        doc.add(charges);
        doc.add(new Paragraph(" "));

        // ---- Total
        Paragraph total = new Paragraph("TOTAL AMOUNT PAYABLE:  ₹ " + String.format("%.2f", c.getTotalBill()), totalFont);
        total.setAlignment(Element.ALIGN_RIGHT);
        doc.add(total);

        doc.add(new Paragraph(" "));
        addLine(doc);
        doc.add(new Paragraph(" "));

        // ---- Footer
        Paragraph footer = new Paragraph("Thank you for choosing Grand Horizon Hotel! We hope to see you again.", normalFont);
        footer.setAlignment(Element.ALIGN_CENTER);
        doc.add(footer);

        doc.close();
        return filename;
    }

    // -------------------------------------------------------------------------
    private static void addInfoCell(PdfPTable t, String label, String value,
                                    Font lf, Font vf) {
        PdfPCell lc = new PdfPCell(new Phrase(label + ": ", lf));
        lc.setBorder(Rectangle.NO_BORDER);
        lc.setPaddingBottom(4);

        PdfPCell vc = new PdfPCell(new Phrase(value, vf));
        vc.setBorder(Rectangle.NO_BORDER);
        vc.setPaddingBottom(4);

        t.addCell(lc);
        t.addCell(vc);
    }

    private static void addChargeRow(PdfPTable t, String desc, String nights,
                                     String rate, String amount, Font f) {
        for (String v : new String[]{desc, nights, rate, amount}) {
            PdfPCell c = new PdfPCell(new Phrase(v, f));
            c.setPadding(5);
            c.setHorizontalAlignment(v.equals(desc) ? Element.ALIGN_LEFT : Element.ALIGN_CENTER);
            t.addCell(c);
        }
    }

    private static void addLine(Document doc) throws DocumentException {
        Paragraph line = new Paragraph("─".repeat(90));
        line.setAlignment(Element.ALIGN_CENTER);
        doc.add(line);
    }
}
