import '@vaadin/grid';
import '@vaadin/grid/vaadin-grid-sort-column.js';
import '@vaadin/icon';
import '@vaadin/icons';
import '@vaadin/vaadin-lumo-styles/vaadin-iconset';
import DayWiseSalesOrdersData from 'Frontend/generated/com/xor/holdall/endpoint/dashboard/DayWiseSalesOrdersData';
import {DashboardEndpoint} from 'Frontend/generated/endpoints';
import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import * as echarts from 'echarts';
import '@vaadin/date-picker';
import {DatePickerValueChangedEvent} from '@vaadin/date-picker';
import {formatISO} from 'date-fns';

@customElement('sale-report-view')
export class Dashboard extends AnimationBase {
  @state()
  dayWiseSalesData: DayWiseSalesOrdersData[] = [];

  @state()
  private startDate = '';

  @state()
  private endDate = '';

  chart: echarts.ECharts = {} as echarts.ECharts;
  chartInitialized: boolean = false;
  showNoData: boolean = false;

  render() {
    return html`<div class="flex flex-col p-l w-full overflow-auto">
      <div class="flex gap-m mb-s">
        <h2 class="flex-1 pt-l">Sales report</h2>
        <vaadin-date-picker
          label="Start date"
          @value-changed="${(e: DatePickerValueChangedEvent) => {
            this.startDate = e.detail.value;
            this.refreshData();
          }}"
          .max="${this.endDate}"
        ></vaadin-date-picker>
        <vaadin-date-picker
          label="End date"
          @value-changed="${(e: DatePickerValueChangedEvent) => {
            this.endDate = e.detail.value;
            this.refreshData();
          }}"
          .min="${this.startDate}"
        ></vaadin-date-picker>
      </div>

      <div class="flex w-full bg-base mb-l shadow-xs flex-1">
        <div id="graph" class="w-full p-l h-full h-40vh"></div>
      </div>
      <div class="flex w-full shadow-s">
        <vaadin-grid .items="${this.dayWiseSalesData}">
          <vaadin-grid-sort-column direction="desc" path="day"></vaadin-grid-sort-column>
          <vaadin-grid-sort-column header="No of orders" path="noOfOrders" auto-width></vaadin-grid-sort-column>
          <vaadin-grid-sort-column path="customerSale"></vaadin-grid-sort-column>
          <vaadin-grid-sort-column path="companyShare"></vaadin-grid-sort-column>
        </vaadin-grid>
      </div>
    </div>`;
  }

  private loadChart() {
    if (!this.chartInitialized) {
      this.initChart();
      this.setChartAsLoading(true);
      this.loadChart();
    }

    if (this.dayWiseSalesData && this.dayWiseSalesData.length > 0) {
      var daysData: string[] = [];
      var dataCustomerShare: number[] = [];
      var dataComapnyShare: number[] = [];

      this.dayWiseSalesData.map((dayData) => {
        daysData.push(dayData.day);
        dataCustomerShare.push(dayData.customerSale);
        dataComapnyShare.push(dayData.companyShare);
      });

      var option: echarts.EChartsOption = {
        legend: {},
        toolbox: {
          show: true,
          feature: {
            magicType: { type: ['line', 'bar'] },
            restore: {},
            saveAsImage: {},
          },
        },
        title: {
          text: 'Day wise sales data',
        },
        tooltip: {
          trigger: 'axis',
        },
        xAxis: {
          type: 'category',
          data: daysData,
        },
        yAxis: {
          type: 'value',
        },
        series: [
          {
            name: 'Customer Sale',
            data: dataCustomerShare,
            type: 'line',
          },
          {
            name: 'Company Share',
            data: dataComapnyShare,
            type: 'line',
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

    var chartDom = document.getElementById('graph') as HTMLDivElement;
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

  async refreshData() {
    const date = new Date();
    var firstDay = new Date(date.getFullYear(), date.getMonth(), 1);
    var lastDay = new Date(date.getFullYear(), date.getMonth() + 1, 0);

    var startDate =
      this.startDate && this.startDate.length > 0 ? this.startDate : formatISO(firstDay, { representation: 'date' });
    var endDate =
      this.endDate && this.endDate.length > 0 ? this.endDate : formatISO(lastDay, { representation: 'date' });

    this.dayWiseSalesData = await DashboardEndpoint.getDayWiseSalesOrdersByDateRange(startDate, endDate);
    this.loadChart();
  }

  async connectedCallback() {
    super.connectedCallback();
    this.classList.add('h-full', 'w-full', 'flex');
    await this.refreshData();
  }
}
