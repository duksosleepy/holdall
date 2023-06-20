package com.xor.holdall.data.service.print;

import com.xor.groundwork.commons.utils.CalendarConverter;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.utils.GWConstants;
import com.xor.holdall.data.model.postal.PostalAddress;
import com.xor.holdall.data.model.salesorder.SalesOrder;
import com.xor.holdall.data.model.salesorder.SalesOrderItem;
import com.xor.holdall.data.model.salesorder.minimaldata.SalesOrderPaymentStatus;
import com.xor.holdall.data.model.salesorder.payments.CustomerPaymentApply;
import com.xor.holdall.data.repository.salesorder.SalesOrderRepository;
import com.xor.holdall.utils.SalesOrderUtils;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import java.awt.*;
import java.io.*;
import java.text.DecimalFormat;
import java.util.List;
import java.util.*;

/**
 * @author Shantanu A Bhosale
 */

@Service
public class SalesOrderInvoicePdfGenerator {
    private static final String FONT_PATH = "/fonts/gentium/GentiumBookPlus-Regular.ttf";

    private final SalesOrderRepository repo;

    private final Environment env;

    public SalesOrderInvoicePdfGenerator(SalesOrderRepository repo, Environment env) {
        this.repo = repo;
        this.env = env;
    }

    public static Point drawInstallmentTable(PDPage page, PDPageContentStream contentStream, float y, float margin,
                                             String[][] content) throws IOException {

        if (content != null) {

            final int rows = content.length;

            contentStream.setFont(PDType1Font.TIMES_ROMAN, 9);

            final int cols = 5;
            final float rowHeight = 8.5f;
            final float[] columnWidth = {50, 90, 67, 82, 100};
            final float tableWidth = 390;
            final String[] columnHeader = {"Sr", "Amount Paid", "Mode", "Date", "Instrument Details"};

            // //draw the rows
            float nexty = y;

            // draw the columns
            float nextx = margin;

            // Add text
            float textx = margin;
            float texty = y - 12;
            for (int i = -1; i < rows; i++) {

                float changedNexty = nexty;
                for (int j = 0; j < cols; j++) {
                    if (i < 0) {
                        String text = columnHeader[j];
                        Point linePrintWithWrap = PDFUtils.linePrintWithWrap(contentStream, textx, texty, true,
                                columnWidth[j], text, PDType1Font.TIMES_ROMAN, 12, rowHeight);
                        changedNexty = ((float) linePrintWithWrap.getY()) < changedNexty
                                ? ((float) linePrintWithWrap.getY())
                                : changedNexty;
                    } else {

                        String text = content[i][j];
                        Point linePrintWithWrap = PDFUtils.linePrintWithWrap(contentStream, textx, texty, true,
                                columnWidth[j], text, PDType1Font.TIMES_ROMAN, 10, rowHeight);
                        changedNexty = ((float) linePrintWithWrap.getY()) < changedNexty
                                ? ((float) linePrintWithWrap.getY())
                                : changedNexty;

                    }
                    textx += columnWidth[j];
                }
                if (changedNexty <= nexty) {
                    nexty = changedNexty;
                    texty = changedNexty - (rowHeight);
                } else {
                    nexty -= rowHeight;
                    nextx -= 5;
                }

                if (i != (rows - 1)) {
                    if (i == (rows - 2)) {
                        drowLine(contentStream, margin, nexty + 3, margin + tableWidth, nexty + 3);
                    } else {
                        drowLine(contentStream, margin, nexty + 3, margin + tableWidth, nexty + 3);
                    }

                    nexty -= rowHeight;
                    textx = margin;

                } else {
                    drowLine(contentStream, margin, nexty + 3, margin + tableWidth, nexty + 3);
                }
            }

            for (int i = 0; i < cols; i++) {
                drowLine(contentStream, nextx, nexty + 2, nextx, y);
                nextx += columnWidth[i];
            }

            return new Point(0, (int) nexty);
        }

        return new Point(0, (int) y);
    }

    public static void drowLine(PDPageContentStream contentStream, float xStart, float yStart, float xEnd, float yEnd) {
        try {
            contentStream.moveTo(xStart, yStart);
            contentStream.lineTo(xEnd, yEnd);
            contentStream.stroke();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static ArrayList<String> StringWidthCheckAsPerColumn(String text, float columnWidth, PDFont font,
                                                                int fontSize) {
        if (text == null) {
            return new ArrayList<>();
        }

        ArrayList<String> stringArray = new ArrayList<>();
        float counter = 0;
        int beginCount = 0;
        float sizeThreshold = columnWidth;
        try {
            float textSize = (font.getStringWidth(text) / 1000 * fontSize);
            // System.out.println("Text > " + text);
            // System.out.println("Text sixa >> > " + textSize);
            // System.out.println("columnWidth > " + columnWidth);
            if (textSize > sizeThreshold) {
                char[] toCharArray = text.toCharArray();
                StringBuilder tempBuilder = new StringBuilder();
                for (char ch : toCharArray) {
                    float charSize = (font.getStringWidth("" + ch) / 1000 * fontSize);
                    counter = counter + charSize;
                    tempBuilder.append(ch);
                    if (counter >= sizeThreshold) {
                        String stringFormed = tempBuilder.toString();
                        String addStringFinal = stringFormed.substring(0,
                                (stringFormed.lastIndexOf(' ') != -1 ? stringFormed.lastIndexOf(' ') : 0));
                        stringArray.add(addStringFinal);
                        beginCount = beginCount + 1;
                        tempBuilder = new StringBuilder();
                        String substring = stringFormed.substring(stringFormed.lastIndexOf(' ') + 1);
                        tempBuilder.append(" ").append(substring);
                        counter = (font.getStringWidth(substring) / 1000 * fontSize);
                    }
                }
                stringArray.add(tempBuilder.toString());
            } else {
                stringArray.add(text);
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }

        // for (String stringArray1 : stringArray) {
        // System.out.println(">>>" + stringArray1);
        // }
        return stringArray;
    }

    public static void printNewLine(PDPageContentStream contentStream, float X, float Y, boolean isAlignCenter,
                                    float linewidth, String text, PDFont font, int fontSize) {

        try {
            contentStream.beginText();
            float textSize;
            if (isAlignCenter) {
                textSize = (font.getStringWidth(text) / 1000 * fontSize);
                // System.out.println("text -> " + text + " Size -- >" + textSize);
                contentStream.newLineAtOffset((X + ((linewidth - textSize) / 2)), Y);

            } else {
                contentStream.newLineAtOffset(X, Y);
            }

            contentStream.showText(text);
            contentStream.endText();
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    private static LinkedList<String[][]> generateDataSourceContents(SalesOrder admission) {
        int i = 0;
        int lastI = 12;

        LinkedList<String[][]> dataSource = new LinkedList<>();
        String[][] tempDataSource = new String[12][7];
        Set<SalesOrderItem> contents = admission.getItems();
        for (SalesOrderItem content : contents) {
            if (i < lastI) {
                tempDataSource[i][0] = String.valueOf(i + 1);
                tempDataSource[i][1] = content.getProduct().getSku();
                tempDataSource[i][2] = String.valueOf(content.calculateFinalQuantity());
                tempDataSource[i][3] = round(content.getPrice());
                tempDataSource[i][4] = round(content.getDiscount());
                tempDataSource[i][5] = round(content.calculateNetTotal());

                i++;
            } else {
                dataSource.add(tempDataSource);
                tempDataSource = new String[12][10];
                i = 0;
                tempDataSource[i][0] = String.valueOf(i + 1);
                tempDataSource[i][1] = content.getProduct().getSku();
                tempDataSource[i][2] = String.valueOf(content.calculateFinalQuantity());
                tempDataSource[i][3] = round(content.getPrice());
                tempDataSource[i][4] = round(content.getDiscount());
                tempDataSource[i][5] = round(content.calculateNetTotal());
                i = 1;
            }
        }

        String[][] lastSource = new String[i][10];
        for (int k = 0; k < 12; k++) {
            for (int j = 0; j < 7; j++) {
                if (tempDataSource[k][j] != null) {
                    lastSource[k][j] = tempDataSource[k][j];
                }
            }
        }
        dataSource.add(lastSource);
        return dataSource;
    }

    private static LinkedList<String[][]> generateDataSourceInstalment(SalesOrder salesOrder) {
        int i = 0;
        int lastI = 9;
        Double totalPaid = 0.0d;

        List<CustomerPaymentApply> orderPayments = SalesOrderUtils.getPaymentsForOrder(salesOrder);
        LinkedList<String[][]> dataSource = new LinkedList<>();
        String[][] tempDataSource = new String[(orderPayments.size() + 1)][5];
        if (dataSource.size() > lastI) {
            dataSource.add(null);
        }

        for (CustomerPaymentApply paymentApply : orderPayments) {
            tempDataSource[i][0] = String.valueOf(i + 1);
            tempDataSource[i][1] = round(paymentApply.getAmountApplied());
            tempDataSource[i][2] = CommonUtils.getStringSafeNA(paymentApply.getPayment().getPaymentMethod().getPaymentMethod());
            tempDataSource[i][3] = CalendarConverter.localDateInString(paymentApply.getCreationDate());
            tempDataSource[i][4] = paymentApply.getCreatedBy() != null
                    ? paymentApply.getCreatedBy().getName()
                    : salesOrder.getCreatedBy() != null ? salesOrder.getCreatedBy().getName() : "NA";
            totalPaid += paymentApply.getAmountApplied();
            i++;
        }

        tempDataSource[i][0] = "Total";
        tempDataSource[i][1] = "" + round(totalPaid);
        tempDataSource[i][2] = " ";
        tempDataSource[i][3] = " ";
        tempDataSource[i][4] = " ";

        String[][] lastSource = new String[(i + 1)][5];
        for (int k = 0; k < (i + 1); k++) {
            for (int j = 0; j < 5; j++) {
                if (tempDataSource[k][j] != null) {
                    lastSource[k][j] = tempDataSource[k][j];
                }
            }
        }

        dataSource.add(lastSource);
        return dataSource;
    }

    public static String round(Double value) {
        return round(value, true);
    }

    public static String round(Double value, boolean fraction) {
        if (value == null) {
            return "NA";
        }
        DecimalFormat format = new DecimalFormat();
        if (fraction) {
            format.setMinimumFractionDigits(2);
            format.setMaximumFractionDigits(2);
        } else {
            format.setMinimumFractionDigits(0);
            format.setMaximumFractionDigits(0);
        }
        return format.format(Math.round(value * 100.0) / 100.0) + "/-";
    }

    //	@PostConstruct
    public void postConstruct() {
        SalesOrder salesOrder = repo.findById(525L).orElse(null);
        if (Objects.nonNull(salesOrder)) {
            createHalfPageInvoice(salesOrder);
        } else {
            System.out.println("Order Not Found");
        }
    }

    public PDPage createHalfPageInvoice(SalesOrder salesOrder, PDDocument document, float margin,
                                        String[][] contents, String[][] installmentContents) {
        PDPage page = new PDPage(PDRectangle.A4);
        final float PAGE_WIDTH = page.getMediaBox().getWidth();
        final float PAGE_HEIGHT = (page.getMediaBox().getHeight());
        final float HALF_PAGE_HEIGHT = page.getMediaBox().getHeight();
        final float INVOICE_WIDTH = page.getMediaBox().getWidth() - (margin * 2);

        final float PAGE_HEIGHT_START = PAGE_HEIGHT - margin;
        final float PAGE_HEIGHT_END = PAGE_HEIGHT - (2 * margin) - HALF_PAGE_HEIGHT;

        final float ROW_HEIGHT = 10;
        float X = margin;
        float Y = PAGE_HEIGHT_START - (margin > 10 ? 10 : margin);
        try {
            PDPageContentStream contentStream = new PDPageContentStream(document, page);
            contentStream.setFont(PDType1Font.TIMES_ROMAN, 12);

            // TOP
            drowLine(contentStream, X, (PAGE_HEIGHT_START - 2), (PAGE_WIDTH - margin), (PAGE_HEIGHT_START - 2));
            // left
            drowLine(contentStream, X, PAGE_HEIGHT_START, X, PAGE_HEIGHT_END);
            // right
            drowLine(contentStream, (PAGE_WIDTH - margin), PAGE_HEIGHT_START, (PAGE_WIDTH - margin), PAGE_HEIGHT_END);
            // Bottom
            drowLine(contentStream, X, PAGE_HEIGHT_END, (PAGE_WIDTH - margin), PAGE_HEIGHT_END);

            // Print Header Start
            float headerColumnWidthLine = INVOICE_WIDTH / 3;
            float headerColumnMargin = 4;
            float headerColumnWidth = headerColumnWidthLine - (2 * headerColumnMargin);
            float headerX = margin + headerColumnMargin;
            float textYInitial = Y - ROW_HEIGHT;
            float headerMaxY = Y - ROW_HEIGHT;

            // Print Header Start
            float textY = textYInitial;
            PDFont textFont = PDType0Font.load(document, getClass().getResourceAsStream(FONT_PATH));
            // Firm Name
            contentStream.setFont(PDType1Font.TIMES_BOLD, 14);
            var firmName = env.getProperty("xor.app.footer.company.name", "XOR Softwares");

            Point headerPoint = PDFUtils.linePrintWithWrap(contentStream, headerX, textY, false, headerColumnWidth,
                    firmName, textFont, 14, ROW_HEIGHT);
            // Address
            textY = (float) headerPoint.getY();
            contentStream.setFont(textFont, 10);
            String address = "Công Ty TNHH Sáng Tâm, MST: 0306131754 do sở KHĐT TPHCM cấp ngày 8/04/2022, Đc: 32-34 Đường 74 phường 10 quận 6 TPHCM";
            Point addressPoint = PDFUtils.linePrintWithWrap(contentStream, headerX, textY, false, headerColumnWidth,
                    address, textFont, 10, ROW_HEIGHT);
            // Contact
            textY = (float) addressPoint.getY();
            String contact = "Email: dnhutnhut@gmail.com";
            Point contactPoint = PDFUtils.linePrintWithWrap(contentStream, headerX, textY, false, headerColumnWidth,
                    contact, textFont, 10, ROW_HEIGHT);
            // GST
            contentStream.setFont(PDType1Font.TIMES_BOLD, 10);
            textY = (float) contactPoint.getY();
            headerMaxY = textY < headerMaxY ? textY : headerMaxY;

            // Customer Details
            headerX += headerColumnWidthLine;
            textY = textYInitial;
            // Customer Name
            contentStream.setFont(PDType1Font.TIMES_BOLD, 12);
            String customerName = salesOrder.getCustomer().getFullName();
            Point custNamePoint = PDFUtils.linePrintWithWrap(contentStream, headerX, textY, false, headerColumnWidth,
                    customerName, textFont, 12, ROW_HEIGHT);
            // Customer Address
            textY = (float) custNamePoint.getY();
            contentStream.setFont(PDType1Font.TIMES_ROMAN, 10);
            PostalAddress billingAddress = salesOrder.getCustomer().getBillingAddress();
//			String customerAddress = "Address : " + billingAddress.toString();
            String customerAddress = "Address : NA";
            Point custAddressPoint = PDFUtils.linePrintWithWrap(contentStream, headerX, textY, false, headerColumnWidth,
                    customerAddress, textFont, 10, ROW_HEIGHT);
            // Customer contact
            textY = (float) custAddressPoint.getY();
            String customerContact = "contact - " + salesOrder.getCustomer().getMobileNo();
            Point custContactPoint = PDFUtils.linePrintWithWrap(contentStream, headerX, textY, false, headerColumnWidth,
                    customerContact, textFont, 10, ROW_HEIGHT);
            // Customer contact
            contentStream.setFont(PDType1Font.TIMES_BOLD, 10);
            textY = (float) custContactPoint.getY();
            headerMaxY = textY < headerMaxY ? textY : headerMaxY;
            // headerMaxY = (((float)custGstPoint.getY()) >
            // headerMaxY)?((float)custGstPoint.getY()):headerMaxY;
            // Invoice Details
            headerX += headerColumnWidthLine;
            textY = textYInitial;

            // Tax Header
            contentStream.setFont(PDType1Font.TIMES_BOLD, 14);

            var paymentStatus = SalesOrderUtils.getPaymentStatusForOrder(salesOrder);
            String taxHeader = Objects.equals(paymentStatus, SalesOrderPaymentStatus.PAID) ? "INVOICE"
                    : "Receipt";
            Point taxHeaderPoint = PDFUtils.linePrintWithWrap(contentStream, headerX, textY, false, headerColumnWidth,
                    taxHeader, textFont, 14, ROW_HEIGHT);
            // Customer contact
            contentStream.setFont(textFont, 10);
            textY = (float) taxHeaderPoint.getY() - ROW_HEIGHT;

            String billNo = "Order No. : " + salesOrder.getOrderNo();
            Point billNoPoint = PDFUtils.linePrintWithWrap(contentStream, headerX, textY, false, headerColumnWidth,
                    billNo, textFont, 10, ROW_HEIGHT);
            // Customer contact
            textY = (float) billNoPoint.getY();
            String orderDate = "Date : " + salesOrder.getOrderDateFormatted();
            Point invoiceDatePoint = PDFUtils.linePrintWithWrap(contentStream, headerX, textY, false, headerColumnWidth,
                    orderDate, textFont, 10, ROW_HEIGHT);
            // Customer contact
            textY = (float) invoiceDatePoint.getY();
            headerMaxY = textY < headerMaxY ? textY : headerMaxY;
            // headerMaxY = (((float)stateCodePoint.getY()) >
            // headerMaxY)?((float)stateCodePoint.getY()):headerMaxY;
            // Header Lines
            // Horizontal
            drowLine(contentStream, margin, headerMaxY, (PAGE_WIDTH - margin), headerMaxY);
            // Vertical
            drowLine(contentStream, (margin + headerColumnWidthLine), PAGE_HEIGHT_START,
                    (margin + headerColumnWidthLine), headerMaxY);
            drowLine(contentStream, (margin + (2 * headerColumnWidthLine)), PAGE_HEIGHT_START,
                    (margin + (2 * headerColumnWidthLine)), headerMaxY);

            // Content
            contentStream.setFont(textFont, 8);
            Point printInvoiceContentPoint = drawTableHalfSize(salesOrder, page, contentStream, (textY - 20), margin,
                    contents);
            textY = (float) printInvoiceContentPoint.getY();
            drawInstallmentTable(page, contentStream, textY, margin, installmentContents);

            contentStream.close();

        } catch (IOException ex) {
            ex.printStackTrace();
        }
        return page;
    }

    public Point drawTableHalfSize(SalesOrder salesOrder, PDPage page, PDPageContentStream contentStream, float y,
                                   float margin, String[][] content) throws IOException {
        final int rows = 15;
        int rowsCount = 6;

        contentStream.setFont(PDType1Font.TIMES_ROMAN, 9);
        final int rowStopper = content.length;

        final float[] columnWidth = {18, 245, 40, 80.5f, 95.5f, 95};
        final String[] columnHeader = {"SR", "Product/Service", "Qty", "Amount", "Disc.",
                "Net Fees"};
        final int cols = columnHeader.length;
        final float rowHeight = 7f;
        final float tableWidth = page.getMediaBox().getWidth() - (2 * margin);
        final float PAGE_HEIGHT_END = page.getMediaBox().getHeight() - (2 * margin)
                - ((page.getMediaBox().getHeight() / 2) - 25);
        final float tableHeight = rowHeight * (rows + 1);
        contentStream.setFont(PDType1Font.TIMES_ROMAN, 9);

        final float cellMargin = 5;

        // //draw the rows
        float nexty = y;

        // draw the columns
        float nextx = margin;
        // Add text
        float textx = margin;

        float texty = y - 12;
        for (int i = -1; i <= rowsCount; i++) {
            if (i <= rowStopper) {
                float changedNexty = nexty;
                for (int j = 0; j < columnHeader.length; j++) {
                    if (i < 0) {
                        String text = columnHeader[j];
                        Point linePrintWithWrap = PDFUtils.linePrintWithWrap(contentStream, textx, texty, true,
                                columnWidth[j], text, PDType1Font.TIMES_ROMAN, 12, rowHeight);
                        changedNexty = ((float) linePrintWithWrap.getY()) < changedNexty
                                ? ((float) linePrintWithWrap.getY())
                                : changedNexty;
                    } else {
                        if (i != rowStopper) {
                            String text = content[i][j];
                            Point linePrintWithWrap;
                            if (j == 1) {
                                linePrintWithWrap = PDFUtils.linePrintWithWrap(contentStream, textx + 4, texty, false,
                                        columnWidth[j], text, PDType1Font.TIMES_ROMAN, 10, rowHeight);
                            } else {
                                linePrintWithWrap = PDFUtils.linePrintWithWrap(contentStream, textx, texty, true,
                                        columnWidth[j], text, PDType1Font.TIMES_ROMAN, 10, rowHeight);
                            }
                            changedNexty = ((float) linePrintWithWrap.getY()) < changedNexty
                                    ? ((float) linePrintWithWrap.getY())
                                    : changedNexty;
                        }
                    }
                    textx += columnWidth[j];
                }
                if (changedNexty <= nexty) {
                    nexty = changedNexty;
                    texty = changedNexty - (rowHeight);
                } else {
                    nexty -= rowHeight;
                    nextx -= 5;
                }
                if (i < 0) {
                    drowLine(contentStream, margin, nexty, margin + tableWidth, nexty);
                    texty = texty - 5;
                }
            }
            nexty -= rowHeight;
            textx = margin;
        }
        nextx = margin;
        float lastY = (nexty > tableHeight) ? nexty : tableHeight;
        float inWordsColumnLegnth = 0;
        for (int i = 0; i < cols; i++) {
            drowLine(contentStream, nextx, lastY, nextx, y);
            // System.out.println("column width " + i + " >" + columnWidth[i]);
            nextx += columnWidth[i];
            if (i < 4) {
                inWordsColumnLegnth += columnWidth[i];
            }
        }
        // System.out.println("inWordsColumnLegnth >>> " + inWordsColumnLegnth);
        drowLine(contentStream, margin, lastY, margin + tableWidth, lastY);

        float tableLineY = (lastY - 35);
        drowLine(contentStream, margin + inWordsColumnLegnth, tableLineY, margin + tableWidth, tableLineY);
        tableLineY -= 17;
        drowLine(contentStream, margin + inWordsColumnLegnth, tableLineY, margin + tableWidth, tableLineY);
        drowLine(contentStream, margin + inWordsColumnLegnth + ((tableWidth - inWordsColumnLegnth) / 2), tableLineY,
                margin + inWordsColumnLegnth + ((tableWidth - inWordsColumnLegnth) / 2), (lastY - 17));
        tableLineY -= 17;
        drowLine(contentStream, margin + inWordsColumnLegnth, tableLineY, margin + tableWidth, tableLineY);
        drowLine(contentStream, margin + inWordsColumnLegnth + ((tableWidth - inWordsColumnLegnth) / 2), tableLineY,
                margin + inWordsColumnLegnth + ((tableWidth - inWordsColumnLegnth) / 2), (lastY - 17));
        tableLineY -= 17;
        drowLine(contentStream, margin + inWordsColumnLegnth, tableLineY, margin + tableWidth, tableLineY);
        drowLine(contentStream, margin + inWordsColumnLegnth + ((tableWidth - inWordsColumnLegnth) / 2), tableLineY,
                margin + inWordsColumnLegnth + ((tableWidth - inWordsColumnLegnth) / 2), (lastY - 17));
        tableLineY -= 17;
        drowLine(contentStream, margin + inWordsColumnLegnth, tableLineY, margin + tableWidth, tableLineY);
        tableLineY -= 17;
        drowLine(contentStream, margin + inWordsColumnLegnth, tableLineY, margin + tableWidth, tableLineY);
        drowLine(contentStream, margin + inWordsColumnLegnth + ((tableWidth - inWordsColumnLegnth) / 2), tableLineY,
                margin + inWordsColumnLegnth + ((tableWidth - inWordsColumnLegnth) / 2), (lastY - 17));
        tableLineY -= 17;
        drowLine(contentStream, margin + inWordsColumnLegnth, tableLineY, margin + tableWidth, tableLineY);
        drowLine(contentStream, margin + inWordsColumnLegnth + ((tableWidth - inWordsColumnLegnth) / 2), tableLineY,
                margin + inWordsColumnLegnth + ((tableWidth - inWordsColumnLegnth) / 2), (lastY - 17));

        nexty -= rowHeight;
        String grandTotalLable = "Grand Total (Rs.) :";
        String grandTotalAmount = "" + round(salesOrder.getTotalAmount(), false);
        contentStream.setFont(PDType1Font.TIMES_ROMAN, 10);

        Point linePrintWithWrap = PDFUtils.linePrintWithWrap(contentStream, margin + cellMargin, nexty - 3, false,
                inWordsColumnLegnth, "", PDType1Font.TIMES_ROMAN, 10, rowHeight);
        nexty = (float) linePrintWithWrap.getY();
        float diff = (lastY - nexty) / 2;

        // Print Total Calculation
        float totalY = lastY - diff - 3;
        PDFUtils.linePrintWithWrap(contentStream, margin + inWordsColumnLegnth, totalY, true,
                ((tableWidth - inWordsColumnLegnth) / 2), "Total", PDType1Font.TIMES_ROMAN, 10, rowHeight);
        PDFUtils.linePrintWithWrap(contentStream,
                margin + inWordsColumnLegnth + ((tableWidth - inWordsColumnLegnth) / 2), totalY, true,
                ((tableWidth - inWordsColumnLegnth) / 2),
                (round(salesOrder.getOrderSubTotal(), false)),
                PDType1Font.TIMES_ROMAN, 10, rowHeight);

        totalY = totalY - diff - 9;
        PDFUtils.linePrintWithWrap(contentStream, margin + inWordsColumnLegnth, totalY, true,
                ((tableWidth - inWordsColumnLegnth) / 2), "Discount", PDType1Font.TIMES_ROMAN, 10, rowHeight);

        PDFUtils.linePrintWithWrap(contentStream,
                margin + inWordsColumnLegnth + ((tableWidth - inWordsColumnLegnth) / 2), totalY, true,
                ((tableWidth - inWordsColumnLegnth) / 2), (round((salesOrder.getTotalDiscount()))),
                PDType1Font.TIMES_ROMAN, 10, rowHeight);

        totalY = totalY - diff - 9;
        PDFUtils.linePrintWithWrap(contentStream, margin + inWordsColumnLegnth, totalY, true,
                ((tableWidth - inWordsColumnLegnth) / 2), "Net Taxable", PDType1Font.TIMES_ROMAN, 10, rowHeight);

        PDFUtils.linePrintWithWrap(contentStream,
                margin + inWordsColumnLegnth + ((tableWidth - inWordsColumnLegnth) / 2), totalY, true,
                ((tableWidth - inWordsColumnLegnth) / 2), (round(salesOrder.getTotalAmount(), false)),
                PDType1Font.TIMES_ROMAN, 10, rowHeight);

        totalY = totalY - diff - 9;
        PDFUtils.linePrintWithWrap(contentStream, margin + inWordsColumnLegnth, totalY, true,
                ((tableWidth - inWordsColumnLegnth) / 2), "Tax", PDType1Font.TIMES_ROMAN, 10, rowHeight);

        PDFUtils.linePrintWithWrap(contentStream,
                margin + inWordsColumnLegnth + ((tableWidth - inWordsColumnLegnth) / 2), totalY, true,
                ((tableWidth - inWordsColumnLegnth) / 2), (round((salesOrder.getTotalTax() / 2))),
                PDType1Font.TIMES_ROMAN, 10, rowHeight);
        totalY = totalY - diff - 9;
        PDFUtils.linePrintWithWrap(contentStream, margin + inWordsColumnLegnth, totalY, true,
                ((tableWidth - inWordsColumnLegnth) / 2), "Shipping", PDType1Font.TIMES_ROMAN, 10, rowHeight);
        PDFUtils.linePrintWithWrap(contentStream,
                margin + inWordsColumnLegnth + ((tableWidth - inWordsColumnLegnth) / 2), totalY, true,
                ((tableWidth - inWordsColumnLegnth) / 2), (round((salesOrder.getTotalShipping() / 2))),
                PDType1Font.TIMES_ROMAN, 10, rowHeight);
        totalY = totalY - diff - 9;
        PDFUtils.linePrintWithWrap(contentStream, margin + inWordsColumnLegnth, totalY, true,
                ((tableWidth - inWordsColumnLegnth) / 2), grandTotalLable, PDType1Font.TIMES_ROMAN, 10, rowHeight);
        PDFUtils.linePrintWithWrap(contentStream,
                margin + inWordsColumnLegnth + ((tableWidth - inWordsColumnLegnth) / 2), totalY, true,
                ((tableWidth - inWordsColumnLegnth) / 2), grandTotalAmount, PDType1Font.TIMES_ROMAN, 10, rowHeight);
        totalY = totalY - diff - 7;
        PDFUtils.linePrintWithWrap(contentStream, margin + inWordsColumnLegnth, totalY, true,
                ((tableWidth - inWordsColumnLegnth) / 2), "Amount Paid(Rs.)", PDType1Font.TIMES_ROMAN, 10, rowHeight);

        double totalPaidAmount = SalesOrderUtils.calculateTotalPaidAmount(salesOrder);
        PDFUtils.linePrintWithWrap(contentStream,
                margin + inWordsColumnLegnth + ((tableWidth - inWordsColumnLegnth) / 2), totalY, true,
                ((tableWidth - inWordsColumnLegnth) / 2), (totalPaidAmount + ""),
                PDType1Font.TIMES_ROMAN, 10, rowHeight);
        totalY = totalY - diff - 9;
        PDFUtils.linePrintWithWrap(contentStream, margin + inWordsColumnLegnth, totalY, true,
                ((tableWidth - inWordsColumnLegnth) / 2), "Pending(Rs.)", PDType1Font.TIMES_ROMAN, 10, rowHeight);
        PDFUtils.linePrintWithWrap(contentStream,
                margin + inWordsColumnLegnth + ((tableWidth - inWordsColumnLegnth) / 2), totalY, true,
                ((tableWidth - inWordsColumnLegnth) / 2), (round(salesOrder.getTotalAmount() - totalPaidAmount) + ""),
                PDType1Font.TIMES_ROMAN, 10, rowHeight);

        // Print Total Calculation
        drowLine(contentStream, margin + inWordsColumnLegnth, PAGE_HEIGHT_END, margin + inWordsColumnLegnth, lastY);
        drowLine(contentStream, margin, nexty, margin + tableWidth, nexty);
        float tempY = nexty;

        drowLine(contentStream, margin + inWordsColumnLegnth + ((tableWidth - inWordsColumnLegnth) / 2), nexty,
                margin + inWordsColumnLegnth + ((tableWidth - inWordsColumnLegnth) / 2), lastY);
        nexty -= rowHeight + 10;
        drowLine(contentStream, margin, PAGE_HEIGHT_END + 24, margin + inWordsColumnLegnth, PAGE_HEIGHT_END + 24);
        drowLine(contentStream, margin, PAGE_HEIGHT_END + 12, margin + tableWidth, PAGE_HEIGHT_END + 12);
        String declaration = " Declaration: Certified that the particulars given above are true and correct.";
        var firmName = env.getProperty("xor.app.footer.company.name", "XOR Softwares");
        PDFUtils.linePrintWithWrap(contentStream, margin, PAGE_HEIGHT_END + 14, false, inWordsColumnLegnth, declaration,
                PDType1Font.TIMES_ROMAN, 10, rowHeight);
        PDFUtils.linePrintWithWrap(contentStream, margin + inWordsColumnLegnth, PAGE_HEIGHT_END + 3, true,
                (tableWidth - inWordsColumnLegnth), firmName, PDType1Font.TIMES_ROMAN, 10, rowHeight);

        return new Point(0, (int) tempY);
    }

    public String createHalfPageInvoice(SalesOrder salesOrder) {
        if (salesOrder == null) {
            return null;
        }
        PDDocument document = new PDDocument();
        String path = null;
        try {
            LinkedList<String[][]> generateDataSource = generateDataSourceContents(salesOrder);
            LinkedList<String[][]> generateDataSourceInstalment = generateDataSourceInstalment(salesOrder);
            System.out.println(">>>>>>>>>generateDataSource >>>" + generateDataSourceInstalment.size());

            for (String[][] dataSource : generateDataSource) {

                PDPage page = createHalfPageInvoice(salesOrder, document, 10, dataSource,
                        generateDataSourceInstalment.get(0));
                document.addPage(page);
            }

            System.out.println("PDF CREATED");
            // String base = "/Users/shantanubhosale/Downloads";
            String base = GWConstants.UPLOAD_FILES_DIRECTORY + "invoices";
            System.out.println("BAse >>>> " + base);

            path = base + File.separator + "invoice_" + salesOrder.getId() + "_"
                    + Calendar.getInstance().getTimeInMillis() + ".pdf";
            System.out.println("Path >>>> " + path);
            document.save(path);
            document.close();
        } catch (IOException ex) {
            ex.printStackTrace();
        } finally {

        }
        return path;
    }

    public InputStream createHalfPageInvoice(Iterable<SalesOrder> billList) {
        PDDocument document = new PDDocument();
        InputStream targetStream = null;
        try {
            for (SalesOrder bill : billList) {
                PDPage page = createHalfPageInvoice(bill, document, 10, null, null);
                document.addPage(page);
            }

            System.out.println("PDF CREATED");
            String base = "";
            // System.out.println("BAse >>>> "+base);

            String path = base + File.separator + "invoiceList.pdf";
            System.out.println("Path >>>> " + path);

            document.save(path);
            document.close();
            File initialFile = new File(path);

            try {
                targetStream = new FileInputStream(initialFile);
            } catch (FileNotFoundException e) {
                e.printStackTrace();
            }

        } catch (IOException ex) {
            ex.printStackTrace();
        } finally {

        }
        return targetStream;
    }

}