import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import * as echarts from 'echarts';
import {CommonUIUtils} from 'Frontend/utils/common-ui-utils';
import * as indiaJSON from './map_data/india_state_geo.json';
import StateWiseSalesOrderData from 'Frontend/generated/com/xor/holdall/endpoint/dashboard/StateWiseSalesOrderData';

@customElement('state-wise-sales-chart')
export class StateWiseSalesChart extends AnimationBase {
    @state()
    stateWiseData: StateWiseSalesOrderData[] = [];

    @state()
    chartInitialized: boolean = false;

    @state()
    mapJson: any = {};

    chart: echarts.ECharts = {} as echarts.ECharts;

    showNoData: boolean = false;

    barChartOption: echarts.EChartsOption = {};

    mapOption: echarts.EChartsOption = {};

    render() {
        return html`
            <div id="state-wise-sales-chart-graph" style="max-width:100%; height: 600px;"></div>`;
    }

    initChart() {
        if (this.chartInitialized) {
            return;
        }

        var chartDom = document.getElementById('state-wise-sales-chart-graph') as HTMLDivElement;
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
            var maxValue = 0;
            var mapData: { name: string; value: number }[] = [];
            this.stateWiseData.map((data) => {
                maxValue = data.totoalValue > maxValue ? data.totoalValue : maxValue;
                mapData.push({name: data.ward.wardName!, value: data.totoalValue});
            });

            echarts.registerMap('INDIA', this.mapJson, {});
            this.mapOption = {
                title: {
                    show: false,
                },
                tooltip: {
                    trigger: 'item',
                    showDelay: 0,
                    transitionDuration: 0.2,
                    formatter: (value: any) => {
                        if (!value.name) {
                            return '-';
                        }

                        return value.name + ': ' + CommonUIUtils.formatToCurrency(value.value);
                    },
                },
                visualMap: {
                    left: 'right',
                    min: 0,
                    max: maxValue,
                    inRange: {
                        color: [
                            '#FFFFFF',
                            '#FFCCCC',
                            '#FF9999',
                            '#E28789',
                            '#FF6666',
                            '#FF3333',
                            '#FF0000',
                            '#CC0000',
                            '#990000',
                            '#800000',
                            '#4D0000',
                        ],
                    },
                    text: ['High', 'Low'],
                    calculable: true,
                },
                toolbox: {
                    show: false,
                },
                series: [
                    {
                        name: 'State wise sales',
                        id: 'salesValue',
                        type: 'map',
                        roam: true,
                        map: 'INDIA',
                        emphasis: {
                            label: {
                                show: true,
                            },
                        },
                        data: mapData,
                    },
                ],
            };

            this.barChartOption = {
                xAxis: {
                    type: 'value',
                },
                yAxis: {
                    type: 'category',
                    axisLabel: {
                        rotate: 30,
                    },
                    data: mapData.map(function (item) {
                        return item.name;
                    }),
                },
                animationDurationUpdate: 1000,
                series: {
                    type: 'bar',
                    id: 'salesValue',
                    data: mapData.map(function (item) {
                        return item.value;
                    }),
                    universalTransition: true,
                },
            };

            this.chart.setOption(this.mapOption);
            this.setChartAsLoading(false);
        }
    }
}

//            color: ['#ECAEAF', '#E28789', '#D96462', '#D55152', '#CA2C2A', '#C21E25'],
