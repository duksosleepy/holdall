import * as echarts from 'echarts';
import DayWiseSalesOrdersData from 'Frontend/generated/com/xor/holdall/endpoint/dashboard/DayWiseSalesOrdersData';
import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, state} from 'lit/decorators.js';

@customElement('company-account-sales-chart')
export class CompanyAccountSalesDataChart extends AnimationBase {
  @state()
  dayWiseSalesData: DayWiseSalesOrdersData[] = [];

  @state()
  dayWiseSalesDataLastMonth: DayWiseSalesOrdersData[] = [];

  @state()
  chartInitialized: boolean = false;

  chart: echarts.ECharts = {} as echarts.ECharts;

  showNoData: boolean = false;

  render() {
    return html`<div id="customer-sale-graph" class="p-l graph-height"></div>`;
  }

  private loadChart() {
    if (!this.chartInitialized) {
      this.initChart();
      this.setChartAsLoading(true);
      this.loadChart();
    }

    if (
      this.dayWiseSalesData &&
      this.dayWiseSalesData.length > 0 &&
      this.dayWiseSalesDataLastMonth &&
      this.dayWiseSalesDataLastMonth.length > 0
    ) {
      var daysData: string[] = [];
      var dataCompanyAccountShare: number[] = [];
      var dataCompanyAccountShareLastMonth: number[] = [];

      this.dayWiseSalesData.map((dayData) => {
        daysData.push(dayData.day);
        dataCompanyAccountShare.push(dayData.companyAccountSale);
      });

      this.dayWiseSalesDataLastMonth.map((dayData) => {
        dataCompanyAccountShareLastMonth.push(dayData.companyAccountSale);
      });

      var option: echarts.EChartsOption = {
        grid: {
          left: 0,
          right: 0,
          bottom: 10,
          top: 10,
        },
        toolbox: {
          show: true,
        },
        tooltip: {
          trigger: 'axis',
        },
        xAxis: {
          show: false,
          type: 'category',
          data: daysData,
          axisLabel: {
            show: false,
            margin: 0,
          },
        },
        yAxis: {
          type: 'value',
          axisLabel: {
            inside: true,
            margin: 0,
          },
          splitNumber: 4,
        },
        color: ['#91cc75', '#879ad7'],
        series: [
          {
            name: 'This Month',
            data: dataCompanyAccountShare,
            type: 'line',
            lineStyle: {
              width: 3,
            },
          },
          {
            name: 'Last Month',
            data: dataCompanyAccountShareLastMonth,
            type: 'line',
            lineStyle: {
              width: 1.7,
            },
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

    var chartDom = document.getElementById('customer-sale-graph') as HTMLDivElement;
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
