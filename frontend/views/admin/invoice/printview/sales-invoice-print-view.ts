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

@customElement('sales-invoice-print-view')
export class SalesInvoicePrintView extends View {
    @state()
    invoice: SalesInvoice = {} as SalesInvoice;

    render() {
        if (!this.invoice || !this.invoice.customer) {
            return;
        }

        return html`
            <div style="max-width: 300px">
                <div class="ticket">
                    <img src="/icons/logo.png" alt="Logo">
                    <p class="centered">RECEIPT EXAMPLE
                        <br>Address line 1
                        <br>Address line 2</p>
                    ${this.invoice.items && this.invoice.items.length > 0 ?
                            html`
                                <table>
                                    <thead>
                                    <tr>
                                        <th class="description">Description</th>
                                        <th class="quantity">Qty.</th>
                                        <th class="price">₫</th>
                                    </tr>
                                    </thead>
                                    <tbody>
                                    ${this.invoice.items.map(invoiceItem => {
                                        if (!invoiceItem) {
                                            return html``;
                                        }

                                        let finalQuantity = invoiceItem.quantity - invoiceItem.refundedQuantity;
                                        let priceForQuantity = invoiceItem.price! * finalQuantity;
                                        let tax = invoiceItem.tax ? (priceForQuantity * invoiceItem.tax / 100) : 0;
                                        let itemTotal = priceForQuantity + tax;

                                        return html`
                                            <tr>
                                                <td class="description">${invoiceItem.product.sku}</td>
                                                <td class="quantity">${invoiceItem.quantity}</td>
                                                <td class="price">${itemTotal}</td>
                                            </tr>`

                                    })}
                                    </tbody>
                                </table>` : ''}
                    <p class="centered">Thanks for your purchase!</p>
                </div>
            </div>
        `;
    }

    async connectedCallback() {
        super.connectedCallback();
        this.classList.add("flex", "justify-center");
    }
}