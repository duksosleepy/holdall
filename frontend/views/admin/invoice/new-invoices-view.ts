import {customElement, query, state} from "lit/decorators.js";
import {View} from "Frontend/view";
import {html, render} from "lit";
import "@vaadin/tabsheet"
import "@vaadin/tabs"


@customElement('new-sales-invoices')
export class NewCounterSalesInvoiceView extends View {

    protected render() {
        return html`
            <vaadin-tabsheet class="flex-1">
                <vaadin-button slot="suffix" theme="icon" aria-label="Add tab">
                    <vaadin-icon icon="vaadin:plus"></vaadin-icon>
                </vaadin-button>
                <vaadin-tabs slot="tabs">
                    <vaadin-tab id="dashboard-tab">Dashboard</vaadin-tab>
                    <vaadin-tab id="payment-tab">Payment</vaadin-tab>
                    <vaadin-tab id="shipping-tab">Shipping</vaadin-tab>
                </vaadin-tabs>

                <div tab="dashboard-tab">This is the Dashboard tab content</div>
                <div tab="payment-tab">This is the Payment tab content</div>
                <div tab="shipping-tab">This is the Shipping tab content</div>
            </vaadin-tabsheet>
        `;
    }

    async connectedCallback() {
        super.connectedCallback();
        this.classList.add('w-full', 'flex', 'gap-m', 'p-m');
    }
}
