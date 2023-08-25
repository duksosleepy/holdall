import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import '@vaadin/details';
import '@vaadin/text-field';
import '@vaadin/button';
import "../components/bread-crumb-component";
import {TextFieldValueChangedEvent} from "@vaadin/text-field";
import {SalesOrderEndpoint} from "Frontend/generated/endpoints";
import SalesOrderPackagingStatus
    from "Frontend/generated/com/xor/holdall/data/model/salesorder/minimaldata/SalesOrderPackagingStatus";
import SalesOrderShippingStatus
    from "Frontend/generated/com/xor/holdall/data/model/salesorder/minimaldata/SalesOrderShippingStatus";
import SalesOrderMinimalData
    from "Frontend/generated/com/xor/holdall/data/model/salesorder/minimaldata/SalesOrderMinimalData";
import SalesOrderItem from "Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrderItem";
import {CommonUIUtils} from "Frontend/utils/common-ui-utils";
import {BeforeEnterObserver, PreventAndRedirectCommands, Router, RouterLocation} from "@vaadin/router";

@customElement('track-order')
export class TrackOrder extends AnimationBase implements BeforeEnterObserver {

    @state()
    private orderNo = "";

    private enteredOrderNo = "";

    @state()
    private orderNoError: string | undefined = undefined;

    @state()
    private foundOrder: SalesOrderMinimalData | undefined = undefined;

    @state()
    private salesOrderItems: SalesOrderItem[] = [];

    render() {

        let inPlacedState: boolean = this.foundOrder ? this.foundOrder.packagingStatus != SalesOrderPackagingStatus.PACKAGED && this.foundOrder.shippingStatus !== SalesOrderShippingStatus.SHIPPED && this.foundOrder.deliveredStatus !== SalesOrderShippingStatus.DELIVERED : false;
        let inPackedState: boolean = this.foundOrder ? this.foundOrder.packagingStatus == SalesOrderPackagingStatus.PACKAGED && this.foundOrder.shippingStatus !== SalesOrderShippingStatus.SHIPPED && this.foundOrder.deliveredStatus !== SalesOrderShippingStatus.DELIVERED : false;
        let inShippedState: boolean = this.foundOrder ? this.foundOrder.packagingStatus == SalesOrderPackagingStatus.PACKAGED && this.foundOrder.shippingStatus == SalesOrderShippingStatus.SHIPPED && this.foundOrder.deliveredStatus !== SalesOrderShippingStatus.DELIVERED : false;
        let inDeliveredState: boolean = this.foundOrder ? this.foundOrder.packagingStatus == SalesOrderPackagingStatus.PACKAGED && this.foundOrder.shippingStatus == SalesOrderShippingStatus.SHIPPED && this.foundOrder.deliveredStatus == SalesOrderShippingStatus.DELIVERED : false;

        return html`
            <div class="px-xl" id="featured-categories-container-other">
                <img class="object-fit-cover w-full rounded-l main-banner"
                     src="/images/page-headers/my-account-header.jpg"
                     alt="FAQ's">
                <div class="p-xl flex justify-center items-center mt-xl">
                    <div class="flex flex-col w-700">
                        <div class="flex justify-between items-start">
                            <div class="flex-1 flex gap-m ">
                                <h1>Shipping info</h1>
                                <span class="text-secondary pt-m text-s">Track your order here</span>
                            </div>
                        </div>
                        <div class="flex flex-col py-xl gap-s">
                            <div class="flex gap-m items-center">
                                <vaadin-text-field class="flex-1"
                                                   .value="${this.orderNo}"
                                                   theme="checkout-field"
                                                   placeholder="Enter Order No."
                                                   @value-changed="${(evt: TextFieldValueChangedEvent) => {
                                                       this.enteredOrderNo = evt.detail.value;
                                                   }}"
                                >
                                </vaadin-text-field>
                                <vaadin-button theme="primary" @click="${() => {
                                    this.searchOrder();
                                }}">Track Order
                                </vaadin-button>
                            </div>
                            ${this.orderNoError && this.orderNoError?.length > 0 ? html`
                                <div class="flex gap-m items-center">
                                    <span class="flex-1 bg-error-10 border border-error-50 rounded-l text-l p-m">
                                        ${this.orderNoError}
                                    </span>
                                </div>
                            ` : html``}

                            ${this.foundOrder ? html`
                                <div class="py-xl flex items-center">
                                    <div class="flex-1 p-m flex flex-col items-center justify-center relative">
                                        <div class="border ${inPackedState ? 'border-blue-light' : 'border-contrast-30'} absolute left-0 w-50 top-39 z-index-neg-1">
                                        </div>
                                        <div class="flex items-center justify-center p-s rounded-50 ${inPlacedState ? 'bg-blue-light' : 'bg-base'}">
                                            ${inPlacedState ? html`<img
                                                    src="/icons/tracking_page_icons/placed_white.png"
                                                    alt="Order Placed">` : html`<img
                                                    src="/icons/tracking_page_icons/placed_dark.png"
                                                    alt="Order Placed">`}
                                        </div>
                                        <div class="flex items-center">
                                            <span class="text-l pt-m">Ordered</span>
                                        </div>
                                        <div class="border ${inPackedState ? 'border-blue-light' : 'border-contrast-30'} absolute right-0 w-50 top-39 z-index-neg-1">
                                        </div>
                                    </div>
                                    <div class="flex-1 p-m flex flex-col items-center justify-center relative">
                                        <div class="border ${inPackedState ? 'border-blue-light' : 'border-contrast-30'} absolute left-0 w-50 top-39 z-index-neg-1">
                                        </div>
                                        <div class="flex items-center justify-center p-s rounded-50 ${inPackedState ? 'bg-blue-light' : 'bg-base'}">
                                            ${inPackedState ? html`<img
                                                    src="/icons/tracking_page_icons/packed-white.png"
                                                    alt="Order Packaged">` : html`<img
                                                    src="/icons/tracking_page_icons/packed-dark.png"
                                                    alt="Order Packaged">`}
                                        </div>
                                        <div class="flex items-center">
                                            <span class="text-l pt-m">Packed</span>
                                        </div>
                                        <div class="border ${inShippedState ? 'border-blue-light' : 'border-contrast-30'} absolute right-0 w-50 top-39 z-index-neg-1">
                                        </div>
                                    </div>
                                    <div class="flex-1 p-m flex flex-col items-center justify-center relative">
                                        <div class="border ${inShippedState ? 'border-blue-light' : 'border-contrast-30'} absolute left-0 w-50 top-39 z-index-neg-1">
                                        </div>
                                        <div class="flex items-center justify-center p-s rounded-50 ${inShippedState ? 'bg-blue-light' : 'bg-base'}">
                                            ${inShippedState ? html`<img
                                                    src="/icons/tracking_page_icons/in_transit_white.png"
                                                    alt="Order Packaged">` : html`<img
                                                    src="/icons/tracking_page_icons/in_transit_dark.png"
                                                    alt="Order Packaged">`}
                                        </div>
                                        <div class="flex items-center">
                                            <span class="text-l pt-m">In transit</span>
                                        </div>
                                        <div class="border ${inDeliveredState ? 'border-blue-light' : 'border-contrast-30'} absolute right-0 w-50 top-39 z-index-neg-1">
                                        </div>
                                    </div>
                                    <div class="flex-1 p-m flex flex-col items-center justify-center relative">
                                        <div class="border ${inDeliveredState ? 'border-blue-light' : 'border-contrast-30'} absolute left-0 w-50 top-39 z-index-neg-1">
                                        </div>
                                        <div class="flex items-center justify-center p-s rounded-50 ${inDeliveredState ? 'bg-blue-light' : 'bg-base'}">
                                            ${inDeliveredState ? html`<img
                                                    src="/icons/tracking_page_icons/delivered_white.png"
                                                    alt="Order Packaged">` : html`<img
                                                    src="/icons/tracking_page_icons/delivered_dark.png"
                                                    alt="Order Packaged">`}
                                        </div>
                                        <div class="flex items-center">
                                            <span class="text-l pt-m">Delivered</span>
                                        </div>
                                        <div class="border ${inDeliveredState ? 'border-blue-light' : 'border-contrast-30'} absolute right-0 w-50 top-39 z-index-neg-1">
                                        </div>
                                    </div>
                                </div>
                            ` : html``}

                            ${this.salesOrderItems.length > 0 ? html`
                                <div class="flex flex-col">
                                    <span class="text-xxl">Product info</span>
                                    <div class="cart-items-container">
                                        <ul class="list-none p-0">
                                            ${this.salesOrderItems.map((soItem) => {
                                                let hasVariation = soItem.purchasedProduct != undefined;
                                                let salePrice = 0;
                                                salePrice =
                                                        soItem.purchasedProduct != undefined ? soItem.purchasedProduct?.price.price! : soItem.product.price.price!;
                                                let oldPrice: number | undefined = 0;
                                                oldPrice =
                                                        soItem.purchasedProduct != undefined ? soItem.purchasedProduct?.price.oldPrice : soItem.product.price.oldPrice;

                                                return html`
                                                    <li class="flex justify-between cart-item-container gap-l py-m border-b border-contrast-10">
                                                        <a href=${'/product-view/' + soItem.product.seoDetails.permanentLink}
                                                           target="_blank"
                                                           rel="noopener noreferrer">
                                                            <img class="image-s"
                                                                 src="${
                                                                         (soItem.product.featuredImage
                                                                                 ? 'app_uploads/media/' + soItem.product.featuredImage!.mediaPath!.replace(/^.*[\\\/]/, '')
                                                                                 : '/images/no-image.png')}"
                                                                 alt=""
                                                            />
                                                        </a>
                                                        <div class="cart-item-details flex-1 flex flex-col gap-s">
                                                            <span class="text-l">
                                                                <a class="text-body"
                                                                   href=${'/product-view/' + soItem.product.seoDetails.permanentLink}
                                                                   target="_blank"
                                                                   rel="noopener noreferrer"
                                                                >${hasVariation
                                                                        ? soItem.purchasedProduct?.name
                                                                        : soItem.product.name}</a
                                                                >
                                                            </span>
                                                            <div class="flex gap-xs">
                                                                <span class="text-m text-body mr-xs text-secondary">${soItem.purchasedProduct.sku}</span>
                                                                <div class="flex">
                                                                    <span class="text-m text-body mr-xs text-secondary">Quantity:</span>
                                                                    <span class="text-m text-body mr-xs">${soItem.quantity}</span>
                                                                </div>
                                                            </div>
                                                            <div class="flex gap-s">
                                                                <span class="text-m ml-xs">${CommonUIUtils.formatToCurrencyStandard(salePrice)}</span>
                                                                ${oldPrice && oldPrice > 0 ? html`<span
                                                                        class="text-m ml-xs text-line-through text-secondary">
                                                                ${CommonUIUtils.formatToCurrencyStandard(oldPrice)}</span>` : html``}
                                                            </div>
                                                        </div>
                                                    </li>`;
                                            })}
                                        </ul>
                                    </div>

                                </div>` : html``}
                        </div>

                    </div>
                </div>
            </div>`;
    }

    async connectedCallback() {
        super.connectedCallback();
    }

    private async searchOrder() {
        if (!this.enteredOrderNo || this.enteredOrderNo.length <= 0) {
            return;
        }

        let result = await SalesOrderEndpoint.findOrderTrackingInfo(this.enteredOrderNo);
        if (result.result) {
            this.foundOrder = result.resultData;
            this.salesOrderItems = await SalesOrderEndpoint.findOrderItems(this.enteredOrderNo);
        } else {
            this.orderNoError = result.message;
        }
    }

    async onBeforeEnter(_location: RouterLocation, _commands: PreventAndRedirectCommands, _router: Router) {
        this.orderNo = _location.params.orderNo + "";
        this.enteredOrderNo = this.orderNo;
        await this.searchOrder();
    }
}
