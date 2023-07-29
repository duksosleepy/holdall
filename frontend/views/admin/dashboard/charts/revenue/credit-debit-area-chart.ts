import * as echarts from 'echarts';
import {CommonUIUtils} from 'Frontend/utils/common-ui-utils';
import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import DayWiseTransactionData from "Frontend/generated/com/xor/holdall/endpoint/dashboard/DayWiseTransactionData";
import {getDate} from "date-fns";
import {DateFormatter} from "Frontend/utils/date-formatter";

@customElement('credit-debit-area-chart-component')
export class CreditDebitAreaChart extends AnimationBase {
    @state()
    dayWiseTransactionData: DayWiseTransactionData[] = [];

    @state()
    chartInitialized: boolean = false;

    @state()
    mapJson: any = {};

    chart: echarts.ECharts = {} as echarts.ECharts;

    showNoData: boolean = false;

    render() {
        return html`
            <div id="credit-debit-area-chart" style="width:100%; height: 300px;"></div>`;
    }

    private loadChart() {
        if (!this.chartInitialized) {
            this.initChart();
            this.setChartAsLoading(true);
            this.loadChart();
        }

        if (this.dayWiseTransactionData && this.dayWiseTransactionData.length > 0) {
            let daysData: string[] = [];
            let creditSeries: number[] = [];
            let debitSeries: number[] = [];
            this.dayWiseTransactionData.map((data) => {
                daysData.push(DateFormatter.formatDateFromStr(data.day));
                creditSeries.push(data.totalCredit);
                debitSeries.push(data.totalDebit);
            });

            let option: echarts.EChartsOption = {
                grid: {
                    left: '5%',
                    right: '2%',
                    bottom: '1%',
                    containLabel: true
                },
                toolbox: {
                    feature: {
                        saveAsImage: {}
                    }
                },
                tooltip: {
                    trigger: 'axis',
                    formatter: (params: any) => {
                        return params[0].seriesName + ": " + CommonUIUtils.formatToCurrencyStandard(params[0].value)
                            + "<br/>" + params[1].seriesName + ": " + CommonUIUtils.formatToCurrencyStandard(params[1].value)
                            + "<br/> Date: " + params[0].axisValue;
                    }
                },
                legend: {
                    data: ['Total Amount Collected', 'Total Amount Refunded']
                },
                xAxis: {
                    type: 'category',
                    data: daysData,
                },
                yAxis: {
                    type: 'value',
                    axisLabel: {
                        inside: true,
                        margin: 0,
                    },
                    splitNumber: 4,
                },
                color: ['#91cc75', '#F72B5A'],
                series: [
                    {
                        name: 'Total Amount Collected',
                        data: creditSeries,
                        type: 'line',
                        smooth: true,
                        areaStyle: {},
                        lineStyle: {
                            width: 3,
                        },
                    },
                    {
                        name: 'Total Amount Refunded',
                        data: debitSeries,
                        type: 'line',
                        smooth: true,
                        areaStyle: {},
                        lineStyle: {
                            width: 1.7,
                        },
                    },
                ],
            };

            this.chart.setOption(option);
            this.setChartAsLoading(false);
        }
    }

    initChart() {
        if (this.chartInitialized) {
            return;
        }

        let chartDom = document.getElementById('credit-debit-area-chart') as HTMLDivElement;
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

    protected firstUpdated() {
        this.loadChart();
    }

    async connectedCallback() {
        super.connectedCallback();
        this.classList.add('w-full');
    }
}
