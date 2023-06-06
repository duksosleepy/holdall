import {customElement, query, state} from "lit/decorators.js";
import {View} from "Frontend/view";
import {html} from "lit";
import '@vaadin/grid';
import type {GridColumn, GridItemModel} from '@vaadin/grid';
import '@vaadin/vaadin-form-layout';
import '@vaadin/menu-bar';
import {MenuBarItemSelectedEvent} from "@vaadin/menu-bar";
import WarehouseTransaction from "Frontend/generated/com/xor/holdall/data/model/warehouse/WarehouseTransaction";
import WarehouseTransactionType from "Frontend/generated/com/xor/holdall/data/model/warehouse/WarehouseTransactionType";
import {AdminWarehouseTransactionEndpoint, DaybookEndpoint} from "Frontend/generated/endpoints";
import {CommonUIUtils} from "Frontend/utils/common-ui-utils";
import DaybookOpeningData from "Frontend/generated/com/xor/holdall/data/model/daybook/DaybookOpeningData";
import {Router} from "@vaadin/router";
import {NumberField, NumberFieldValueChangedEvent} from "@vaadin/number-field";
import {AppNotification} from "Frontend/utils/messages/show-notifications";
import WarehouseTransactionMode from "Frontend/generated/com/xor/holdall/data/model/warehouse/WarehouseTransactionMode";
import {GridColumnBodyLitRenderer} from "@vaadin/grid/lit";
import {columnBodyRenderer} from "@vaadin/grid/lit.js";
import {Binder, field} from "@hilla/form";
import WarehouseTransactionModel
    from "Frontend/generated/com/xor/holdall/data/model/warehouse/WarehouseTransactionModel";
import {dialogFooterRenderer, dialogRenderer} from '@vaadin/dialog/lit.js';
import type {DialogOpenedChangedEvent} from '@vaadin/dialog';
import '@vaadin/dialog';
import ApprovalStatus from "Frontend/generated/com/xor/groundwork/domain/model/entities/ApprovalStatus";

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

    @query("#opening-bal-field")
    openingBalField: any;

    transactions: WarehouseTransaction[] = [];

    cashCredit: number = 0;
    cashDebit: number = 0;
    totalCash: number = 0;

    onlineCredit: number = 0;
    onlineDebit: number = 0;
    totalOnline: number = 0;

    otherCredit: number = 0;
    otherDebit: number = 0;
    totalOther: number = 0;
    private openingToday: DaybookOpeningData | undefined;
    private enteredOpening: number = 0;

    private binder = new Binder<WarehouseTransaction, WarehouseTransactionModel>(this, WarehouseTransactionModel);

    private savingData: boolean = false;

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
                            <th>Mode</th>
                            <th>Credit</th>
                            <th>Debit</th>
                            <th>Balance</th>
                        </tr>
                        <tr>
                            <td class="font-bold font-size-m">Cash</td>
                            <td class="text-success font-bold font-size-m">${CommonUIUtils.formatToCurrencyStandard(this.cashCredit)}</td>
                            <td class="text-error font-bold font-size-m">-${CommonUIUtils.formatToCurrencyStandard(this.cashDebit)}</td>
                            <td class="font-bold font-size-m">${CommonUIUtils.formatToCurrencyStandard(this.totalCash)}</td>
                        </tr>
                        <tr>
                            <td class="font-bold font-size-m">Online</td>
                            <td class="text-success font-bold font-size-m">${CommonUIUtils.formatToCurrencyStandard(this.onlineCredit)}</td>
                            <td class="text-error font-bold font-size-m">-${CommonUIUtils.formatToCurrencyStandard(this.onlineDebit)}</td>
                            <td class="font-bold font-size-m">${CommonUIUtils.formatToCurrencyStandard(this.totalOnline)}</td>
                        </tr>
                        <tr>
                            <td class="font-bold font-size-m">Other</td>
                            <td class="text-success font-bold font-size-m">${CommonUIUtils.formatToCurrencyStandard(this.otherCredit)}</td>
                            <td class="text-error font-bold font-size-m">-${CommonUIUtils.formatToCurrencyStandard(this.otherDebit)}</td>
                            <td class="font-bold font-size-m">${CommonUIUtils.formatToCurrencyStandard(this.totalOther)}</td>
                        </tr>
                    </table>
                </div>
                <div class="flex gap-m p-m pt-0">
                    <div class="shadow-s px-m py-s flex-1 rounded-s flex flex-col bg-base">
                        <span class="text-xl font-bold">${CommonUIUtils.formatToCurrencyStandard((this.cashCredit + this.onlineCredit + this.otherCredit))}</span>
                        <span class="text-m text-secondary">Total Credit</span>
                    </div>
                    <div class="shadow-s px-m py-s flex-1 rounded-s flex flex-col bg-base">
                        <span class="text-xl font-bold">${CommonUIUtils.formatToCurrencyStandard((this.cashDebit + this.onlineDebit + this.otherDebit))}</span>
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
                    <vaadin-grid-column path="transactionMode" header="Mode" auto-width></vaadin-grid-column>
                    <vaadin-grid-column
                            path="notes" header="Notes"
                            ${columnBodyRenderer(this.notesRenderer, [])}
                            width="300px"></vaadin-grid-column>
                </vaadin-grid>
            </div>


            <vaadin-dialog
                    header-title="New Transaction"
                    .opened="${this.newTransactionOpened}"
                    @opened-changed="${(event: DialogOpenedChangedEvent) => {
                        this.newTransactionOpened = event.detail.value;
                    }}"
                    ${dialogRenderer(this.renderDialog, [])}
                    ${dialogFooterRenderer(this.renderFooter, [])}
            ></vaadin-dialog>
        `;
    }

    private renderDialog = () => html`
        <vaadin-form-layout>
            <vaadin-number-field label="Enter Amount" ${field(this.binder.model.amount)}></vaadin-number-field>
            <vaadin-combo-box
                    label="Transaction Type"
                    .items="${[WarehouseTransactionType.CREDIT, WarehouseTransactionType.DEBIT]}"
                    ${field(this.binder.model.transactionType)}
            ></vaadin-combo-box>
            <vaadin-combo-box
                    label="Payment Mode"
                    .items="${[WarehouseTransactionMode.CASH, WarehouseTransactionMode.ONLINE, WarehouseTransactionMode.OTHER]}"
                    ${field(this.binder.model.transactionMode)}
            ></vaadin-combo-box>
            <vaadin-text-area label="Notes" ${field(this.binder.model.notes)}>
            </vaadin-text-area>
        </vaadin-form-layout>
    `;

    private renderFooter = () => html`
    <vaadin-button @click="${() => {
        this.closeNewTransactionEditor();
    }}">Cancel</vaadin-button>
    <vaadin-button theme="primary" @click="${() => {
        this.saveTransaction().then();
    }}">Save</vaadin-button>
  `;

    private notesRenderer: GridColumnBodyLitRenderer<WarehouseTransaction> = (transaction) => html`
        <span class="whitespace-normal">${transaction.notes}</span>
    `;

    private amountRenderer: GridColumnBodyLitRenderer<WarehouseTransaction> = (transaction) => html`
        <span class="whitespace-normal">${(transaction.transactionType == WarehouseTransactionType.CREDIT ? "" : "-") + CommonUIUtils.formatToCurrencyStandard(transaction.amount)}</span>
    `;

    itemSelected(e: MenuBarItemSelectedEvent) {
        console.warn(e.detail.value.text);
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

    private async loadData() {
        this.loadingData = true;

        this.openingToday = await DaybookEndpoint.getOpeningBalanceForToday();

        this.transactions = await DaybookEndpoint.getTransactionsForToday();
        this.cashCredit = await DaybookEndpoint.getTotalForTodayByTransactionTypeAndTransactionMode(WarehouseTransactionType.CREDIT, WarehouseTransactionMode.CASH)
        this.cashDebit = await DaybookEndpoint.getTotalForTodayByTransactionTypeAndTransactionMode(WarehouseTransactionType.DEBIT, WarehouseTransactionMode.CASH)
        this.totalCash = this.cashCredit - this.cashDebit;

        this.onlineCredit = await DaybookEndpoint.getTotalForTodayByTransactionTypeAndTransactionMode(WarehouseTransactionType.CREDIT, WarehouseTransactionMode.ONLINE)
        this.onlineDebit = await DaybookEndpoint.getTotalForTodayByTransactionTypeAndTransactionMode(WarehouseTransactionType.DEBIT, WarehouseTransactionMode.ONLINE)
        this.totalOnline = this.onlineCredit - this.onlineDebit;

        this.otherCredit = await DaybookEndpoint.getTotalForTodayByTransactionTypeAndTransactionMode(WarehouseTransactionType.CREDIT, WarehouseTransactionMode.OTHER)
        this.otherDebit = await DaybookEndpoint.getTotalForTodayByTransactionTypeAndTransactionMode(WarehouseTransactionType.DEBIT, WarehouseTransactionMode.OTHER)
        this.totalOther = this.otherCredit - this.otherDebit;

        this.loadingData = false;
    }

    private async saveTransaction() {
        let valid = await this.binder.validate();
        console.warn(valid);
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
        transaction.warehouse = undefined;

        console.warn(transaction);
        let result = await AdminWarehouseTransactionEndpoint.createNewTransaction(transaction);
        if (result.result) {
            AppNotification.showSuccess("Transaction successfully created");
            await this.loadData();
            this.closeNewTransactionEditor();
        } else {
            AppNotification.showError(result.message!);
        }

        this.savingData = false;
    }

    private closeNewTransactionEditor() {
        this.binder.clear();
        this.newTransactionOpened = false;
    }

    private printTransactionsForToday() {

    }
}
