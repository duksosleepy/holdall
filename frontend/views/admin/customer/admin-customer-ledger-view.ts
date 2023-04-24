import '@vaadin/combo-box';
import '@vaadin/dialog';
import '@vaadin/email-field';
import '@vaadin/grid';
import {GridColumnBodyLitRenderer} from '@vaadin/grid/lit';
import {columnBodyRenderer} from '@vaadin/grid/lit.js';
import '@vaadin/icon';
import '@vaadin/number-field';
import '@vaadin/text-field';
import '@vaadin/vaadin-lumo-styles/vaadin-iconset';
import '@vaadin/vertical-layout';
import Customer from 'Frontend/generated/com/xor/holdall/data/model/user/customer/Customer';
import CLETransactionType from 'Frontend/generated/com/xor/holdall/data/model/user/customer/ledger/CLETransactionType';
import CustomerLedger from 'Frontend/generated/com/xor/holdall/data/model/user/customer/ledger/CustomerLedger';
import CustomerLedgerEntry
    from 'Frontend/generated/com/xor/holdall/data/model/user/customer/ledger/CustomerLedgerEntry';
import {AdminCustomerEndpoint} from 'Frontend/generated/endpoints';
import {CommonUIUtils} from 'Frontend/utils/common-ui-utils';
import {DateFormatter} from 'Frontend/utils/date-formatter';
import {View} from 'Frontend/view';
import {html} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import './components/postal-address-form-admin';
import {unsafeHTML} from 'lit-html/directives/unsafe-html.js';
import {DatePickerValueChangedEvent} from '@vaadin/date-picker';

@customElement('admin-customer-ledger-view')
export class CustomerLedgerView extends View {
    loadingData = true;

    @state()
    customer: Customer = {} as Customer;

    @state()
    customerLedger: CustomerLedger | undefined = undefined;

    @state()
    openingBalance: number = 0;

    @state()
    totalInvoiced: number = 0;

    @state()
    totalReceived: number = 0;

    @state()
    balanceDue: number = 0;

    startDate = '';
    endDate = '';

    render() {
        if (!this.customer || !this.customer.id || this.customer.id < 0) {
            return html``;
        }

        if (this.loadingData) {
            return html`
                <div class="xorapp-page-loading-indicator"></div>`;
        }

        return html`
            <div class="flex gap-m p-m shadow-s bg-base flex-col min-h-80vh">
                <div class="flex justify-between">
                    <div class="flex flex-col">
                        <h4 class="mb-0">${this.customer.firstName} ${this.customer.lastName}</h4>
                        <span>${this.customer.email}</span>
                        <span>${this.customer.mobileNo}</span>
                    </div>

                    <div>
                        <vaadin-date-picker
                                placeholder="Start Date"
                                @value-changed="${(evt: DatePickerValueChangedEvent) => {
                                    this.startDate = evt.detail.value;
                                    this.loadData();
                                }}"
                                .max="${this.endDate}"
                                clear-button-visible
                        ></vaadin-date-picker>
                        <vaadin-date-picker
                                placeholder="End Date"
                                @value-changed="${(evt: DatePickerValueChangedEvent) => {
                                    this.endDate = evt.detail.value;
                                    this.loadData();
                                }}"
                                .min="${this.startDate}"
                                clear-button-visible
                        ></vaadin-date-picker>
                    </div>
                </div>
                ${this.customerLedger
                        ? html`
                            <vaadin-grid .items="${this.customerLedger.entries}">
                                <vaadin-grid-column
                                        header="Date"
                                        auto-width
                                        ${columnBodyRenderer(this.dateRenderer, [])}
                                ></vaadin-grid-column>
                                <vaadin-grid-column
                                        header="Transaction Type"
                                        auto-width
                                        ${columnBodyRenderer(this.transactionTypeRenderer, [])}
                                ></vaadin-grid-column>
                                <vaadin-grid-column
                                        header="Details"
                                        auto-width
                                        ${columnBodyRenderer(this.transactionDetailsRenderer, [])}
                                ></vaadin-grid-column>
                                <vaadin-grid-column
                                        header="Amount"
                                        auto-width
                                        ${columnBodyRenderer(this.amountRenderer, [])}
                                ></vaadin-grid-column>
                                <vaadin-grid-column
                                        header="Payment"
                                        auto-width
                                        ${columnBodyRenderer(this.paymentRenderer, [])}
                                ></vaadin-grid-column>
                                <vaadin-grid-column
                                        header="Balance"
                                        auto-width
                                        ${columnBodyRenderer(this.balanceRenderer, [])}
                                ></vaadin-grid-column>
                            </vaadin-grid>
                            <div class="flex justify-end">
                                <div class="p-s rounded-m bg-success-10 border border-success-50 w-30 flex flex-col">
                                    <h3>Account Summary</h3>
                                    <div class="flex justify-between">
                                        <h5>Opening Balance:</h5>
                                        <h5>${CommonUIUtils.formatToCurrency(this.openingBalance)}</h5>
                                    </div>
                                    <div class="flex justify-between">
                                        <h5>Invoiced Amount:</h5>
                                        <h5>${CommonUIUtils.formatToCurrency(this.totalInvoiced)}</h5>
                                    </div>
                                    <div class="flex justify-between">
                                        <h5>Amount Received:</h5>
                                        <h5>${CommonUIUtils.formatToCurrency(this.totalReceived)}</h5>
                                    </div>
                                    <div class="flex justify-between border-t pt-s mt-s">
                                        <h5>Balance Due:</h5>
                                        <h5>${CommonUIUtils.formatToCurrency(this.balanceDue)}</h5>
                                    </div>
                                </div>
                            </div>`
                        : html`
                            <div class="bg-primary-10 p-m border border-primary-50">
                                No ledger entries found for this customer
                            </div>`}
            </div>
        `;
    }

    async loadData() {
        if (!this.customer || !this.customer.id || this.customer.id < 0) {
            return;
        }

        this.loadingData = true;
        this.customerLedger = await AdminCustomerEndpoint.getCustomerLedger(
            this.customer.id!,
            this.startDate,
            this.endDate
        );

        if (this.customerLedger && this.customerLedger.entries && this.customerLedger.entries.length) {
            this.openingBalance = this.customerLedger.entries[0].balance!;
            this.balanceDue = this.customerLedger.entries[this.customerLedger.entries.length - 1].balance!;

            var totalInvoiced = 0;
            var totalReceived = 0;

            for (let index = 0; index < this.customerLedger.entries.length; index++) {
                const entry = this.customerLedger.entries[index];
                switch (entry.transactionType) {
                    case CLETransactionType.PAYMENT_RECEIVED:
                    case CLETransactionType.CREDIT_NOTE:
                        totalReceived += entry.payment!;
                        break;
                    case CLETransactionType.INVOICE:
                        totalInvoiced += entry.amount!;
                        break;
                    case CLETransactionType.CREDIT_NOTE_REFUND:
                    case CLETransactionType.PAYMENT_REFUND:
                        totalReceived -= entry.amount!;
                        totalInvoiced -= entry.amount!;
                        break;
                    default:
                        break;
                }
            }

            this.totalInvoiced = totalInvoiced;
            this.totalReceived = totalReceived;
        } else {
            this.openingBalance = 0;
            this.balanceDue = 0;
            this.totalInvoiced = 0;
            this.totalReceived = 0;
        }

        this.loadingData = false;
    }

    async connectedCallback() {
        super.connectedCallback();
        this.loadData();
    }

    private dateRenderer: GridColumnBodyLitRenderer<CustomerLedgerEntry> = (entry) => {
        return html` <span>${entry.date ? DateFormatter.formatDateFromStr(entry.date) : ''}</span> `;
    };

    private transactionTypeRenderer: GridColumnBodyLitRenderer<CustomerLedgerEntry> = (entry) => {
        if (
            entry.transactionType === CLETransactionType.OPENING_BALANCE ||
            entry.transactionType === CLETransactionType.CLOSING_BALANCE
        ) {
            return html``;
        }

        return html`<span theme="${CommonUIUtils.getThemeByTransactionType('badge', entry.transactionType!)}"
        >${CommonUIUtils.getTransactionTypeStr(entry.transactionType!)}</span
        >`;
    };

    private transactionDetailsRenderer: GridColumnBodyLitRenderer<CustomerLedgerEntry> = (entry) => {
        if (entry.transactionType === CLETransactionType.OPENING_BALANCE) {
            return html`<h5>**Opening Balance</h5>`;
        }

        var details = html``;
        switch (entry.transactionType) {
            case CLETransactionType.PAYMENT_RECEIVED:
                details = html`Payment Received of ${CommonUIUtils.formatToCurrency(entry.payment!, 2)}, <br/>
                Payment ID: ${entry.paymentId}
                ${entry.description && entry.description.length > 0 ? html`<br/>${entry.description}` : ''}`;
                break;
            case CLETransactionType.CREDIT_NOTE:
                details = html`${unsafeHTML(entry.description)}`;
                break;
            case CLETransactionType.INVOICE:
                details = html`Invoice created of ${CommonUIUtils.formatToCurrency(entry.amount!, 2)}, <br/>
                Order No: ${entry.orderNo}<br/>
                ZOHO Invoice No: ${entry.invoiceNo}`;
                break;
            case CLETransactionType.CREDIT_NOTE_REFUND:
                details = html`${CommonUIUtils.formatToCurrency(entry.amount!, 2)} credits refunded, <br/>
                From payment ID: ${entry.paymentId}, <br/>Invoice No: ${entry.invoiceNo}`;
                break;
            case CLETransactionType.PAYMENT_REFUND:
                details = html`Refunded ${CommonUIUtils.formatToCurrency(entry.amount!, 2)},<br/>
                Order No: ${entry.invoiceNo} <br/>
                Payment ID: ${entry.paymentId}`;
                break;
            default:
                break;
        }

        return html` <span class="whitespace-normal">${details}</span>`;
    };

    private amountRenderer: GridColumnBodyLitRenderer<CustomerLedgerEntry> = (entry) => {
        return html`
            <span class="text-success"> ${entry.amount ? CommonUIUtils.formatToCurrency(entry.amount, 2) : ''}</span>
        `;
    };

    private paymentRenderer: GridColumnBodyLitRenderer<CustomerLedgerEntry> = (entry) => {
        if (entry.transactionType === CLETransactionType.CLOSING_BALANCE) {
            return html`<h5>Balance Due</h5>`;
        }

        return html`
            <span class="text-error"> ${entry.payment ? CommonUIUtils.formatToCurrency(entry.payment, 2) : ''}</span>
        `;
    };

    private balanceRenderer: GridColumnBodyLitRenderer<CustomerLedgerEntry> = (entry) => {
        return html` <span class="font-semibold"> ${CommonUIUtils.formatToCurrency(entry.balance, 2)}</span> `;
    };
}
