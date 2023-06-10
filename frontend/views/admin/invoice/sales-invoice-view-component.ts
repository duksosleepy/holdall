import '@vaadin/avatar';
import '@vaadin/tabs';
import '@vaadin/vaadin-tabs/vaadin-tab';
import '@vaadin/grid';
import type {GridItemModel} from '@vaadin/grid';
import {AdminSalesInvoiceEndpoint} from 'Frontend/generated/endpoints';
import {appStore} from 'Frontend/stores/app-store';
import {CommonUIUtils} from 'Frontend/utils/common-ui-utils';
import {DateFormatter} from 'Frontend/utils/date-formatter';
import {AppNotification} from 'Frontend/utils/messages/show-notifications';
import {View} from 'Frontend/view';
import {html, render} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import {guard} from 'lit/directives/guard.js';
import {DialogOpenedChangedEvent} from '@vaadin/dialog';
import {dialogFooterRenderer, dialogRenderer} from '@vaadin/dialog/lit.js';
import SalesInvoice from "Frontend/generated/com/xor/holdall/data/model/salesinvoice/SalesInvoice";
import SalesInvoiceItem from "Frontend/generated/com/xor/holdall/data/model/salesinvoice/SalesInvoiceItem";
import {Router} from "@vaadin/router";
import jsPDF from "jspdf";
import {PdfUtils} from "Frontend/utils/pdf/PdfUtils";

@customElement('sales-invoice-view-component')
export class SalesInvoiceViewComponent extends View {
    @state()
    showOrderNo: boolean = true;

    @state()
    showActionButtons: boolean = true;

    @state()
    componentTopGap: string = '253px';

    @state()
    invoice: SalesInvoice = {} as SalesInvoice;

    @state()
    isRefundAccess: boolean = false;

    @state()
    showCancelProcessingConfirmDialog: boolean = false;

    render() {
        if (!this.invoice || !this.invoice.customer) {
            return;
        }

        console.log(this.invoice);
        let refundAmount = CommonUIUtils.calculateSalesInvoiceTotalRefundAmount(this.invoice);

        return html`
            <div class="flex gap-xs flex-1">
                <div class="shadow-xs bg-base overflow-auto flex-1"
                     style="height: calc(100vh - ${this.componentTopGap});">
                    ${this.showOrderNo
                            ? html`
                                <div class="flex flex-1 p-l border-b border-contrast-30 hidden-print">
                                    <div class="flex-1 flex flex-col">
                                        <div>
                                            ${refundAmount > 0
                                                    ? html`<span
                                                            class="mt-xs mb-xs ml-xs"
                                                            theme="badge small error"> REFUNDED </span>`
                                                    : ''}
                                        </div>
                                        <h3 class="m-0 font-normal mb-xs">Order #${this.invoice.invoiceNo}</h3>
                                    </div>
                                    <div class="flex flex-col">
                                        <div>
                                            <div class="flex flex-col">
                                                <span class="text-primary font-bold">Order Date:</span>
                                                <span>${DateFormatter.formatDateFromStr(this.invoice.creationDate!) + ' @ ' + DateFormatter.formatTimeFromStr(this.invoice.creationDate!)}</span>
                                            </div>
                                        </div>
                                    </div>
                                </div>`
                            : html``}

                    <div class="hidden-print">
                        <div class="flex flex-row p-l items-start">
                            <div class="flex flex-col flex-1">
                                <span class="text-primary font-bold">Customer:</span>
                                <a href="secured/customer-details-view/${this.invoice.customer?.id}"
                                ><span>${this.invoice.customer?.firstName + ' ' + this.invoice.customer?.lastName}</span></a
                                >
                                <span>${this.invoice.customer?.email}</span>
                                <span>${this.invoice.customer?.mobileNo}</span>
                            </div>
                            <div class="px-m flex-1 ">
                                <div class="flex flex-col">
                                    <span class="text-primary font-bold">Bill To:</span>
                                    <span>${CommonUIUtils.parsePostalAddressInString(this.invoice.billingAddress!)}</span>
                                </div>
                            </div>
                            <div class="px-m flex-1 ">
                                <div class="flex flex-col">
                                    <span class="text-primary font-bold">Ship To:</span>
                                    <span>${CommonUIUtils.parsePostalAddressInString(this.invoice.shippingAddress!)}</span>
                                </div>
                            </div>
                        </div>

                        <div>
                            <vaadin-grid .items="${this.invoice.items}" all-rows-visible>
                                <vaadin-grid-column
                                        header="Product"
                                        .renderer="${this.productRenderer}"
                                        flex-grow="1"
                                        auto-width
                                ></vaadin-grid-column>
                                <vaadin-grid-column
                                        header="Quantity"
                                        .renderer="${this.quantityRenderer}"
                                        flex-grow="0"
                                        auto-width
                                ></vaadin-grid-column>
                                <vaadin-grid-column
                                        header="Price"
                                        .renderer="${this.priceRenderer}"
                                        flex-grow="0"
                                        auto-width
                                ></vaadin-grid-column>
                                <vaadin-grid-column
                                        header="Tax"
                                        .renderer="${this.taxRenderer}"
                                        flex-grow="0"
                                        auto-width
                                ></vaadin-grid-column>
                                <vaadin-grid-column
                                        header="Total"
                                        .renderer="${this.totalRenderer}"
                                        flex-grow="0"
                                        auto-width
                                ></vaadin-grid-column>
                            </vaadin-grid>
                        </div>

                        <div class="flex gap-m p-m border-b border-contrast-30 ${this.invoice.orderPayments && this.invoice.orderPayments.length > 0 ? 'justify-between' : 'justify-end'}">
                            ${this.invoice.orderPayments && this.invoice.orderPayments.length > 0 ?
                                    html`
                                        <div class="bg-contrast-10 rounded-s border border-contrast-30">
                                            ${this.invoice.orderPayments.map((paymentApply, index) => {
                                                if (!paymentApply) {
                                                    return '';
                                                }

                                                let lastItem = (index + 1) >= this.invoice.orderPayments?.length!;
                                                return html`
                                                    <div class="${lastItem ? '' : 'border-b'} border-primary-50 p-m flex flex-col">
                                                        <sapn>
                                                            Received
                                                            ${CommonUIUtils.formatToCurrencyStandard(paymentApply.amountApplied!)}
                                                            on
                                                            ${DateFormatter.formatDateFromStr(paymentApply.creationDate!)}
                                                        </sapn>
                                                        <span>
                                                        Payment Mode: ${paymentApply.payment!.paymentMethod.paymentMethod}
                                                    </span>
                                                        ${paymentApply.payment!.paymentMethod.isCash ?
                                                                html`
                                                                    <sapn>Paid By Customer:
                                                                        ${CommonUIUtils.formatToCurrencyStandard(paymentApply.payment!.cashPaidByCustomer)}
                                                                    </sapn>` :
                                                                html``}
                                                        ${paymentApply.payment!.paymentMethod.isCash ?
                                                                html`
                                                                    <sapn>Returned By Customer:
                                                                        ${CommonUIUtils.formatToCurrencyStandard(paymentApply.payment!.cashReturned)}
                                                                    </sapn>` :
                                                                html``}

                                                    </div>`;
                                            })}
                                        </div>` :
                                    ''}
                            <div class="flex flex justify-end p-l border-b border-contrast-30">
                                <div class="flex flex-col text-right">
                                    <span>Subtotal:</span>
                                    <span>Shipping:</span>
                                    <span>Tax:</span>
                                    <span>Invoice Total:</span>
                                    ${refundAmount > 0 ?
                                            html`<span>Total Refunded:</span>
                                            <span>Total:</span>
                                            ` : ''}
                                </div>
                                <div class="flex flex-col text-right ml-xl pl-xl font-bold">
                                    <span>${CommonUIUtils.formatToCurrencyStandard((this.invoice.orderSubTotal! - this.invoice.totalDiscount!))}</span>
                                    <span>${CommonUIUtils.formatToCurrencyStandard(this.invoice.totalShipping!)}</span>
                                    <span>${CommonUIUtils.formatToCurrencyStandard(this.invoice.totalTax!)} </span>
                                    <span>${CommonUIUtils.formatToCurrencyStandard(this.invoice.totalAmount!)}</span>
                                    ${refundAmount > 0 ?
                                            html`<span
                                                    class="text-error">${CommonUIUtils.formatToCurrencyStandard(refundAmount)}</span>
                                            <span
                                                    class="text-primary">${CommonUIUtils.formatToCurrencyStandard((this.invoice.totalAmount! - refundAmount))}</span>`
                                            : ''}
                                </div>
                            </div>
                        </div>

                    </div>
                </div>
            </div>

            <vaadin-dialog
                    header-title="${`Cancelling order "${this.invoice?.invoiceNo}"?`}"
                    .opened="${this.showCancelProcessingConfirmDialog}"
                    @opened-changed="${(e: DialogOpenedChangedEvent) => (this.showCancelProcessingConfirmDialog = e.detail.value)}"
                    ${dialogRenderer(() => html`Are your sure you want to cancel this invoice?`, [])}
                    ${dialogFooterRenderer(
                            () => html`
                                <vaadin-button theme="primary error" @click="${() => this.voidInvoice()}"
                                               style="margin-right: auto;">
                                    Void It!
                                </vaadin-button>
                                <vaadin-button theme="tertiary"
                                               @click="${() => (this.showCancelProcessingConfirmDialog = false)}"
                                >Close
                                </vaadin-button
                                >
                            `,
                            []
                    )}
            ></vaadin-dialog>`;
    }

    printInvoice() {
        if (!this.invoice) {
            return;
        }

        let doc = new jsPDF("p", "px", [5000, PdfUtils.PAGE_WIDTH_IN_PX]);
        let height = PdfUtils.calculateInvoiceHeight(this.invoice, doc);
        const finalDoc = new jsPDF("p", "px", [height, PdfUtils.PAGE_WIDTH_IN_PX]);
        console.warn(finalDoc.internal.pageSize.width);
        console.warn(finalDoc.internal.pageSize.height);
        PdfUtils.setupFonts(finalDoc);
        PdfUtils.printInvoiceData(this.invoice, finalDoc);

        window.open(finalDoc.output("bloburl"), "_blank");
        doc.autoPrint({variant: 'non-conform'});
    }

    async loadInvoice() {
        this.invoice = await AdminSalesInvoiceEndpoint.get(this.invoice.id!);
    }

    openPaymentLink() {
        if (!this.invoice) {
            AppNotification.showError('Something went wrong, please try again!');
        }

        // window.open(this.invoice.paymentInfo.paymentURL, '_blank')!.focus();
    }

    copyPaymentLinkToClipboard() {
        if (!this.invoice) {
            AppNotification.showError('Something went wrong, please try again!');
        }

        // navigator.clipboard.writeText(this.invoice.paymentInfo.paymentURL).then(() => {
        //     AppNotification.showSuccess('Payment link coped to clipboard!');
        // });
    }

    async voidInvoice() {
        if (!this.invoice) {
            return;
        }

        let result = await AdminSalesInvoiceEndpoint.cancelInvoice(this.invoice.id!);
        AppNotification.showSuccess('Invoice ' + this.invoice.invoiceNo + ' is cancelled');
        if (result) {
            await this.loadInvoice();
        }
        this.showCancelProcessingConfirmDialog = false;
    }

    async connectedCallback() {
        super.connectedCallback();
        this.classList.add('w-full');
        this.isRefundAccess = appStore.isSystemAdmin || appStore.isWarehouseManager || appStore.isWarehouseEmployee;
    }

    private totalRenderer = (root: HTMLElement, _: HTMLElement, model: GridItemModel<SalesInvoiceItem>) => {
        const invoiceItem = model.item;
        const itemPrice = invoiceItem.price! - invoiceItem.price! * (invoiceItem.discount! / 100);
        const taxAmt = itemPrice * (invoiceItem.tax! / 100) * invoiceItem.quantity;
        const total = CommonUIUtils.roundUpTwoDecimals(itemPrice * invoiceItem.quantity + taxAmt);

        const refundedTaxAmt = itemPrice * (invoiceItem.tax! / 100) * invoiceItem.refundedQuantity;
        const refundTotal = CommonUIUtils.roundUpTwoDecimals(itemPrice * invoiceItem.refundedQuantity + refundedTaxAmt);

        render(
            html`
                <div class="flex flex-col">
                    <div class="text-right pr-s"><span>${CommonUIUtils.formatToCurrencyStandard(total)}</span>
                    </div>
                    ${refundTotal > 0
                            ? html`
                                <div class="text-right pr-s">
                                    <vaadin-icon
                                            aria-label="Refunded"
                                            icon="lumo:redo"
                                            style="padding: var(--lumo-space-xs)"
                                            title="Confirmed"
                                            class="text-error text-xs"
                                    ></vaadin-icon>
                                    <span class="text-error text-xs"> ${CommonUIUtils.formatToCurrencyStandard(refundTotal)}</span>
                                </div>
                            `
                            : html``}
                </div>`,
            root
        );
    };

    private taxRenderer = (root: HTMLElement, _: HTMLElement, model: GridItemModel<SalesInvoiceItem>) => {
        const invoiceItem = model.item;
        const itemPrice = invoiceItem.price! - invoiceItem.price! * (invoiceItem.discount! / 100);
        let taxAmt = itemPrice * (invoiceItem.tax! / 100) * invoiceItem.quantity;
        taxAmt = CommonUIUtils.roundUpTwoDecimals(taxAmt);

        let refundedTaxAmt = itemPrice * (invoiceItem.tax! / 100) * invoiceItem.refundedQuantity;
        refundedTaxAmt = CommonUIUtils.roundUpTwoDecimals(refundedTaxAmt);

        render(
            html`
                <div class="flex flex-col">
                    <div class="text-right pr-s">
                        <span>${CommonUIUtils.formatToCurrencyStandard(taxAmt)}</span>
                        <span> (${CommonUIUtils.formatToCurrencyStandard(invoiceItem.tax!)}%)</span>
                    </div>
                    ${refundedTaxAmt > 0
                            ? html`
                                <div class="text-right pr-s">
                                    <vaadin-icon
                                            aria-label="Refunded"
                                            icon="lumo:redo"
                                            style="padding: var(--lumo-space-xs)"
                                            title="Confirmed"
                                            class="text-error text-xs"
                                    ></vaadin-icon>
                                    <span class="text-error text-xs"> ${CommonUIUtils.formatToCurrencyStandard(refundedTaxAmt)}</span>
                                    <span class="text-error text-xs"> (${CommonUIUtils.formatToCurrencyStandard(invoiceItem.tax!)}
                                        %)</span>
                                </div>
                            `
                            : html``}
                </div>
            `,
            root
        );
    };

    private priceRenderer = (root: HTMLElement, _: HTMLElement, model: GridItemModel<SalesInvoiceItem>) => {
        const soItem = model.item;
        const itemPrice = soItem.price! - soItem.price! * (soItem.discount! / 100);
        render(
            html`
                <div class="flex flex-col">
                    <div class="text-right pr-s">${CommonUIUtils.formatToCurrencyStandard(itemPrice)}</div>
                    ${soItem.refundedQuantity > 0
                            ? html`
                                <div class="text-right pr-s" style="visibility: hidden">refunded</div> `
                            : html``}
                </div>
                <span></span> `,
            root
        );
    };

    private quantityRenderer = (root: HTMLElement, _: HTMLElement, model: GridItemModel<SalesInvoiceItem>) => {
        const soItem = model.item;
        render(
            html`
                <div class="flex flex-col">
                    <div class="text-right pr-s">${soItem.quantity}</div>
                    ${soItem.refundedQuantity > 0
                            ? html`
                                <div class="text-right pr-s">
                                    <vaadin-icon
                                            aria-label="Refunded"
                                            icon="lumo:redo"
                                            style="padding: var(--lumo-space-xs)"
                                            title="Refunded"
                                            class="text-error text-xs"
                                    ></vaadin-icon>
                                    <span class="text-error text-xs"> ${soItem.refundedQuantity}</span>
                                </div>
                            `
                            : html``}
                </div> `,
            root
        );
    };

    private refundQuantityRenderer = (root: HTMLElement, _: HTMLElement, model: GridItemModel<SalesInvoiceItem>) => {
        const soItem = model.item;
        const maxRefundQty = soItem.quantity - soItem.refundedQuantity;
        render(
            html`
                <div>₫${soItem.quantity}</div>`,
            root
        );
    };

    private productRenderer = (root: HTMLElement, _: HTMLElement, model: GridItemModel<SalesInvoiceItem>) => {
        const soItem = model.item;
        let featuredImage =
            soItem.product.featuredImage && soItem.product.featuredImage.mediaPath!.length > 0
                ? 'app_uploads/media/' + soItem.product.featuredImage.mediaPath!.replace(/^.*[\\\/]/, '')
                : '/images/no-image.png';

        let productName = soItem.product.name;
        let productSku = soItem.product.sku;

        render(
            html`
                <vaadin-horizontal-layout style="align-items: center;" theme="spacing">
                    <vaadin-avatar img="${featuredImage}" name="${soItem.product.name}"
                                   alt="Product Image"></vaadin-avatar>
                    <vaadin-vertical-layout style="line-height: var(--lumo-line-height-m);">
                        <span> ${productName}</span>
                        <span> ${productSku} </span>
                    </vaadin-vertical-layout>
                </vaadin-horizontal-layout>
            `,
            root
        );
    };

    private refundInvoice() {
        Router.go("/secured/sales-invoice-refund/" + this.invoice.id);
    }
}