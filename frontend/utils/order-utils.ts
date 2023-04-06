import {CommonUIUtils} from "Frontend/utils/common-ui-utils";
import PostalState from "Frontend/generated/com/xor/holdall/data/model/postal/PostalState";
import SalesOrder from "Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrder";
import SalesReturn from "Frontend/generated/com/xor/holdall/data/model/salesorder/exchange/SalesReturn";
import {AdminSalesOrderEndpoint} from "Frontend/generated/endpoints";


export class OrderUtils {

    public static calculateAmountToPay(order: SalesOrder, salesReturn: SalesReturn) {
        if (!order || !order.isExchangeOrder) {
            return 0;
        }

        let total: number = order.orderSubTotal! + order.totalShpping! + order.totalTax!;
        total = total - this.calculateCreditsApplied(order, salesReturn);
        return CommonUIUtils.roundUpTwoDecimals(total);
    }

    public static calculateCreditsApplied(order: SalesOrder, salesReturn: SalesReturn): number {
        if (!order || !order.isExchangeOrder || !salesReturn) {
            return 0;
        }

        let cartDiscount = 0;
        for (let returnItem of salesReturn?.items!) {
            let taxAmount = 0;
            let currentState = returnItem!.soItem.billingState;

            if (currentState === PostalState.MAHARASHTRA) {
                let taxPercent = returnItem?.soItem!.tax! / 2;
                let itemTax: number = CommonUIUtils.roundUpTwoDecimals(returnItem?.soItem!.price! * (taxPercent / 100));
                taxAmount = itemTax + itemTax;
            } else {
                let itemTax: number = returnItem?.soItem!.price! * (returnItem?.soItem!.tax! / 100);
                taxAmount = CommonUIUtils.roundUpTwoDecimals(itemTax);
            }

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