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
import Product from 'Frontend/generated/com/xor/holdall/data/model/product/Product';
import DayWiseSalesOrdersData from 'Frontend/generated/com/xor/holdall/endpoint/dashboard/DayWiseSalesOrdersData';
import StateWiseSalesOrderData from 'Frontend/generated/com/xor/holdall/endpoint/dashboard/StateWiseSalesOrderData';
import {DashboardEndpoint, WarehouseEndpoint} from 'Frontend/generated/endpoints';
import {CommonUIUtils} from 'Frontend/utils/common-ui-utils';
import {AnimationBase} from 'Frontend/view';
import {html, render} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import './charts/average-order-value-guage';
import './charts/channel-wise-sale-chart';
import './charts/new-customer-chart';
import './charts/company-account-sales-chart';
import './charts/customer-sales-chart';
import './charts/top-selling-products-bar-chart';
import './charts/top-customers-bar-chart';
import './charts/total-stock-value-guage';
import './charts/credit-debit-area-chart';
import TopCustomerData from 'Frontend/generated/com/xor/holdall/data/model/dashboard/TopCustomerData';
import Warehouse from "Frontend/generated/com/xor/holdall/data/model/warehouse/Warehouse";
import DayWiseTransactionData from "Frontend/generated/com/xor/holdall/endpoint/dashboard/DayWiseTransactionData";

@customElement('dashboard-view')
export class Dashboard extends AnimationBase {
    @state()
    loadingData = false;

    warehouses: Warehouse[] = [];

    totalRevenue = 0;
    totalCredits = 0;
    totalRefunds = 0;
    dayWiseTransactionData: DayWiseTransactionData[] = [];

    totalStockValue = 0;
    totalOrders = 0;
    totalCustomers = 0;
    totalNewCustomers = 0;
    topCustomerData: TopCustomerData[] = [];
    topSellingProducts: Product[] = [];
    stateWiseSalesOrders: StateWiseSalesOrderData[] = [];
    dayWiseSalesData: DayWiseSalesOrdersData[] = [];
    dayWiseSalesDataLastMonth: DayWiseSalesOrdersData[] = [];
    totalCustomerSales: number = 0;
    totalCustomerSalesTillDate: number = 0;

    @state()
    private startDate: string | undefined = undefined;
    @state()
    private endDate: string | undefined = undefined;

    render() {
        if (this.loadingData) {
            return html`
                <div class="xorapp-page-loading-indicator"></div>`;
        }

        return html`
            <div class="cards p-l gap-m">
                <div class="flex flex-col gap-m">
                    <div class="flex-1 shadow-xs p-m bg-base rounded-l card">
                        <h3 class="m-0 card-head">Total Revenue</h3>
                        <div class="flex-1 flex">
                            <div class="p-s">
                                <h3 class="m-0 amount">
                                    ${CommonUIUtils.formatToCurrencyStandard(this.totalRevenue)}</h3>
                                <span>Total revenue current month</span>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="flex flex-col gap-m">
                    <div class="flex-1 shadow-xs p-m bg-base rounded-l card">
                        <h3 class="m-0 card-head">Total Amount Collected</h3>
                        <div class="flex-1 flex">
                            <div class="p-s">
                                <h3 class="m-0 amount">
                                    ${CommonUIUtils.formatToCurrencyStandard(this.totalCredits)}</h3>
                                <span>Current month</span>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="flex flex-col gap-m">
                    <div class="flex-1 shadow-xs p-m bg-base rounded-l card">
                        <h3 class="m-0 card-head">Total Refunds</h3>
                        <div class="flex-1 flex">
                            <div class="p-s">
                                <h3 class="m-0 amount">
                                    ${CommonUIUtils.formatToCurrencyStandard(this.totalRefunds)}</h3>
                                <span>Current month</span>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="flex flex-col gap-m">
                    <div class="flex-1 shadow-xs p-m bg-base rounded-l card">
                        <h3 class="m-0 card-head">Total Orders</h3>
                        <div class="flex-1 flex">
                            <div class="p-s">
                                <h3 class="m-0 amount">
                                    ${this.totalOrders}</h3>
                                <span>Current month</span>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
            
            <div class="flex p-l pt-0">
                <div class="flex-1 shadow-xs bg-base rounded-l card">
                    <div class="p-s pb-s">
                        <h3 class="p-m pb-0 mb-0">Monthly Sales / Refunds</h3>
                        <span class="p-m pt-0">Current month</span>
                    </div>
                    ${this.dayWiseTransactionData && this.dayWiseTransactionData.length > 0
                            ? html`
                                <credit-debit-area-chart-component
                                        .dayWiseTransactionData=${this.dayWiseTransactionData}></credit-debit-area-chart-component>`
                            : html``}
                </div>
            </div>
            

            <div class="cards-2 p-l pt-0 gap-m">
                <div class="flex-1 shadow-xs bg-base rounded-l card">
                    <div class="p-s pb-xl">
                        <h3 class="p-m pb-0 mb-0">Top Customers</h3>
                        <span class="p-m pt-0">this month</span>
                    </div>
                    ${this.topCustomerData && this.topCustomerData.length > 0
                            ? html`
                                <top-customers-bar-chart
                                        .topCustomers=${this.topCustomerData}></top-customers-bar-chart>`
                            : html`
                                <top-customers-bar-chart></top-customers-bar-chart>`}
                </div>
                <div class="flex-1 shadow-xs bg-base rounded-l card p-m">
                    <h3 class="m-0 card-head">New Customers</h3>
                    <div class="flex-1 flex">
                        <div class="">
                            <h3 class="m-0 amount">${this.totalNewCustomers}</h3>
                            <span>New registrations this month</span>
                        </div>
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
                                ? html`
                                    <top-selling-products-bar-chart
                                            .topSellingProducts=${this.topSellingProducts}
                                    ></top-selling-products-bar-chart>`
                                : html`
                                    <top-selling-products-bar-chart></top-selling-products-bar-chart>`}
                    </div>
                </div>
            </div>
            <!--<div class="flex p-l pt-0 gap-m">
                <div class="flex-1 flex gap-m">
                    <div class="flex-1 flex flex-row shadow-xs bg-base rounded-l card">
                        <div class="flex-1">
                            <div class="p-s pb-xl">
                                <h3 class="p-m pb-0 mb-0">Customer Sales by State</h3>
                                <span class="p-m pt-0">This month</span>
                            </div>
                            ${this.stateWiseSalesOrders && this.stateWiseSalesOrders.length > 0
                    ? html`
                        <state-wise-sales-chart
                                .stateWiseData=${this.stateWiseSalesOrders}></state-wise-sales-chart>`
                    : html`
                        <state-wise-sales-chart></state-wise-sales-chart>`}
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
                    ? html`
                        <state-wise-bar-sales-chart
                                .stateWiseData=${this.stateWiseSalesOrders}
                        ></state-wise-bar-sales-chart>`
                    : html`
                        <state-wise-bar-sales-chart></state-wise-bar-sales-chart>`}
                        </div>
                    </div>
                </div>
            </div>-->
        `;
    }

    async connectedCallback() {
        super.connectedCallback();
        this.loadingData = true;
        this.classList.add('h-full', 'w-full', 'flex', 'flex-col', 'overflow-auto');
        this.warehouses = await WarehouseEndpoint.getAllWarehouses();

        this.totalRevenue = await DashboardEndpoint.getTotalRevenue(this.warehouses, undefined, undefined);
        this.totalCredits = await DashboardEndpoint.getTotalCredits(this.warehouses, undefined, undefined);
        this.totalRefunds = await DashboardEndpoint.getTotalRefunds(this.warehouses, undefined, undefined);
        this.totalOrders = await DashboardEndpoint.getTotalOrdersAndInvoices(this.warehouses, undefined, undefined);
        this.dayWiseTransactionData = await DashboardEndpoint.getDayWiseTransactionData(this.warehouses, undefined, undefined);

        this.totalCustomerSales = await DashboardEndpoint.getTotalSalesCurrentMonthCustomersD(this.warehouses);
        this.totalCustomerSalesTillDate = await DashboardEndpoint.getCustomersTotalSalesTillDate(this.warehouses);
        this.totalStockValue = await DashboardEndpoint.getTotalStockValueD(this.warehouses);
        this.topSellingProducts = await DashboardEndpoint.getTopSellingProductsWithLimit(15);
        this.dayWiseSalesData = await DashboardEndpoint.getDayWiseSalesOrders(this.warehouses);
        this.dayWiseSalesDataLastMonth = await DashboardEndpoint.getDayWiseSalesOrdersLastMonth(this.warehouses);
        this.totalCustomers = await DashboardEndpoint.getTotalCustomers();
        this.totalNewCustomers = await DashboardEndpoint.getTotalNewCustomersCurrentMonthByRole();
        this.topCustomerData = await DashboardEndpoint.getTopCustomersForCurrentMonth(this.warehouses);
        this.loadStateData();
        this.loadingData = false;
    }

    async loadStateData() {
        this.stateWiseSalesOrders = [];
        // this.stateWiseSalesOrders = await DashboardEndpoint.getStateWiseSalesOrders(this.startDate, this.endDate, this.warehouses);
    }

    private stockValueRenderer = (root: HTMLElement, _: HTMLElement, model: GridItemModel<Product>) => {
        const product = model.item;
        render(html` <span>${product.price.price * product.soldTill}</span> `, root);
    };
}
