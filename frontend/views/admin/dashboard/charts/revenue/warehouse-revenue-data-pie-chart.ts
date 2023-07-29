import * as echarts from 'echarts';
import {CommonUIUtils} from 'Frontend/utils/common-ui-utils';
import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import WarehouseRevenueData from "Frontend/generated/com/xor/holdall/endpoint/dashboard/WarehouseRevenueData";

@customElement('warehouse-revenue-data-pie-chart')
export class CreditDebitAreaChart extends AnimationBase {

    @state()
    warehouseRevenueData: WarehouseRevenueData[] = [];

    @state()
    chartInitialized: boolean = false;

    chart: echarts.ECharts = {} as echarts.ECharts;

    render() {
        return html`
            <div id="warehouse-revenue-data-pie-chart-container" style="width:100%; height: 350px;"></div>`;
    }

    initChart() {
        if (this.chartInitialized) {
            return;
        }

        let chartDom = document.getElementById('warehouse-revenue-data-pie-chart-container') as HTMLDivElement;
        if (chartDom) {
            this.chart = echarts.init(chartDom);
            this.chartInitialized = true;
        }
    }


    private loadChart() {
        if (!this.chartInitialized) {
            this.initChart();
            this.setChartAsLoading(true);
            this.loadChart();
        }

        if (this.warehouseRevenueData && this.warehouseRevenueData.length > 0) {
            let legendData: string[] = [];
            let warehouseTotalRevenueSeriesData: {
                value: number,
                name: string,
                totalOrders: number,
                totalInvoices: number
            } [] = [];
            let warehouseOnlineOfflineRevenueSeriesData: {
                value: number,
                name: string,
                totalOrdersOrInvoices: number,
                totalText: string
            } [] = [];
            this.warehouseRevenueData.map((data) => {
                if (data.totalRevenue <= 0) {
                    return;
                }

                legendData.push(data.warehouse.name);
                legendData.push("Online " + data.warehouse.name);
                legendData.push("Offline " + data.warehouse.name);
                warehouseTotalRevenueSeriesData.push({
                    value: data.totalRevenue,
                    name: data.warehouse.name,
                    totalInvoices: data.totalInvoicesOffline,
                    totalOrders: data.totalOrdersOnline
                });

                warehouseOnlineOfflineRevenueSeriesData.push({
                    value: data.onlineRevenue,
                    name: "Online Sales " + data.warehouse.name,
                    totalOrdersOrInvoices: data.totalOrdersOnline,
                    totalText: "No of Orders: "
                });
                warehouseOnlineOfflineRevenueSeriesData.push({
                    value: data.offlineRevenue,
                    name: "Offline Sales " + data.warehouse.name,
                    totalOrdersOrInvoices: data.totalInvoicesOffline,
                    totalText: "No of Invoices: "
                });

            });

            let option: echarts.EChartsOption = {
                tooltip: {
                    trigger: 'item',
                    formatter: (params: any) => {
                        let tooltipText =
                            params.data.name + "<br/> " +
                            CommonUIUtils.formatToCurrencyStandard(params.data.value) + " (" + params.percent + "%)";

                        if (params.data.totalInvoices || params.data.totalOrders) {
                            tooltipText += "<br/> No of orders: " + params.data.totalOrders;
                            tooltipText += "<br/> No of Invoices: " + params.data.totalInvoices;
                        } else if (params.data.totalText) {
                            tooltipText += "<br/>" + params.data.totalText + params.data.totalOrdersOrInvoices;
                        }

                        return tooltipText;
                    }
                },
                legend: {
                    data: legendData,
                    selectedMode: false,
                },
                series: [
                    {
                        name: 'Warehouse Revenue',
                        type: 'pie',
                        selectedMode: 'single',
                        radius: [0, '30%'],
                        label: {
                            show: false
                        },
                        labelLine: {
                            show: false
                        },
                        data: warehouseTotalRevenueSeriesData
                    },
                    {
                        name: 'Warehouse Revenue',
                        type: 'pie',
                        radius: ['45%', '80%'],
                        labelLine: {
                            length: 30
                        },
                        label: {
                            show: false,
                        },
                        data: warehouseOnlineOfflineRevenueSeriesData
                    }
                ]
            };

            this.chart.setOption(option);
            this.setChartAsLoading(false);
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

    protected firstUpdated() {
        this.loadChart();
    }

    async connectedCallback() {
        super.connectedCallback();
        this.classList.add('w-full');
    }
}
