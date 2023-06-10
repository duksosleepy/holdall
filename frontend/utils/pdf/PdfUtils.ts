import SalesInvoice from "Frontend/generated/com/xor/holdall/data/model/salesinvoice/SalesInvoice";
import jsPDF from "jspdf";
import "./PDFFonts";
import {PDFFonts} from "Frontend/utils/pdf/PDFFonts";
import {DateFormatter} from "Frontend/utils/date-formatter";
import autoTable, {RowInput} from "jspdf-autotable";
import {CommonUIUtils} from "Frontend/utils/common-ui-utils";
import SalesOrder from "Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrder";

export class PdfUtils {
    public static PAGE_WIDTH_IN_PX = 300;
    public static PAGE_MARGIN_TOP = 30;
    public static PAGE_MARGIN_BOT = 30;
    public static PAGE_MARGIN_LEFT = 30;
    public static GAP_Y = 14;
    public static FONT_NAME = "unicode_font";

    public static COMPANY_NAME_NORMAL = "HoldAll";
    public static COMPANY_ADDRESS_LINE_1 = "Công Ty TNHH Sáng Tâm,";
    public static COMPANY_ADDRESS_LINE_2 = "MST: 0306131754 do sở KHĐT TPHCM";
    public static COMPANY_ADDRESS_LINE_3 = " cấp ngày 8/04/2022,";
    public static COMPANY_ADDRESS_LINE_4 = "Đc: 32-34 Đường 74 phường 10 quận 6 TPHCM";

    public static setupFonts(doc: jsPDF) {
        doc.addFileToVFS("unicode_font.ttf", PDFFonts.BE_VIETNAM);
        doc.addFont("unicode_font.ttf", "unicode_font", "normal");
        doc.setFont("Amiri");
    }

    public static calculateInvoiceHeight(invoice: SalesInvoice, doc: jsPDF): number {
        let pageHeight = 0;
        pageHeight += doc.getTextDimensions(this.COMPANY_NAME_NORMAL).h + this.GAP_Y;
        pageHeight += doc.getTextDimensions(this.COMPANY_ADDRESS_LINE_1).h + this.GAP_Y;
        pageHeight += doc.getTextDimensions(this.COMPANY_ADDRESS_LINE_2).h + this.GAP_Y;
        pageHeight += doc.getTextDimensions(this.COMPANY_ADDRESS_LINE_3).h + this.GAP_Y;
        pageHeight += doc.getTextDimensions(this.COMPANY_ADDRESS_LINE_4).h + this.GAP_Y;
        pageHeight += doc.getTextDimensions(invoice.warehouse?.name!).h + this.GAP_Y;

        let warehouseAddress = invoice.warehouse?.address!;
        pageHeight += doc.getTextDimensions(warehouseAddress.addressLine1!).h + this.GAP_Y;
        if (warehouseAddress.addressLine2 && warehouseAddress.addressLine2.length > 0) {
            pageHeight += doc.getTextDimensions(warehouseAddress.addressLine2!).h + this.GAP_Y;
        }

        if (warehouseAddress.landmark && warehouseAddress.landmark.length > 0) {
            pageHeight += doc.getTextDimensions(warehouseAddress.landmark).h + this.GAP_Y;
        }

        let wardNameLevel = warehouseAddress.ward.wardName + ", " + warehouseAddress.ward.level?.level;
        pageHeight += doc.getTextDimensions(wardNameLevel).h + this.GAP_Y;
        pageHeight += doc.getTextDimensions(warehouseAddress.ward.level?.district?.name!).h + this.GAP_Y;
        let provinceAndCountry = warehouseAddress.ward.level?.district?.province?.name! + ", " +
            warehouseAddress.ward.level?.district?.province?.country;
        pageHeight += doc.getTextDimensions(provinceAndCountry).h + this.GAP_Y;

        let dateTime = DateFormatter.formatDateFromStr(invoice.creationDate!) + ' @ ' + DateFormatter.formatTimeFromStr(invoice.creationDate!);
        pageHeight += this.GAP_Y;
        pageHeight += doc.getTextDimensions(dateTime).h + this.GAP_Y;
        pageHeight += doc.getTextDimensions(invoice.customer?.fullName!).h + this.GAP_Y;

        let tableHeight = 0;
        invoice.items!.forEach(item => {
            let lines = item?.product.name.length! / 26;
            tableHeight += lines * 16;
        });

        pageHeight += tableHeight;
        // pageHeight += 60;

        return pageHeight;
    }

    public static printInvoiceData(invoice: SalesInvoice, doc: jsPDF) {
        let y = this.PAGE_MARGIN_TOP;
        this.printTextCenterToPDF(doc, this.COMPANY_NAME_NORMAL, y, -10, 24, "bold");
        y += this.GAP_Y;
        this.printTextCenterToPDF(doc, this.COMPANY_ADDRESS_LINE_1, y, 60);
        y += this.GAP_Y;
        this.printTextCenterToPDF(doc, this.COMPANY_ADDRESS_LINE_2, y, 10);
        y += this.GAP_Y;
        this.printTextCenterToPDF(doc, this.COMPANY_ADDRESS_LINE_3, y, 10);
        y += this.GAP_Y;
        this.printTextCenterToPDF(doc, this.COMPANY_ADDRESS_LINE_4, y, 10);
        y += this.GAP_Y;
        this.printTextCenterToPDF(doc, invoice.warehouse?.name!, y, 0, 14, "bold");

        let warehouseAddress = invoice.warehouse?.address!;
        let line1AndLine2 = warehouseAddress.addressLine1 + (warehouseAddress.addressLine2 && warehouseAddress.addressLine2.length > 0 ? (", " + warehouseAddress.addressLine2) : '');
        y += this.GAP_Y;
        this.printTextCenterToPDF(doc, line1AndLine2, y, 10);

        let wardNameLevel = warehouseAddress.ward.wardName + ", " + warehouseAddress.ward.level?.level;
        y += this.GAP_Y;
        this.printTextCenterToPDF(doc, wardNameLevel, y, 10);
        y += this.GAP_Y;
        this.printTextCenterToPDF(doc, warehouseAddress.ward.level?.district?.name!, y, 10);

        let provinceAndCountry = warehouseAddress.ward.level?.district?.province?.name! + ", " +
            warehouseAddress.ward.level?.district?.province?.country;
        y += this.GAP_Y;
        this.printTextCenterToPDF(doc, provinceAndCountry, y, 10);

        let dateTime = DateFormatter.formatDateFromStr(invoice.creationDate!) + ' @ ' + DateFormatter.formatTimeFromStr(invoice.creationDate!);
        y += this.GAP_Y;
        y += this.GAP_Y;
        this.printTextToPDF(doc, "Invoice No:" + invoice.invoiceNo!, y, 12, "bold");
        y += this.GAP_Y;
        this.printTextToPDF(doc, dateTime, y, 12, "bold");
        y += this.GAP_Y;
        this.printTextToPDF(doc, (invoice.customer ? CommonUIUtils.getStringSafeNA(invoice.customer.fullName) : "NA"), y, 10, "bold");

        let body: RowInput[] = [];
        invoice.items?.map(invoiceItem => {
            if (!invoiceItem) {
                return;
            }

            let finalQuantity = invoiceItem.quantity - invoiceItem.refundedQuantity;
            let priceForQuantity = invoiceItem.price! * finalQuantity;
            let tax = invoiceItem.tax ? (priceForQuantity * invoiceItem.tax / 100) : 0;
            let itemTotal = priceForQuantity + tax;

            body.push([invoiceItem.product.name, finalQuantity, (finalQuantity > 0 ? CommonUIUtils.formatToCurrencyStandard(itemTotal) : "Refunded")]);
        })


        y += this.GAP_Y;
        autoTable(doc, {
            head: [['SKU', 'Qty', "Amt"]],
            body: body,
            theme: "plain",
            startY: y,
            styles: {overflow: 'linebreak', cellWidth: 'wrap', font: this.FONT_NAME, fontStyle: "bold"},
            columnStyles: {
                0: { cellWidth: 150 }
            },
            willDrawCell: function (data) {
                // add borders around the head cells
                if (data.row.section === "head") {
                    doc.setDrawColor(0, 0, 0); // set the border color
                    doc.setLineWidth(0.5); // set the border with

                    // draw bottom border
                    doc.line(
                        data.cell.x,
                        data.cell.y + data.cell.height,
                        data.cell.x + data.cell.width,
                        data.cell.y + data.cell.height
                    );
                    // draw top border
                    doc.line(
                        data.cell.x + data.cell.width,
                        data.cell.y,
                        data.cell.x,
                        data.cell.y
                    );
                }

                y = data.cell.y + data.cell.height;
            },
        });

        y += this.GAP_Y;
        doc.setDrawColor(0, 0, 0); // set the border color
        doc.setLineWidth(0.5); // set the border with
        doc.line(this.PAGE_MARGIN_LEFT, y, this.PAGE_WIDTH_IN_PX - this.PAGE_MARGIN_LEFT, y);

        y += this.GAP_Y;
        this.printTextToPDFRight(doc, ("Sub Total: " + CommonUIUtils.formatToCurrencyStandard(invoice.orderSubTotal!)), y, 15);
        y += this.GAP_Y;
        this.printTextToPDFRight(doc, ("Tax: " + CommonUIUtils.formatToCurrencyStandard(invoice.totalTax!)), y, 0);
/*
        y += this.GAP_Y;
        this.printTextToPDFRight(doc, ("Shipping: " + CommonUIUtils.formatToCurrencyStandard(invoice.totalShipping!)), y, 0);
*/
        y += this.GAP_Y;
        this.printTextToPDFRight(doc, ("Total: " + CommonUIUtils.formatToCurrencyStandard(invoice.totalAmount!)), y, 0);

        let totalRefund = CommonUIUtils.calculateSalesInvoiceTotalRefundAmount(invoice);
        if (totalRefund > 0) {
            y += this.GAP_Y;
            this.printTextToPDFRight(doc, ("Total Refund: " + CommonUIUtils.formatToCurrencyStandard(totalRefund)), y, 0);
            y += this.GAP_Y;
            this.printTextToPDFRight(doc, ("Grand Total: " + CommonUIUtils.formatToCurrencyStandard((invoice.totalAmount! - totalRefund))), y, 0);
        }

    }

    public static calculateOrderHeight(salesOrder: SalesOrder, doc: jsPDF): number {
        let pageHeight = 0;
        pageHeight += doc.getTextDimensions(this.COMPANY_NAME_NORMAL).h + this.GAP_Y;
        pageHeight += doc.getTextDimensions(this.COMPANY_ADDRESS_LINE_1).h + this.GAP_Y;
        pageHeight += doc.getTextDimensions(this.COMPANY_ADDRESS_LINE_2).h + this.GAP_Y;
        pageHeight += doc.getTextDimensions(this.COMPANY_ADDRESS_LINE_3).h + this.GAP_Y;
        pageHeight += doc.getTextDimensions(this.COMPANY_ADDRESS_LINE_4).h + this.GAP_Y;
        pageHeight += doc.getTextDimensions(salesOrder.warehouse?.name!).h + this.GAP_Y;

        let warehouseAddress = salesOrder.warehouse?.address!;
        pageHeight += doc.getTextDimensions(warehouseAddress.addressLine1!).h + this.GAP_Y;
        if (warehouseAddress.addressLine2 && warehouseAddress.addressLine2.length > 0) {
            pageHeight += doc.getTextDimensions(warehouseAddress.addressLine2!).h + this.GAP_Y;
        }

        if (warehouseAddress.landmark && warehouseAddress.landmark.length > 0) {
            pageHeight += doc.getTextDimensions(warehouseAddress.landmark).h + this.GAP_Y;
        }

        let wardNameLevel = warehouseAddress.ward.wardName + ", " + warehouseAddress.ward.level?.level;
        pageHeight += doc.getTextDimensions(wardNameLevel).h + this.GAP_Y;
        pageHeight += doc.getTextDimensions(warehouseAddress.ward.level?.district?.name!).h + this.GAP_Y;
        let provinceAndCountry = warehouseAddress.ward.level?.district?.province?.name! + ", " +
            warehouseAddress.ward.level?.district?.province?.country;
        pageHeight += doc.getTextDimensions(provinceAndCountry).h + this.GAP_Y;

        let dateTime = DateFormatter.formatDateFromStr(salesOrder.creationDate!) + ' @ ' + DateFormatter.formatTimeFromStr(salesOrder.creationDate!);
        pageHeight += this.GAP_Y;
        pageHeight += doc.getTextDimensions(dateTime).h + this.GAP_Y;
        pageHeight += doc.getTextDimensions(salesOrder.customer?.fullName!).h + this.GAP_Y;

        let tableHeight = 0;
        salesOrder.items!.forEach(item => {
            let lines = item?.product.name.length! / 26;
            tableHeight += lines * 16;
        });

        pageHeight += tableHeight;

        return pageHeight;
    }

    public static printOrderData(salesOrder: SalesOrder, doc: jsPDF) {
        let y = this.PAGE_MARGIN_TOP;
        this.printTextCenterToPDF(doc, this.COMPANY_NAME_NORMAL, y, -10, 24, "bold");
        y += this.GAP_Y;
        this.printTextCenterToPDF(doc, this.COMPANY_ADDRESS_LINE_1, y, 60);
        y += this.GAP_Y;
        this.printTextCenterToPDF(doc, this.COMPANY_ADDRESS_LINE_2, y, 10);
        y += this.GAP_Y;
        this.printTextCenterToPDF(doc, this.COMPANY_ADDRESS_LINE_3, y, 10);
        y += this.GAP_Y;
        this.printTextCenterToPDF(doc, this.COMPANY_ADDRESS_LINE_4, y, 10);
        y += this.GAP_Y;
        this.printTextCenterToPDF(doc, salesOrder.warehouse?.name!, y, 0, 14, "bold");

        let warehouseAddress = salesOrder.warehouse?.address!;
        let line1AndLine2 = warehouseAddress.addressLine1 + (warehouseAddress.addressLine2 && warehouseAddress.addressLine2.length > 0 ? (", " + warehouseAddress.addressLine2) : '');
        y += this.GAP_Y;
        this.printTextCenterToPDF(doc, line1AndLine2, y, 10);

        let wardNameLevel = warehouseAddress.ward.wardName + ", " + warehouseAddress.ward.level?.level;
        y += this.GAP_Y;
        this.printTextCenterToPDF(doc, wardNameLevel, y, 10);
        y += this.GAP_Y;
        this.printTextCenterToPDF(doc, warehouseAddress.ward.level?.district?.name!, y, 10);

        let provinceAndCountry = warehouseAddress.ward.level?.district?.province?.name! + ", " +
            warehouseAddress.ward.level?.district?.province?.country;
        y += this.GAP_Y;
        this.printTextCenterToPDF(doc, provinceAndCountry, y, 10);

        let dateTime = DateFormatter.formatDateFromStr(salesOrder.creationDate!) + ' @ ' + DateFormatter.formatTimeFromStr(salesOrder.creationDate!);
        y += this.GAP_Y;
        y += this.GAP_Y;
        this.printTextToPDF(doc, dateTime, y, 10);
        y += this.GAP_Y;
        this.printTextToPDF(doc, salesOrder.customer?.fullName!, y, 10);

        let body: RowInput[] = [];
        salesOrder.items?.map(orderItem => {
            if (!orderItem) {
                return;
            }

            let finalQuantity = orderItem.quantity - orderItem.quantityRefunded - orderItem.quantityReturned;
            let priceForQuantity = orderItem.price! * finalQuantity;
            let tax = orderItem.tax ? (priceForQuantity * orderItem.tax / 100) : 0;
            let itemTotal = priceForQuantity + tax;

            body.push([orderItem.product.name, finalQuantity, (finalQuantity > 0 ? CommonUIUtils.formatToCurrencyStandard(itemTotal) : "Refunded")]);
        })


        y += this.GAP_Y;
        autoTable(doc, {
            head: [['SKU', 'Qty', "Amt"]],
            body: body,
            theme: "plain",
            startY: y,
            styles: {overflow: 'linebreak', cellWidth: 'wrap', font: this.FONT_NAME},
            columnStyles: {text: {cellWidth: 'auto'}},
            willDrawCell: function (data) {
                // add borders around the head cells
                if (data.row.section === "head") {
                    doc.setDrawColor(0, 0, 0); // set the border color
                    doc.setLineWidth(0.5); // set the border with

                    // draw bottom border
                    doc.line(
                        data.cell.x,
                        data.cell.y + data.cell.height,
                        data.cell.x + data.cell.width,
                        data.cell.y + data.cell.height
                    );
                    // draw top border
                    doc.line(
                        data.cell.x + data.cell.width,
                        data.cell.y,
                        data.cell.x,
                        data.cell.y
                    );
                }

                y = data.cell.y + data.cell.height;
            },
        });

        y += this.GAP_Y;
        doc.setDrawColor(0, 0, 0); // set the border color
        doc.setLineWidth(0.5); // set the border with
        doc.line(this.PAGE_MARGIN_LEFT, y, this.PAGE_WIDTH_IN_PX - this.PAGE_MARGIN_LEFT, y);

        y += this.GAP_Y;
        this.printTextToPDFRight(doc, ("Sub Total: " + CommonUIUtils.formatToCurrencyStandard(salesOrder.orderSubTotal!)), y, 15);
        y += this.GAP_Y;
        this.printTextToPDFRight(doc, ("Tax: " + CommonUIUtils.formatToCurrencyStandard(salesOrder.totalTax!)), y, 0);
        y += this.GAP_Y;
        this.printTextToPDFRight(doc, ("Shipping: " + CommonUIUtils.formatToCurrencyStandard(salesOrder.totalShipping!)), y, 0);
        y += this.GAP_Y;
        this.printTextToPDFRight(doc, ("Total: " + CommonUIUtils.formatToCurrencyStandard(salesOrder.totalAmount!)), y, 0);

        let totalRefund = CommonUIUtils.calculateTotalRefundAmount(salesOrder);
        if (totalRefund > 0) {
            y += this.GAP_Y;
            this.printTextToPDFRight(doc, ("Total Refund: " + CommonUIUtils.formatToCurrencyStandard(totalRefund)), y, 0);
            y += this.GAP_Y;
            this.printTextToPDFRight(doc, ("Grand Total: " + CommonUIUtils.formatToCurrencyStandard((salesOrder.totalAmount! - totalRefund))), y, 0);
        }

    }

    public static printTextToPDFRight(doc: jsPDF, text: string, y: number, offsetX: number = 0, fontSize: number = 12, fontWeight: "bold" | "normal" = "normal") {
        let x = this.PAGE_WIDTH_IN_PX - this.PAGE_MARGIN_LEFT - doc.getTextDimensions(text).w;
        doc.setFontSize(fontSize);
        doc.setFont(this.FONT_NAME, "", fontWeight);
        doc.text(text, x - offsetX, y);
    }

    public static printTextToPDF(doc: jsPDF, text: string, y: number, fontSize: number = 14, fontWeight: "bold" | "normal" = "normal") {
        let x = this.PAGE_MARGIN_LEFT;
        doc.setFontSize(fontSize);
        doc.setFont(this.FONT_NAME, "", fontWeight);
        doc.text(text, x, y, {
            charSpace: 1
        });
    }

    public static printTextCenterToPDF(doc: jsPDF, text: string, y: number, offsetX: number = 0, fontSize: number = 12, fontWeight: "bold" | "normal" = "normal") {
        let x = (this.PAGE_WIDTH_IN_PX / 2) - (doc.getTextDimensions(text).w / 2);
        doc.setFontSize(fontSize);
        doc.setFont(this.FONT_NAME, "", fontWeight);
        doc.text(text, x + offsetX, y, {
            charSpace: 0.1
        });
    }

    public static printInvoice(invoice: SalesInvoice) {
        if (!invoice) {
            return;
        }

        const mockPdf = new jsPDF("p", "px", [5000, PdfUtils.PAGE_WIDTH_IN_PX]);
        let height = PdfUtils.calculateInvoiceHeight(invoice, mockPdf);
        const finalDoc = new jsPDF("p", "px", [height, PdfUtils.PAGE_WIDTH_IN_PX]);
        PdfUtils.setupFonts(finalDoc);
        PdfUtils.printInvoiceData(invoice, finalDoc);

        // Open the print dialog
        finalDoc.autoPrint({variant: 'non-conform'});
        finalDoc.autoPrint();
        window.open(finalDoc.output('bloburl'), '_blank');

        // setTimeout(() => {
        //     console.warn("Closing");
        //     newTab!.close();
        // }, 2000);
    }

}
