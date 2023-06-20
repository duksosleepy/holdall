import SalesInvoice from "Frontend/generated/com/xor/holdall/data/model/salesinvoice/SalesInvoice";
import jsPDF from "jspdf";
import "./PDFFonts";
import {PDFFonts} from "Frontend/utils/pdf/PDFFonts";
import {DateFormatter} from "Frontend/utils/date-formatter";
import autoTable, {RowInput} from "jspdf-autotable";
import {CommonUIUtils} from "Frontend/utils/common-ui-utils";
import SalesOrder from "Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrder";
import Warehouse from "Frontend/generated/com/xor/holdall/data/model/warehouse/Warehouse";
import PaymentMethod from "Frontend/generated/com/xor/holdall/data/model/settings/PaymentMethod";
import {AdminSalesInvoiceEndpoint} from "Frontend/generated/endpoints";
import {appStore} from "Frontend/stores/app-store";
import DaybookOpeningData from "Frontend/generated/com/xor/holdall/data/model/daybook/DaybookOpeningData";

export class PdfUtils {
    public static A80PAGE_WIDTH_IN_PX = 216;
    public static PAGE_WIDTH_IN_PX = 300;
    public static HEADER_FONT_SIZE = 20;
    public static HEADER2_FONT_SIZE = 14;
    public static HEADER3_FONT_SIZE = 12;
    public static DEFAULT_FONT_SIZE = 11;
    public static PAGE_MARGIN_TOP = 30;
    public static PAGE_MARGIN_LEFT = 15;
    public static PAGE_MARGIN_RIGHT = 15;
    public static PAGE_INNER_WIDTH = PdfUtils.PAGE_WIDTH_IN_PX - PdfUtils.PAGE_MARGIN_LEFT - PdfUtils.PAGE_MARGIN_RIGHT;
    public static GAP_Y = 14;
    public static DOC_FONT_NAME = "Roboto";

    public static COMPANY_NAME_NORMAL = "HoldAll";
    public static COMPANY_ADDRESS_LINE_1 = "Công Ty TNHH Sáng Tâm,";
    public static COMPANY_ADDRESS_LINE_2 = "MST: 0306131754 do sở KHĐT TPHCM";
    public static COMPANY_ADDRESS_LINE_3 = " cấp ngày 8/04/2022,";
    public static COMPANY_ADDRESS_LINE_4 = "Đc: 32-34 Đường 74 phường 10 quận 6 TPHCM";

    public static setupFonts(doc: jsPDF) {
        doc.addFileToVFS("roboto_regular.ttf", PDFFonts.ROBOTO_REGULAR);
        doc.addFileToVFS("roboto_bold.ttf", PDFFonts.ROBOTO_REGULAR);
        doc.addFont("roboto_regular.ttf", "Roboto", "normal");
        doc.addFont("roboto_bold.ttf", "Roboto", "bold");
        doc.setFont("Roboto");
    }

    public static calculateInvoiceHeight(invoice: SalesInvoice, doc: jsPDF): number {
        let pageHeight = PdfUtils.calculateHeaderHeight(doc, invoice.warehouse!,
            DateFormatter.formatDateFromStr(invoice.creationDate!) + ' @ ' + DateFormatter.formatTimeFromStr(invoice.creationDate!),
            "Invoice No:", invoice.invoiceNo!, invoice.customer?.fullName!);

        let tableHeight = 0;
        invoice.items!.forEach(item => {
            let lines = item?.product.name.length! / 26;
            tableHeight += lines * 16;
        });

        pageHeight += tableHeight;
        if (invoice.items!.length > 6) {
            pageHeight += 30;
        }

        pageHeight += doc.getTextDimensions("Sub Total:", {
            fontSize: PdfUtils.HEADER_FONT_SIZE
        }).h + this.GAP_Y;
        pageHeight += doc.getTextDimensions("Tax", {
            fontSize: PdfUtils.HEADER_FONT_SIZE
        }).h + this.GAP_Y;
        pageHeight += doc.getTextDimensions("Total", {
            fontSize: PdfUtils.HEADER_FONT_SIZE
        }).h + this.GAP_Y;

        let totalRefund = CommonUIUtils.calculateSalesInvoiceTotalRefundAmount(invoice);
        if (totalRefund > 0) {
            pageHeight += doc.getTextDimensions("Total Refund", {
                fontSize: PdfUtils.HEADER_FONT_SIZE
            }).h + this.GAP_Y;
            pageHeight += doc.getTextDimensions("Grand Total", {
                fontSize: PdfUtils.HEADER_FONT_SIZE
            }).h + this.GAP_Y;
        }

        return pageHeight;
    }

    public static calculateOrderHeight(salesOrder: SalesOrder, doc: jsPDF): number {
        let pageHeight = PdfUtils.calculateHeaderHeight(doc, salesOrder.warehouse!,
            DateFormatter.formatDateFromStr(salesOrder.creationDate!) + ' @ ' + DateFormatter.formatTimeFromStr(salesOrder.creationDate!),
            "Order No:", salesOrder.orderNo!, salesOrder.customer?.fullName!);

        let tableHeight = 0;
        salesOrder.items!.forEach(item => {
            let lines = item?.product.name.length! / 26;
            tableHeight += lines * 16;
        });

        pageHeight += tableHeight;
        if (salesOrder.items!.length > 6) {
            pageHeight += 30;
        }

        pageHeight += doc.getTextDimensions("Sub Total:", {
            fontSize: PdfUtils.HEADER_FONT_SIZE
        }).h + this.GAP_Y;
        pageHeight += doc.getTextDimensions("Tax", {
            fontSize: PdfUtils.HEADER_FONT_SIZE
        }).h + this.GAP_Y;
        pageHeight += doc.getTextDimensions("Total", {
            fontSize: PdfUtils.HEADER_FONT_SIZE
        }).h + this.GAP_Y;

        let totalRefund = salesOrder.totalRefundedAmount;
        if (totalRefund > 0) {
            pageHeight += doc.getTextDimensions("Total Refund", {
                fontSize: PdfUtils.HEADER_FONT_SIZE
            }).h + this.GAP_Y;
            pageHeight += doc.getTextDimensions("Grand Total", {
                fontSize: PdfUtils.HEADER_FONT_SIZE
            }).h + this.GAP_Y;
        }

        return pageHeight;
    }

    public static calculateHeaderHeight(doc: jsPDF, warehouse: Warehouse, creationDateTime: string,
                                        noLabel: string, noText: string, customerFullName: string,
                                        printCompanyAddress = true, printWarehouseAddress = true): number {
        let pageHeight = 0;
        pageHeight += doc.getTextDimensions(this.COMPANY_NAME_NORMAL, {
            fontSize: PdfUtils.HEADER_FONT_SIZE
        }).h + this.GAP_Y;

        if (printCompanyAddress) {
            pageHeight += doc.getTextDimensions(this.COMPANY_ADDRESS_LINE_1, {
                fontSize: PdfUtils.DEFAULT_FONT_SIZE
            }).h + this.GAP_Y;
            pageHeight += doc.getTextDimensions(this.COMPANY_ADDRESS_LINE_2, {
                fontSize: PdfUtils.DEFAULT_FONT_SIZE
            }).h + this.GAP_Y;
            pageHeight += doc.getTextDimensions(this.COMPANY_ADDRESS_LINE_3, {
                fontSize: PdfUtils.DEFAULT_FONT_SIZE
            }).h + this.GAP_Y;
            pageHeight += doc.getTextDimensions(this.COMPANY_ADDRESS_LINE_4, {
                fontSize: PdfUtils.DEFAULT_FONT_SIZE
            }).h + this.GAP_Y;
        }

        pageHeight += doc.getTextDimensions(warehouse.name!, {
            fontSize: PdfUtils.HEADER2_FONT_SIZE
        }).h + this.GAP_Y;

        if (printWarehouseAddress) {
            let warehouseAddress = warehouse.address!;
            pageHeight += doc.getTextDimensions(warehouseAddress.addressLine1!).h + this.GAP_Y;
            if (warehouseAddress.addressLine2 && warehouseAddress.addressLine2.length > 0) {
                pageHeight += doc.getTextDimensions(warehouseAddress.addressLine2!, {
                    fontSize: PdfUtils.DEFAULT_FONT_SIZE
                }).h + this.GAP_Y;
            }

            if (warehouseAddress.landmark && warehouseAddress.landmark.length > 0) {
                pageHeight += doc.getTextDimensions(warehouseAddress.landmark, {
                    fontSize: PdfUtils.DEFAULT_FONT_SIZE
                }).h + this.GAP_Y;
            }

            let wardNameLevel = warehouseAddress.ward.wardName + ", " + warehouseAddress.ward.level?.level;
            pageHeight += doc.getTextDimensions(wardNameLevel, {
                fontSize: PdfUtils.DEFAULT_FONT_SIZE
            }).h + this.GAP_Y;
            pageHeight += doc.getTextDimensions(warehouseAddress.ward.level?.district?.name!, {
                fontSize: PdfUtils.DEFAULT_FONT_SIZE
            }).h + this.GAP_Y;
            let provinceAndCountry = warehouseAddress.ward.level?.district?.province?.name! + ", " +
                warehouseAddress.ward.level?.district?.province?.country;
            pageHeight += doc.getTextDimensions(provinceAndCountry, {
                fontSize: PdfUtils.DEFAULT_FONT_SIZE
            }).h + this.GAP_Y;
        }

        pageHeight += this.GAP_Y;
        pageHeight += doc.getTextDimensions((noText + "" + noLabel), {
            fontSize: PdfUtils.HEADER3_FONT_SIZE
        }).h + this.GAP_Y;
        pageHeight += doc.getTextDimensions(creationDateTime, {
            fontSize: PdfUtils.HEADER3_FONT_SIZE
        }).h + this.GAP_Y;

        if (customerFullName.length > 0) {
            pageHeight += doc.getTextDimensions(customerFullName, {
                fontSize: PdfUtils.HEADER3_FONT_SIZE
            }).h + this.GAP_Y;
        }

        return pageHeight;
    }

    public static printInvoiceData(invoice: SalesInvoice, doc: jsPDF) {
        let y = PdfUtils.printHeader(doc, invoice.warehouse!,
            DateFormatter.formatDateFromStr(invoice.creationDate!) + ' @ ' + DateFormatter.formatTimeFromStr(invoice.creationDate!),
            "Invoice No:", invoice.invoiceNo!, invoice.customer?.fullName!)

        let body: RowInput[] = [];
        invoice.items?.map(invoiceItem => {
            if (!invoiceItem) {
                return;
            }

            let finalQuantity = invoiceItem.quantity - invoiceItem.refundedQuantity - invoiceItem.exchangedQuantity;
            let priceForQuantity = invoiceItem.price! * finalQuantity;
            let tax = invoiceItem.tax ? (priceForQuantity * invoiceItem.tax / 100) : 0;
            let itemTotal = priceForQuantity + tax;

            body.push([invoiceItem.product.name, finalQuantity, (finalQuantity > 0 ? CommonUIUtils.formatToCurrencyStandard(itemTotal) : "Refunded")]);
        })

        y = this.printTable(doc, y, body);

        y += this.GAP_Y;
        doc.setDrawColor(0, 0, 0); // set the border color
        doc.setLineWidth(0.5); // set the border with
        doc.line(this.PAGE_MARGIN_LEFT, y, this.PAGE_WIDTH_IN_PX - this.PAGE_MARGIN_LEFT, y);

        y += this.GAP_Y;
        this.printTextToPDFRight(doc, ("Sub Total: " + CommonUIUtils.formatToCurrencyStandard(invoice.orderSubTotal!)), y);
        y += this.GAP_Y;
        this.printTextToPDFRight(doc, ("Tax: " + CommonUIUtils.formatToCurrencyStandard(invoice.totalTax!)), y);
        /*
                y += this.GAP_Y;
                this.printTextToPDFRight(doc, ("Shipping: " + CommonUIUtils.formatToCurrencyStandard(invoice.totalShipping!)), y, 0);
        */
        y += this.GAP_Y;
        this.printTextToPDFRight(doc, ("Total: " + CommonUIUtils.formatToCurrencyStandard(invoice.totalAmount!)), y);

        let totalRefund = CommonUIUtils.calculateSalesInvoiceTotalRefundAmount(invoice);
        if (totalRefund > 0) {
            y += this.GAP_Y;
            this.printTextToPDFRight(doc, ("Total Refund: " + CommonUIUtils.formatToCurrencyStandard(totalRefund)), y);
            y += this.GAP_Y;
            this.printTextToPDFRight(doc, ("Grand Total: " + CommonUIUtils.formatToCurrencyStandard((invoice.totalAmount!))), y);
        }
    }

    public static printOrderData(salesOrder: SalesOrder, doc: jsPDF) {
        let y = PdfUtils.printHeader(doc, salesOrder.warehouse!,
            DateFormatter.formatDateFromStr(salesOrder.creationDate!) + ' @ ' + DateFormatter.formatTimeFromStr(salesOrder.creationDate!),
            "Order No:", salesOrder.orderNo!, salesOrder.customer?.fullName!)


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

        y = this.printTable(doc, y, body);

        y += this.GAP_Y;
        this.printTextToPDFRight(doc, ("Sub Total: " + CommonUIUtils.formatToCurrencyStandard(salesOrder.orderSubTotal!)), y);
        y += this.GAP_Y;
        this.printTextToPDFRight(doc, ("Tax: " + CommonUIUtils.formatToCurrencyStandard(salesOrder.totalTax!)), y);
        y += this.GAP_Y;
        this.printTextToPDFRight(doc, ("Shipping: " + CommonUIUtils.formatToCurrencyStandard(salesOrder.totalShipping!)), y);
        y += this.GAP_Y;
        this.printTextToPDFRight(doc, ("Total: " + CommonUIUtils.formatToCurrencyStandard(salesOrder.totalAmount!)), y);

        let totalRefund = salesOrder.totalRefundedAmount;
        if (totalRefund > 0) {
            y += this.GAP_Y;
            this.printTextToPDFRight(doc, ("Total Refund: " + CommonUIUtils.formatToCurrencyStandard(totalRefund)), y);
            y += this.GAP_Y;
            this.printTextToPDFRight(doc, ("Grand Total: " + CommonUIUtils.formatToCurrencyStandard((salesOrder.totalAmount! - totalRefund))), y);
        }
    }

    public static printHeader(doc: jsPDF, warehouse: Warehouse, creationDateTime: string,
                              noLabel: string, noText: string, customerFullName: string, printCompanyAddress = true, printWarehouseAddress = true): number {
        let y = this.PAGE_MARGIN_TOP;
        this.printTextCenterToPDF(doc, this.COMPANY_NAME_NORMAL, y, 0, PdfUtils.HEADER_FONT_SIZE, "bold");
        if (printCompanyAddress) {
            y += this.GAP_Y;
            this.printTextCenterToPDF(doc, this.COMPANY_ADDRESS_LINE_1, y);
            y += this.GAP_Y;
            this.printTextCenterToPDF(doc, this.COMPANY_ADDRESS_LINE_2, y);
            y += this.GAP_Y;
            this.printTextCenterToPDF(doc, this.COMPANY_ADDRESS_LINE_3, y);
            y += this.GAP_Y;
            this.printTextCenterToPDF(doc, this.COMPANY_ADDRESS_LINE_4, y);
        }

        y += this.GAP_Y;
        this.printTextCenterToPDF(doc, warehouse.name!, y, 0, PdfUtils.HEADER2_FONT_SIZE, "bold");

        if (printWarehouseAddress) {
            let warehouseAddress = warehouse.address!;
            let line1AndLine2 = warehouseAddress.addressLine1 + (warehouseAddress.addressLine2 && warehouseAddress.addressLine2.length > 0 ? (", " + warehouseAddress.addressLine2) : '');
            y += this.GAP_Y;
            this.printTextCenterToPDF(doc, line1AndLine2, y);

            let wardNameLevel = warehouseAddress.ward.wardName + ", " + warehouseAddress.ward.level?.level;
            y += this.GAP_Y;
            this.printTextCenterToPDF(doc, wardNameLevel, y);
            y += this.GAP_Y;
            this.printTextCenterToPDF(doc, warehouseAddress.ward.level?.district?.name!, y);

            let provinceAndCountry = warehouseAddress.ward.level?.district?.province?.name! + ", " +
                warehouseAddress.ward.level?.district?.province?.country;
            y += this.GAP_Y;
            this.printTextCenterToPDF(doc, provinceAndCountry, y);
        }

        y += this.GAP_Y;
        y += this.GAP_Y;
        this.printTextToPDF(doc, noLabel + noText, y, PdfUtils.HEADER3_FONT_SIZE, "bold");
        y += this.GAP_Y;
        this.printTextToPDF(doc, creationDateTime, y, PdfUtils.HEADER3_FONT_SIZE, "bold");

        if (customerFullName.length > 0) {
            y += this.GAP_Y;
            this.printTextToPDF(doc, CommonUIUtils.getStringSafeNA(customerFullName), y, PdfUtils.HEADER3_FONT_SIZE, "bold");
        }

        return y;
    }

    public static printTable(doc: jsPDF, startY: number, body: RowInput[]) {
        startY += this.GAP_Y;
        autoTable(doc, {
            margin: {
                left: PdfUtils.PAGE_MARGIN_LEFT,
                right: PdfUtils.PAGE_MARGIN_RIGHT,
            },
            head: [['SKU', 'Qty', "Amt"]],
            body: body,
            theme: "plain",
            startY: startY,
            styles: {overflow: 'linebreak', cellWidth: 'wrap', font: this.DOC_FONT_NAME, fontStyle: "bold"},
            columnStyles: {
                0: {cellWidth: 140}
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

                startY = data.cell.y + data.cell.height;
            },
        });

        startY += this.GAP_Y;
        doc.setDrawColor(0, 0, 0); // set the border color
        doc.setLineWidth(0.5); // set the border with
        doc.line(this.PAGE_MARGIN_LEFT, startY, this.PAGE_WIDTH_IN_PX - this.PAGE_MARGIN_LEFT, startY);

        return startY;
    }


    public static printTextToPDFRight(doc: jsPDF, text: string, y: number, offsetX: number = 0, fontSize: number = 12, fontWeight: "bold" | "normal" = "normal") {
        let x = this.PAGE_INNER_WIDTH - doc.getTextDimensions(text, {
            fontSize: fontSize
        }).w;
        doc.setFontSize(fontSize);
        doc.setFont(this.DOC_FONT_NAME, "", fontWeight);
        doc.text(text, x - offsetX, y);
    }

    public static printTextToPDF(doc: jsPDF, text: string, y: number, fontSize: number = 14, fontWeight: "bold" | "normal" = "normal") {
        let x = this.PAGE_MARGIN_LEFT;
        doc.setFontSize(fontSize);
        doc.setFont(this.DOC_FONT_NAME, "", fontWeight);
        doc.text(text, x, y);
    }

    public static printTextCenterToPDF(doc: jsPDF, text: string, y: number, offsetX: number = 0, fontSize: number = 12, fontWeight: "bold" | "normal" = "normal") {
        let x = (PdfUtils.PAGE_MARGIN_LEFT) + (PdfUtils.PAGE_INNER_WIDTH / 2) - (doc.getTextDimensions(text, {
            fontSize: fontSize
        }).w / 2);

        doc.setFontSize(fontSize);
        doc.setFont(this.DOC_FONT_NAME, "", fontWeight);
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
        PdfUtils.printDoc(finalDoc);
    }

    public static async printInvoiceById(invoiceId: number) {
        let invoice = await AdminSalesInvoiceEndpoint.get(invoiceId);
        PdfUtils.printInvoice(invoice);
    }

    public static printOrder(order: SalesOrder) {
        if (!order) {
            return;
        }

        const mockPdf = new jsPDF("p", "px", [5000, PdfUtils.PAGE_WIDTH_IN_PX]);
        let height = PdfUtils.calculateOrderHeight(order, mockPdf);
        const finalDoc = new jsPDF("p", "px", [height, PdfUtils.PAGE_WIDTH_IN_PX]);
        PdfUtils.setupFonts(finalDoc);
        PdfUtils.printOrderData(order, finalDoc);

        // Open the print dialog
        PdfUtils.printDoc(finalDoc);
    }

    public static printDoc(finalDoc: jsPDF) {
        finalDoc.autoPrint({variant: 'non-conform'});
        finalDoc.autoPrint();
        window.open(finalDoc.output('bloburl'), '_blank');
    }


    public static calculateDaybookHeight(warehouse: Warehouse, paymentMethods: PaymentMethod[], doc: jsPDF): number {
        let pageHeight = PdfUtils.calculateHeaderHeight(doc, warehouse!,
            DateFormatter.formatDate(new Date()) + ' @ ' +
            DateFormatter.formatTime(new Date()),
            "Employee Name:", (appStore.currentUser.firstName + appStore.currentUser.lastName), "",
            false, false);

        pageHeight += doc.getTextDimensions("Total Sale:", {
            fontSize: PdfUtils.HEADER_FONT_SIZE
        }).h + this.GAP_Y;
        pageHeight += doc.getTextDimensions("Total Expense:", {
            fontSize: PdfUtils.HEADER_FONT_SIZE
        }).h + this.GAP_Y;
        pageHeight += doc.getTextDimensions("Income - Expense:", {
            fontSize: PdfUtils.HEADER_FONT_SIZE
        }).h + this.GAP_Y;

        pageHeight += paymentMethods.length * 40;
        pageHeight += 30;
        return pageHeight;
    }

    public static printDaybookData(warehouse: Warehouse,
                                   openingToday: DaybookOpeningData | undefined,
                                   totalSale: number,
                                   totalExpense: number,
                                   totalMap: Map<PaymentMethod, number>,
                                   paymentMethods: PaymentMethod[],
                                   doc: jsPDF) {

        let y = PdfUtils.printHeader(doc, warehouse,
            DateFormatter.formatDate(new Date()) + ' @ ' + DateFormatter.formatTime(new Date()),
            "Employee Name: ", (appStore.currentUser.firstName + " " + appStore.currentUser.lastName), "", false, false)

        y += this.GAP_Y;
        doc.setDrawColor(0, 0, 0); // set the border color
        doc.setLineWidth(0.5); // set the border with
        doc.line(this.PAGE_MARGIN_LEFT, y, this.PAGE_WIDTH_IN_PX - this.PAGE_MARGIN_LEFT, y);

        y += this.GAP_Y;
        if (openingToday && openingToday.amount && openingToday.amount > 0) {
            y += this.GAP_Y;
            this.printTextToPDF(doc,
                ("Opening Balance: " + CommonUIUtils.formatToCurrencyStandard(openingToday.amount)), y);
        }

        y += this.GAP_Y;
        this.printTextToPDF(doc, ("Total Sale: " + CommonUIUtils.formatToCurrencyStandard(totalSale)), y);
        y += this.GAP_Y;
        this.printTextToPDF(doc, ("Total Expense: " + CommonUIUtils.formatToCurrencyStandard(totalExpense)), y);
        y += this.GAP_Y;
        this.printTextToPDF(doc, ("Income - Expense: " + CommonUIUtils.formatToCurrencyStandard(totalSale - totalExpense)), y);

        for (let paymentMethod of paymentMethods) {
            console.warn(paymentMethod.paymentMethod);
            y += this.GAP_Y;
            this.printTextToPDF(doc, (paymentMethod.paymentMethod + ": " +
                (totalMap.get(paymentMethod) ? CommonUIUtils.formatToCurrencyStandard(totalMap.get(paymentMethod)!) : '0')
            ), y);
        }

        y += this.GAP_Y;
        doc.setDrawColor(0, 0, 0); // set the border color
        doc.setLineWidth(0.5); // set the border with
        doc.line(this.PAGE_MARGIN_LEFT, y, this.PAGE_WIDTH_IN_PX - this.PAGE_MARGIN_LEFT, y);
    }

    public static printDaybook(warehouse: Warehouse,
                               openingToday: DaybookOpeningData | undefined,
                               totalSale: number,
                               totalExpense: number,
                               totalMap: Map<PaymentMethod, number>, paymentMethods: PaymentMethod[]) {

        const mockPdf = new jsPDF("p", "px", [5000, PdfUtils.PAGE_WIDTH_IN_PX]);
        let height = PdfUtils.calculateDaybookHeight(warehouse, paymentMethods, mockPdf);
        const finalDoc = new jsPDF("p", "px", [height, PdfUtils.PAGE_WIDTH_IN_PX]);
        PdfUtils.setupFonts(finalDoc);
        PdfUtils.printDaybookData(warehouse, openingToday, totalSale, totalExpense, totalMap, paymentMethods, finalDoc);

        // Open the print dialog
        PdfUtils.printDoc(finalDoc);
    }

}
