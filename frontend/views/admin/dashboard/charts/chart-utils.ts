import TopSellingProductChartData from "Frontend/views/admin/dashboard/charts/products/TopSellingProductChartData";
import Product from "Frontend/generated/com/xor/holdall/data/model/product/Product";
import * as echarts from "echarts";
import {CommonUIUtils} from "Frontend/utils/common-ui-utils";
import TopCustomerData from "Frontend/generated/com/xor/holdall/data/model/dashboard/TopCustomerData";

export class ChartUtils {
    public static LABEL_OFFSET = 250000;
    public static LABEL_OFFSET_CUSTOMER = 550000;

    public static generateTopSellingChartData(products: Product[], dataType: "all" | "online" | "offline" = "all"): TopSellingProductChartData {
        let seriesData: any[] = [];
        let maxValue = 0;
        let labelMaxLength = 0;
        products.forEach(product => {
            let totalSold = dataType === "all" ? product.totalSold : dataType === "online" ? product.totalSoldOnlineOrder : product.totalSoldInvoice;
            if (!totalSold || totalSold <= 0) {
                return;
            }

            let value = totalSold * product.price.price;
            maxValue = value > maxValue ? value : maxValue;

            let labelText = value + ": " + product.sku;
            labelMaxLength = labelText.length > labelMaxLength ? labelText.length : labelMaxLength;

            seriesData.push([value, product.sku, product.name]);
        });

        maxValue = maxValue + (labelMaxLength * ChartUtils.LABEL_OFFSET);

        return {
            labelMaxLength: labelMaxLength,
            maxValue: maxValue,
            seriesData: seriesData
        };
    }


    public static generateTopSellingChartOptions(products: Product[], dataType: "all" | "online" | "offline" = "all", seriesColor = '#0164E8'): echarts.EChartsOption {
        let chartData = ChartUtils.generateTopSellingChartData(products, dataType);
        return {
            grid: {
                left: 20,
                right: 50,
                bottom: 40,
                top: 5,
            },
            toolbox: {
                feature: {
                    saveAsImage: {},
                }
            },
            tooltip: {
                trigger: 'axis',
                axisPointer: {
                    type: 'shadow',
                },
                formatter: (value: any) => {
                    return value[0].value[2] + ': ' + CommonUIUtils.formatToCurrencyStandard(value[0].value[0]);
                },
            },
            dataset: [
                {
                    dimensions: ['value', 'name'],
                    source: chartData.seriesData,
                },
                {
                    transform: {
                        type: 'sort',
                        config: {dimension: 'value', order: 'asc'},
                    },
                },
            ],

            yAxis: {
                type: 'category',
                axisLabel: {
                    show: false
                },
            },
            xAxis: {
                max: chartData.maxValue,
            },
            color: [seriesColor],
            series: [
                {
                    type: 'bar',
                    showBackground: false,
                    encode: {x: 'value', y: 'name'},
                    datasetIndex: 1,
                    barWidth: 25,
                    label: {
                        show: true,
                        fontWeight: "bold",
                        position: "right",
                        formatter: (value: any) => {
                            return value.value[1] + ": " + CommonUIUtils.formatToCurrencyStandard(value.value[0]);
                        }
                    }
                },
            ],
        };
    }

    public static generateStackedTopSellingChartOptions(products: Product[], seriesColor = '#0164E8'): echarts.EChartsOption {
        let chartDataOnline = ChartUtils.generateTopSellingChartData(products, "online");
        let chartDataOffline = ChartUtils.generateTopSellingChartData(products, "offline");
        let maxLength = chartDataOnline.maxValue > chartDataOffline.maxValue ? chartDataOnline.maxValue : chartDataOffline.maxValue;

        return {
            grid: {
                left: 20,
                right: 50,
                bottom: 40,
                top: 5,
                containLabel: true
            },
            legend: {
                show: true,
            },
            toolbox: {
                feature: {
                    saveAsImage: {},
                }
            },
            tooltip: {
                trigger: 'axis',
                axisPointer: {
                    type: 'shadow',
                },
                formatter: (value: any) => {
                    return value[0].value[2] + ': ' + CommonUIUtils.formatToCurrencyStandard(value[0].value[0]);
                },
            },
            yAxis: {
                type: 'category',
                axisLabel: {
                    show: false
                },
            },
            xAxis: {
                max: maxLength,
            },
            color: ["#91CC75", "#FAC858"],
            series: [
                {
                    name: "Online",
                    type: 'bar',
                    stack: 'chartStack',
                    showBackground: false,
                    encode: {x: 'value', y: 'name'},
                    datasetIndex: 1,
                    barWidth: 25,
                    label: {
                        show: true,
                        fontWeight: "bold",
                        position: "insideRight",
                        formatter: (value: any) => {
                            return CommonUIUtils.formatToCurrencyStandard(value.value[0]);
                        }
                    },
                    data: chartDataOnline.seriesData,
                },
                {
                    name: "Offline",
                    type: 'bar',
                    stack: 'chartStack',
                    showBackground: false,
                    encode: {x: 'value', y: 'name'},
                    datasetIndex: 1,
                    barWidth: 25,
                    label: {
                        show: true,
                        fontWeight: "bold",
                        position: "right",
                        formatter: (value: any) => {
                            return CommonUIUtils.formatToCurrencyStandard(value.value[0]);
                        }
                    },
                    data: chartDataOffline.seriesData,
                },
            ],
        };
    }

    public static generateTopSellingCustomerData(topCustomerData: TopCustomerData[]): TopSellingProductChartData {
        let seriesData: any[] = [];
        let maxValue = 0;
        let labelMaxLength = 0;
        topCustomerData.forEach(topData => {
            if (topData.total <= 0) {
                return;
            }

            let value = topData.total;
            maxValue = value > maxValue ? value : maxValue;

            let labelText = value + ": " + topData.customer.fullName!;
            labelMaxLength = labelText.length > labelMaxLength ? labelText.length : labelMaxLength;

            seriesData.push([value, topData.customer.fullName]);
        });

        maxValue = maxValue + (labelMaxLength * ChartUtils.LABEL_OFFSET_CUSTOMER);

        return {
            labelMaxLength: labelMaxLength,
            maxValue: maxValue,
            seriesData: seriesData
        };
    }

    public static generateTopSellingCustomersChartOptions(topCustomerData: TopCustomerData[],
                                                          seriesColor = '#0164E8'): echarts.EChartsOption {
        let chartData = ChartUtils.generateTopSellingCustomerData(topCustomerData);
        return {
            grid: {
                left: 20,
                right: 50,
                bottom: 40,
                top: 5,
            },
            toolbox: {
                feature: {
                    saveAsImage: {},
                }
            },
            tooltip: {
                trigger: 'axis',
                axisPointer: {
                    type: 'shadow',
                },
                formatter: (value: any) => {
                    return value[0].value[1] + ': ' + CommonUIUtils.formatToCurrencyStandard(value[0].value[0]);
                },
            },
            dataset: [
                {
                    dimensions: ['value', 'name'],
                    source: chartData.seriesData,
                },
                {
                    transform: {
                        type: 'sort',
                        config: {dimension: 'value', order: 'asc'},
                    },
                },
            ],

            yAxis: {
                type: 'category',
                axisLabel: {
                    show: false
                },
            },
            xAxis: {
                max: chartData.maxValue,
            },
            color: [seriesColor],
            series: [
                {
                    type: 'bar',
                    showBackground: false,
                    encode: {x: 'value', y: 'name'},
                    datasetIndex: 1,
                    barWidth: 25,
                    label: {
                        show: true,
                        fontWeight: "bold",
                        position: "right",
                        formatter: (value: any) => {
                            return value.value[1] + ": " + CommonUIUtils.formatToCurrencyStandard(value.value[0]);
                        }
                    }
                },
            ],
        };
    }

}