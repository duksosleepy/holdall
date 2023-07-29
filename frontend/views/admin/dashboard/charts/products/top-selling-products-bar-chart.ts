import * as echarts from 'echarts';
import Product from 'Frontend/generated/com/xor/holdall/data/model/product/Product';
import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import {ChartUtils} from "Frontend/views/admin/dashboard/charts/chart-utils";

@customElement('top-selling-products-bar-chart')
export class TopSellingProductsBarChart extends AnimationBase {
    @state()
    topSellingProducts: Product[] = [];

    @state()
    chartInitialized: boolean = false;

    chart: echarts.ECharts = {} as echarts.ECharts;

    render() {
        return html`
            <div id="top-selling-products-bar-chart-graph" style="width:100%; height: 400px;"></div>`;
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
            this.loadChart();
        }

        if (this.topSellingProducts && this.topSellingProducts.length > 0) {
            this.chart.setOption(ChartUtils.generateTopSellingChartOptions(this.topSellingProducts, "all"));
        }
    }
}