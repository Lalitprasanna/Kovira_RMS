package com.kovira.rms.service;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

import com.kovira.rms.model.Order;
import com.kovira.rms.model.OrderItem;

import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

@Service
public class PdfService {

    public ByteArrayInputStream generateInvoice(
            Order order) {

        Document document =
                new Document();

        ByteArrayOutputStream out =
                new ByteArrayOutputStream();

        try {

            PdfWriter.getInstance(
                    document,
                    out);

            document.open();

            Font titleFont =
                    FontFactory.getFont(
                            FontFactory.HELVETICA_BOLD,
                            20);

            Paragraph title =
                    new Paragraph(
                            "Kovira Heritage Invoice",
                            titleFont);

            title.setAlignment(
                    Element.ALIGN_CENTER);

            document.add(title);

            document.add(
                    new Paragraph(" "));

            document.add(
                    new Paragraph(
                            "Order Number : "
                                    + order.getOrderNumber()));

            document.add(
                    new Paragraph(
                            "Order Date : "
                                    + order.getOrderDate()));

            document.add(
                    new Paragraph(
                            "Status : "
                                    + order.getStatus()));

            document.add(
                    new Paragraph(" "));

            PdfPTable table =
                    new PdfPTable(4);

            table.setWidthPercentage(100);

            table.addCell("Product");
            table.addCell("Price");
            table.addCell("Quantity");
            table.addCell("Total");

            for(OrderItem item :
                    order.getItems()) {

                table.addCell(
                        item.getProduct()
                                .getName());

                table.addCell(
                        String.valueOf(
                                item.getPrice()));

                table.addCell(
                        String.valueOf(
                                item.getQuantity()));

                table.addCell(
                        String.valueOf(
                                item.getPrice()
                                        * item.getQuantity()));
            }

            document.add(table);

            document.add(
                    new Paragraph(" "));

            document.add(
                    new Paragraph(
                            "Grand Total : ₹"
                                    + order.getTotalAmount()));

            document.close();

        } catch (Exception e) {

            e.printStackTrace();
        }

        return new ByteArrayInputStream(
                out.toByteArray());
    }
}