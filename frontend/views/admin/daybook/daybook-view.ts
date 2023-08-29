import {customElement, query, state} from "lit/decorators.js";
import {View} from "Frontend/view";
import {html} from "lit";
import '@vaadin/grid';
import type {GridColumn, GridItemModel} from '@vaadin/grid';
import '@vaadin/form-layout';
import '@vaadin/menu-bar';
import {MenuBarItemSelectedEvent} from "@vaadin/menu-bar";
import WarehouseTransaction from "Frontend/generated/com/xor/holdall/data/model/warehouse/WarehouseTransaction";
import WarehouseTransactionType from "Frontend/generated/com/xor/holdall/data/model/warehouse/WarehouseTransactionType";
import {
    AdminWarehouseTransactionEndpoint,
    DaybookEndpoint,
    PaymentMethodEndpoint,
    WarehouseEndpoint
} from "Frontend/generated/endpoints";
import {CommonUIUtils} from "Frontend/utils/common-ui-utils";
import DaybookOpeningData from "Frontend/generated/com/xor/holdall/data/model/daybook/DaybookOpeningData";
import {Router} from "@vaadin/router";
import {NumberField, NumberFieldValueChangedEvent} from "@vaadin/number-field";
import {AppNotification} from "Frontend/utils/messages/show-notifications";
import {GridColumnBodyLitRenderer} from "@vaadin/grid/lit";
import {columnBodyRenderer} from "@vaadin/grid/lit.js";
import {Binder, field} from "@hilla/form";
import WarehouseTransactionModel
    from "Frontend/generated/com/xor/holdall/data/model/warehouse/WarehouseTransactionModel";
import {dialogFooterRenderer, dialogRenderer} from '@vaadin/dialog/lit.js';
import type {DialogOpenedChangedEvent} from '@vaadin/dialog';
import '@vaadin/dialog';
import ApprovalStatus from "Frontend/generated/com/xor/groundwork/domain/model/entities/ApprovalStatus";
import PaymentMethod from "Frontend/generated/com/xor/holdall/data/model/settings/PaymentMethod";
import {PdfUtils} from "Frontend/utils/pdf/PdfUtils";
import WarehouseTransactionChannel
    from "Frontend/generated/com/xor/holdall/data/model/warehouse/WarehouseTransactionChannel";
import {translate} from "lit-translate";

@customElement('daybook-view')
export class DaybookView extends View {

    @state()
    loadingData = false;

    @state()
    showOpeningBalField = false;

    @state()
    newTransactionOpened: boolean = false;

    @state()
    private menuItems = [
        {text: 'Add / Update Opening Balance'},
        {
            text: 'New Transaction',
            children: [
                {text: 'Transaction'},
                {text: 'Invoice'},
            ],
        },
        {text: 'Print'},
    ];

    private menuItemsVn =[
        {text:'Add / Update Opening Balance'},
        {
            text: 'Giao Dịch Mới',
            children:[
                {text:'Transaction'},
                {text: 'Invoice'},
            ],
        },
        {text:"In"},

        ]

    @query("#opening-bal-field")
    openingBalField: any;

    transactions: WarehouseTransaction[] = [];

    creditMap: Map<PaymentMethod, number> = new Map();
    debitMap: Map<PaymentMethod, number> = new Map();
    totalMap: Map<PaymentMethod, number> = new Map();

    private openingToday: DaybookOpeningData | undefined;
    private enteredOpening: number = 0;

    private binder = new Binder<WarehouseTransaction, WarehouseTransactionModel>(this, WarehouseTransactionModel);

    private savingData: boolean = false;
    private paymentMethods: PaymentMethod[] = [];

    render() {
        if (this.loadingData) {
            return html`
                <div class="xorapp-page-loading-indicator"></div>`;
        }

        return html`
            <div class="flex-1 flex flex-col">
                <div class="flex justify-end p-s gap-m">
                    ${this.showOpeningBalField ? html`
                        <vaadin-number-field id="opening-bal-field"
                                             class="w-20"
                                             clear-button-visible
                                             placeholder="Enter Opening Amount"
                                             .min="${1}"
                                             @value-changed="${(evt: NumberFieldValueChangedEvent) => {
                                                 this.enteredOpening = +evt.detail.value;
                                             }}"></vaadin-number-field>
                        <vaadin-button theme="primary success" @click="${() => this.updateOpeningBalance()}">
                            <vaadin-icon icon="vaadin:check"></vaadin-icon>
                        </vaadin-button>
                        <vaadin-button theme="primary error" @click="${() => {
                            if (this.openingBalField) {
                                (this.openingBalField as NumberField).clear();
                            }
                            this.enteredOpening = 0;
                            this.showOpeningBalField = false;
                        }}">
                            <vaadin-icon icon="vaadin:close-small"></vaadin-icon>
                        </vaadin-button>
                    ` : html`
                        <vaadin-menu-bar
                                theme="primary"
                                .items="${this.menuItems}"
                                @item-selected="${this.itemSelected}"
                        ></vaadin-menu-bar>`}
                </div>
                <div class="p-m bg-base flex">
                    <table class="app-styled-table">
                        <tr>
                            <th>${translate('daybook.mode')}</th>
                            <th>${translate('daybook.credit')}</th>
                            <th>${translate('daybook.debit')}</th>
                            <th>${translate('daybook.balance')}</th>
                        </tr>
                        ${this.paymentMethods.map(paymentMethod => {
                            return html`
                                <tr>
                                    <td class="font-bold font-size-m">${paymentMethod.paymentMethod}</td>
                                    <td class="text-success font-bold font-size-m">
                                        ${this.creditMap.get(paymentMethod) ? CommonUIUtils.formatToCurrencyStandard(this.creditMap.get(paymentMethod)!) : '0'}
                                    </td>
                                    <td class="text-error font-bold font-size-m">
                                            -${this.debitMap.get(paymentMethod) ? CommonUIUtils.formatToCurrencyStandard(this.debitMap.get(paymentMethod)!) : '0'}
                                    </td>
                                    <td class="font-bold font-size-m">
                                        ${this.totalMap.get(paymentMethod) ? CommonUIUtils.formatToCurrencyStandard(this.totalMap.get(paymentMethod)!) : '0'}
                                    </td>
                                </tr>
                            `;
                        })}
                    </table>
                </div>
                <div class="flex gap-m p-m pt-0">
                    <div class="shadow-s px-m py-s flex-1 rounded-s flex flex-col bg-base">
                        <span class="text-xl font-bold">${CommonUIUtils.formatToCurrencyStandard(this.calculateTotalCredit())}</span>
                        <span class="text-m text-secondary">Total Credit</span>
                    </div>
                    <div class="shadow-s px-m py-s flex-1 rounded-s flex flex-col bg-base">
                        <span class="text-xl font-bold">${CommonUIUtils.formatToCurrencyStandard(this.calculateTotalDebit())}</span>
                        <span class="text-m text-secondary">Total Debit</span>
                    </div>
                    <div class="shadow-s px-m py-s flex-1 rounded-s flex flex-col bg-base">
                        <span class="text-xl font-bold">${CommonUIUtils.formatToCurrencyStandard((this.openingToday ? this.openingToday.amount! : 0))}</span>
                        <span class="text-m text-secondary">Opening Balance</span>
                    </div>
                </div>
                <vaadin-grid .items="${this.transactions}" .cellClassNameGenerator="${this.cellClassNameGenerator}">
                    <vaadin-grid-column path="transactionType" header="Type" auto-width></vaadin-grid-column>
                    <vaadin-grid-column ${columnBodyRenderer(this.amountRenderer, [])} header="Amount"
                                        auto-width></vaadin-grid-column>
                    <vaadin-grid-column path="transactionMode.paymentMethod" header="Mode"
                                        auto-width></vaadin-grid-column>
                    <vaadin-grid-column
                            path="notes" header="Notes"
                            ${columnBodyRenderer(this.notesRenderer, [])}
                            width="300px"></vaadin-grid-column>
                    <vaadin-grid-column
                            header="Action"
                            ${columnBodyRenderer(this.printButtonRenderer, [])}
                            auto-width></vaadin-grid-column>
                </vaadin-grid>
            </div>


            <vaadin-dialog
                    header-title="New Transaction"
                    .opened="${this.newTransactionOpened}"
                    @opened-changed="${(event: DialogOpenedChangedEvent) => {
                        this.newTransactionOpened = event.detail.value;
                    }}"
                    ${dialogRenderer(this.renderDialog, [this.binder])}
                    ${dialogFooterRenderer(this.renderFooter, [])}
            ></vaadin-dialog>
        `;
    }

    calculateTotalCredit(): number {
        let totalCredit = 0;
        for (const value of this.creditMap.values()) {
            totalCredit += value;
        }

        return totalCredit;
    }

    calculateTotalDebit(): number {
        let totalDebit = 0;
        for (const value of this.debitMap.values()) {
            totalDebit += value;
        }

        return totalDebit;
    }

    private renderDialog = () => html`
        <vaadin-form-layout>
            <vaadin-text-field label="Bill No" ${field(this.binder.model.billNo)}></vaadin-text-field>
            <vaadin-text-field label="Receiver/Payer Name"
                               ${field(this.binder.model.nameOfReceiver)}></vaadin-text-field>
            <vaadin-text-area label="Address" ${field(this.binder.model.address)}></vaadin-text-area>
            <vaadin-number-field label="Enter Amount" ${field(this.binder.model.amount)}></vaadin-number-field>
            <vaadin-combo-box
                    label="Transaction Type"
                    .items="${[WarehouseTransactionType.CREDIT, WarehouseTransactionType.DEBIT]}"
                    ${field(this.binder.model.transactionType)}
            ></vaadin-combo-box>
            <vaadin-combo-box
                    label="Payment Mode"
                    item-label-path="paymentMethod"
                    .items="${this.paymentMethods}"
                    ${field(this.binder.model.transactionMode)}
            ></vaadin-combo-box>
            <vaadin-text-area label="Notes" ${field(this.binder.model.notes)}>
            </vaadin-text-area>
        </vaadin-form-layout>
    `;

    private renderFooter = () => html`
        <vaadin-button @click="${() => {
            this.closeNewTransactionEditor();
        }}">Cancel
        </vaadin-button>
        <vaadin-button theme="primary" @click="${() => {
            this.saveTransaction().then();
        }}">Save
        </vaadin-button>
    `;

    private amountRenderer: GridColumnBodyLitRenderer<WarehouseTransaction> = (transaction) => html`
        <span class="whitespace-normal">${(transaction.transactionType == WarehouseTransactionType.CREDIT ? "" : "-") + CommonUIUtils.formatToCurrencyStandard(transaction.amount)}</span>
    `;

    private notesRenderer: GridColumnBodyLitRenderer<WarehouseTransaction> = (transaction) => html`
        <span class="whitespace-normal">${transaction.notes}</span>
    `;

    private printButtonRenderer: GridColumnBodyLitRenderer<WarehouseTransaction> = (transaction) => html`
        <vaadin-button theme="small" @click="${() => this.printTransaction(transaction)}">
            <vaadin-icon icon="vaadin:print"></vaadin-icon>
        </vaadin-button>
    `;

    itemSelected(e: MenuBarItemSelectedEvent) {
        if (e.detail.value.text === this.menuItems[0].text) {
            this.showOpeningBalField = true;
            return;
        } else if (e.detail.value.text === "Invoice") {
            Router.go("/secured/delivery-sales-invoice");
        } else if (e.detail.value.text === "Transaction") {
            this.newTransactionOpened = true;
        } else if (e.detail.value.text === "Print") {
            this.printTransactionsForToday();
        }
    }

    private cellClassNameGenerator(column: GridColumn, model: GridItemModel<WarehouseTransaction>) {
        const item = model.item;
        let classes = '';
        // Make the customer rating column bold
        if (column.header?.startsWith('Amount')) {
            classes += ' font-weight-bold';
            if (item.transactionType == WarehouseTransactionType.CREDIT) {
                classes += ' success-10';
                // Add low-rating class to customer ratings of 4 or lower
            } else {
                classes += ' error-10';
            }
        }
        return classes;
    }

    async connectedCallback() {
        super.connectedCallback();
        this.paymentMethods = await PaymentMethodEndpoint.getAllPaymentMethods();
        this.paymentMethods = this.paymentMethods.filter(method => {
            return !method.isCashOnDelivery;
        })
        this.classList.add("flex-1", "flex", "flex-col");
        this.loadData().then();
    }

    private async updateOpeningBalance() {
        if (this.enteredOpening <= 0) {
            AppNotification.showError("Please enter valid amount");
        }

        let result = await DaybookEndpoint.updateOpeningBalanceForToday(this.enteredOpening);
        if (result.result) {
            AppNotification.showSuccess("Opening amount updated!")
            await this.loadData();
            this.showOpeningBalField = false;
            this.enteredOpening = 0;
            return;
        } else {
            AppNotification.showError(result.message!);
        }
    }

    private async saveTransaction() {
        let valid = await this.binder.validate();
        if (valid.length > 7) {
            return;
        }

        if (this.savingData) {
            return;
        }

        this.savingData = true;
        let transaction = this.binder.value;
        transaction.approvalStatus = ApprovalStatus.APPROVED;
        transaction.referenceId = -1;
        transaction.transactionChannel = WarehouseTransactionChannel.DAYBOOK_TRANSACTION;
        transaction.warehouse = undefined;

        let result = await AdminWarehouseTransactionEndpoint.createNewTransaction(transaction);
        if (result.result) {
            AppNotification.showSuccess("Transaction successfully created");
            this.binder.clear();
            await this.loadData();
            this.closeNewTransactionEditor();
        } else {
            this.binder.clear();
            AppNotification.showError(result.message!);
        }

        this.savingData = false;
    }

    private closeNewTransactionEditor() {
        this.binder.clear();
        this.newTransactionOpened = false;
    }

    private async loadData() {
        this.loadingData = true;

        this.openingToday = await DaybookEndpoint.getOpeningBalanceForToday();

        this.transactions = await DaybookEndpoint.getTransactionsForToday();

        for (let paymentMethod of this.paymentMethods) {
            let creditTotal = await DaybookEndpoint.getTotalForTodayByTransactionTypeAndTransactionMode(WarehouseTransactionType.CREDIT, paymentMethod);
            this.creditMap.set(paymentMethod, creditTotal);

            let debitTotal = await DaybookEndpoint.getTotalForTodayByTransactionTypeAndTransactionMode(WarehouseTransactionType.DEBIT, paymentMethod);
            this.debitMap.set(paymentMethod, debitTotal);

            let totalByPaymentMode = creditTotal - debitTotal;
            this.totalMap.set(paymentMethod, totalByPaymentMode);
        }

        this.loadingData = false;
    }

    private async printTransactionsForToday() {
        let totalSale = 0;
        for (const [key, value] of this.creditMap) {
            totalSale += value;
        }

        let totalExpense = 0;
        for (const [key, value] of this.debitMap) {
            totalExpense += value;
        }

        let warehouse = await WarehouseEndpoint.getCurrentUserWarehouses();
        PdfUtils.printDaybook(warehouse, this.openingToday, totalSale, totalExpense, this.totalMap, this.paymentMethods).then();
    }

    private printTransaction(transaction: WarehouseTransaction) {
        PdfUtils.printTransaction(transaction);

    }
}
