import '@vaadin/button';
import '@vaadin/integer-field';
import {BeforeEnterObserver, PreventAndRedirectCommands, Router, RouterLocation} from '@vaadin/router';
import {View} from 'Frontend/view';
import {html} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import "../landing/components/bread-crumb-component";
import {VnPayUtils} from "Frontend/utils/vn-pay-utils";
import VNPayPaymentDetails from "Frontend/generated/com/xor/holdall/endpoint/salesorder/VNPayPaymentDetails";
import {SalesOrderEndpoint} from "Frontend/generated/endpoints";

@customElement('vnpay-response-view')
export class VnpayResponseView extends View implements BeforeEnterObserver {

    @state()
    processingPayment: boolean = true;

    @state()
    paymentSuccess: boolean = true;

    @state()
    errorMessage = "";

    orderPlacedNo: string = "";

    render() {
        if (this.processingPayment) {
            return html`
                <div class="container min-h-70vh flex items-center justify-center">
                    <div class="flex flex-col content-center items-center p-l m-l">
                        <h2 class="text-success">Processing payment information, please wait</h2>
                        <div class="xorapp-page-loading-indicator"></div>
                    </div>
                </div>`;
        }

        if (this.paymentSuccess) {
            return html`
            <div class="container min-h-70vh flex items-center justify-center">
                <div class="flex flex-col content-center items-center p-l m-l">
                    <h1 class="m-0 mb-m text-success">
                        <vaadin-icon icon="vaadin:check-circle"></vaadin-icon>
                    </h1>
                    <h2 class="text-success">Thank you for your order!</h2>
                    <span class="text-success">Your order is placed and Order No is ${this.orderPlacedNo}</span>
                    <span class="text-success">Your can use order no and track your order here <a
                            href="/track_order/${this.orderPlacedNo}">Track Order</a></span>
                </div>
            </div>`;
        }

        return html`
            <div class="container min-h-70vh flex items-center justify-center">
                <div class="flex flex-col content-center items-center p-l m-l">
                    <h1 class="m-0 mb-m text-error">
                        <vaadin-icon icon="vaadin:close-circle"></vaadin-icon>
                    </h1>
                    <h1 class="m-0">Sorry! Your payment has failed.</h1>
                    <span class="mb-m">${this.errorMessage}</span>
                    <vaadin-button theme="primary" @click="${() => Router.go('/shop')}">Browse Products
                    </vaadin-button>
                </div>
            </div>`;

    }

    async onBeforeEnter(_location: RouterLocation, _commands: PreventAndRedirectCommands, _router: Router) {
        if (_location.search && _location.search.length > 0) {
            this.processingPayment = true;
            let parameterString = _location.search;
            let paymentDetails : VNPayPaymentDetails = VnPayUtils.parseUrlParameters(parameterString);
            console.warn(paymentDetails);
            let result = await SalesOrderEndpoint.orderPaymentSuccessVNPay(paymentDetails);

            if (result?.result) {
                this.paymentSuccess = true;
                this.orderPlacedNo = result.resultData.orderNo;
            } else {
                this.paymentSuccess = false;
                this.errorMessage = result?.message!;
            }

            this.processingPayment = false;
        }
    }

    connectedCallback() {
        super.connectedCallback();
        this.scrollToTop();
    }
}