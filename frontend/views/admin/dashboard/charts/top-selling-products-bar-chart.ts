import * as echarts from 'echarts';
import Product from 'Frontend/generated/com/xor/holdall/data/model/product/Product';
import {CommonUIUtils} from 'Frontend/utils/common-ui-utils';
import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, state} from 'lit/decorators.js';

@customElement('top-selling-products-bar-chart')
export class StateWiseSalesBarChart extends AnimationBase {
    @state()
    topSellingProducts: Product[] = [];

    @state()
    chartInitialized: boolean = false;

    @state()
    mapJson: any = {};

    chart: echarts.ECharts = {} as echarts.ECharts;

    showNoData: boolean = false;

    render() {
        return html`
            <div id="top-selling-products-bar-chart-graph" style="width:100%; height: 600px;"></div>`;
    }

    initChart() {
        if (this.chartInitialized) {
            return;
        }

        let chartDom = document.getElementById('top-selling-products-bar-chart-graph') as HTMLDivElement;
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

        if (this.topSellingProducts && this.topSellingProducts.length > 0) {
            let source: any[] = [];
            this.topSellingProducts.map((product) => {
                source.push([product.name, product.soldTill * product.price.price]);
            });

            let option: echarts.EChartsOption = {
                grid: {
                    left: 100,
                    right: 50,
                    bottom: 200,
                    top: 10,
                },
                tooltip: {
                    trigger: 'axis',
                    axisPointer: {
                        type: 'shadow',
                    },
                    formatter: (value: any) => {
                        return value[0].axisValue + ': ' + CommonUIUtils.formatToCurrency(value[0].value[1]);
                    },
                },
                dataset: [
                    {
                        dimensions: ['name', 'value'],
                        source: source,
                    },
                    {
                        transform: {
                            type: 'sort',
                            config: {dimension: 'value', order: 'desc'},
                        },
                    },
                ],

                xAxis: {
                    type: 'category',
                    axisLabel: {interval: 0, rotate: 30},
                },
                yAxis: {},
                series: [
                    {
                        type: 'bar',
                        showBackground: false,
                        encode: {x: 'name', y: 'value'},
                        datasetIndex: 1,
                        barWidth: 40,
                    },
                ],
            };

            this.chart.setOption(option);
            this.setChartAsLoading(false);
        }
    }
}