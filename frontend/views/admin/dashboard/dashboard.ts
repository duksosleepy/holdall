import '@vaadin/dialog';
import '@vaadin/grid';
import type {GridItemModel} from '@vaadin/grid';
import '@vaadin/icon';
import '@vaadin/icons';
import '@vaadin/progress-bar';
import '@vaadin/date-picker';
import {DatePickerValueChangedEvent} from '@vaadin/date-picker';
import '@vaadin/vertical-layout';
import '@vaadin/vaadin-lumo-styles/vaadin-iconset';
import LedgerEntry from 'Frontend/generated/com/xor/holdall/data/model/dashboard/LedgerEntry';
import Product from 'Frontend/generated/com/xor/holdall/data/model/product/Product';
import SystemUserDefaultRoles from 'Frontend/generated/com/xor/holdall/data/model/user/roles/SystemUserDefaultRoles';
import DayWiseSalesOrdersData from 'Frontend/generated/com/xor/holdall/endpoint/dashboard/DayWiseSalesOrdersData';
import StateWiseSalesOrderData from 'Frontend/generated/com/xor/holdall/endpoint/dashboard/StateWiseSalesOrderData';
import {DashboardEndpoint, LedgerEntryEndpoint} from 'Frontend/generated/endpoints';
import {CommonUIUtils} from 'Frontend/utils/common-ui-utils';
import {AnimationBase} from 'Frontend/view';
import {html, render} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import {guard} from 'lit/directives/guard.js';
import './charts/average-order-value-guage';
import './charts/channel-wise-sale-chart';
import './charts/new-customer-chart';
import './charts/company-account-sales-chart';
import './charts/company-sales-chart';
import './charts/customer-sales-chart';
import './charts/state-wise-data-bar-chart';
import './charts/state-wise-data-chart';
import './charts/top-selling-products-bar-chart';
import './charts/top-customers-bar-chart';
import './charts/total-stock-value-guage';
import {Binder, field} from '@hilla/form';
import LedgerEntryModel from 'Frontend/generated/com/xor/holdall/data/model/dashboard/LedgerEntryModel';
import {AppNotification} from 'Frontend/utils/messages/show-notifications';
import ApprovalStatus from 'Frontend/generated/com/xor/groundwork/domain/model/entities/ApprovalStatus';
import TopCustomerData from 'Frontend/generated/com/xor/holdall/data/model/dashboard/TopCustomerData';
import {differenceInHours, differenceInMinutes} from 'date-fns';
import {DateFormatter} from 'Frontend/utils/date-formatter';

@customElement('dashboard-view')
export class Dashboard extends AnimationBase {
  @state()
  totalStockValue = 0;

  @state()
  totalOrders = 0;

  @state()
  totalCustomers = 0;

  @state()
  totalNewCustomers = 0;

  @state()
  topCustomerData: TopCustomerData[] = [];

  @state()
  topSellingProducts: Product[] = [];

  @state()
  stateWiseSalesOrders: StateWiseSalesOrderData[] = [];

  @state()
  dayWiseSalesData: DayWiseSalesOrdersData[] = [];

  @state()
  dayWiseSalesDataLastMonth: DayWiseSalesOrdersData[] = [];

  @state()
  totalCustomerSales: number = 0;

  @state()
  totalCustomerSalesTillDate: number = 0;

  @state()
  totalReceived: number = 0;

  @state()
  totalOutstanding: number = 0;

  @state()
  ledgerEntry: LedgerEntry[] = [];

  @state()
  totalCompanySalesTillDate = 0;

  @state()
  totalRMSalesTillDate = 0;

  @state()
  newEntryDialogOpened: boolean = false;

  @state()
  isNewEntryDataValid: boolean = true;

  @state()
  private startDate: string | undefined = undefined;

  @state()
  private endDate: string | undefined = undefined;

  savingEntry: boolean = false;
  private binder = new Binder<LedgerEntry, LedgerEntryModel>(this, LedgerEntryModel);

  render() {
    return html`
      <div class="cards p-l gap-m">
        <div class="flex flex-col gap-m">
          <div class="flex-1 shadow-xs p-m bg-base rounded-l cursor-pointer card">
            <h3 class="m-0 card-head">Customer Sales</h3>
            <div class="flex-1 flex">
              <div class="p-s">
                <h3 class="m-0 amount">${CommonUIUtils.formatToCurrency(this.totalCustomerSales, 2)}</h3>
                <span>Net sales this month vs last month</span>
              </div>
            </div>
            ${this.dayWiseSalesData &&
            this.dayWiseSalesData.length > 0 &&
            this.dayWiseSalesDataLastMonth &&
            this.dayWiseSalesDataLastMonth.length > 0
              ? html`<customer-sales-chart
                  .dayWiseSalesData=${this.dayWiseSalesData}
                  .dayWiseSalesDataLastMonth=${this.dayWiseSalesDataLastMonth}
                ></customer-sales-chart>`
              : html`<customer-sales-chart></customer-sales-chart>`}
          </div>
        </div>
        <div class="flex flex-col gap-m">
          <div class="flex-1 shadow-xs p-m bg-base rounded-l card">
            <h3 class="m-0 card-head">Total Stock Value</h3>
            <div class="p-s">
              <h3 class="m-0 amount">${CommonUIUtils.formatToCurrency(this.totalStockValue)}</h3>
              <span>As on date</span>
            </div>
            <div class="flex-1 flex">
              ${this.totalStockValue
                ? html`<total-stock-value-guage .totalStockValue=${this.totalStockValue}></total-stock-value-guage>`
                : html`<total-stock-value-guage></total-stock-value-guage>`}
            </div>
          </div>
        </div>
        <div class="flex flex-col gap-m">
          <div class="flex-1 shadow-xs p-m bg-base rounded-l card">
            <h3 class="m-0 card-head">Average Order Value</h3>
            <div class="p-s">
              <h3 class="m-0 amount">
                ${CommonUIUtils.formatToCurrency(this.totalCustomerSalesTillDate / this.totalOrders, 2)}
              </h3>
              <span>As on date</span>
            </div>

            <div class="flex-1 flex">
              ${this.totalOrders && this.totalCustomerSalesTillDate
                ? html`<average-order-value-guage
                    .totalStockValue=${this.totalCustomerSalesTillDate / this.totalOrders}
                    .minValue=${0}
                    .maxValue=${20000}
                  ></average-order-value-guage>`
                : html`<average-order-value-guage></average-order-value-guage>`}
            </div>
          </div>
        </div>
      </div>

      <div class="cards-2 p-l pt-0 gap-m">
        <div class="flex-1 shadow-xs bg-base rounded-l card">
          <div class="p-s pb-xl">
            <h3 class="p-m pb-0 mb-0">Top Customers</h3>
            <span class="p-m pt-0">this month</span>
          </div>
          ${this.topCustomerData && this.topCustomerData.length > 0
            ? html`<top-customers-bar-chart .topCustomers=${this.topCustomerData}></top-customers-bar-chart>`
            : html`<top-customers-bar-chart></top-customers-bar-chart>`}
        </div>
        <div class="flex-1 shadow-xs bg-base rounded-l card p-m">
          <h3 class="m-0 card-head">New Customers</h3>
          <div class="flex-1 flex">
            <div class="">
              <h3 class="m-0 amount">${this.totalNewCustomers}</h3>
              <span>New registrations this month</span>
            </div>
          </div>
          <div style="width: 100%;">
            ${this.totalNewCustomers > 0
              ? html`<new-customer-chart .newCustomers=${this.totalNewCustomers}></new-customer-chart>`
              : html`<new-customer-chart></new-customer-chart>`}
          </div>
        </div>
      </div>

      <div class="flex p-l pt-0 gap-m">
        <div class="flex-1 flex flex-col gap-m">
          <div class="flex-1 shadow-xs bg-base rounded-l card">
            <div class="p-s pb-xl">
              <h3 class="p-m pb-0 mb-0">Top Selling Products by Value</h3>
              <span class="p-m pt-0">As on date</span>
            </div>
            ${this.topSellingProducts && this.topSellingProducts.length > 0
              ? html`<top-selling-products-bar-chart
                  .topSellingProducts=${this.topSellingProducts}
                ></top-selling-products-bar-chart>`
              : html`<top-selling-products-bar-chart></top-selling-products-bar-chart>`}
          </div>
        </div>
      </div>
      <div class="flex p-l pt-0 gap-m">
        <div class="flex-1 flex gap-m">
          <div class="flex-1 flex flex-row shadow-xs bg-base rounded-l card">
            <div class="flex-1">
              <div class="p-s pb-xl">
                <h3 class="p-m pb-0 mb-0">Customer Sales by State</h3>
                <span class="p-m pt-0">This month</span>
              </div>
              ${this.stateWiseSalesOrders && this.stateWiseSalesOrders.length > 0
                ? html`<state-wise-sales-chart .stateWiseData=${this.stateWiseSalesOrders}></state-wise-sales-chart>`
                : html`<state-wise-sales-chart></state-wise-sales-chart>`}
            </div>
            <div class="flex-1">
              <div>
                <div class="flex justify-end pr-l gap-l">
                  <vaadin-date-picker
                    label="Start date"
                    @value-changed="${(e: DatePickerValueChangedEvent) => {
                      this.startDate = e.detail.value;
                      this.loadStateData();
                    }}"
                    .max="${this.endDate}"
                  ></vaadin-date-picker>
                  <vaadin-date-picker
                    label="End date"
                    @value-changed="${(e: DatePickerValueChangedEvent) => {
                      this.endDate = e.detail.value;
                      this.loadStateData();
                    }}"
                    .min="${this.startDate}"
                  ></vaadin-date-picker>
                </div>
              </div>

              ${this.stateWiseSalesOrders && this.stateWiseSalesOrders.length > 0
                ? html`<state-wise-bar-sales-chart
                    .stateWiseData=${this.stateWiseSalesOrders}
                  ></state-wise-bar-sales-chart>`
                : html`<state-wise-bar-sales-chart></state-wise-bar-sales-chart>`}
            </div>
          </div>
        </div>
      </div>

      <vaadin-dialog
        aria-label="Create new employee"
        .opened="${this.newEntryDialogOpened}"
        @opened-changed="${(e: CustomEvent) => (this.newEntryDialogOpened = e.detail.value)}"
        .renderer="${guard([this.isNewEntryDataValid], () => (root: HTMLElement) => {
          render(
            html`
              <vaadin-vertical-layout theme="spacing" style="width: 300px; max-width: 100%; align-items: stretch;">
                <h2 style="margin: var(--lumo-space-m) 0 0 0; font-size: 1.5em; font-weight: bold;">
                  Add new ledger entry
                </h2>
                <vaadin-vertical-layout style="align-items: stretch;">
                  <vaadin-number-field
                    ${field(this.binder.model.amount)}
                    label="Enter Amount"
                    class="w-full"
                  ></vaadin-number-field>
                  <vaadin-date-picker ${field(this.binder.model.entryDate)} label="Date"></vaadin-date-picker>
                </vaadin-vertical-layout>
                <vaadin-horizontal-layout theme="spacing" style="justify-content: flex-end">
                  <vaadin-button @click="${() => this.cancelNewEntry()}"> Cancel </vaadin-button>
                  <vaadin-button theme="primary" @click="${() => this.saveNewEntry()}"> Save </vaadin-button>
                </vaadin-horizontal-layout>
              </vaadin-vertical-layout>
            `,
            root
          );
        })}"
      ></vaadin-dialog>
    `;
  }

  private ledgerEntryAmountRenderer = (root: HTMLElement, _: HTMLElement, model: GridItemModel<LedgerEntry>) => {
    const ledgerEntry = model.item;
    render(html` <span>${CommonUIUtils.formatToCurrency(ledgerEntry.amount)}</span> `, root);
  };

  private ledgerEntryDateRenderer = (root: HTMLElement, _: HTMLElement, model: GridItemModel<LedgerEntry>) => {
    const ledgerEntry = model.item;
    var difference = differenceInHours(Date.now(), DateFormatter.getDateFromStr(ledgerEntry.creationDate!));
    if (difference < 1) {
      var differenceInMins = differenceInMinutes(Date.now(), DateFormatter.getDateFromStr(ledgerEntry.creationDate!));
      if (differenceInMins < 0) {
        render(html`<span>Few Seconds ago</span>`, root);
      } else {
        render(html`<span>${differenceInMins} mins ago</span>`, root);
      }
    } else {
      if (difference < 24) {
        render(html`<span>${difference} hours ago</span>`, root);
      } else {
        render(
          html`<span class="whitespace-normal">${DateFormatter.formatDateFromStr(ledgerEntry.creationDate!)}</span>`,
          root
        );
      }
    }
  };

  async saveNewEntry() {
    if (this.savingEntry) {
      return;
    }

    this.savingEntry = true;

    var valid = await this.binder.validate();
    if (valid.length > 0) {
      this.isNewEntryDataValid = false;
      return;
    }

    this.isNewEntryDataValid = true;

    var data = this.binder.value;
    data.approvalStatus = ApprovalStatus.APPROVED;
    var result = await LedgerEntryEndpoint.update(data);
    if (result.result) {
      AppNotification.showSuccess('Entry saved');
      this.loadLogEntries();
      this.clearNewEntryForm();
      this.newEntryDialogOpened = false;
      this.savingEntry = false;
    }
  }

  cancelNewEntry() {
    this.clearNewEntryForm();
    this.newEntryDialogOpened = false;
  }

  newLedgerEntry() {
    this.newEntryDialogOpened = true;
    this.clearNewEntryForm();
  }

  clearNewEntryForm() {
    this.binder.clear();
  }

  private rendererPostal = (root: HTMLElement, _: HTMLElement, model: GridItemModel<StateWiseSalesOrderData>) => {
    const state = model.item.state;
    render(
      html` <div style="display: flex;">${CommonUIUtils.upperCaseUnderscoreToHumanFriendly(state.toString())}</div> `,
      root
    );
  };

  private stockValueRenderer = (root: HTMLElement, _: HTMLElement, model: GridItemModel<Product>) => {
    const product = model.item;
    render(html` <span>${product.price.price * product.soldTill}</span> `, root);
  };

  async connectedCallback() {
    super.connectedCallback();
    this.classList.add('h-full', 'w-full', 'flex', 'flex-col', 'overflow-auto');
    this.totalCustomerSales = await DashboardEndpoint.getTotalSalesCurrentMonthCustomersD();
    this.totalCustomerSalesTillDate = await DashboardEndpoint.getCustomersTotalSalesTillDate();
    this.totalStockValue = await DashboardEndpoint.getTotalStockValueD();
    this.totalOrders = await DashboardEndpoint.getTotalOrders();
    this.topSellingProducts = await DashboardEndpoint.getTopSellingProductsWithLimit(15);
    this.dayWiseSalesData = await DashboardEndpoint.getDayWiseSalesOrders();
    this.dayWiseSalesDataLastMonth = await DashboardEndpoint.getDayWiseSalesOrdersLastMonth();
    this.totalCustomers = await DashboardEndpoint.getTotalCustomers();
    this.totalNewCustomers = await DashboardEndpoint.getTotalNewCustomersCurrentMonthByRole(
      SystemUserDefaultRoles.CUSTOMER
    );

    this.totalOutstanding = await LedgerEntryEndpoint.getTotalOutStanding();
    this.totalCompanySalesTillDate = await LedgerEntryEndpoint.getTotalCompanySale();
    this.totalRMSalesTillDate = await LedgerEntryEndpoint.getTotalCompanyAccountSale();
    this.totalReceived = await LedgerEntryEndpoint.getTotalReceivedTillDate();

    this.topCustomerData = await DashboardEndpoint.getTopCustomersForCurrentmonth();
    this.loadLogEntries();
    this.loadStateData();
  }

  async loadLogEntries() {
    this.ledgerEntry = await LedgerEntryEndpoint.list('');
  }

  async loadStateData() {
    this.stateWiseSalesOrders = [];
    this.stateWiseSalesOrders = await DashboardEndpoint.getStateWiseSalesOrders(this.startDate, this.endDate);
  }
}
