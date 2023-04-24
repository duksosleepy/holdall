import {CommonUIUtils} from "Frontend/utils/common-ui-utils";
import SalesOrder from "Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrder";
import {AdminSalesOrderEndpoint} from "Frontend/generated/endpoints";
import SalesExchangeReturn from "Frontend/generated/com/xor/holdall/data/model/saleexchange/SalesExchangeReturn";


export class OrderUtils {

    public static calculateAmountToPay(order: SalesOrder, salesReturn: SalesExchangeReturn) {
        if (!order || !order.isExchangeOrder) {
            return 0;
        }

        let total: number = order.orderSubTotal! + order.totalShipping! + order.totalTax!;
        total = total - this.calculateCreditsApplied(order, salesReturn);
        return CommonUIUtils.roundUpTwoDecimals(total);
    }

    public static calculateCreditsApplied(order: SalesOrder, salesReturn: SalesExchangeReturn): number {
        if (!order || !order.isExchangeOrder || !salesReturn) {
            return 0;
        }

        let cartDiscount = 0;
        for (let returnItem of salesReturn?.items!) {
            let taxAmount = 0;
            let itemTax: number = returnItem?.soItem!.price! * (returnItem?.soItem!.tax! / 100);
            taxAmount = CommonUIUtils.roundUpTwoDecimals(itemTax);

            cartDiscount += (returnItem?.soItem!.price! + taxAmount) * (returnItem?.quantity ? returnItem?.quantity : 0);
        }

        return cartDiscount;
    }

    public static printPackagingSlip(order: SalesOrder) {
        if (order.packagingSlipPath && order.packagingSlipPath.length > 0) {
            let url = '/app_uploads/packaging_slips/' + order.packagingSlipPath.replace(/^.*[\\\/]/, '');
            window.open(url, '_blank')!.focus();
        } else {
            let path = AdminSalesOrderEndpoint.pullPackagingSlipForOrder(order.id);
            path.then((value) => {
                let url = '/app_uploads/packaging_slips/' + value.replace(/^.*[\\\/]/, '');
                window.open(url, '_blank')!.focus();
            });
        }
    }
}