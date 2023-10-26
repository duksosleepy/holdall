import '@vaadin/dialog';
import '@vaadin/grid';
import '@vaadin/icon';
import '@vaadin/icons';
import '@vaadin/progress-bar';
import '@vaadin/date-picker';
import '@vaadin/vertical-layout';
import '@vaadin/vaadin-lumo-styles/vaadin-iconset';
import Product from 'Frontend/generated/com/xor/holdall/data/model/product/Product';
import {DashboardEndpoint, WarehouseEndpoint} from 'Frontend/generated/endpoints';
import {CommonUIUtils} from 'Frontend/utils/common-ui-utils';
import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import './charts/average-order-value-guage';
import './charts/channel-wise-sale-chart';
import './charts/new-customer-chart';
import './charts/company-account-sales-chart';
import './charts/customer-sales-chart';
import './charts/products/top-selling-products-bar-chart';
import './charts/products/online-top-selling-products-bar-chart';
import './charts/products/offline-top-selling-products-bar-chart';
import './charts/customer/top-customers-bar-chart';
import './charts/customer/online-top-customers-bar-chart';
import './charts/customer/offline-top-customers-bar-chart';
import './charts/total-stock-value-guage';
import './charts/revenue/credit-debit-area-chart';
import './charts/revenue/warehouse-revenue-data-pie-chart';
import '../product/low-on-stock-product-grid';
import TopCustomerData from 'Frontend/generated/com/xor/holdall/data/model/dashboard/TopCustomerData';
import Warehouse from "Frontend/generated/com/xor/holdall/data/model/warehouse/Warehouse";
import DayWiseTransactionData from "Frontend/generated/com/xor/holdall/endpoint/dashboard/DayWiseTransactionData";
import {TabSheetSelectedChangedEvent} from "@vaadin/tabsheet";
import WarehouseRevenueData from "Frontend/generated/com/xor/holdall/endpoint/dashboard/WarehouseRevenueData";
import {appStore} from "Frontend/stores/app-store";
import {DatePickerValueChangedEvent} from "@vaadin/date-picker";
import {MultiSelectComboBoxSelectedItemsChangedEvent} from "@vaadin/multi-select-combo-box";
import {DateFormatter} from "Frontend/utils/date-formatter";
import {unsafeHTML} from "lit-html/directives/unsafe-html.js";
import {translate} from "lit-translate";

@customElement('dashboard-view')
export class Dashboard extends AnimationBase {
    @state()
    loadingData = true;

    @state()
    currentTopSellingProductsTab: number = 0;

    @state()
    currentTopSellingCustomersTab: number = 0;

    warehouses: Warehouse[] = [];
    warehouseFilters: Warehouse[] = [];

    totalRevenueToday = 0;
    totalCreditsToday = 0;
    totalRefundsToday = 0;

    percentDifferenceRevenue = 0;
    percentDifferenceCredits = 0;
    percentDifferenceRefunds = 0;

    totalRevenueYesterday = 0;
    totalCreditsYesterday = 0;
    totalRefundsYesterday = 0;

    totalRevenue = 0;
    totalCredits = 0;
    totalRefunds = 0;
    dayWiseTransactionData: DayWiseTransactionData[] = [];
    warehouseWiseRevenueData: WarehouseRevenueData[] = [];
    topCustomerData: TopCustomerData[] = [];
    onlineTopCustomerData: TopCustomerData[] = [];
    offlineTopCustomerData: TopCustomerData[] = [];

    totalOrders = 0;
    topSellingProducts: Product[] = [];
    topSellingOnlineProducts: Product[] = [];
    topSellingOfflineProducts: Product[] = [];

    private startDate: string = "";
    private endDate: string = "";

    render() {
        return html`
            <div class="bg-base shadow-s flex gap-m justify-between p-l items-center flex-wrap sticky top-0 z-index-10">
                <h3 class="mb-0">
                    ${translate('dashboard.showing-data-month')}: &nbsp;&nbsp;
                    ${this.startDate.length <= 0 && this.endDate.length <= 0 ?
                            translate("global.current-month") : this.startDate.length > 0 && this.endDate.length > 0 ?
                                    html`${translate("global.from")} <span
                                            class='text-primary font-bold'> ${DateFormatter.formatDateFromStr(this.startDate)} </span> ${translate("global.to")}
                                    <span class='text-primary font-bold'> ${DateFormatter.formatDateFromStr(this.endDate)} </span>` :
                                    this.startDate.length <= 0 ? html`${translate("global.till")}
                                            <span class='text-primary font-bold'> ${DateFormatter.formatDateFromStr(this.endDate)} </span>` :
                                            this.endDate.length <= 0 ? html`${translate("global.from")}
                                            <span class='text-primary font-bold'> ${DateFormatter.formatDateFromStr(this.startDate)} </span> ${translate("global.till")}` : ''}
                </h3>
                <div class="flex gap-m">
                    ${!(appStore.isWarehouseManager || appStore.isWarehouseEmployee) ? html`
                        <vaadin-multi-select-combo-box
                                placeholder=${translate('dashboard.warehouse-filter')}
                                item-label-path="name"
                                .items="${this.warehouses}"
                                @selected-items-changed="${(evt: MultiSelectComboBoxSelectedItemsChangedEvent<Warehouse>) => {
                                    this.warehouseFilters = evt.detail.value;
                                }}" clear-button-visible>
                        </vaadin-multi-select-combo-box>` : html``}

                    <vaadin-date-picker
                            placeholder=${translate('dashboard.start-day')}
                            @value-changed="${(event: DatePickerValueChangedEvent) => {
                                this.startDate = event.detail.value;
                            }}" clear-button-visible></vaadin-date-picker>
                    <vaadin-date-picker
                            placeholder=${translate('dashboard.end-day')}
                            @value-changed="${(event: DatePickerValueChangedEvent) => {
                                this.endDate = event.detail.value;
                            }}" clear-button-visible></vaadin-date-picker>
                    <vaadin-button theme="primary" @click="${() => {
                        this.loadDashboardData().then();
                    }}">
                        <vaadin-icon icon="vaadin:refresh"></vaadin-icon>
                        ${translate('dashboard.filter')}
                    </vaadin-button>
                </div>
            </div>
            ${this.loadingData ? html`
                        <div class="xorapp-page-loading-indicator"></div>` :
                    html`
                        <div class="cards p-l pb-0 gap-m">
                            <div class="flex flex-col gap-m">
                                <div class="flex-1 shadow-xs p-m bg-base rounded-l card">
                                    <h3 class="m-0 card-head">${translate('dashboard.revenue-today')}</h3>
                                    <div class="flex-1 flex justify-between">
                                        <div class="p-s">
                                            <h3 class="m-0 amount flex-1">
                                                ${CommonUIUtils.formatToCurrencyStandard(this.totalRevenueToday)}</h3>
                                        </div>

                                        <span theme="badge ${this.percentDifferenceRevenue < 0 ? 'error' : 'success'}">
                                            ${CommonUIUtils.roundUpTwoDecimals(this.percentDifferenceRevenue)} % &nbsp;
                                            ${this.percentDifferenceRevenue < 0 ? html`
                                                <vaadin-icon icon="lumo:arrow-down"></vaadin-icon>` : html`
                                                <vaadin-icon icon="lumo:arrow-up"></vaadin-icon>`}
                                        </span>
                                    </div>
                                </div>
                            </div>
                            <div class="flex flex-col gap-m">
                                <div class="flex-1 shadow-xs p-m bg-base rounded-l card">
                                    <h3 class="m-0 card-head">${translate('dashboard.refunds-today')}</h3>
                                    <div class="flex-1 flex justify-between">
                                        <div class="p-s">
                                            <h3 class="m-0 amount">
                                                ${CommonUIUtils.formatToCurrencyStandard(this.totalRefundsToday)}</h3>
                                        </div>
                                        <span theme="badge ${this.percentDifferenceRefunds <= 0 ? 'success' : 'error'}">
                                            ${CommonUIUtils.roundUpTwoDecimals(this.percentDifferenceRefunds)} % &nbsp;
                                            ${this.percentDifferenceRefunds <= 0 ? html`
                                                <vaadin-icon icon="lumo:arrow-up"></vaadin-icon>` : html`
                                                <vaadin-icon icon="lumo:arrow-down"></vaadin-icon>`}
                                        </span>
                                    </div>
                                </div>
                            </div>
                            <div class="flex flex-col gap-m">
                                <div class="flex-1 shadow-xs p-m bg-base rounded-l card">
                                    <h3 class="m-0 card-head">${translate('dashboard.amount-collected-today')}</h3>
                                    <div class="flex-1 flex justify-between">
                                        <div class="p-s">
                                            <h3 class="m-0 amount">
                                                ${CommonUIUtils.formatToCurrencyStandard(this.totalCreditsToday)}</h3>
                                        </div>
                                        <span theme="badge ${this.percentDifferenceCredits < 0 ? 'error' : 'success'}">
                                            ${CommonUIUtils.roundUpTwoDecimals(this.percentDifferenceCredits)} % &nbsp;
                                            ${this.percentDifferenceCredits < 0 ? html`
                                                <vaadin-icon icon="lumo:arrow-down"></vaadin-icon>` : html`
                                                <vaadin-icon icon="lumo:arrow-up"></vaadin-icon>`}
                                        </span>
                                    </div>
                                </div>
                            </div>
                        </div>
                        <div class="cards p-l gap-m">
                            <div class="flex flex-col gap-m">
                                <div class="flex-1 shadow-xs p-m bg-base rounded-l card">
                                    <h3 class="m-0 card-head">${translate('dashboard.total-revenue')}</h3>
                                    <div class="flex-1 flex">
                                        <div class="p-s">
                                            <h3 class="m-0 amount">
                                                ${CommonUIUtils.formatToCurrencyStandard(this.totalRevenue)}</h3>
                                        </div>
                                    </div>
                                </div>
                            </div>
                            <div class="flex flex-col gap-m">
                                <div class="flex-1 shadow-xs p-m bg-base rounded-l card">
                                    <h3 class="m-0 card-head">${translate('dashboard.total-refunds')}</h3>
                                    <div class="flex-1 flex">
                                        <div class="p-s">
                                            <h3 class="m-0 amount">
                                                ${CommonUIUtils.formatToCurrencyStandard(this.totalRefunds)}</h3>
                                        </div>
                                    </div>
                                </div>
                            </div>
                            <div class="flex flex-col gap-m">
                                <div class="flex-1 shadow-xs p-m bg-base rounded-l card">
                                    <h3 class="m-0 card-head">${translate('dashboard.total-amount-collected')}</h3>
                                    <div class="flex-1 flex">
                                        <div class="p-s">
                                            <h3 class="m-0 amount">
                                                ${CommonUIUtils.formatToCurrencyStandard(this.totalCredits)}</h3>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </div>
                        <div class="flex p-l pt-0 gap-m">
                            <div class="flex-1 shadow-xs bg-base rounded-l card">
                                <div class="p-s pb-s">
                                    <h3 class="p-m pb-0 mb-0">${translate('dashboard.sales-refunds')}</h3>
                                </div>
                                ${this.dayWiseTransactionData && this.dayWiseTransactionData.length > 0
                                        ? html`
                                            <credit-debit-area-chart-component
                                                    .dayWiseTransactionData=${this.dayWiseTransactionData}></credit-debit-area-chart-component>`
                                        : html``}
                            </div>
                            <div class="shadow-xs bg-base rounded-l card w-35">
                                <div class="p-s pb-s">
                                    <h3 class="p-m pb-0 mb-0">${translate('dashboard.warehouse-sales')}</h3>
                                </div>
                                ${this.warehouseWiseRevenueData && this.warehouseWiseRevenueData.length > 0
                                        ? html`
                                            <warehouse-revenue-data-pie-chart
                                                    .warehouseRevenueData=${this.warehouseWiseRevenueData}></warehouse-revenue-data-pie-chart>`
                                        : html``}
                            </div>
                        </div>
                        <div class="flex p-l pt-0 gap-m">
                            <div class="flex-1 flex flex-col gap-m">
                                <div class="flex-1 shadow-xs bg-base rounded-l card">
                                    <vaadin-tabsheet theme="equal-width-tabs"
                                                     @selected-changed="${(evt: TabSheetSelectedChangedEvent) => {
                                                         this.currentTopSellingProductsTab = evt.detail.value;
                                                     }}">
                                        <div slot="prefix" class="p-s pb-s">
                                            <h3 class="p-m pb-0">
                                                ${translate('dashboard.top-selling-products-by-value')}</h3>
                                        </div>

                                        <vaadin-tabs slot="tabs">
                                            <vaadin-tab id="top-selling-tab">${translate('dashboard.top-selling')}
                                            </vaadin-tab>
                                            <vaadin-tab id="online-tab">${translate('dashboard.online-top-selling')}
                                            </vaadin-tab>
                                            <vaadin-tab id="offline-tab">${translate('dashboard.offline-top-selling')}
                                            </vaadin-tab>
                                        </vaadin-tabs>

                                        <div tab="top-selling-tab">
                                            ${this.currentTopSellingProductsTab == 0 && this.topSellingProducts && this.topSellingProducts.length > 0
                                                    ? html`
                                                        <top-selling-products-bar-chart
                                                                .topSellingProducts=${this.topSellingProducts}
                                                        ></top-selling-products-bar-chart>`
                                                    : html``}
                                        </div>
                                        <div tab="online-tab">
                                            ${this.currentTopSellingProductsTab == 1 && this.topSellingOnlineProducts && this.topSellingOnlineProducts.length > 0
                                                    ? html`
                                                        <online-top-selling-products-bar-chart
                                                                .products=${this.topSellingOnlineProducts}
                                                        ></online-top-selling-products-bar-chart>` : ''}
                                        </div>
                                        <div tab="offline-tab">
                                            ${this.currentTopSellingProductsTab == 2 && this.topSellingOfflineProducts && this.topSellingOfflineProducts.length > 0
                                                    ? html`
                                                        <offline-top-selling-products-bar-chart
                                                                .products=${this.topSellingOfflineProducts}
                                                        ></offline-top-selling-products-bar-chart>` : ''}
                                        </div>
                                    </vaadin-tabsheet>


                                </div>
                            </div>
                        </div>
                        <div class="flex p-l pt-0 gap-m">
                            <div class="flex-1 shadow-xs bg-base rounded-l card">

                                <vaadin-tabsheet theme="equal-width-tabs"
                                                 @selected-changed="${(evt: TabSheetSelectedChangedEvent) => {
                                                     this.currentTopSellingCustomersTab = evt.detail.value;
                                                 }}">

                                    <div slot="prefix" class="p-s pb-m">
                                        <h3 class="p-m pb-0 mb-0">${translate('dashboard.top-customers')}</h3>
                                        <div class="p-m pt-0">${this.startDate.length <= 0 && this.endDate.length <= 0 ?
                                                "Current month" : this.startDate.length > 0 && this.endDate.length > 0 ?
                                                        html`${translate("global.from")} <span class='text-primary font-bold'> ${DateFormatter.formatDateFromStr(this.startDate)} </span> ${translate("global.to")} <span class='text-primary font-bold'> ${DateFormatter.formatDateFromStr(this.endDate)} </span>` :
                                                        this.startDate.length <= 0 ? html`${translate("global.till")}
                                                                <span class='text-primary font-bold'> ${DateFormatter.formatDateFromStr(this.endDate)} </span>` :
                                                                this.endDate.length <= 0 ? html`${translate("global.from")}
                                                                <span class='text-primary font-bold'> ${DateFormatter.formatDateFromStr(this.startDate)} </span> ${translate("global.till")}` : ''}
                                        </div>
                                    </div>

                                    <vaadin-tabs slot="tabs">
                                        <vaadin-tab id="top-customers-tab">${translate('dashboard.top-customer')}
                                        </vaadin-tab>
                                        <vaadin-tab id="online-top-customers-tab">
                                            ${translate('dashboard.online-top-selling')}
                                        </vaadin-tab>
                                        <vaadin-tab id="offline-top-customers-tab">
                                            ${translate('dashboard.offline-top-selling')}
                                        </vaadin-tab>
                                    </vaadin-tabs>

                                    <div tab="top-customers-tab">
                                        ${this.currentTopSellingCustomersTab == 0 && this.topCustomerData && this.topCustomerData.length > 0
                                                ? html`
                                                    <top-customers-bar-chart
                                                            .topCustomers=${this.topCustomerData}></top-customers-bar-chart>`
                                                : html``}
                                    </div>
                                    <div tab="online-top-customers-tab">
                                        ${this.currentTopSellingCustomersTab == 1 && this.onlineTopCustomerData && this.onlineTopCustomerData.length > 0
                                                ? html`
                                                    <online-top-customers-bar-chart
                                                            .topCustomers=${this.onlineTopCustomerData}></online-top-customers-bar-chart>`
                                                : html``}
                                    </div>
                                    <div tab="offline-top-customers-tab">
                                        ${this.currentTopSellingCustomersTab == 2 && this.offlineTopCustomerData && this.offlineTopCustomerData.length > 0
                                                ? html`
                                                    <offline-top-customers-bar-chart
                                                            .topCustomers=${this.offlineTopCustomerData}></offline-top-customers-bar-chart>`
                                                : html``}
                                    </div>
                                </vaadin-tabsheet>


                            </div>
                        </div>
                        <div class="flex p-l pt-0 gap-m">
                            <div class="flex-1 shadow-xs bg-base rounded-l card">
                                ${this.warehouses && this.warehouses.length > 0 ? html`
                                    <low-on-stock-product-grid .warehouses="${this.warehouses}">
                                    </low-on-stock-product-grid>` : html``}
                            </div>
                        </div>
                    `}
        `;
    }

    async connectedCallback() {
        super.connectedCallback();
        this.classList.add('h-full', 'w-full', 'flex', 'flex-col', 'overflow-auto', 'relative');
        this.warehouses = await WarehouseEndpoint.getAllWarehouses();
        this.warehouseFilters = this.warehouses;
        this.loadDashboardData().then();
    }

    async loadDashboardData() {
        this.loadingData = true;

        let startDateFilter: string | undefined = undefined;
        let endDateFilter: string | undefined = undefined;
        if (this.startDate && this.startDate.length > 0) {
            startDateFilter = this.startDate + "T00:00";
        }

        if (this.endDate && this.endDate.length > 0) {
            endDateFilter = this.endDate + "T23:59:59";
        }

        let todayStart = CommonUIUtils.getTodayInStr() + "T00:00";
        let todayEnd = CommonUIUtils.getTodayInStr() + "T23:59:59";

        let yesterdayStart = CommonUIUtils.getYesterdayInStr() + "T00:00";
        let yesterdayEnd = CommonUIUtils.getYesterdayInStr() + "T23:59:59";

        this.totalRevenueToday = await DashboardEndpoint.getTotalRevenue(this.warehouseFilters, todayStart, todayEnd);
        this.totalCreditsToday = await DashboardEndpoint.getTotalCredits(this.warehouseFilters, todayStart, todayEnd);
        this.totalRefundsToday = await DashboardEndpoint.getTotalRefunds(this.warehouseFilters, todayStart, todayEnd);

        this.totalRevenueYesterday = await DashboardEndpoint.getTotalRevenue(this.warehouseFilters, yesterdayStart, yesterdayEnd);
        this.totalCreditsYesterday = await DashboardEndpoint.getTotalCredits(this.warehouseFilters, yesterdayStart, yesterdayEnd);
        this.totalRefundsYesterday = await DashboardEndpoint.getTotalRefunds(this.warehouseFilters, yesterdayStart, yesterdayEnd);

        if (this.totalRevenueYesterday > 0) {
            this.percentDifferenceRevenue = ((this.totalRevenueToday - this.totalRevenueYesterday) / this.totalRevenueYesterday) * 100;
        } else {
            this.percentDifferenceRevenue = 0;
        }

        if (this.totalCreditsYesterday > 0) {
            this.percentDifferenceCredits = ((this.totalCreditsToday - this.totalCreditsYesterday) / this.totalCreditsYesterday) * 100;
        } else {
            this.percentDifferenceRefunds = 0;
        }

        if (this.totalRefundsYesterday > 0) {
            this.percentDifferenceRefunds = ((this.totalRefundsToday - this.totalRefundsYesterday) / this.totalRefundsYesterday) * 100;
        } else {
            this.percentDifferenceRefunds = 0;
        }
        this.percentDifferenceRefunds = this.percentDifferenceRefunds ? this.percentDifferenceRefunds : 0;

        this.totalRevenue = await DashboardEndpoint.getTotalRevenue(this.warehouseFilters, startDateFilter, endDateFilter);
        this.totalCredits = await DashboardEndpoint.getTotalCredits(this.warehouseFilters, startDateFilter, endDateFilter);
        this.totalRefunds = await DashboardEndpoint.getTotalRefunds(this.warehouseFilters, startDateFilter, endDateFilter);
        this.totalOrders = await DashboardEndpoint.getTotalOrdersAndInvoices(this.warehouseFilters, startDateFilter, endDateFilter);
        this.dayWiseTransactionData = await DashboardEndpoint.getDayWiseTransactionData(this.warehouseFilters, startDateFilter, endDateFilter);
        this.warehouseWiseRevenueData = await DashboardEndpoint.getRevenueDataForWarehouses(this.warehouseFilters, startDateFilter, endDateFilter);
        this.topSellingProducts = await DashboardEndpoint.getTopSellingProductsWithLimit(10, this.warehouseFilters, startDateFilter, endDateFilter);
        this.topSellingOnlineProducts = await DashboardEndpoint.getOnlineTopSellingProductsWithLimit(10, this.warehouseFilters, startDateFilter, endDateFilter);
        this.topSellingOfflineProducts = await DashboardEndpoint.getOfflineTopSellingProductsWithLimit(10, this.warehouseFilters, startDateFilter, endDateFilter);
        this.topCustomerData = await DashboardEndpoint.getTopCustomers(this.warehouseFilters, startDateFilter, endDateFilter);
        this.onlineTopCustomerData = await DashboardEndpoint.getTopCustomersOnline(this.warehouseFilters, startDateFilter, endDateFilter);
        this.offlineTopCustomerData = await DashboardEndpoint.getTopCustomersOffline(this.warehouseFilters, startDateFilter, endDateFilter);
        this.loadingData = false;
    }


}
