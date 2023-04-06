import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import * as echarts from 'echarts';

@customElement('channel-wise-sale-chart')
export class CustomerSalesDataChart extends AnimationBase {
  @state()
  totalDealerSale = 0;

  @state()
  totalRetailerSale = 0;

  @state()
  totalEmployeeSales = 0;

  @state()
  totalOtherSales = 0;

  @state()
  totalCustomerSales = 0;

  @state()
  chartInitialized: boolean = false;

  chart: echarts.ECharts = {} as echarts.ECharts;

  showNoData: boolean = false;

  render() {
    return html`<div
      id="channel-wise-sale-chart-graph"
      class="p-l h-full"
      style="width:250px; height: 300px; margin-bottom: -40px;"
    ></div>`;
  }

  private loadChart() {
    if (!this.chartInitialized) {
      this.initChart();
      this.setChartAsLoading(true);
      this.loadChart();
    }

    if (
      this.totalDealerSale > 0 &&
      this.totalRetailerSale > 0 &&
      this.totalEmployeeSales > 0 &&
      this.totalOtherSales > 0
    ) {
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
              { value: this.totalDealerSale, name: 'Dealer' },
              { value: this.totalRetailerSale, name: 'Retailer' },
              { value: this.totalOtherSales, name: 'Other' },
              { value: this.totalEmployeeSales, name: 'Employee' },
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

    var chartDom = document.getElementById('channel-wise-sale-chart-graph') as HTMLDivElement;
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
