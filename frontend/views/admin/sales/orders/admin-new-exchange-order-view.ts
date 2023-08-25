import '@vaadin/avatar';
import '@vaadin/button';
import '@vaadin/checkbox';
import {dialogRenderer} from '@vaadin/dialog/lit.js';
import '@vaadin/integer-field';
import {Router} from '@vaadin/router';
import '@vaadin/select';
import {SelectItem} from '@vaadin/select';
import Product from 'Frontend/generated/com/xor/holdall/data/model/product/Product';
import ProductVariation from 'Frontend/generated/com/xor/holdall/data/model/product/ProductVariation';
import SalesOrder from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrder';
import Customer from 'Frontend/generated/com/xor/holdall/data/model/user/customer/Customer';
import ApprovalStatus from 'Frontend/generated/com/xor/groundwork/domain/model/entities/ApprovalStatus';
import {
    AdminCustomerEndpoint,
    AdminSalesOrderEndpoint, PaymentMethodEndpoint,
    ProductEndpoint,
    RecaptchaEndpoint,
} from 'Frontend/generated/endpoints';
import {isLoggedIn} from 'Frontend/login/auth';
import {localAdminExchangeCart} from 'Frontend/stores/admin-exchange-cart';
import {appStore} from 'Frontend/stores/app-store';
import {CommonUIUtils} from 'Frontend/utils/common-ui-utils';
import {AppNotification} from 'Frontend/utils/messages/show-notifications';
import {ProductUtils} from 'Frontend/utils/product-utils';
import {View} from 'Frontend/view';
import {html} from 'lit';
import {customElement, property, state} from 'lit/decorators.js';
import {load, ReCaptchaInstance} from 'recaptcha-v3';
import PostalAddress from "Frontend/generated/com/xor/holdall/data/model/postal/PostalAddress";
import SalesExchangeReturn from "Frontend/generated/com/xor/holdall/data/model/saleexchange/SalesExchangeReturn";
import ExchangeCartItem from "Frontend/generated/com/xor/holdall/data/model/saleexchange/ExchangeCartItem";
import Warehouse from "Frontend/generated/com/xor/holdall/data/model/warehouse/Warehouse";
import PaymentMethod from "Frontend/generated/com/xor/holdall/data/model/settings/PaymentMethod";
import {translate} from "lit-translate";

@customElement('admin-new-exchange-order-view')
export class AdminNewExchangeOrderView extends View {
    @property({
        reflect: true,
    })
    orderId: any = '';

    @state()
    loadingData = false;

    @state()
    pendingOrApprovedSalesReturn: SalesExchangeReturn | undefined = undefined;

    @state()
    salesOrderToExchange: SalesOrder | undefined = undefined;

    @state()
    customer: Customer = {} as Customer;

    @state()
    cartValid = true;

    addressId: any;

    @state()
    selectedShippingAddressId: number = -1;

    @state()
    currentEditShippingAddress: PostalAddress | undefined = undefined;

    @state()
    showShippingAddressDialog: boolean = false;

    @state()
    shippingDialogError = false;

    @state()
    selectedPaymentMethodId: number | undefined = undefined;

    private paymentMethods: PaymentMethod[] = [];

    @state()
    processingOrder = false;

    recaptcha: ReCaptchaInstance = {} as ReCaptchaInstance;

    @state()
    includeShipping = true;

    render() {
        if (this.loadingData) {
            return html`
                <div class="xorapp-page-loading-indicator"></div>`;
        }

        // if (this.pendingOrApprovedSalesReturn) {
        //   if (this.pendingOrApprovedSalesReturn.approvalStatus === ApprovalStatus.PENDING_FOR_APPROVAL) {
        //     return html`<div class="m-l p-l bg-error-10 rounded-l border border-error-50">
        //       <h3 class="m-0">
        //         Order already have pending exchange with order no ${this.pendingOrApprovedSalesReturn.placedOrder?.orderNo}
        //       </h3>
        //     </div>`;
        //   } else if (this.pendingOrApprovedSalesReturn.approvalStatus === ApprovalStatus.APPROVED) {
        //     return html`<div class="m-l p-l bg-error-10 rounded-l border border-error-50">
        //       <h3 class="m-0">
        //         Order is already exchanged with order no ${this.pendingOrApprovedSalesReturn.placedOrder?.orderNo}
        //       </h3>
        //     </div>`;
        //   }
        // }

        if (!this.salesOrderToExchange) {
            return html`
                <div class="container">
                    <div class="m-xl">
                        <h3>Requested order not found</h3>
                    </div>
                </div>`;
        }

        if (!localAdminExchangeCart.adminExchangeCart.size || localAdminExchangeCart.adminExchangeCart.size <= 0) {
            return html`
                <div class="container">
                    <div class="m-xl">
                        <h3>NO PRODUCTS IN THE CART.</h3>
                    </div>
                </div>`;
        }

        let exchangeCart = Array.from(localAdminExchangeCart.adminExchangeCart.values());
        let subTotal: number = localAdminExchangeCart.calculateExchangeSubtotal();
        let discount: number = localAdminExchangeCart.calculateExchangeDiscount();
        let shipping: number = this.includeShipping ? localAdminExchangeCart.calculateExchangeShipping() : 0;
        let totalTax: number = localAdminExchangeCart.calculateExchangeTotalTax(this.includeShipping);
        let total: number = subTotal + shipping + totalTax - discount;
        total = CommonUIUtils.roundUpTwoDecimals(total);

        let billingAddress = this.customer.parentBusiness
            ? this.customer.parentBusiness.billingAddress!
            : this.customer.billingAddress!;
        let shippingAddresses = this.customer.shippingAddresses!;
        let gst = this.customer.parentBusiness ? this.customer.parentBusiness.gstNo! : '';

        return html`
            <div class="bg-base shadow-s m-l rounded-s overflow-auto" style="height: calc(100vh - 150px);">
                <div>
                    <div class="flex flex-row p-l pt-0 gap-xl">
                        <div class="cart-items-container flex-1">
                            <ul class="list-none p-0">
                                <li class="flex flex-row cart-item-container gap-l p-s border-b border-contrast-10">
                                    <h3>New Exchange Order against order #${this.salesOrderToExchange.orderNo}</h3>
                                </li>
                                ${exchangeCart.map((exchangeCartItem) => {
                                    let salesOrderItem = exchangeCartItem.soItem;
                                    let exchangeItem = exchangeCartItem.exhnageItem;
                                    let hasVariation = salesOrderItem.variation != undefined;
                                    let soItemSalePrice = hasVariation
                                            ? salesOrderItem.variation?.price.price!
                                            : salesOrderItem.product.price.price!;

                                    let exchangeItemSalePrice =
                                            exchangeItem.variation != undefined ? exchangeItem.variation?.price.price! : -1;
                                    let exchangeFinalPrice =
                                            exchangeItemSalePrice > 0 && exchangeItem.quantity > 0
                                                    ? html`<span
                                                            class="text-l text-primary mr-xs">${exchangeItem.quantity}</span
                                                    ><span class="text-xs">x</span><span
                                                            class="text-l ml-xs">${CommonUIUtils.getCurrencySymbol() + exchangeItemSalePrice}</span>
                                                    =
                                                    <span class="text-l ml-xs">${CommonUIUtils.getCurrencySymbol() + (exchangeItemSalePrice * exchangeItem.quantity)}</span>
                                                    <br/>`
                                                    : exchangeItem.quantity <= 0
                                                            ? html`<span class="text-s">Please add quantity</span>`
                                                            : html`<span class="text-s">Please select size</span>`;

                                    let variationNames = '';
                                    if (hasVariation) {
                                        for (let index = 0; index < salesOrderItem.variation!.attributeItems!.length; index++) {
                                            const attrItem = salesOrderItem.variation!.attributeItems![index];
                                            variationNames += attrItem?.attribute?.name + ': ' + attrItem?.name;
                                            if (index + 1 < salesOrderItem.variation!.attributeItems!.length) {
                                                variationNames += ', ';
                                            }
                                        }
                                    }

                                    let availableVariations: SelectItem[] = [];
                                    let isNonExchangeable = salesOrderItem.product.nonExchangeable;
                                    if (hasVariation && !isNonExchangeable) {
                                        var productVariations = Array.from(salesOrderItem.product.variations);
                                        productVariations.forEach((variation) => {
                                            if (salesOrderItem.variation!.id === variation.id) {
                                                return;
                                            }

                                            if (
                                                    variation.approvalStatus !== ApprovalStatus.APPROVED &&
                                                    variation.approvalStatus !== ApprovalStatus.ACTIVE
                                            ) {
                                                return;
                                            }

                                            let inStock: boolean =
                                                    variation && variation.availableStock && variation.availableStock! > 0 ? true : false;
                                            inStock = inStock || ProductUtils.isAvailableForBackOrder(salesOrderItem.product);

                                            let variationDesc = '';
                                            for (let index = 0; index < variation.attributeItems!.length; index++) {
                                                const attrItem = variation.attributeItems![index];
                                                variationDesc += attrItem?.attribute?.name + ': ' + attrItem?.name;
                                                if (index + 1 < variation.attributeItems!.length) {
                                                    variationDesc += ', ';
                                                }
                                            }

                                            availableVariations.push({
                                                label: variationDesc + (inStock ? '' : ' (Out of stock)'),
                                                value: variation.id! + '',
                                                disabled: false,
                                            });
                                        });
                                    }

                                    return html`
                                        <li
                                                class="flex flex-row cart-item-container gap-l p-m border-b border-contrast-10 items-center"
                                        >
                                            <vaadin-checkbox
                                                    @checked-changed="${(evt: CustomEvent) => {
                                                        this.exchangeableExchangeSelectionChanged(exchangeCartItem, evt.detail.value);
                                                    }}"
                                                    value="${exchangeCartItem.selectedForExchange}"
                                            ></vaadin-checkbox>
                                            <a href=${'/product-view/' + salesOrderItem.product.seoDetails.permanentLink}
                                               target="_blank"
                                               rel="noopener noreferrer">
                                                <vaadin-avatar
                                                        .img="${'app_uploads/media/' +
                                                        (salesOrderItem.product.featuredImage
                                                                ? salesOrderItem.product.featuredImage!.mediaPath!.replace(/^.*[\\\/]/, '')
                                                                : '/images/no-image.png')}"
                                                        .name="${`${salesOrderItem.product.name}`}"
                                                        theme="xlarge"
                                                ></vaadin-avatar>
                                            </a>
                                            <div class="cart-item-details flex-1">
                                                <h5>
                                                    <a
                                                            href=${'/product-view/' + salesOrderItem.product.seoDetails.permanentLink}
                                                            target="_blank"
                                                            rel="noopener noreferrer"
                                                            class="${exchangeCartItem.selectedForExchange ? 'text-primary' : 'text-disabled'}"
                                                    >${hasVariation
                                                            ? salesOrderItem.variation?.name + ' (' + variationNames + ')'
                                                            : salesOrderItem.product.name}</a
                                                    >
                                                </h5>
                                                <div class="">
                        <span
                                class="text-l ${exchangeCartItem.selectedForExchange
                                        ? 'text-primary'
                                        : 'text-disabled'} mr-xs"
                        >${salesOrderItem.quantity}</span
                        ><span class="text-xs ${exchangeCartItem.selectedForExchange ? '' : 'text-disabled'}">x</span
                                                ><span class="text-l ml-xs ${exchangeCartItem.selectedForExchange ? '' : 'text-disabled'}"
                                                >₫${soItemSalePrice}</span
                                                >
                                                    =
                                                    <span class="text-l ml-xs ${exchangeCartItem.selectedForExchange ? '' : 'text-disabled'}"
                                                    >₫${soItemSalePrice * salesOrderItem.quantity}</span
                                                    >
                                                    <br/>
                                                </div>
                                            </div>
                                            ${hasVariation && !isNonExchangeable
                                                    ? html`
                                                        <vaadin-integer-field
                                                                .disabled="${!exchangeCartItem.selectedForExchange}"
                                                                value="${exchangeCartItem.quantity}"
                                                                label="Exchange Quantity"
                                                                class="mr-m pt-0"
                                                                has-controls
                                                                min="0"
                                                                max=${salesOrderItem.quantity}
                                                                @value-changed=${(evt: CustomEvent) => {
                                                                    localAdminExchangeCart.updateCartItemQuantity(exchangeCartItem, +evt.detail.value);
                                                                    this.checkIfExchangeCartValid();
                                                                }}
                                                        ></vaadin-integer-field>
                                                        ${availableVariations && availableVariations.length > 0
                                                                ? html`
                                                                    <vaadin-select
                                                                            .disabled="${!exchangeCartItem.selectedForExchange}"
                                                                            class="mr-m pt-0"
                                                                            label="Exchange Size"
                                                                            .items="${availableVariations}"
                                                                            @value-changed="${(evt: CustomEvent) => {
                                                                                this.exchangeVariationChanged(exchangeCartItem, evt.detail.value);
                                                                            }}"
                                                                            value="${exchangeItem.variation?.id + ''}"
                                                                    ></vaadin-select>`
                                                                : html``}
                                                        <div
                                                                class="text-right ${exchangeCartItem.selectedForExchange
                                                                        ? 'text-primary'
                                                                        : 'text-disabled'}"
                                                        >
                                                            ${exchangeFinalPrice}
                                                        </div>`
                                                    : html`<span>This product is not exchangeable</span>`}
                                        </li>`;
                                })}
                            </ul>
                            <span class="text-secondary">Select items to exchange in above list</span>

                            <div class="flex flex-row pt-0 gap-xl">
                                <div class="address-details flex-1 mt-s">
                                    <div class="billing-details">
                                        <h3>BILLING DETAILS</h3>
                                        <div class="flex text-l flex-col bg-contrast-10 p-m border border-contrast-20 mb-m">
                                            ${gst && gst.length > 0
                                                    ? CommonUIUtils.parsePostalAddressInStringHTML(billingAddress)
                                                    : CommonUIUtils.parsePostalAddressInStringHTML(billingAddress)}
                                        </div>
                                    </div>
                                    <div class="shipping-details">
                                        <h3>SHIP TO</h3>
                                        <div class="shipping-details-data border-b border-contrast-10 pb-m mb-m flex">
                                            <vaadin-radio-group
                                                    theme="address-card-group"
                                                    class="relative mb-m flex-1"
                                                    @value-changed=${(evt: CustomEvent) => (this.addressId = evt.detail.value)}
                                            >
                                                ${shippingAddresses && shippingAddresses.length > 0
                                                        ? html`${shippingAddresses.map((shippingAddr, index) => {
                                                            let selectAddress = false;
                                                            if (this.selectedShippingAddressId > 0) {
                                                                selectAddress = shippingAddr?.id == this.selectedShippingAddressId;
                                                            } else if (index == 0) {
                                                                selectAddress = true;
                                                            }
                                                            if (selectAddress) {
                                                                return html`
                                                                    <vaadin-radio-button theme="address-card"
                                                                                         value="${shippingAddr?.id!}"
                                                                                         checked>
                                                                        <div
                                                                                slot="label"
                                                                                class="address-card-container admin-address-card-container-checkout flex flex-col border border-contrast-20 mr-s p-s"
                                                                        >
                                                                            <div class="address-details h-full">
                                                                                <div>
                                                                                    ${CommonUIUtils.parsePostalAddressInStringHTML(shippingAddr!)}
                                                                                </div>
                                                                            </div>
                                                                            <div class="flex gap-s buttons-container z-index-3 justify-end">
                                                                                <vaadin-button
                                                                                        theme="tertiary small"
                                                                                        @click="${() => this.editShippingAddress(shippingAddr!)}"
                                                                                >Edit
                                                                                </vaadin-button
                                                                                >
                                                                                <vaadin-button
                                                                                        theme="error tertiary small"
                                                                                        @click="${() => this.deleteShippingAddress(shippingAddr!)}"
                                                                                >Delete
                                                                                </vaadin-button
                                                                                >
                                                                            </div>
                                                                        </div>
                                                                    </vaadin-radio-button>
                                                                `;
                                                            } else {
                                                                return html`
                                                                    <vaadin-radio-button theme="address-card"
                                                                                         value="${shippingAddr?.id!}">
                                                                        <div
                                                                                slot="label"
                                                                                class="address-card-container admin-address-card-container-checkout flex flex-col border border-contrast-20 mr-s p-s"
                                                                        >
                                                                            <div class="address-details h-full">
                                                                                <div>
                                                                                    ${CommonUIUtils.parsePostalAddressInStringHTML(shippingAddr!)}
                                                                                </div>
                                                                            </div>
                                                                            <div class="flex gap-s buttons-container z-index-3 justify-end">
                                                                                <vaadin-button
                                                                                        theme="tertiary small"
                                                                                        @click="${() => this.editShippingAddress(shippingAddr!)}"
                                                                                >Edit
                                                                                </vaadin-button
                                                                                >
                                                                                <vaadin-button
                                                                                        theme="error tertiary small"
                                                                                        @click="${() => this.deleteShippingAddress(shippingAddr!)}"
                                                                                >Delete
                                                                                </vaadin-button
                                                                                >
                                                                            </div>
                                                                        </div>
                                                                    </vaadin-radio-button>
                                                                `;
                                                            }
                                                        })}`
                                                        : html`
                                                            <div class="p-m bg-error-10 text-l text-error">Please add
                                                                shipping address
                                                            </div>`}
                                            </vaadin-radio-group>
                                        </div>
                                        <vaadin-button theme="primary"
                                                       @click="${() => (this.showShippingAddressDialog = true)}"
                                        >
                                            <vaadin-icon class="mb-xs mr-s" icon="lumo:plus"></vaadin-icon>
                                            Create new shipping
                                            address
                                        </vaadin-button
                                        >
                                    </div>
                                </div>
                            </div>
                        </div>
                        <div class="order-summary bg-contrast-5 shadow-xs p-m mt-l w-25">
                            <h2 class="text-center">Exchange Order Summary</h2>
                            <div class="p-m bg-base">
                                <div class="cart-items border-b border-contrast-70 mt-0 pt-0 pb-m">
                                    ${exchangeCart.map((exchangeCartItem) => {
                                        if (!exchangeCartItem.selectedForExchange) {
                                            return;
                                        }

                                        var hasVariation = exchangeCartItem.exhnageItem.variation != undefined;
                                        var salePrice = hasVariation ? exchangeCartItem.exhnageItem.variation?.price.price! : 0;
                                        var variationNames = '';
                                        if (hasVariation) {
                                            for (
                                                    let index = 0;
                                                    index < exchangeCartItem.exhnageItem.variation!.attributeItems!.length;
                                                    index++
                                            ) {
                                                const attrItem = exchangeCartItem.exhnageItem.variation!.attributeItems![index];
                                                variationNames += attrItem?.attribute?.name + ': ' + attrItem?.name;
                                                if (index + 1 < exchangeCartItem.exhnageItem.variation!.attributeItems!.length) {
                                                    variationNames += ', ';
                                                }
                                            }
                                        }

                                        return html`
                                            <div class="flex">
                                                <h5 class="flex-1 mt-xs">
                                                    ${hasVariation
                                                            ? exchangeCartItem.exhnageItem.variation?.name + ' (' + variationNames + ')'
                                                            : exchangeCartItem.exhnageItem.product.name}
                                                </h5>
                                                <div>
                          <span class="text-m text-primary mr-xs">${exchangeCartItem.quantity}</span
                          ><span class="text-xs">x</span><span class="text-m ml-xs">₫${salePrice}</span> =
                                                    <span class="text-m ml-xs">₫${salePrice * exchangeCartItem.quantity}</span>
                                                </div>
                                            </div>
                                        `;
                                    })}
                                </div>
                                <div class="flex flex-row mt-l border-b border-contrast-10 pb-s">
                                    <h5 class="flex-1">Subtotal</h5>
                                    <span class="text-m text-secondary">₫${CommonUIUtils.createTrimmedDisplayAmount(subTotal)}</span>
                                </div>
                                <div class="flex flex-row mt-l border-b border-contrast-10 pb-s">
                                    <h5 class="flex-1">Credit</h5>
                                    <span class="text-m text-secondary">-₫${CommonUIUtils.createTrimmedDisplayAmount(discount)}</span>
                                </div>
                                <div class="flex flex-row mt-l border-b border-contrast-10 pb-s">
                                    <h5 class="flex-1">Your Total</h5>
                                    <span class="text-m text-secondary"
                                    >₫${CommonUIUtils.createTrimmedDisplayAmount(subTotal - discount)}</span
                                    >
                                </div>
                                <div class="flex flex-row border-b border-contrast-10 pb-s pt-s">
                                    <vaadin-checkbox
                                            checked
                                            @checked-changed=${(evt: CustomEvent) => (this.includeShipping = evt.detail.value)}
                                            label="Include shipping"
                                    ></vaadin-checkbox>
                                </div>
                                <div class="flex flex-row mt-l border-b border-contrast-10 pb-s">
                                    <h5 class="flex-1">Shipping</h5>
                                    <span class="text-m text-secondary"
                                    >${shipping >= 0 ? CommonUIUtils.formatToCurrencyStandard(shipping) : ('Free Shipping: 0 ' + CommonUIUtils.getCurrencySymbol())}</span
                                    >
                                </div>
                                <div class="flex flex-row mt-l border-b border-contrast-10 pb-s">
                                    <h5 class="flex-1">Total Tax</h5>
                                    <span class="text-m text-secondary">₫${totalTax}</span>
                                </div>
                                <div class="flex flex-row mt-l border-b border-contrast-10 pb-s">
                                    <h3 class="flex-1">${total >= 0 ? 'Total' : 'Total Refund'}</h3>
                                    <span class="text-m text-primary">${CommonUIUtils.formatToCurrencyStandard(total)}</span>
                                </div>
                                <div class="flex flex-col mt-l border-b border-contrast-10 pb-s hidden">
                                    <vaadin-radio-group
                                            theme="vertical checkout-radio-group"
                                            @value-changed="${(evt: CustomEvent) => {
                                                this.selectedPaymentMethodId = evt.detail.value;
                                            }}">
                                        <div slot="label" class="pb-s">
                                            <span class="text-l text-body">${translate('checkout.how-would-pay')}</span>
                                        </div>
                                        ${this.paymentMethods.map(method => {
                                            if (method.isCash) {
                                                return '';
                                            }

                                            let iconPath = "";
                                            if (method.gatewayIcon) {
                                                iconPath = 'app_uploads/media/' + method.gatewayIcon.mediaPath!.replace(/^.*[\\\/]/, '');
                                            }

                                            return html`
                                                <vaadin-radio-button
                                                        theme="checkout-radio"
                                                        value="${method.id}">
                                                    <div slot="label" class="flex flex-col">
                                                        <div class="flex justify-between items-center">
                                                <span class="text-m">
                                                    ${CommonUIUtils.getStringSafeCurrentLang(method.paymentMethod, method.paymentMethodVN)}
                                                </span>
                                                            ${iconPath.length > 0 ? html`
                                                                <img src="${iconPath}"
                                                                     alt="${method.paymentMethod}">
                                                            ` : html``}
                                                        </div>
                                                    </div>
                                                </vaadin-radio-button>
                                                ${this.selectedPaymentMethodId == method.id && method.bankTransfer && method.bankTransferDetails && method.bankTransferDetails.length > 0 ? html`
                                                    <div class="bg-contrast-30 show-on-selection p-m rounded-l"
                                                         style="margin-top: -14px;">
                                                        <span>${method.bankTransferDetails}</span>
                                                    </div>
                                                ` : html``}
                                            `;
                                        })}

                                    </vaadin-radio-group>
                                </div>
                                <div class="mt-l">
                                    ${this.cartValid
                                            ? html`
                                                <vaadin-button class="w-full" theme="primary"
                                                               @click=${() => this.placeExchangeOrder()}
                                                >Place Exchange Order
                                                </vaadin-button
                                                >`
                                            : html`
                                                <vaadin-button class="w-full" theme="primary" disabled>Place Exchange
                                                    Order
                                                </vaadin-button>`}
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            <vaadin-dialog
                    theme="no-padding"
                    aria-label="Create new shipping address"
                    .opened="${this.showShippingAddressDialog}"
                    @opened-changed="${(e: CustomEvent) => {
                        this.showShippingAddressDialog = e.detail.value;
                        if (e.detail.value == false) {
                            this.currentEditShippingAddress = undefined;
                        }
                    }}"
                    ${dialogRenderer(
                            () => this.shippingDialogRenderer(),
                            [this.shippingDialogError, this.currentEditShippingAddress]
                    )}
            ></vaadin-dialog>

            <vaadin-dialog
                    aria-label="Processing Order"
                    no-close-on-esc
                    no-close-on-outside-click
                    .opened="${this.processingOrder}"
                    @opened-changed="${(e: CustomEvent) => (this.processingOrder = e.detail.value)}"
                    ${dialogRenderer(
                            () => html`
                                <vaadin-vertical-layout
                                        theme="spacing"
                                        style="width: 300px; max-width: 100%; align-items: stretch;"
                                >
                                    <span>Please Wait while your order is being processed</span>
                                </vaadin-vertical-layout>`,
                            []
                    )}
            ></vaadin-dialog>
        `;
    }

    async placeExchangeOrder() {
        if (!this.cartValid) {
            return;
        }

        if (this.processingOrder) {
            return;
        }
        this.processingOrder = true;

        const token = await this.recaptcha.execute('submit');
        var valid = await RecaptchaEndpoint.validateToken(token);
        if (!valid.result) {
            AppNotification.showError('Captcha validation failed, Please try again');
            this.processingOrder = false;
            return;
        }

        if (!this.addressId || this.addressId <= 0) {
            AppNotification.show('Please select delivery address', 'middle', 'error', 4000);

            this.processingOrder = false;
            return;
        }

        if (!this.selectedPaymentMethodId || this.selectedPaymentMethodId <= 0) {
            AppNotification.showError("Please select payment method");
            this.processingOrder = false;
            return;
        }

        let subTotal: number = localAdminExchangeCart.calculateExchangeSubtotal();
        let discount: number = localAdminExchangeCart.calculateExchangeDiscount();
        let shipping: number = this.includeShipping ? localAdminExchangeCart.calculateExchangeShipping() : 0;
        let totalTax: number = localAdminExchangeCart.calculateExchangeTotalTax(this.includeShipping);
        let total: number = subTotal + shipping + totalTax - discount;
        total = CommonUIUtils.roundUpTwoDecimals(total);

        let exchangeCart = Array.from(localAdminExchangeCart.adminExchangeCart.values());

        let result = await AdminSalesOrderEndpoint.placeExchangeOrder(
            this.salesOrderToExchange!.id!,
            this.addressId,
            exchangeCart,
            total,
            this.includeShipping,
            this.selectedPaymentMethodId
        );

        if (result.result) {
            localAdminExchangeCart.resetCart();
            this.processingOrder = false;
            AppNotification.showSuccess('Order successfully created, order no is ' + result.resultData.orderNo);
            Router.go('/secured/single-order-view/' + result.resultData.id);
        } else {
            this.addressId = -1;
            AppNotification.showError('Trouble communicating with server, please try after some time');
        }
        this.processingOrder = false;
    }

    shippingDialogRenderer = () => {
        if (!this.currentEditShippingAddress) {
            return html`
                <postal-address-form-admin
                        @on-error=${() => {
                            this.shippingDialogError = true;
                        }}
                        @on-error-reset=${() => {
                            this.shippingDialogError = false;
                        }}
                        @on-save=${() => {
                            this.refreshCustomerData();
                            this.currentEditShippingAddress = undefined;
                            this.showShippingAddressDialog = false;
                        }}
                        @on-cancel=${() => {
                            this.showShippingAddressDialog = false;
                            this.currentEditShippingAddress = undefined;
                        }}
                        .customerId=${this.customer.id!}
                        .ward="${[this.customer.billingAddress?.ward]}"
                ></postal-address-form-admin>`;
        } else {
            return html`
                <postal-address-form-admin
                        .toEditAddress=${this.currentEditShippingAddress}
                        @on-error=${() => {
                            this.shippingDialogError = true;
                        }}
                        @on-error-reset=${() => {
                            this.shippingDialogError = false;
                        }}
                        @on-save=${() => {
                            this.refreshCustomerData();
                            this.currentEditShippingAddress = undefined;
                            this.showShippingAddressDialog = false;
                        }}
                        @on-cancel=${() => {
                            this.currentEditShippingAddress = undefined;
                            this.showShippingAddressDialog = false;
                        }}
                        .customerId=${this.customer.id!}
                        .ward="${[this.customer.billingAddress?.ward]}"
                ></postal-address-form-admin>`;
        }
    };

    editShippingAddress(shippingAddr: PostalAddress) {
        this.currentEditShippingAddress = shippingAddr;
        this.showShippingAddressDialog = true;
    }

    async deleteShippingAddress(address: PostalAddress) {
        let result = await AdminCustomerEndpoint.deleteShippingAddress(address, this.salesOrderToExchange?.customer!.id!);
        if (result) {
            await this.refreshCustomerData();
        }
    }

    async refreshCustomerData() {
        this.customer = await AdminCustomerEndpoint.get(this.customer.id!);
        this.showShippingAddressDialog = false;
    }

    exchangeableExchangeSelectionChanged(exchangeCartItem: ExchangeCartItem, selected: boolean) {
        exchangeCartItem.selectedForExchange = selected;
        localAdminExchangeCart.updateCartItem(exchangeCartItem);
        this.checkIfExchangeCartValid();
    }

    exchangeVariationChanged(exchangeCartItem: ExchangeCartItem, variationId: any) {
        if (isNaN(variationId)) {
            exchangeCartItem.exhnageItem.variation = undefined;
        } else {
            variationId = Number(variationId);
            var selectedVariation: ProductVariation | undefined = undefined;
            for (let index = 0; index < exchangeCartItem.soItem.product.variations.length; index++) {
                const variation = exchangeCartItem.soItem.product.variations[index];
                if (variation.id === variationId) {
                    selectedVariation = variation;
                }
            }
        }

        exchangeCartItem.exhnageItem.variation = selectedVariation;
        localAdminExchangeCart.updateCartItem(exchangeCartItem);
        this.checkIfExchangeCartValid();
    }

    async fetchProductStock(id: number) {

        var current = await ProductEndpoint.getAvailableQuantity(id, this.salesOrderToExchange?.warehouse?.id!);
        return current ? current : 0;
    }

    isAvailableForBackOrder(product: Product) {
        if (product && product.backOrderDetails.allowBackOrders) {
            if (product.backOrderDetails.allowAllUsers) {
                return true;
            }

            if (isLoggedIn()) {
                for (let index = 0; index < product.backOrderDetails.backOrderAllowedList.length; index++) {
                    const allowedUser = product.backOrderDetails.backOrderAllowedList[index];
                    if (appStore.currentUser.id === allowedUser?.id) {
                        return true;
                    }
                }
            }

            return false;
        }

        return false;
    }

    async checkIfExchangeCartValid() {
        let exchangeCart = Array.from(localAdminExchangeCart.adminExchangeCart.values());
        let totalExchanges = 0;
        let valid = true;

        for (let index = 0; index < exchangeCart.length; index++) {
            const exchangeCartItem = exchangeCart[index];
            if (exchangeCartItem.selectedForExchange) {
                totalExchanges++;
                if (exchangeCartItem.quantity <= 0) {
                    valid = false;
                    return;
                }

                if (!exchangeCartItem.exhnageItem.variation) {
                    valid = false;
                    return;
                }
            }
        }

        if (totalExchanges <= 0) {
            valid = false;
        }

        if (!this.addressId || this.addressId <= 0) {
            valid = false;
        }

        this.cartValid = valid;
    }

    async loadOrderForExchange() {
        if (!this.salesOrderToExchange) {
            return;
        }

        localAdminExchangeCart.resetCart();
        localAdminExchangeCart.originalOrder = this.salesOrderToExchange;
        var items = this.salesOrderToExchange.items!;
        for (let index = 0; index < items.length; index++) {
            const soItem = items[index]!;
            localAdminExchangeCart.addItemToCart(soItem);
        }
    }

    async connectedCallback() {
        super.connectedCallback();
        this.classList.add('w-full', 'h-full');
        if (!isLoggedIn()) {
            Router.go('/login-register');
            return;
        }

        if (this.loadingData) {
            return;
        }

        this.loadingData = true;
        if (!this.orderId || isNaN(this.orderId) || +this.orderId < 0) {
            this.loadingData = false;
            return;
        }

        this.salesOrderToExchange = await AdminSalesOrderEndpoint.get(this.orderId);
        let operationResult = await AdminSalesOrderEndpoint.getPendingOrApprovedSalesReturnForOrderId(this.orderId);
        if (operationResult?.result) {
            this.pendingOrApprovedSalesReturn = operationResult.resultData;
            console.log(this.pendingOrApprovedSalesReturn);
        }
        this.customer = this.salesOrderToExchange.customer!;
        this.paymentMethods = await PaymentMethodEndpoint.getAllCheckoutPaymentMethods();
        await this.loadOrderForExchange();
        await this.checkIfExchangeCartValid();
        let siteKey = await RecaptchaEndpoint.getCaptchaSiteKey();
        this.recaptcha = await load(siteKey);

        this.loadingData = false;
    }
}