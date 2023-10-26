import '@vaadin/button';
import '@vaadin/checkbox';
import '@vaadin/combo-box';
import '@vaadin/dialog';
import '@vaadin/horizontal-layout';
import '@vaadin/icon';
import '@vaadin/icons';
import '@vaadin/number-field';
import '@vaadin/integer-field';
import '@vaadin/radio-group';
import '@vaadin/radio-group/vaadin-radio-button';
import {BeforeEnterObserver, PreventAndRedirectCommands, Router, RouterLocation} from '@vaadin/router';
import '@vaadin/scroller';
import '@vaadin/text-field';
import '@vaadin/vaadin-lumo-styles/vaadin-iconset';
import '@vaadin/vertical-layout';
import SalesOrder from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrder';
import Customer from 'Frontend/generated/com/xor/holdall/data/model/user/customer/Customer';
import {
    ApplicationSettingsEndpoint,
    CustomerEndpoint,
    CustomerLoyaltyPointEndpoint,
    HomePageEndpoint,
    PaymentMethodEndpoint,
    PostalEndpoint,
    ProductEndpoint,
    PromotionsEndpoint,
    RecaptchaEndpoint,
    SalesOrderEndpoint,
    UserInfoEndpoint,
    VNPostDispatchCarrierEndpoint,
    WarehouseEndpoint,
} from 'Frontend/generated/endpoints';
import {customerCart} from 'Frontend/stores/customer-cart';
import {CommonUIUtils} from 'Frontend/utils/common-ui-utils';
import {AppNotification} from 'Frontend/utils/messages/show-notifications';
import {View} from 'Frontend/view';
import {html, PropertyValues, render} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import {guard} from 'lit/directives/guard.js';
import {PmtFailedResponse} from 'razorpay-checkout';
import './components/postal-address-form';
import {load, ReCaptchaInstance} from 'recaptcha-v3';
import PostalAddress from "Frontend/generated/com/xor/holdall/data/model/postal/PostalAddress";
import CheckoutPageConditions from "Frontend/generated/com/xor/holdall/data/model/homepage/CheckoutPageConditions";
import PromotionalCoupon from "Frontend/generated/com/xor/holdall/data/model/promotions/PromotionalCoupon";
import {DialogOpenedChangedEvent} from "@vaadin/dialog";
import {isLoggedIn} from "Frontend/login/auth";
import Warehouse from "Frontend/generated/com/xor/holdall/data/model/warehouse/Warehouse";
import {warehouseStore} from "Frontend/stores/warehouse-store";
import SalesOrderShippingMethod
    from "Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrderShippingMethod";
import PaymentMethod from "Frontend/generated/com/xor/holdall/data/model/settings/PaymentMethod";
import {NumberFieldValueChangedEvent} from "@vaadin/number-field";
import "../landing/components/bread-crumb-component";
import {Binder, field} from "@hilla/form";
import PostalProvince from "Frontend/generated/com/xor/holdall/data/model/postal/PostalProvince";
import PostalDistrict from "Frontend/generated/com/xor/holdall/data/model/postal/PostalDistrict";
import PostalWard from "Frontend/generated/com/xor/holdall/data/model/postal/PostalWard";
import {query} from "lit/decorators";
import {ComboBox, ComboBoxSelectedItemChangedEvent} from "@vaadin/combo-box";
import CustomerModel from "Frontend/generated/com/xor/holdall/data/model/user/customer/CustomerModel";
import {BinderUtils} from "Frontend/utils/binder-utils";
import CartItem from "Frontend/generated/com/xor/holdall/data/model/user/customer/cart/CartItem";
import ApprovalStatus from "Frontend/generated/com/xor/groundwork/domain/model/entities/ApprovalStatus";
import {translate} from "lit-translate";
import {ProductUtils} from "Frontend/utils/product-utils";
import {languageStore} from "Frontend/stores/language-store";
import SalesOrderDeliveryType from "Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrderDeliveryType";
import DeliveryTypeCharges from "Frontend/generated/com/xor/holdall/endpoint/carrier/DeliveryTypeCharges";
import OperationResult from "Frontend/generated/com/xor/groundwork/result/OperationResult";

@customElement('checkout-page')
export class CheckoutPage extends View implements BeforeEnterObserver {
    @state()
    currentCustomer: Customer | undefined = undefined;

    @state()
    errorMessage = '';

    @state()
    showNewAddressDialog: boolean = false;

    @state()
    currentEditShippingAddress: PostalAddress | undefined = undefined;

    @state()
    selectedShippingAddressId: number = -1;

    termsAccepted: boolean = false;
    orderNotes = "";
    redInvoiceNotes = "";
    addressId: any;

    @state()
    redInvoiceSelected: boolean = false;

    paymentstatus: string = '';
    showPaymentCanceled: boolean = false;

    @state()
    orderPlaced = false;

    @state()
    orderPlacedNo: string | undefined = undefined;

    @state()
    orderError = false;

    @state()
    shippingDialogError = false;

    @state()
    processingOrder = false;

    @state()
    processingPayment = false;

    @state()
    showPaymentFailed: boolean = false;

    @state()
    loadingData: boolean = false;

    @state()
    cartValid = false;

    @state()
    isBackOrder = false;

    @state()
    checkoutPageConditions: CheckoutPageConditions[] = [];

    @state()
    couponDialogOpened = false;

    @state()
    couponTotalDiscount = 0;

    @state()
    selectedPaymentMethodId: number | undefined = undefined;

    @state()
    shippingMethod: SalesOrderShippingMethod | undefined = undefined;

    @state()
    deliveryType: SalesOrderDeliveryType | undefined = undefined;

    @state()
    deliveryTypesAvailable: DeliveryTypeCharges[] | undefined = undefined;

    @state()
    deliveryTypesError: string | undefined = '';

    @state()
    fetchingDeliveryTypes = false;


    recaptcha: ReCaptchaInstance = {} as ReCaptchaInstance;

    private enteredCouponCode = "";

    @state()
    private warehouse: Warehouse | undefined = undefined;
    private paymentMethods: PaymentMethod[] = [];

    @state()
    private loyaltyPointsRedeemed: number = 0;

    private maxLoyaltyPointsRedemption: number = 0;

    @state()
    private maxLoyaltyPointsCanRedeem: number = 0;

    private loyaltyPoints: number = 0;

    @state()
    selectedProvince: PostalProvince | null | undefined = undefined;

    @state()
    selectedDistrict: PostalDistrict | null | undefined = undefined;

    @state()
    selectedPostalWard: PostalWard | null | undefined = undefined;

    @query("#province-district-combo")
    provinceCombo: any;

    @query("#postal-district-combo")
    districtCombo: any;

    @query("#postal-ward-combo")
    wardCombo: any;

    @state()
    provinceData: PostalProvince[] = [];

    @state()
    districtData: PostalDistrict[] = [];

    @state()
    wardsData: PostalWard[] = [];

    private customerBinder = new Binder<Customer, CustomerModel>(this, CustomerModel);

    constructor() {
        super();
        BinderUtils.setupCustomerBinder(this.customerBinder);
    }

    render() {
        if (this.loadingData) {
            return html`
                <div class="mt-xl"></div>
                <div class="xorapp-page-loading-indicator"></div>`;
        }

        if (this.orderError) {
            return html`
                <div class="container min-h-70vh flex items-center justify-center">
                    <div class="flex flex-col content-center items-center p-l m-l mt-xl">
                        <h1 class="m-0 mb-m text-error">
                            <vaadin-icon icon="vaadin:close-circle"></vaadin-icon>
                        </h1>
                        <h2 class="text-error">Your order can not be processed, Please try again</h2>
                        <span class="text-error">Unable to process order</span>
                    </div>
                </div>`;
        }

        if (this.orderPlaced) {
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

        if (this.showPaymentFailed || this.showPaymentCanceled) {
            return html`
                <div class="container min-h-70vh flex items-center justify-center">
                    <div class="flex flex-col content-center items-center p-l m-l">
                        <h1 class="m-0 mb-m text-error">
                            <vaadin-icon icon="vaadin:close-circle"></vaadin-icon>
                        </h1>
                        <h1 class="m-0">Sorry! Your payment has failed.</h1>
                        <span class="mb-m">Please try again</span>
                        <vaadin-button theme="primary primary-frontend" @click="${() => Router.go('/shop')}">Browse Products
                        </vaadin-button>
                    </div>
                </div>`;
        }

        let userCart = Array.from(customerCart.userCart.values());
        if (userCart.length <= 0) {
            return html`
                <div class="container min-h-70vh flex items-center justify-center">
                    <div class="flex flex-col content-center items-center p-l m-l">
                        <h1 class="m-0 mb-m text-success text-3xl">
                            <vaadin-icon icon="vaadin:clock"></vaadin-icon>
                        </h1>
                        <h1 class="m-0">Your Payment is under review.</h1>
                        <span class="mb-m"
                        >Please chceck in the <strong>Orders</strong> section of
            <strong><a href="/my-account">My Account</a></strong> for further updates</span
                        >
                    </div>
                </div>`;
        }

        let subTotal = customerCart.calculateCartSubtotal();
        let discount = customerCart.calculateCartDiscount();
        let loyaltyDiscount = customerCart.calculateLoyaltyDiscount();
        let shipping = customerCart.shippingCharges;

        let totalTax = customerCart.calculateTotalTax();
        let total: number = subTotal + shipping + totalTax - discount - loyaltyDiscount;
        total = CommonUIUtils.roundUpTwoDecimals(total);

        // let shippingAddresses = this.currentCustomer.shippingAddresses?.filter((addr) => {
        //   return addr?.address.state === billingAddress.state;
        // });

        let shippingAddresses = this.currentCustomer?.shippingAddresses!;

        let isXSScreen = false;
        let isSmallScreen = false;
        if (window.screen) {
            isSmallScreen = window.screen.availWidth < 1025;
        }

        return html`
            <bread-crumb-component .crumbText="${'Checkout'}"></bread-crumb-component>
            <div class="flex flex-row ${(!isSmallScreen && !isXSScreen) ? 'gap-xl' : ''} p-xl p-s-xs">
                <div class="flex-1 flex flex-col gap-m px-xl">
                    <div class="flex flex-col gap-s">
                        <span class="text-xl">${translate("checkout.have-promotion")}</span>
                        <vaadin-text-field class="flex-1" theme="checkout-field"
                                           @value-changed="${(evt: CustomEvent) => {
                                               this.enteredCouponCode = evt.detail.value;
                                           }}">

                            <vaadin-button slot="suffix" theme="primary primary-frontend" class="text-primary-contrast"
                                           @click="${() => this.validateCoupon()}">${translate("global.apply")}
                                Coupon
                            </vaadin-button>
                        </vaadin-text-field>

                    </div>
                    ${this.currentCustomer ? html`
                        <div class="flex flex-col gap-s">
                            <span class="text-xl">${translate("checkout.loyalty-points-avail")}
                                : ${CommonUIUtils.roundUpTwoDecimals(this.loyaltyPoints)}</span>
                            <vaadin-number-field placeholder="Points to redeem" class="w-full"
                                                 .max="${this.maxLoyaltyPointsCanRedeem}"
                                                 .value="${this.loyaltyPointsRedeemed > 0 ? this.loyaltyPointsRedeemed : ''}"
                                                 @value-changed="${(evt: NumberFieldValueChangedEvent) => {
                                                     let pointsEntered = +evt.detail.value;
                                                     if (pointsEntered <= this.maxLoyaltyPointsCanRedeem) {
                                                         this.updateLoyaltyPoints(pointsEntered)
                                                     } else {
                                                         this.updateLoyaltyPoints(this.maxLoyaltyPointsCanRedeem)
                                                     }
                                                 }}">
                                <vaadin-button slot="suffix" class="text-primary-contrast" theme="primary primary-frontend small"
                                               @click="${() => {
                                                   console.warn(this.maxLoyaltyPointsRedemption);
                                                   if (this.loyaltyPoints > this.maxLoyaltyPointsRedemption) {
                                                       this.updateLoyaltyPoints(this.maxLoyaltyPointsRedemption)
                                                   } else {
                                                       this.updateLoyaltyPoints(this.loyaltyPoints)
                                                   }
                                               }}">Max
                                </vaadin-button>
                            </vaadin-number-field>
                        </div>` : html``}

                    ${!this.currentCustomer ? html`
                        <div class="flex flex-col gap-m mt-m">
                            <span class="text-l text-body">${translate("checkout.enter-name-address")}:</span>
                            <vaadin-form-layout .responsiveSteps="${[
                                {minWidth: 0, columns: 1},
                                {minWidth: '500px', columns: 2}]}">

                                <vaadin-text-field theme="checkout-field"
                                                   placeholder="${translate('global.first-name')}"
                                                   ${field(this.customerBinder.model.firstName)}></vaadin-text-field>
                                <vaadin-text-field theme="checkout-field"
                                                   placeholder="${translate('global.last-name')}"
                                                   ${field(this.customerBinder.model.lastName)}></vaadin-text-field>
                                <vaadin-text-field theme="checkout-field"
                                                   placeholder="${translate('global.mobile-no')}"
                                                   ${field(this.customerBinder.model.mobileNo)}></vaadin-text-field>
                                <vaadin-email-field theme="checkout-field" placeholder="Email"
                                                    ${field(this.customerBinder.model.email)}
                                                    error-message="Enter a valid email address"></vaadin-email-field>
                                <vaadin-combo-box
                                        theme="checkout-field"
                                        id="postal-province-combo"
                                        .items="${this.provinceData}"
                                        item-label-path="name"
                                        placeholder="${translate('global.city')}"
                                        @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<PostalProvince>) => {
                                            this.selectedProvince = evt.detail.value;
                                            this.updateDistrictData().then();
                                        }}"
                                ></vaadin-combo-box>
                                <vaadin-combo-box
                                        theme="checkout-field"
                                        ?disabled="${!this.selectedProvince}"
                                        id="postal-district-combo"
                                        .items="${this.districtData}"
                                        item-label-path="name"
                                        placeholder="${translate('global.district')}"
                                        @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<PostalDistrict>) => {
                                            this.selectedDistrict = evt.detail.value;
                                            this.updateWardData().then();
                                        }}"
                                ></vaadin-combo-box>
                                <vaadin-combo-box
                                        theme="checkout-field"
                                        colspan="2"
                                        ?disabled="${!this.selectedDistrict}"
                                        id="postal-ward-combo"
                                        item-label-path="wardName"
                                        placeholder="${translate('global.ward')}"
                                        .selectedItem=${null}
                                        .items="${this.wardsData}"
                                        ${field(this.customerBinder.model.billingAddress.ward)}
                                        @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<PostalWard>) => {
                                            this.selectedPostalWard = evt.detail.value;
                                            this.calculateShippingCharges(this.selectedPostalWard).then();
                                        }}"
                                ></vaadin-combo-box>
                                <vaadin-text-field theme="checkout-field"
                                                   placeholder="${translate('global.address')}"
                                                   colspan="2"
                                                   ${field(this.customerBinder.model.billingAddress.street)}></vaadin-text-field>

                            </vaadin-form-layout>
                        </div>` : ''
                    }


                    <vaadin-radio-group
                            label="Shipping Method"
                            theme="checkout-radio-group"
                            @value-changed="${(evt: CustomEvent) => {
                                this.shippingMethod = evt.detail.value;
                            }}">

                        <div slot="label" class="pb-s">
                            <span class="text-l text-body">${translate("shipping.shipping-method")}</span>
                        </div>

                        <vaadin-radio-button
                                theme="checkout-radio"
                                value="${SalesOrderShippingMethod.SELF_PICKUP}">
                            <div slot="label" class="flex flex-col">
                                <span class="text-m text-body">${translate("shipping.self-pickup")}</span>
                            </div>
                        </vaadin-radio-button>

                        <vaadin-radio-button
                                theme="checkout-radio"
                                value="${SalesOrderShippingMethod.DELIVER_TO_ADDRESS}">
                            <div slot="label" class="flex flex-col">
                                <span class="text-m text-body">${translate("shipping.ship-to-address")}</span>
                            </div>
                        </vaadin-radio-button>
                    </vaadin-radio-group>

                    <div>
                        ${this.shippingMethod === SalesOrderShippingMethod.DELIVER_TO_ADDRESS ?
                                html`
                                    <div class="flex flex-col gap-m">

                                        ${this.currentCustomer ? html`
                                            <div class="shipping-details flex flex-col">
                                                ${this.shippingMethod === SalesOrderShippingMethod.DELIVER_TO_ADDRESS ?
                                                        html`
                                                            <span class="text-l text-body pt-l">Select Shipping Address</span>
                                                            <div class="shipping-details-data border-b border-contrast-10 pb-m mb-m flex">
                                                                <vaadin-radio-group
                                                                        theme="address-card-group"
                                                                        class="relative mb-m flex-1"
                                                                        @value-changed=${(evt: CustomEvent) => {
                                                                            this.addressId = evt.detail.value;
                                                                            this.calculateShippingCharges(undefined).then();
                                                                        }}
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
                                                                                        <vaadin-radio-button
                                                                                                theme="address-card"
                                                                                                value="${shippingAddr?.id!}"
                                                                                                checked>
                                                                                            <div
                                                                                                    slot="label"
                                                                                                    class="address-card-container address-card-container-checkout flex flex-col border border-contrast-30 rounded-l mr-s p-s"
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
                                                                                        <vaadin-radio-button
                                                                                                theme="address-card"
                                                                                                value="${shippingAddr?.id!}">
                                                                                            <div
                                                                                                    slot="label"
                                                                                                    class="address-card-container address-card-container-checkout flex flex-col border border-contrast-30 rounded-l mr-s p-s"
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
                                                                                <div class="p-m bg-error-10 text-l text-error">
                                                                                    Please add shipping address
                                                                                </div>`}
                                                                </vaadin-radio-group>
                                                            </div>
                                                            <vaadin-button theme="primary"
                                                                           @click="${() => (this.showNewAddressDialog = true)}"
                                                            >
                                                                <vaadin-icon class="mb-xs mr-s"
                                                                             icon="lumo:plus"></vaadin-icon>
                                                                Create new shipping
                                                                address
                                                            </vaadin-button
                                                            >
                                                        ` : this.shippingMethod === SalesOrderShippingMethod.SELF_PICKUP ? html`
                                                        ` : ''}

                                            </div>` : ''}

                                        ${this.deliveryTypesAvailable && this.deliveryTypesAvailable.length > 0 ? html`
                                            <vaadin-radio-group
                                                    label=""
                                                    theme="checkout-radio-group"
                                                    @value-changed="${(evt: CustomEvent) => {
                                                        this.deliveryTypeChanged(evt.detail.value);
                                                    }}">

                                                ${this.deliveryTypesAvailable.map(deliveryTpe => {
                                                    if (deliveryTpe.deliveryType == SalesOrderDeliveryType.STANDARD_DELIVERY ||
                                                            deliveryTpe.deliveryType == SalesOrderDeliveryType.EXPRESS_DELIVERY) {
                                                        return html`
                                                            <vaadin-radio-button
                                                                    theme="checkout-radio"
                                                                    value="${deliveryTpe.deliveryType}"
                                                            >
                                                                <div slot="label" class="flex justify-between">
                                                                    <span class="text-m text-body">${deliveryTpe.deliveryType == SalesOrderDeliveryType.STANDARD_DELIVERY ?
                                                                            'Standard Delivery' : 'Express Delivery'}</span>
                                                                    <span class="text-m text-body">${CommonUIUtils.formatToCurrencyStandard(deliveryTpe.charges)}</span>
                                                                </div>

                                                            </vaadin-radio-button>`;
                                                    }

                                                    return '';
                                                })}
                                            </vaadin-radio-group>
                                        ` : html`
                                            ${!this.deliveryTypesAvailable || this.deliveryTypesAvailable.length <= 0 ?
                                                    html`
                                                        <div class="p-m bg-error-10 border border-error-50 rounded-m">
                                                            <span class="text-s text-error">${this.deliveryTypesError ? this.deliveryTypesError :
                                                                    'Address is not serviceable, please select self pickup option'}</span>
                                                        </div>` : ''}

                                        `}
                                    </div>` :
                                this.shippingMethod === SalesOrderShippingMethod.SELF_PICKUP ?
                                        html`
                                            <div class="billing-details pt-m flex flex-col gap-s">
                                                <span class="text-m">Please pick your order from below address.</span>
                                                <div class="flex text-m flex-col p-s border border-contrast-30 rounded-l  mb-m">
                                                    <span class="text-l">${this.warehouse?.name}</span>
                                                    ${this.warehouse ? CommonUIUtils.parsePostalAddressInStringHTML(this.warehouse.address)
                                                            : ''}
                                                </div>
                                            </div>` : ''}
                    </div>
                    <div>
                        <div class="flex flex-col pb-s">
                            <vaadin-text-area theme="checkout-field"
                                              placeholder="${translate('checkout.order-note')} (Optional)"
                                              @value-changed="${(evt: CustomEvent) => {
                                                  this.orderNotes = evt.detail.value;
                                              }}"></vaadin-text-area>

                            <vaadin-radio-group
                                    theme="vertical checkout-radio-group"
                                    @value-changed="${(evt: CustomEvent) => {
                                        this.selectedPaymentMethodId = evt.detail.value;
                                    }}"
                            >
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

                    </div>
                </div>
                <div class="order-summary flex-1 flex flex-col px-xl">
                    <span class="text-xxl font-bold">${translate("checkout.order-summary")}</span>
                    <div class="cart-items-container">
                        <ul class="list-none p-0">
                            ${userCart.map((cartItem) => {
                                let hasVariation = cartItem.variation != undefined;
                                let salePrice = 0;
                                salePrice =
                                        cartItem.variation != undefined ? cartItem.variation?.price.price! : cartItem.product.price.price!;
                                let oldPrice: number | undefined = 0;
                                oldPrice =
                                        cartItem.variation != undefined ? cartItem.variation?.price.oldPrice : cartItem.product.price.oldPrice;

                                let tax = hasVariation ? cartItem.variation?.price.taxClass! : cartItem.product.price.taxClass!;

                                return html`
                                    <li class="flex justify-between cart-item-container gap-l py-m border-b border-contrast-10 gap-0-xs">
                                        <a href=${'/product-view/' + cartItem.product.seoDetails.permanentLink}
                                           target="_blank"
                                           rel="noopener noreferrer">
                                            <img class="image-s"
                                                 src="${
                                                         (cartItem.product.featuredImage
                                                                 ? 'app_uploads/media/' + cartItem.product.featuredImage!.mediaPath!.replace(/^.*[\\\/]/, '')
                                                                 : '/images/no-image.png')}"
                                                 alt=""
                                            />
                                        </a>
                                        <div class="cart-item-details flex-1 flex flex-col gap-s">
                                                <span class="text-l">
                                                    <a class="text-body"
                                                       href=${'/product-view/' + cartItem.product.seoDetails.permanentLink}
                                                       target="_blank"
                                                       rel="noopener noreferrer"
                                                    >${hasVariation
                                                            ? cartItem.variation?.name
                                                            : cartItem.product.name}</a
                                                    >
                                                </span>
                                            <div class="grid grid-cols-1 gap-0">
                                                    <!--${hasVariation ?
                                                        Object.keys(cartItem.variation?.itemAttrMap!).map((key) => {
                                                            const value = cartItem.variation?.itemAttrMap[key];
                                                            return html`
                                                                <div class="flex">
                                                                        <span class="text-m text-body mr-xs text-secondary">${key}
                                                                            :</span>
                                                                    <span class="text-m text-body mr-xs">${value}</span>
                                                                </div>`;
                                                        }) : html``}-->
                                                <div class="flex">
                                                    <span class="text-m text-body mr-s pt-s text-secondary">${translate("global.quantity")}
                                                        :</span>
                                                    <vaadin-integer-field
                                                            class="mr-m"
                                                            value="${cartItem.quantity}"
                                                            has-controls
                                                            min="0"
                                                            max=${cartItem.variation ? cartItem.variation.maxQuantitySingleOrder : cartItem.product.maxQuantitySingleOrder}
                                                            @value-changed=${(evt: CustomEvent) => {
                                                                if (+evt.detail.value != cartItem.quantity) {
                                                                    customerCart.updateCartItem(cartItem, +evt.detail.value);
                                                                    this.checkIfCartValid();
                                                                }
                                                            }}
                                                    ></vaadin-integer-field>
                                                    <!--<span class="text-m text-body mr-xs">${cartItem.quantity}</span>-->
                                                </div>
                                            </div>
                                            <div class="flex gap-s">
                                                <span class="text-l ml-xs font-bold">${CommonUIUtils.formatToCurrencyStandard(salePrice)}</span>
                                                ${oldPrice && oldPrice > 0 ? html`<span
                                                        class="text-m ml-xs text-line-through text-secondary">
                                                        ${CommonUIUtils.formatToCurrencyStandard(oldPrice)}</span>` : html``}
                                            </div>
                                        </div>
                                    </li>`;
                            })}
                        </ul>
                    </div>

                    <div class="flex flex-col gap-s border-b border-contrast-20 pb-m">
                        <div class="flex justify-between">
                            <span class="text-l">${translate("global.subtotal")}</span>
                            <span class="text-l text-secondary">${CommonUIUtils.formatToCurrencyStandard(subTotal)}</span>
                        </div>
                        <div class="flex justify-between">
                            <span class="text-l">${translate("global.discount")}</span>
                            <span class="text-l text-secondary">${CommonUIUtils.formatToCurrencyStandard(discount)}</span>
                        </div>
                        <div class="flex justify-between">
                            <span class="text-l">${translate("checkout.loyalty-points")}</span>
                            <span class="text-l text-secondary">${CommonUIUtils.formatToCurrencyStandard(loyaltyDiscount)}</span>
                        </div>
                        <div class="flex justify-between">
                            <span class="text-l">${translate("checkout.delivery-handling")}</span>
                            <span class="text-l text-secondary">${shipping > 0 ? (CommonUIUtils.formatToCurrencyStandard(shipping)) : (CommonUIUtils.formatToCurrencyStandard(0))}</span>
                        </div>
                    </div>
                    <div class="flex justify-between border-b border-contrast-20 py-m">
                        <span class="text-xl">${translate("global.total")}</span>
                        <span class="text-xl">${CommonUIUtils.formatToCurrencyStandard(total)}</span>
                    </div>

                    <div class="mt-l flex flex-col">
                        <div class="flex flex-col">
                            ${this.checkoutPageConditions && this.checkoutPageConditions.length > 0 ?
                                    html`
                                        <ul class="p-0 pl-l">
                                            ${this.checkoutPageConditions.map(checkoutPageCondition => html`
                                                <li>${checkoutPageCondition.checkoutCondition}</li>`)}
                                        </ul>` :
                                    html``}
                        </div>
                        <div class="flex flex-col py-m">
                            <div class="p-m border border-contrast-20 rounded-l bg-base z-index-1">
                                <vaadin-checkbox theme="checkout-check"
                                                 @checked-changed=${(evt: CustomEvent) => (this.redInvoiceSelected = evt.detail.value)}
                                                 label="${translate("checkout.red-invoice")}"
                                >
                                </vaadin-checkbox>
                            </div>
                            ${this.redInvoiceSelected ? html`
                                <div class="p-m bg-contrast-20 flex" style="margin-top: -10px">
                                    <vaadin-text-area class="flex-1"
                                                      label="${translate("checkout.red-invoice-details")}"
                                                      @value-changed="${(evt: CustomEvent) => {
                                                          this.redInvoiceNotes = evt.detail.value;
                                                      }}"></vaadin-text-area>
                                </div>` : html``}

                        </div>
                        <div class="p-m border border-contrast-20 rounded-l bg-base">
                            <vaadin-checkbox
                                    theme="checkout-check"
                                    @checked-changed=${(evt: CustomEvent) => (this.termsAccepted = evt.detail.value)}
                                    label="${translate('checkout.accept-terms')}"
                            ></vaadin-checkbox>
                        </div>
                    </div>
                    <div class="mt-l">
                        <vaadin-button class="w-full h-xl" theme="bordered" @click=${() => this.placeOrder()}>
                            ${translate('global.place-order')}
                        </vaadin-button>
                    </div>
                </div>
            </div>

            <vaadin-dialog
                    theme="no-padding"
                    aria-label="Create new shipping address"
                    .opened="${this.showNewAddressDialog}"
                    @opened-changed="${(e: CustomEvent) => {
                        this.showNewAddressDialog = e.detail.value;
                    }}"
                    .renderer="${guard([this.shippingDialogError, this.currentEditShippingAddress], () => this.dialogRenderer)}"
            ></vaadin-dialog>

            <vaadin-dialog
                    aria-label="Processing Order"
                    no-close-on-esc
                    no-close-on-outside-click
                    .opened="${this.processingOrder}"
                    @opened-changed="${(e: CustomEvent) => (this.processingOrder = e.detail.value)}"
                    .renderer="${guard([], () => (root: HTMLElement) => {
                        render(
                                html`
                                    <vaadin-vertical-layout theme="spacing"
                                                            style="width: 300px; max-width: 100%; align-items: stretch;">
                                        <span>Please Wait while your order is being processed</span>
                                    </vaadin-vertical-layout>
                                `,
                                root
                        );
                    })}"
            ></vaadin-dialog
            >
            <vaadin-dialog
                    aria-label="Processing Payment"
                    no-close-on-esc
                    no-close-on-outside-click
                    .opened="${this.processingPayment}"
                    @opened-changed="${(e: CustomEvent) => (this.processingPayment = e.detail.value)}"
                    .renderer="${guard([], () => (root: HTMLElement) => {
                        render(
                                html`
                                    <vaadin-vertical-layout theme="spacing"
                                                            style="width: 300px; max-width: 100%; align-items: stretch;">
                                        <span>Please Wait while your order is being processed</span>
                                    </vaadin-vertical-layout>
                                `,
                                root
                        );
                    })}"
            ></vaadin-dialog>

            <vaadin-dialog
                    .opened="${this.couponDialogOpened}"
                    @opened-changed="${(event: DialogOpenedChangedEvent) => {
                        this.couponDialogOpened = event.detail.value;
                    }}"
                    .renderer="${guard([this.couponTotalDiscount], () => (root: HTMLElement) => {
                        render(
                                html`
                                    <vaadin-vertical-layout theme="spacing"
                                                            style="width: 300px; max-width: 100%; align-items: stretch;">
                                        <span class="text-success text-xl text-center font-bold">Coupon Applied!</span>
                                        <span class="text-success text-xl text-center">You saved ${this.couponTotalDiscount}</span>
                                    </vaadin-vertical-layout>
                                `,
                                root
                        );
                    })}"
            ></vaadin-dialog>

            <vaadin-dialog
                    aria-label="Fetching shipping charges"
                    no-close-on-esc
                    no-close-on-outside-click
                    .opened="${this.fetchingDeliveryTypes}"
                    @opened-changed="${(e: CustomEvent) => (this.fetchingDeliveryTypes = e.detail.value)}"
                    .renderer="${guard([], () => (root: HTMLElement) => {
                        render(
                                html`
                                    <vaadin-vertical-layout theme="spacing"
                                                            style="width: 300px; max-width: 100%; align-items: stretch;">
                                        <span>Please Wait while we calculate best shipping options available for your address</span>
                                    </vaadin-vertical-layout>
                                `,
                                root
                        );
                    })}"
            ></vaadin-dialog>
        `;
    }

    async checkIfCartValid() {
        let userCart = Array.from(customerCart.userCart.values());
        for (let cartItem of userCart) {
            if (cartItem.variation) {
                cartItem.variation.itemAttrMap = await ProductEndpoint.getAttrItemMap(cartItem.variation.id!);
            }
        }
        let valid = true;
        let backOrder = false;

        for (let index = 0; index < userCart.length; index++) {
            const cartItem = userCart[index];
            let hasVariation = cartItem.variation != undefined;
            let isAvailableForBackOrder = ProductUtils.isProductAvailableForBackOrder(hasVariation ? cartItem.variation! : cartItem.product);
            let currentStock = await this.fetchProductStock(hasVariation ? cartItem.variation?.id! : cartItem.product.id!);

            if (!isAvailableForBackOrder && currentStock < cartItem.quantity) {
                valid = false;
            }

            if (isAvailableForBackOrder && currentStock < cartItem.quantity) {
                backOrder = true;
            }
        }

        this.isBackOrder = backOrder;
        this.cartValid = valid;
    }

    private updateLoyaltyPoints(loyaltyPoints: number) {
        this.loyaltyPointsRedeemed = loyaltyPoints;
        customerCart.applyLoyaltyPointsToCurrentCart(this.loyaltyPointsRedeemed);
    }

    async fetchProductStock(id: number) {
        let current = await ProductEndpoint.getAvailableQuantity(id, warehouseStore.warehouseId);
        return current ? current : 0;
    }

    async deleteShippingAddress(address: PostalAddress) {
        if (!this.currentCustomer) {
            return;
        }

        let result = await CustomerEndpoint.deleteShippingAddress(address, this.currentCustomer.id!);
        if (result) {
            this.refreshCustomerData();
        }
    }

    editShippingAddress(shippingAddr: PostalAddress) {
        this.currentEditShippingAddress = shippingAddr;
        this.showNewAddressDialog = true;
    }

    dialogRenderer = (root: HTMLElement) => {
        if (!this.currentEditShippingAddress) {
            return render(
                html`
                    <postal-address-form
                            @on-error=${() => {
                                this.shippingDialogError = true;
                            }}
                            @on-error-reset=${() => {
                                this.shippingDialogError = false;
                            }}
                            @on-save=${(evt: CustomEvent) => {
                                this.selectedShippingAddressId = evt.detail.createdAddressId;
                                this.refreshCustomerData();
                            }}
                            @on-cancel=${() => {
                                this.showNewAddressDialog = false;
                            }}
                            .currentCustomer=${this.currentCustomer}
                            .ward="${[this.currentCustomer?.billingAddress?.ward]}"
                    ></postal-address-form>`,
                root
            );
        } else {
            return render(
                html`
                    <postal-address-form
                            .toEditAddress=${this.currentEditShippingAddress}
                            @on-error=${() => {
                                this.shippingDialogError = true;
                            }}
                            @on-error-reset=${() => {
                                this.shippingDialogError = false;
                                this.currentEditShippingAddress = undefined;
                            }}
                            @on-save=${(evt: CustomEvent) => {
                                this.currentEditShippingAddress = undefined;
                                this.selectedShippingAddressId = evt.detail.createdAddressId;
                                this.refreshCustomerData();
                            }}
                            @on-cancel=${() => {
                                this.currentEditShippingAddress = undefined;
                                this.showNewAddressDialog = false;
                            }}
                            .currentCustomer=${this.currentCustomer}
                            .ward="${[this.currentCustomer?.billingAddress?.ward]}"
                    ></postal-address-form>`,
                root
            );
        }
    };

    async placeOrder() {
        if (!this.cartValid) {
            return;
        }

        if (this.processingOrder) {
            return;
        }
        this.processingOrder = true;

        // const token = await this.recaptcha.execute('submit');
        // let valid = await RecaptchaEndpoint.validateToken(token);
        // if (!valid.result) {
        //     AppNotification.showError('Captcha validation failed, Please try again');
        //     this.processingOrder = false;
        //     return;
        // }

        if (!this.termsAccepted) {
            AppNotification.showError('Please accept terms and conditions');
            this.processingOrder = false;
            return;
        }

        if (this.redInvoiceSelected && (!this.redInvoiceNotes || this.redInvoiceNotes.length < 0)) {
            AppNotification.showError('Please add details required for red invoice');
            this.processingOrder = false;
            return;
        }

        let selectedPM = this.getCurrentSelectedPaymentMethod();
        if (!selectedPM) {
            AppNotification.showError('Please select payment method', 4000)
            this.processingOrder = false;
            return;
        }

        if (!this.shippingMethod || this.shippingMethod.length <= 0) {
            AppNotification.showError('Please select shipping method', 4000)
            this.processingOrder = false;
            return;
        }

        if (this.shippingMethod === SalesOrderShippingMethod.DELIVER_TO_ADDRESS) {
            if (!this.deliveryType || this.deliveryType.length <= 0) {
                if (!this.deliveryTypesAvailable || this.deliveryTypesAvailable.length <= 0) {
                    AppNotification.showError('Your address is not eligible for delivery, please select different address or self pickup option',
                        4000);
                } else {
                    AppNotification.showError('Please select delivery option, standard or express delivery',
                        4000);
                }
                this.processingOrder = false;
                return;
            }
        }

        let result = undefined;
        if (this.currentCustomer) {
            if ((this.shippingMethod === SalesOrderShippingMethod.DELIVER_TO_ADDRESS)
                && !this.addressId || this.addressId <= 0) {
                AppNotification.showError('Please select delivery address', 4000)
                this.processingOrder = false;
                return;
            }

            result = await this.placeOrderLoggedIn();
            this.processingOrder = false;
        } else {
            const valid = await this.customerBinder.validate();
            if (valid.length > 0) {
                this.processingOrder = false;
                return;
            }

            let customer = this.customerBinder.value;
            customer.approvalStatus = ApprovalStatus.APPROVED;

            let cartItems: Array<CartItem> = new Array<CartItem>();
            for (let cartItem of customerCart.userCart) {
                cartItems.push(cartItem);
            }

            if (!cartItems || cartItems.length <= 0) {
                AppNotification.showError('Please add items to cart', 4000)
                this.processingOrder = false;
                return;
            }

            result = await this.placeOrderNotLoggedIn(customer, cartItems);
            this.processingOrder = false;
        }

        if (result.result) {
            this.orderPlaced = true;
            this.orderPlacedNo = (result.resultData as SalesOrder).orderNo;
            await customerCart.refreshCart();
            await this.performPayment(result.resultData!);

        } else {
            AppNotification.showError('Trouble communicating with server, please try after some time', 4000)
        }
        this.processingOrder = false;
    }

    async placeOrderNotLoggedIn(customer: Customer, cartItems: Array<CartItem>) {
        let selectedPM = this.getCurrentSelectedPaymentMethod();
        return await SalesOrderEndpoint.placeOrderGuest(customer, cartItems,
            warehouseStore.warehouseId, selectedPM!, this.enteredCouponCode,
            this.shippingMethod, this.deliveryType, customerCart.shippingCharges,
            this.orderNotes, this.redInvoiceNotes);
    }

    async placeOrderLoggedIn() {
        let selectedPM = this.getCurrentSelectedPaymentMethod();
        let pointsRedeemed = this.loyaltyPointsRedeemed ? this.loyaltyPointsRedeemed : 0;
        return await SalesOrderEndpoint.placeOrderForCurrentCart(this.addressId,
            warehouseStore.warehouseId, selectedPM!, this.enteredCouponCode,
            this.shippingMethod, this.deliveryType, customerCart.shippingCharges,
            this.orderNotes, this.redInvoiceNotes, pointsRedeemed);
    }

    private getCurrentSelectedPaymentMethod(): PaymentMethod | undefined {
        let selectedPM: PaymentMethod | undefined = undefined;
        for (let paymentMethod of this.paymentMethods) {
            if (paymentMethod.id == this.selectedPaymentMethodId) {
                selectedPM = paymentMethod;
            }
        }

        return selectedPM;
    }

    async performPayment(order: SalesOrder) {
        let total = order.totalAmount!;
        let selectedPM = this.getCurrentSelectedPaymentMethod();
        if (selectedPM?.paymentGateway) {
            await this.performGatewayPayment(total, order, selectedPM);
        }
    }

    async performGatewayPayment(total: number, order: SalesOrder, selectedPM: PaymentMethod) {
        let result = await SalesOrderEndpoint.createPaymentGatewayURL(total, languageStore.selectedLanguage, order, selectedPM);
        if (!result.result) {
            AppNotification.showError(result.message!);
            this.orderError = true;
            await SalesOrderEndpoint.revertOrder(order, 'Invalid user details');
            return;
        }

        let updatedOrder = result.resultData as SalesOrder;
        if (!updatedOrder.paymentInfo.paymentURL || updatedOrder.paymentInfo.paymentURL.length <= 0) {
            AppNotification.showError("Payment url generation failed please try after some time");
            this.orderError = true;
            return;
        }

        console.warn("Url:" + updatedOrder.paymentInfo.paymentURL);
        if (selectedPM.paymentGateway) {
            window.open(updatedOrder.paymentInfo.paymentURL);
        }
    }

    async paymentFailed(order: SalesOrder, response: PmtFailedResponse) {
        await SalesOrderEndpoint.paymentFailed(order, response.error.reason);
        this.showPaymentFailed = true;
    }

    async paymentFailedError(order: SalesOrder, error: string) {
        await SalesOrderEndpoint.paymentFailed(order, error);
        this.showPaymentFailed = true;
    }

    async refreshCustomerData() {
        this.loadingData = true;
        this.currentCustomer = await UserInfoEndpoint.getCurrentCustomerInfo();
        this.loadingData = false;
    }

    async connectedCallback() {
        super.connectedCallback();
        if (isLoggedIn()) {
            this.loyaltyPoints = await CustomerLoyaltyPointEndpoint.getLoyaltyPoints();
            let appSettings = await ApplicationSettingsEndpoint.getApplicationSettings();
            if (appSettings && appSettings.maxLoyaltyPointsRedemptionSingleOrderCustomer) {
                this.maxLoyaltyPointsRedemption = appSettings.maxLoyaltyPointsRedemptionSingleOrderCustomer;
                this.maxLoyaltyPointsCanRedeem = this.maxLoyaltyPointsRedemption;
            } else {
                this.maxLoyaltyPointsRedemption = 0;
            }
            await this.refreshCustomerData();
        } else {
            this.provinceData = await PostalEndpoint.getProvinces();
        }

        this.paymentMethods = await PaymentMethodEndpoint.getAllCheckoutPaymentMethods();
        this.checkoutPageConditions = await HomePageEndpoint.getCheckoutPageConditions();
        let siteKey = await RecaptchaEndpoint.getCaptchaSiteKey();
        this.recaptcha = await load(siteKey);

        this.warehouse = await WarehouseEndpoint.getById(warehouseStore.warehouseId);
    }

    async onBeforeEnter(_location: RouterLocation, _commands: PreventAndRedirectCommands, _router: Router) {
        await this.checkIfCartValid();

        if (!_location.params.paymentstatus) {
            if (!isNaN(+_location.params.orderid)) {
                SalesOrderEndpoint.hardDeleteOrder(+_location.params.orderid);
                this.showPaymentCanceled = true;
            }
            return;
        }

        if (isNaN(+_location.params.paymentstatus)) {
            this.paymentstatus = _location.params.paymentstatus.toString();

            if (this.paymentstatus == 'success') {
                this.addressId = -1;
                this.termsAccepted = false;
                return _commands.redirect('/order-confirmation/');
            } else if (this.paymentstatus == 'paymentfailed') {
                this.showPaymentFailed = true;
            } else if (this.paymentstatus == 'canceled') {
                this.showPaymentCanceled = true;
            }
        }

        return;
    }

    async validateCoupon() {
        if (!this.enteredCouponCode || this.enteredCouponCode.length < 0) {
            AppNotification.showError("Please enter coupon code!");
        }

        let result = await PromotionsEndpoint.getIdValidForCurrentCustomer(this.enteredCouponCode);
        if (result?.result) {
            let coupon: PromotionalCoupon = result.resultData;
            this.couponTotalDiscount = customerCart.applyCouponToCurrentCart(coupon);
            this.couponDialogOpened = true;
        } else {
            this.enteredCouponCode = '';
            AppNotification.showError(result?.message!);
        }
    }

    private async updateDistrictData() {
        this.clearDistrictAndWardCombo();
        if (!this.selectedProvince) {
            this.districtData = [];
            return;
        }

        this.districtData = await PostalEndpoint.getDistricts(this.selectedProvince.id!);
    }

    private async updateWardData() {
        this.clearWardCombo();
        if (!this.selectedDistrict) {
            this.wardsData = [];
            return;
        }

        this.wardsData = await PostalEndpoint.getWards(this.selectedDistrict.id!);
    }

    private clearAllAddressCombo() {
        let provinceCombo = document.getElementById("postal-province-combo");
        if (provinceCombo) {
            (provinceCombo as ComboBox).clear();
        }

        this.clearDistrictAndWardCombo();
    }

    private clearDistrictAndWardCombo() {
        let districtCombo = document.getElementById("postal-district-combo");
        if (districtCombo) {
            (districtCombo as ComboBox).clear();
        }

        this.clearWardCombo();
    }

    private clearWardCombo() {
        let wardCombo = document.getElementById("postal-ward-combo");
        if (wardCombo) {
            (wardCombo as ComboBox).clear();
        }
    }

    protected firstUpdated(_changedProperties: PropertyValues) {
        super.firstUpdated(_changedProperties);
        this.clearWardCombo();
    }

    private async calculateShippingCharges(forWard: PostalWard | null | undefined) {
        if (this.fetchingDeliveryTypes) {
            return;
        }

        this.fetchingDeliveryTypes = true;
        let userCartIds: number[] = [];
        let userCart = Array.from(customerCart.userCart.values());
        for (let cartItem of userCart) {
            userCartIds.push(cartItem.product.id!);
        }

        let result: OperationResult | undefined = undefined;
        if (this.currentCustomer) {
            if (this.addressId && this.addressId > 0) {
                result = await VNPostDispatchCarrierEndpoint.calculateShippingChargesForAddressID(warehouseStore.warehouseId,
                    this.addressId, userCartIds);
            }
        } else {
            if (forWard && forWard.id! > 0) {
                result = await VNPostDispatchCarrierEndpoint.calculateShippingCharges(warehouseStore.warehouseId,
                    forWard, userCartIds);
            }
        }

        if (result) {
            if (result.resultData) {
                console.warn(result.resultData);
                this.deliveryTypesAvailable = result.resultData;
            } else {
                this.deliveryTypesAvailable = [];
                this.deliveryTypesError = result.message;
            }
        } else {
            this.deliveryTypesAvailable = undefined;
        }

        this.fetchingDeliveryTypes = false;
    }

    private deliveryTypeChanged(value: SalesOrderDeliveryType | undefined) {
        this.deliveryType = value;
        if (this.deliveryType && this.deliveryTypesAvailable) {
            for (let deliveryCharges of this.deliveryTypesAvailable!) {
                if (this.deliveryType === deliveryCharges.deliveryType) {
                    customerCart.shippingCharges = deliveryCharges.charges;
                }
            }
        } else {
            customerCart.shippingCharges = 0;
        }
    }
}