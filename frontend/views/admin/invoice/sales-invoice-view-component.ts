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
import {DialogOpenedChangedEvent} from '@vaadin/dialog';
import {dialogFooterRenderer, dialogRenderer} from '@vaadin/dialog/lit.js';
import SalesInvoice from "Frontend/generated/com/xor/holdall/data/model/salesinvoice/SalesInvoice";
import SalesInvoiceItem from "Frontend/generated/com/xor/holdall/data/model/salesinvoice/SalesInvoiceItem";
import {Router} from "@vaadin/router";
import {PdfUtils} from "Frontend/utils/pdf/PdfUtils";
import PaymentMethod from "Frontend/generated/com/xor/holdall/data/model/settings/PaymentMethod";
import {columnBodyRenderer, GridColumnBodyLitRenderer} from "@vaadin/grid/lit.js";


interface InvoicePaymentTransactions {
    amount: number;
    mode: PaymentMethod;
    transactionDate: string;
    paid: string;
    returned: string;
    type: "credit" | "debit";
    note: string;
}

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

        let refundAmount = CommonUIUtils.calculateSalesInvoiceTotalRefundAmount(this.invoice);
        let exchangeCredit = CommonUIUtils.calculateSalesInvoicePaymentTotalPaidInCredits(this.invoice);
        let amountPaid = CommonUIUtils.calculateSalesInvoicePaymentTotalPaidAmount(this.invoice) - exchangeCredit;

        let transactions: InvoicePaymentTransactions[] = [];
        this.invoice.orderPayments?.forEach(payment => {
            if (!payment) {
                return;
            }

            let transaction = {} as InvoicePaymentTransactions;
            transaction.amount = payment.amountApplied!;
            transaction.mode = payment.payment?.paymentMethod!;
            transaction.transactionDate = DateFormatter.formatDateFromStr(payment.creationDate!);
            transaction.paid = "Paid by customer: " + (!payment.payment?.cashPaidByCustomer ? "NA" : CommonUIUtils.formatToCurrencyStandard(payment.payment?.cashPaidByCustomer));
            transaction.returned = "Returned to customer: " + (!payment.payment?.cashReturned ? "NA" : CommonUIUtils.formatToCurrencyStandard(payment.payment?.cashReturned));
            transaction.type = "credit";
            transaction.note = "Paid by customer";

            transactions.push(transaction);
        });

        this.invoice.orderPaymentRefunds?.forEach(refund => {
            if (!refund) {
                return;
            }

            let transaction = {} as InvoicePaymentTransactions;
            transaction.amount = refund.refundAmount!;
            transaction.mode = refund.refundMode;
            transaction.transactionDate = DateFormatter.formatDateFromStr(refund.creationDate!);
            transaction.paid = "Paid to customer: " + (!refund.cashPaidToCustomer ? "NA" : CommonUIUtils.formatToCurrencyStandard(refund.cashPaidToCustomer));
            transaction.returned = "Returned by customer: " + (!refund.cashReturned ? "NA" : CommonUIUtils.formatToCurrencyStandard(refund.cashReturned));
            transaction.type = "debit";
            transaction.note = "Paid to customer";
            transactions.push(transaction);
        })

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
                                        width="250px"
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

                        <div class="flex flex-col gap-m p-m border-b border-contrast-30 ${transactions.length > 0 ? 'justify-between' : 'justify-end'}">
                            <div class="flex flex justify-end p-l">
                                <div class="flex flex-col text-right">
                                    <span>Subtotal:</span>
                                    ${this.invoice.voucherApplied ? html`
                                        <span>Discount (Voucher: ${this.invoice.voucherApplied.voucherCode}
                                            ):</span>` : html`
                                        <span>Discount:</span>`}
                                    <span>Points Redeemed:</span>
                                    <span>Shipping:</span>
                                    <span>Tax:</span>
                                    <span>Invoice Total:</span>
                                </div>
                                <div class="flex flex-col text-right ml-xl pl-xl font-bold">
                                    <span>${CommonUIUtils.formatToCurrencyStandard((this.invoice.orderSubTotal!))}</span>
                                    <span>${CommonUIUtils.formatToCurrencyStandard((this.invoice.totalDiscount!))}</span>
                                    <span>${CommonUIUtils.formatToCurrencyStandard((this.invoice.loyaltyPointsApplied ? this.invoice.loyaltyPointsApplied : 0))}</span>
                                    <span>${CommonUIUtils.formatToCurrencyStandard(this.invoice.totalShipping!)}</span>
                                    <span>${CommonUIUtils.formatToCurrencyStandard(this.invoice.totalTax!)} </span>
                                    <span>${CommonUIUtils.formatToCurrencyStandard(this.invoice.totalAmount! > 0 ? this.invoice.totalAmount! : 0)}</span>
                                </div>
                            </div>

                            <div class="flex gap-m flex-1 flex-wrap">
                                <vaadin-grid .items="${transactions}" all-rows-visible>
                                    <vaadin-grid-column
                                            header="Amount"
                                            ${columnBodyRenderer(this.transactionAmountRenderer, [])}
                                            flex-grow="1"
                                            auto-width
                                    ></vaadin-grid-column>
                                    <vaadin-grid-column
                                            header="Type"
                                            ${columnBodyRenderer(this.transactionTypeRenderer, [])}
                                            flex-grow="1"
                                            auto-width
                                    ></vaadin-grid-column>
                                    <vaadin-grid-column
                                            header="Date"
                                            path="transactionDate"
                                            flex-grow="1"
                                            auto-width
                                    ></vaadin-grid-column>
                                    <vaadin-grid-column
                                            path="paid"
                                            flex-grow="1"
                                            auto-width
                                    ></vaadin-grid-column>
                                    <vaadin-grid-column
                                            path="returned"
                                            flex-grow="1"
                                            auto-width
                                    ></vaadin-grid-column>
                                </vaadin-grid>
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

    private transactionAmountRenderer: GridColumnBodyLitRenderer<InvoicePaymentTransactions> = ({amount, type}) => html`
        <span class="${type === "credit" ? 'text-success' : 'text-error'} font-bold text-l">${type === "credit" ? '' : '-'}${CommonUIUtils.formatToCurrencyStandard(amount)}</span>
    `;

    private transactionTypeRenderer: GridColumnBodyLitRenderer<InvoicePaymentTransactions> = ({amount, type}) => html`
        <span theme="badge ${type === "credit" ? 'success' : 'error'}">${type === "credit" ? "Paid" : "Refunded"}</span>
    `;

    printInvoice() {
        if (!this.invoice) {
            return;
        }

        PdfUtils.printInvoice(this.invoice);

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
        this.isRefundAccess = appStore.isSystemAdmin || appStore.isWarehouseManager || appStore.isWarehouseEmployee;
    }

    private totalRenderer = (root: HTMLElement, _: HTMLElement, model: GridItemModel<SalesInvoiceItem>) => {
        const invoiceItem = model.item;
        const itemPrice = invoiceItem.price! - (invoiceItem.price! * (invoiceItem.discount! / 100)) - invoiceItem.loyaltyPointsDiscount;
        const taxAmt = itemPrice * (invoiceItem.tax! / 100) * (invoiceItem.quantity - invoiceItem.refundedQuantity - invoiceItem.exchangedQuantity);
        const total = CommonUIUtils.roundUpTwoDecimals(itemPrice * (invoiceItem.quantity - invoiceItem.refundedQuantity - invoiceItem.exchangedQuantity) + taxAmt);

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
                        <span> (${invoiceItem.tax!}%)</span>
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
        const itemPrice = soItem.price! - (soItem.price! * (soItem.discount! / 100)) - soItem.loyaltyPointsDiscount;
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
                                    <span class="text-error text-xs"> ${soItem.refundedQuantity} returned</span>
                                </div>
                            `
                            : html``}
                    ${soItem.exchangedQuantity > 0
                            ? html`
                                <div class="text-right pr-s">
                                    <vaadin-icon
                                            aria-label="Exchanged"
                                            icon="vaadin:exchange"
                                            style="padding: var(--lumo-space-xs)"
                                            title="Refunded"
                                            class="text-primary text-xs"
                                    ></vaadin-icon>
                                    <span class="text-primary text-xs"> ${soItem.exchangedQuantity} exchanged</span>
                                </div>
                            `
                            : html``}
                </div> `,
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
                <div class="flex gap-m pr-m">
                    <vaadin-avatar img="${featuredImage}" name="${soItem.product.name}"
                                   alt="Product Image"></vaadin-avatar>
                    <div class="flex flex-col">
                        <span class="whitespace-normal"> ${productName}</span>
                        <span class="whitespace-normal"> ${productSku} </span>
                    </div>
                </div>
            `,
            root
        );
    };

    private refundInvoice() {
        Router.go("/secured/sales-invoice-refund/" + this.invoice.id);
    }
}