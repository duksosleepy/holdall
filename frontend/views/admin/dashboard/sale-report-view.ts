import '@vaadin/grid';
import '@vaadin/grid/vaadin-grid-sort-column.js';
import '@vaadin/icon';
import '@vaadin/icons';
import '@vaadin/vaadin-lumo-styles/vaadin-iconset';
import {DashboardEndpoint} from 'Frontend/generated/endpoints';
import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import * as echarts from 'echarts';
import '@vaadin/date-picker';
import {DatePickerValueChangedEvent} from '@vaadin/date-picker';
import {formatISO} from 'date-fns';
import {DateFormatter} from 'Frontend/utils/date-formatter';
import {CommonUIUtils} from 'Frontend/utils/common-ui-utils';
import DayWiseSalesOrdersData from "Frontend/generated/com/xor/holdall/endpoint/dashboard/DayWiseSalesOrdersData";

@customElement('sale-report-view')
export class Dashboard extends AnimationBase {
    @state()
    dayWiseSalesData: DayWiseSalesOrdersData[] = [];
    chart: echarts.ECharts = {} as echarts.ECharts;
    chartInitialized: boolean = false;
    showNoData: boolean = false;
    @state()
    private startDate = '';
    @state()
    private endDate = '';
    @state()
    private filterStartDate = '';
    @state()
    private filterEndDate = '';
    @state()
    private totalCustomerSale: number | undefined = undefined;
    @state()
    private totalDiscount: number | undefined = undefined;

    render() {
        return html`
            <div class="flex flex-col w-full overflow-auto pt-0 gap-m">
                <div class="flex flex-col gap-m p-m px-l bg-base shadow-s ">
                    <div class="flex justify-between items-center">
                        <h2 class="m-0">Sales report</h2>
                        <div class="flex gap-m">
                            <vaadin-date-picker
                                    placeholder="Select filter start date"
                                    @value-changed="${(e: DatePickerValueChangedEvent) => {
                                        this.startDate = e.detail.value;
                                        this.refreshData();
                                    }}"
                                    .max="${this.endDate}"
                            ></vaadin-date-picker>
                            <vaadin-date-picker
                                    placeholder="Select filter end date"
                                    @value-changed="${(e: DatePickerValueChangedEvent) => {
                                        this.endDate = e.detail.value;
                                        this.refreshData();
                                    }}"
                                    .min="${this.startDate}"
                            ></vaadin-date-picker>
                        </div>
                    </div>
                    <div class="flex justify-between items-center">
                        ${this.filterStartDate &&
                        this.filterStartDate.length > 0 &&
                        this.filterEndDate &&
                        this.filterEndDate.length > 0
                                ? html`
                                    <div class="flex flex-col bg-contrast-10 p-s px-m rounded-m border border-contrast-30">
                                        <h4 class="mb-0">Showing results for:</h4>
                                        <span
                                        >Start date: ${DateFormatter.formatDateFromStr(this.filterStartDate)} End date:
                  ${DateFormatter.formatDateFromStr(this.filterEndDate)}</span
                                        >
                                    </div>`
                                : html``}
                        ${this.totalCustomerSale && this.totalDiscount
                                ? html`
                                    <div class="flex flex-col bg-primary-10 p-s px-m rounded-m border border-primary-50">
                                        <h4>Customer Share:
                                            ${CommonUIUtils.formatToCurrency(this.totalCustomerSale, 2)}</h4>
                                        <h4 class="mb-0">Total Discount:
                                            ${CommonUIUtils.formatToCurrency(this.totalDiscount, 2)}</h4>
                                    </div>`
                                : html``}
                    </div>
                </div>

                <div class="flex bg-base shadow-xs flex-1 p-m mx-m">
                    <div id="graph" class="w-full p-l h-full h-40vh"></div>
                </div>
                <div class="flex shadow-s p-m bg-base mx-m">
                    <vaadin-grid .items="${this.dayWiseSalesData}">
                        <vaadin-grid-sort-column direction="desc" path="day"></vaadin-grid-sort-column>
                        <vaadin-grid-sort-column header="No of orders" path="noOfOrders"
                                                 auto-width></vaadin-grid-sort-column>
                        <vaadin-grid-sort-column path="customerSale"></vaadin-grid-sort-column>
                        <vaadin-grid-sort-column path="companyShare" header="Total Discount"></vaadin-grid-sort-column>
                    </vaadin-grid>
                </div>
            </div>`;
    }

    initChart() {
        if (this.chartInitialized) {
            return;
        }

        var chartDom = document.getElementById('graph') as HTMLDivElement;
        if (chartDom) {
            this.chart = echarts.init(chartDom);
            this.chartInitialized = true;
        }
    }

    setChartAsLoading(loading: boolean) {
        if (!this.chartInitialized) {
            return;
        }
        if (loading) {
            this.chart.showLoading();
        } else {
            this.chart.hideLoading();
        }
    }

    async refreshData() {
        const date = new Date();
        var firstDay = new Date(date.getFullYear(), date.getMonth(), 1);
        var lastDay = new Date(date.getFullYear(), date.getMonth() + 1, 0);

        var startDate =
            this.startDate && this.startDate.length > 0 ? this.startDate : formatISO(firstDay, {representation: 'date'});
        var endDate =
            this.endDate && this.endDate.length > 0 ? this.endDate : formatISO(lastDay, {representation: 'date'});

        this.filterStartDate = startDate;
        this.filterEndDate = endDate;

        this.dayWiseSalesData = await DashboardEndpoint.getDayWiseSalesOrdersByDateRange(startDate, endDate, []);
        if (this.dayWiseSalesData) {
            this.totalCustomerSale = 0;
            this.totalDiscount = 0;
            for (let index = 0; index < this.dayWiseSalesData.length; index++) {
                const data = this.dayWiseSalesData[index];
                this.totalCustomerSale += CommonUIUtils.roundUpTwoDecimals(data.customerSale);
                this.totalDiscount += CommonUIUtils.roundUpTwoDecimals(data.companyShare);
            }
        }
        this.loadChart();
    }

    async connectedCallback() {
        super.connectedCallback();
        this.classList.add('h-full', 'w-full', 'flex');
        await this.refreshData();
    }

    private loadChart() {
        if (!this.chartInitialized) {
            this.initChart();
            this.setChartAsLoading(true);
            this.loadChart();
        }

        if (this.dayWiseSalesData && this.dayWiseSalesData.length > 0) {
            var daysData: string[] = [];
            var dataCustomerShare: number[] = [];
            var dataDiscountData: number[] = [];

            this.dayWiseSalesData.map((dayData) => {
                daysData.push(dayData.day);
                dataCustomerShare.push(dayData.customerSale);
                dataDiscountData.push(dayData.companyShare);
            });

            var option: echarts.EChartsOption = {
                legend: {},
                toolbox: {
                    show: true,
                    feature: {
                        magicType: {type: ['line', 'bar']},
                        restore: {},
                        saveAsImage: {},
                    },
                },
                title: {
                    text: 'Day wise sales data',
                },
                tooltip: {
                    trigger: 'axis',
                },
                xAxis: {
                    type: 'category',
                    data: daysData,
                },
                yAxis: {
                    type: 'value',
                },
                series: [
                    {
                        name: 'Customer Share',
                        data: dataCustomerShare,
                        type: 'line',
                    },
                    {
                        name: 'Total Discount',
                        data: dataDiscountData,
                        type: 'line',
                    },
                ],
            };

            this.chart.setOption(option);
            this.setChartAsLoading(false);
        } else {
            this.showNoData = true;
        }
    }
}
