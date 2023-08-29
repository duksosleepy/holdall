import '@vaadin/button';
import '@vaadin/context-menu';
import '@vaadin/dialog';
import '@vaadin/grid';
import '@vaadin/icon';
import '@vaadin/icons';
import '@vaadin/menu-bar';
import '@vaadin/text-field';
import {View} from 'Frontend/view';
import {customElement, query, state} from "lit/decorators.js";
import {html, PropertyValues} from "lit";
import {AdminSalesInvoiceEndpoint} from "Frontend/generated/endpoints";
import {Grid, GridDataProvider, GridDataProviderCallback, GridDataProviderParams} from '@vaadin/grid';
import type {GridColumnBodyLitRenderer} from '@vaadin/grid/lit.js';
import {columnBodyRenderer} from "@vaadin/grid/lit.js";
import Pageable from "Frontend/generated/dev/hilla/mappedtypes/Pageable";
import SalesInvoiceMinimalData
    from "Frontend/generated/com/xor/holdall/data/model/salesinvoice/SalesInvoiceMinimalData";
import {differenceInHours, differenceInMinutes} from "date-fns";
import {DateFormatter} from "Frontend/utils/date-formatter";
import {CommonUIUtils} from "Frontend/utils/common-ui-utils";
import {MenuBarItem, MenuBarItemSelectedEvent} from "@vaadin/menu-bar";
import './single-sales-invoice-view';
import {Router} from "@vaadin/router";
import {PdfUtils} from "Frontend/utils/pdf/PdfUtils";
import {translate} from "lit-translate";


@customElement('invoices-view')
export class InvoicesView extends View {
    private static EDIT_ITEM: string = 'Edit';
    private static EXCHANGE_ITEM: string = 'Exchange';
    private static PRINT_INVOICE_ITEM: string = 'Print Invoice';
    private static REFUND_INVOICE_ITEM: string = 'Refund';

    private currentProcessingInvoice: SalesInvoiceMinimalData | undefined = undefined;

    filter = "";

    @query("#invoices-grid")
    grid: any;

    @state()
    private items: MenuBarItem[] = [
        {text: InvoicesView.PRINT_INVOICE_ITEM},
        {text: InvoicesView.EXCHANGE_ITEM},
        {text: InvoicesView.REFUND_INVOICE_ITEM},
        {text: InvoicesView.EDIT_ITEM}
    ];

    @state()
    viewSalesInvoice: boolean = false;

    render() {

        if (this.viewSalesInvoice) {
            return html`
                <single-sales-invoice-view
                        invoiceId="${this.currentProcessingInvoice!.id}"
                        .redirectOnClose="${false}"
                        @on-close="${() => this.closeCurrentInvoiceView()}"
                ></single-sales-invoice-view>`;
        }

        return html`
            <div class="flex-1 flex flex-col gap-m p-l ${this.viewSalesInvoice ? 'hidden' : ''}">
                <vaadin-text-field placeholder="Search by invoice no, customer name, customer mobile no"
                                   @value-changed="${(evt: CustomEvent) => {
                                       this.filter = evt.detail.value;
                                       this.filterGrid();
                                   }}">
                    <vaadin-icon slot="prefix" icon="vaadin:search"></vaadin-icon>
                </vaadin-text-field>
                <div class="flex-1">
                    <vaadin-grid id="invoices-grid" .dataProvider=${this.dataProvider} class="h-full">
                        <vaadin-grid-column
                                ${columnBodyRenderer(this.invoiceNoRenderer)}
                                header=${translate('invoices.invoice-no')}
                                auto-width
                                flex-grow="0"
                                resizable
                        ></vaadin-grid-column>
                        <vaadin-grid-column header=${translate('invoices.date')}
                                            ${columnBodyRenderer(this.dateRenderer)} auto-width></vaadin-grid-column>
                        <vaadin-grid-column path="orderNo" auto-width header=${translate('invoices.order-no')}></vaadin-grid-column>
                        <vaadin-grid-column path="customerName" header=${translate('invoices.customer')}></vaadin-grid-column>
                        <vaadin-grid-column header=${translate('invoices.total-amount')}
                                            ${columnBodyRenderer(this.totalAmountRenderer)}
                                            auto-width></vaadin-grid-column>
                        <vaadin-grid-column path="warehouseName" header=${translate('invoices.store')}></vaadin-grid-column>
                        <vaadin-grid-column
                                header=${translate('invoices.actions')}
                                width="250px"
                                flex-grow="0"
                                ${columnBodyRenderer(this.menuBarRenderer)}
                        ></vaadin-grid-column>

                    </vaadin-grid>
                </div>
            </div>

        `;
    }

    private invoiceNoRenderer: GridColumnBodyLitRenderer<SalesInvoiceMinimalData> = (invoiceData) =>
        html`<span
                @click="${() => {
                    this.viewInvoice(invoiceData);
                }}"
                class="text-primary cursor-pointer"
        >${invoiceData.invoiceNo}
    </span> `;


    private menuBarRenderer: GridColumnBodyLitRenderer<SalesInvoiceMinimalData> = (salesInvoice) => {
        let menuItems: MenuBarItem[] = [...this.items];
        if (salesInvoice.havePayments) {
            menuItems = [this.items[0], this.items[1], this.items[2]]
        }
        return html`
            <vaadin-menu-bar
                    theme="tertiary"
                    .items="${menuItems}"
                    @item-selected="${(evt: MenuBarItemSelectedEvent) => this.itemSelected(evt, salesInvoice)}"
            ></vaadin-menu-bar>
        `;
    };

    itemSelected(evt: MenuBarItemSelectedEvent, salesInvoice: SalesInvoiceMinimalData) {
        if (!evt) {
            return;
        }

        const item = evt.detail.value;
        switch (item.text) {
            case InvoicesView.EDIT_ITEM:
                this.editInvoice(salesInvoice);
                break;
            case InvoicesView.EXCHANGE_ITEM:
                this.exchangeInvoice(salesInvoice);
                break;
            case InvoicesView.PRINT_INVOICE_ITEM:
                this.printInvoice(salesInvoice);
                break;
            case InvoicesView.REFUND_INVOICE_ITEM:
                this.refundInvoice(salesInvoice);
                break;
        }
    }

    editInvoice(salesInvoice: SalesInvoiceMinimalData) {
        Router.go("/secured/edit-invoice/" + salesInvoice.id)
    }

    exchangeInvoice(salesInvoice: SalesInvoiceMinimalData) {
        Router.go("/secured/exchange-invoice/" + salesInvoice.id)
    }

    viewInvoice(salesOrder: SalesInvoiceMinimalData) {
        this.currentProcessingInvoice = salesOrder;
        this.viewSalesInvoice = true;
    }

    closeCurrentInvoiceView() {
        this.currentProcessingInvoice = undefined;
        this.viewSalesInvoice = false;
    }

    async printInvoice(salesInvoice: SalesInvoiceMinimalData) {
        if (!salesInvoice) {
            return;
        }

        let invoice = await AdminSalesInvoiceEndpoint.get(salesInvoice.id);
        PdfUtils.printInvoice(invoice);
    }


    private totalAmountRenderer: GridColumnBodyLitRenderer<SalesInvoiceMinimalData> = (salesInvoice) => html`
        <div
                class="flex flex-col"
        >
            <span>${CommonUIUtils.formatToCurrencyStandard(salesInvoice.totalAmount!)}</span>

            ${salesInvoice.refundedAmount && salesInvoice.refundedAmount > 0 ? html`
                        <div class="">
                            <vaadin-icon
                                    aria-label="Refund Amount"
                                    icon="lumo:redo"
                                    style="padding: var(--lumo-space-xs)"
                                    title="Confirmed"
                                    class="text-error text-xs"
                            ></vaadin-icon>
                            <span class="text-error"> ${CommonUIUtils.formatToCurrencyStandard(salesInvoice.refundedAmount)}</span>
                        </div>`
                    : ''}
        </div>`;

    private dateRenderer: GridColumnBodyLitRenderer<SalesInvoiceMinimalData> = (salesInvoice) => {
        let difference = differenceInHours(Date.now(), DateFormatter.getDateFromStr(salesInvoice.creationDate!)!);
        if (difference < 1) {
            let differenceInMinis = differenceInMinutes(Date.now(), DateFormatter.getDateFromStr(salesInvoice.creationDate!)!);
            if (differenceInMinis < 0) {
                return html`<span>Few Seconds ago</span>`;
            } else {
                return html`<span>${differenceInMinis} mins ago</span>`;
            }
        } else {
            if (difference < 24) {
                return html`<span>${difference} hours ago</span>`;
            } else {
                return html`<span class="whitespace-normal"
                >${DateFormatter.formatDateFromStr(salesInvoice.creationDate!)}</span
                >`;
            }
        }
    };

    protected firstUpdated(_changedProperties: PropertyValues) {
        super.firstUpdated(_changedProperties);
        this.filterGrid();
    }

    filterGrid() {
        if (!this.filter) {
            return;
        }

        if (this.grid) {
            (this.grid as Grid).clearCache();
        }
    }

    dataProvider: GridDataProvider<SalesInvoiceMinimalData> = async (
        params: GridDataProviderParams<SalesInvoiceMinimalData>,
        callback: GridDataProviderCallback<SalesInvoiceMinimalData>
    ) => {
        let filter: string = "";
        let page: Pageable = {
            pageNumber: params.page,
            pageSize: params.pageSize,
            sort: {
                orders: [],
            },
        };

        let gridData = await AdminSalesInvoiceEndpoint.listPageableMinData(filter, page);
        let itemCount = await AdminSalesInvoiceEndpoint.count(filter);
        callback(gridData, itemCount);
    };

    connectedCallback() {
        super.connectedCallback();
        this.classList.add("flex", "flex-1");
    }

    private refundInvoice(salesInvoice: SalesInvoiceMinimalData) {
        Router.go("/secured/sales-invoice-refund/" + salesInvoice.id);
    }
}