import * as echarts from 'echarts';
import TopCustomerData from 'Frontend/generated/com/xor/holdall/data/model/dashboard/TopCustomerData';
import {CommonUIUtils} from 'Frontend/utils/common-ui-utils';
import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, state} from 'lit/decorators.js';

@customElement('top-customers-bar-chart')
export class StateWiseSalesBarChart extends AnimationBase {
  @state()
  topCustomers: TopCustomerData[] = [];

  @state()
  chartInitialized: boolean = false;

  @state()
  mapJson: any = {};

  chart: echarts.ECharts = {} as echarts.ECharts;

  showNoData: boolean = false;

  render() {
    return html`<div id="top-customers-bar-chart-graph" style="width:100%; height: 600px;"></div>`;
  }

  private loadChart() {
    if (!this.chartInitialized) {
      this.initChart();
      this.setChartAsLoading(true);
      this.loadChart();
    }

    if (this.topCustomers && this.topCustomers.length > 0) {
      var source: any[] = [];
      this.topCustomers.map((data) => {
        source.push([data.customer!.firstName + ' ' + data.customer!.lastName, data.total!]);
      });

      var option: echarts.EChartsOption = {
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
              config: { dimension: 'value', order: 'desc' },
            },
          },
        ],

        xAxis: {
          type: 'category',
          axisLabel: { interval: 0, rotate: 30 },
        },
        yAxis: {},
        series: [
          {
            type: 'bar',
            showBackground: false,
            encode: { x: 'name', y: 'value' },
            datasetIndex: 1,
            barWidth: 40,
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

    var chartDom = document.getElementById('top-customers-bar-chart-graph') as HTMLDivElement;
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
