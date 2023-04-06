import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import * as echarts from 'echarts';
import {CommonUIUtils} from 'Frontend/utils/common-ui-utils';

@customElement('average-order-value-guage')
export class AverageOrderValueGuage extends AnimationBase {
  @state()
  totalStockValue: number = 0;

  @state()
  minValue: number = 0;

  @state()
  maxValue: number = 0;

  @state()
  chartInitialized: boolean = false;

  chart: echarts.ECharts = {} as echarts.ECharts;

  showNoData: boolean = false;

  render() {
    return html`<div
      id="average-order-value-guage-graph"
      style="width:300px; height: 300px;  margin-bottom: -350px;"
    ></div>`;
  }

  private loadChart() {
    if (!this.chartInitialized) {
      this.initChart();
      this.setChartAsLoading(true);
      this.loadChart();
    }

    if (this.totalStockValue > 0) {
      var option: echarts.EChartsOption = {
        grid: {
          left: 0,
          right: 0,
          bottom: 0,
          top: 0,
        },
        series: [
          {
            type: 'gauge',
            center: ['50%', '45%'],
            startAngle: 180,
            endAngle: 0,
            min: this.minValue,
            max: this.maxValue,
            splitNumber: 1,
            itemStyle: {
              color: '#91cc75',
            },
            progress: {
              show: true,
              width: 30,
            },
            pointer: {
              offsetCenter: [0, '0%'],
              icon: 'path://M2090.36389,615.30999 L2090.36389,615.30999 C2091.48372,615.30999 2092.40383,616.194028 2092.44859,617.312956 L2096.90698,728.755929 C2097.05155,732.369577 2094.2393,735.416212 2090.62566,735.56078 C2090.53845,735.564269 2090.45117,735.566014 2090.36389,735.566014 L2090.36389,735.566014 C2086.74736,735.566014 2083.81557,732.63423 2083.81557,729.017692 C2083.81557,728.930412 2083.81732,728.84314 2083.82081,728.755929 L2088.2792,617.312956 C2088.32396,616.194028 2089.24407,615.30999 2090.36389,615.30999 Z',
              length: '100%',
              itemStyle: {
                color: 'transparent',
                borderColor: '#000',
              },
            },
            axisLine: {
              lineStyle: {
                width: 30,
              },
            },
            axisTick: {
              show: false,
            },
            splitLine: {
              show: false,
            },
            axisLabel: {
              show: false,
            },
            anchor: {
              show: false,
            },
            title: {
              show: false,
            },
            detail: {
              show: false,
              valueAnimation: true,
              width: '60%',
              lineHeight: 40,
              borderRadius: 8,
              offsetCenter: [0, '-15%'],
              fontSize: 25,
              fontWeight: 'bolder',
              formatter: (value) => {
                return CommonUIUtils.formatToCurrency(value);
              },
              fontFamily: 'Lato, sans-serif',
              color: '#000',
            },
            data: [
              {
                value: this.totalStockValue,
              },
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

    var chartDom = document.getElementById('average-order-value-guage-graph') as HTMLDivElement;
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
