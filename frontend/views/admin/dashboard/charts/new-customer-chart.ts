import * as echarts from 'echarts';
import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, state} from 'lit/decorators.js';

@customElement('new-customer-chart')
export class NewCustomerChart extends AnimationBase {
  @state()
  newDealers = 0;

  @state()
  newRetailers = 0;

  @state()
  newEmployees = 0;

  @state()
  newOthers = 0;

  @state()
  chartInitialized: boolean = false;

  chart: echarts.ECharts = {} as echarts.ECharts;

  showNoData: boolean = false;

  render() {
    return html`<div
      id="new-customer-chart-graph"
      class="p-l h-full"
      style="width:550px; height: 600px; margin-bottom: -40px;"
    ></div>`;
  }

  private loadChart() {
    if (!this.chartInitialized) {
      this.initChart();
      this.setChartAsLoading(true);
      this.loadChart();
    }

    if (this.newDealers > 0 && this.newRetailers > 0 && this.newEmployees > 0 && this.newOthers > 0) {
      var option: echarts.EChartsOption = {
        grid: {
          left: 0,
          right: 0,
          bottom: 10,
          top: 10,
        },
        legend: {
          top: '0',
          left: 'center',
        },
        toolbox: {
          show: false,
        },
        tooltip: {
          trigger: 'item',
        },
        color: ['#5470c6', '#91cc75', '#fac858', '#ee6666', '#73c0de', '#3ba272', '#fc8452', '#9a60b4', '#ea7ccc'],
        series: [
          {
            top: 40,
            name: 'Sales by Role',
            type: 'pie',
            radius: ['30%', '70%'],
            avoidLabelOverlap: false,
            itemStyle: {
              borderRadius: 10,
              borderWidth: 2,
            },
            label: {
              show: false,
              position: 'center',
            },
            emphasis: {
              label: {
                show: true,
                fontSize: '20',
                fontWeight: 'bold',
                color: '#000',
                borderWidth: 0,
              },
            },
            labelLine: {
              show: false,
            },
            data: [
              { value: this.newDealers, name: 'Dealer' },
              { value: this.newRetailers, name: 'Retailer' },
              { value: this.newOthers, name: 'Other' },
              { value: this.newEmployees, name: 'Employee' },
            ],
          },
        ],
      };

      this.chart.setOption(option);
      this.setChartAsLoading(false);
    } else {
      this.showNoData = true;
    }
  }

  initChart() {
    if (this.chartInitialized) {
      return;
    }

    var chartDom = document.getElementById('new-customer-chart-graph') as HTMLDivElement;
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
