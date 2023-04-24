import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import * as echarts from 'echarts';
import {CommonUIUtils} from 'Frontend/utils/common-ui-utils';
import * as indiaJSON from './map_data/india_state_geo.json';
import StateWiseSalesOrderData from 'Frontend/generated/com/xor/holdall/endpoint/dashboard/StateWiseSalesOrderData';

@customElement('state-wise-bar-sales-chart')
export class StateWiseSalesBarChart extends AnimationBase {
    @state()
    stateWiseData: StateWiseSalesOrderData[] = [];

    @state()
    chartInitialized: boolean = false;

    @state()
    mapJson: any = {};

    chart: echarts.ECharts = {} as echarts.ECharts;

    showNoData: boolean = false;

    render() {
        return html`
            <div id="state-wise-bar-sales-chart-graph" style="width:100%; height: 600px;"></div>`;
    }

    initChart() {
        if (this.chartInitialized) {
            return;
        }

        var chartDom = document.getElementById('state-wise-bar-sales-chart-graph') as HTMLDivElement;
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

    async connectedCallback() {
        super.connectedCallback();
        this.classList.add('w-full');
        this.mapJson = indiaJSON;
    }

    protected firstUpdated() {
        this.loadChart();
    }

    private loadChart() {
        if (!this.chartInitialized) {
            this.initChart();
            this.setChartAsLoading(true);
            this.loadChart();
        }

        if (this.stateWiseData && this.stateWiseData.length > 0) {
            var mapData: number[] = [];
            let dataAxis: string[] = [];

            this.stateWiseData.map((data) => {
                mapData.push(data.totoalValue);
                dataAxis.push(data.ward.wardName!);
            });

            mapData = mapData.reverse();
            dataAxis = dataAxis.reverse();

            // for (let i = this.stateWiseData.length - 1; i >= 0; i--) {
            //   mapData.push(this.stateWiseData[i].totoalValue);
            //   dataAxis.push(CommonUIUtils.stateToShortCode(this.stateWiseData[i].state));
            // }

            var option: echarts.EChartsOption = {
                grid: {
                    left: 100,
                    right: 50,
                    bottom: 50,
                    top: 100,
                },
                tooltip: {
                    trigger: 'axis',
                    axisPointer: {
                        type: 'shadow',
                    },
                    formatter: (value: any) => {
                        return (
                            CommonUIUtils.shortCodeToFullCountry(value[0].axisValue) +
                            ': ' +
                            CommonUIUtils.formatToCurrency(value[0].value)
                        );
                    },
                },
                title: {
                    show: false,
                },
                xAxis: {
                    axisLabel: {
                        inside: false,
                        color: '#fff',
                    },
                    axisTick: {
                        show: false,
                    },
                    axisLine: {
                        show: false,
                    },
                    z: 10,
                },
                yAxis: {
                    data: dataAxis,
                    axisLine: {
                        show: false,
                    },
                    axisTick: {
                        show: false,
                    },
                    axisLabel: {
                        color: '#999',
                    },
                },
                series: [
                    {
                        type: 'bar',
                        showBackground: false,
                        itemStyle: {
                            color: '#C21E25',
                        },
                        emphasis: {
                            itemStyle: {
                                color: '#C21E25',
                            },
                        },
                        data: mapData,
                    },
                ],
            };

            this.chart.setOption(option);
            this.setChartAsLoading(false);
        }
    }
}
