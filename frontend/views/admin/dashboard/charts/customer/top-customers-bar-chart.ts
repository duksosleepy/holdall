import * as echarts from 'echarts';
import TopCustomerData from 'Frontend/generated/com/xor/holdall/data/model/dashboard/TopCustomerData';
import {CommonUIUtils} from 'Frontend/utils/common-ui-utils';
import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import {ChartUtils} from "Frontend/views/admin/dashboard/charts/chart-utils";

@customElement('top-customers-bar-chart')
export class TopCustomersBarChart extends AnimationBase {
  @state()
  topCustomers: TopCustomerData[] = [];

  @state()
  chartInitialized: boolean = false;

  @state()
  mapJson: any = {};

  chart: echarts.ECharts = {} as echarts.ECharts;

  showNoData: boolean = false;

  render() {
    return html`<div id="top-customers-bar-chart-graph" style="width:100%; height: 300px;"></div>`;
  }

  private loadChart() {
    if (!this.chartInitialized) {
      this.initChart();
      this.setChartAsLoading(true);
      this.loadChart();
    }

    if (this.topCustomers && this.topCustomers.length > 0) {
      let option: echarts.EChartsOption = ChartUtils.generateTopSellingCustomersChartOptions(this.topCustomers);
      this.chart.setOption(option);
      this.setChartAsLoading(false);
    }
  }

  initChart() {
    if (this.chartInitialized) {
      return;
    }

    let chartDom = document.getElementById('top-customers-bar-chart-graph') as HTMLDivElement;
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
