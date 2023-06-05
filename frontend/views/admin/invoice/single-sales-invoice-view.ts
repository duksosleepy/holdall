import '@vaadin/tabs';
import '@vaadin/vaadin-tabs/vaadin-tab';
import {AdminSalesInvoiceEndpoint} from 'Frontend/generated/endpoints';
import {CommonUIUtils} from 'Frontend/utils/common-ui-utils';
import {DateFormatter} from 'Frontend/utils/date-formatter';
import {View} from 'Frontend/view';
import {html} from 'lit';
import {customElement, property, state} from 'lit/decorators.js';
import '@vaadin/menu-bar';
import type {MenuBarItem, MenuBarItemSelectedEvent} from '@vaadin/menu-bar';
import {Router} from '@vaadin/router';
import {AppNotification} from 'Frontend/utils/messages/show-notifications';
import {appStore} from "Frontend/stores/app-store";
import SalesInvoice from "Frontend/generated/com/xor/holdall/data/model/salesinvoice/SalesInvoice";
import './sales-invoice-view-component';
import './printview/sales-invoice-print-view';
import jsPDF from "jspdf";
import {PdfUtils} from "Frontend/utils/pdf/PdfUtils";

@customElement('single-sales-invoice-view')
export class SingleSalesInvoiceView extends View {
    public static ON_CLOSE_EVENT = 'on-close';

    private static INVOICE_PRINT_ITEM: string = 'Print';
    private static INVOICE_REFUND_ITEM: string = 'Create Refund';

    @property({
        reflect: true,
    })
    invoiceId: any = '';

    @state()
    redirectOnClose = true;

    @state()
    invoice: SalesInvoice | undefined = undefined;

    @state()
    loadingData = false;

    @state()
    isEditorOrAdmin: boolean = false;

    @state()
    printMode: boolean = false;

    render() {
        if (this.loadingData) {
            return html`
                <div class="xorapp-page-loading-indicator"></div>`;
        }

        if (!this.invoice) {
            return html``;
        }

        let items: MenuBarItem[] = [];
        items.push({text: SingleSalesInvoiceView.INVOICE_PRINT_ITEM});
        items.push({text: SingleSalesInvoiceView.INVOICE_REFUND_ITEM});

        let refundAmount = CommonUIUtils.calculateSalesInvoiceTotalRefundAmount(this.invoice);
        return html`
            <div class="p-m pl-l pr-l bg-base flex mb-xs shadow-xs items-center justify-between hidden-print">
                <div class="flex flex-col">
                    <div>
                        ${refundAmount > 0
                                ? html`<span
                                        class="mt-xs mb-xs ml-xs"
                                        theme="badge small error"> REFUNDED </span>`
                                : ''}
                    </div>
                    <h4 class="m-0 font-normal">Order #${this.invoice.invoiceNo}</h4>
                    <span class="text-s text-secondary">
            ${DateFormatter.formatDateFromStr(this.invoice.creationDate!) +
            ' @ ' +
            DateFormatter.formatTimeFromStr(this.invoice.creationDate!)}
          </span>
                </div>
                <div class="flex gap-s mr-xl">
                    <vaadin-menu-bar .items="${items}" @item-selected="${this.itemSelected}"
                                     theme="primary"></vaadin-menu-bar>
                    <vaadin-button theme="primary error normal" class="mt-1px" @click="${() => this.closeOrder()}">
                        <vaadin-icon icon="vaadin:close-small" slot="prefix"></vaadin-icon>
                        Close
                    </vaadin-button>
                </div>
            </div>
            <sales-invoice-view-component
                    .showOrderNo=${false}
                    .showActionButtons=${false}
                    .invoice=${this.invoice}
                    .componentTopGap=${'213px'}
            ></sales-invoice-view-component>

        `;
    }

    closeOrder() {
        if (this.redirectOnClose) {
            Router.go('/secured/order-management');
            return;
        }

        this.dispatchEvent(new Event(SingleSalesInvoiceView.ON_CLOSE_EVENT, {bubbles: true, cancelable: false}));
    }

    itemSelected(evt: MenuBarItemSelectedEvent) {
        const item = evt.detail.value;
        switch (item.text) {
            case SingleSalesInvoiceView.INVOICE_PRINT_ITEM:
                this.printInvoice();
                break;
            case SingleSalesInvoiceView.INVOICE_REFUND_ITEM:
                Router.go("/secured/sales-invoice-refund/" + this.invoice!.id);
                break;
        }
    }

    printInvoice() {
        if (!this.invoice) {
            return;
        }

        this.printMode = true;
        const doc = new jsPDF("p", "px", [5000, PdfUtils.PAGE_WIDTH_IN_PX]);
        let height = PdfUtils.calculateInvoiceHeight(this.invoice, doc);
        const finalDoc = new jsPDF("p", "px", [height, PdfUtils.PAGE_WIDTH_IN_PX]);
        console.warn(finalDoc.internal.pageSize.width);
        console.warn(finalDoc.internal.pageSize.height);
        PdfUtils.setupFonts(finalDoc);
        PdfUtils.printInvoiceData(this.invoice, finalDoc);

        window.open(finalDoc.output("bloburl"), "_blank");
    }

    async loadOrder() {
        if (this.loadingData) {
            return;
        }

        this.loadingData = true;

        if (!this.invoiceId || isNaN(this.invoiceId) || +this.invoiceId < 0) {
            this.loadingData = false;
            return;
        }

        this.invoice = await AdminSalesInvoiceEndpoint.get(this.invoiceId);
        this.loadingData = false;
    }

    async connectedCallback() {
        super.connectedCallback();
        this.classList.add('w-full');
        this.isEditorOrAdmin = appStore.isSystemAdmin || appStore.isWarehouseManager || appStore.isWarehouseEmployee;
        await this.loadOrder();
    }
}