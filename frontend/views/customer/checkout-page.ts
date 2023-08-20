import '@vaadin/button';
import '@vaadin/checkbox';
import '@vaadin/combo-box';
import '@vaadin/dialog';
import '@vaadin/horizontal-layout';
import '@vaadin/icon';
import '@vaadin/icons';
import '@vaadin/number-field';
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
    WarehouseEndpoint,
} from 'Frontend/generated/endpoints';
import {appStore} from 'Frontend/stores/app-store';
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
import Product from 'Frontend/generated/com/xor/holdall/data/model/product/Product';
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
    orderPlacedNo : string | undefined = undefined;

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
                        <span class="text-success">Your can use order no and track your order here <a href="/track_order">Track Order</a></span>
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
                        <vaadin-button theme="primary" @click="${() => Router.go('/shop')}">Browse Products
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
        let shipping = customerCart.calculateShipping();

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
                                           }
                                           }">

                            <vaadin-button slot="suffix" theme="primary" class="text-primary-contrast"
                                           @click="${() => this.validateCoupon()}">${translate("global.apply")}
                                Coupon
                            </vaadin-button>
                        </vaadin-text-field>

                    </div>
                    ${this.currentCustomer ? html`
                        <div class="flex flex-col gap-s">
                            <span class="text-xl">Available loyalty points: ${CommonUIUtils.roundUpTwoDecimals(this.loyaltyPoints)}</span>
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
                                <vaadin-button slot="suffix" class="text-primary-contrast" theme="primary small"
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


                    <div>
                        ${this.currentCustomer ? html`
                            <div class="shipping-details flex flex-col">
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
                                            value="${SalesOrderShippingMethod.SELF_PICKUP}"
                                            label="${translate("shipping.self-pickup")}"
                                    ></vaadin-radio-button>
                                    <vaadin-radio-button
                                            theme="checkout-radio"
                                            value="${SalesOrderShippingMethod.DELIVER_TO_ADDRESS}"
                                            label="${translate("shipping.ship-to-address")}"
                                    ></vaadin-radio-button>
                                </vaadin-radio-group>

                                ${this.shippingMethod === SalesOrderShippingMethod.DELIVER_TO_ADDRESS ?
                                        html`
                                            <span class="text-l text-body pt-l">Select Shipping Address</span>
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
                                                                        <vaadin-radio-button theme="address-card"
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
                                                                <div class="p-m bg-error-10 text-l text-error">Please
                                                                    add
                                                                    shipping
                                                                    address
                                                                </div>`}
                                                </vaadin-radio-group>
                                            </div>
                                            <vaadin-button theme="primary"
                                                           @click="${() => (this.showNewAddressDialog = true)}"
                                            >
                                                <vaadin-icon class="mb-xs mr-s" icon="lumo:plus"></vaadin-icon>
                                                Create new shipping
                                                address
                                            </vaadin-button
                                            >
                                        ` : this.shippingMethod === SalesOrderShippingMethod.SELF_PICKUP ? html`
                                            <div class="billing-details pt-m flex flex-col gap-s">
                                                <span class="text-m">Please pick your order from below address.</span>
                                                <div class="flex text-m flex-col p-s border border-contrast-30 rounded-l  mb-m">
                                                    <span class="text-l">${this.warehouse?.name}</span>
                                                    ${this.warehouse ? CommonUIUtils.parsePostalAddressInStringHTML(this.warehouse.address)
                                                            : ''}
                                                </div>
                                            </div>` : ''}

                            </div>
                        ` : html`
                            <div class="flex flex-col gap-m mt-m">
                                <span class="text-l text-body">${translate("checkout.enter-name-address")}:</span>
                                <vaadin-form-layout .responsiveSteps="${[
                                    {minWidth: 0, columns: 1},
                                    {minWidth: '500px', columns: 2}]}">

                                    <vaadin-text-field theme="checkout-field" placeholder="${translate('global.first-name')}"
                                                       ${field(this.customerBinder.model.firstName)}></vaadin-text-field>
                                    <vaadin-text-field theme="checkout-field" placeholder="${translate('global.last-name')}"
                                                       ${field(this.customerBinder.model.lastName)}></vaadin-text-field>
                                    <vaadin-text-field theme="checkout-field" placeholder="${translate('global.mobile-no')}"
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
                                            }}"
                                    ></vaadin-combo-box>
                                    <vaadin-text-field theme="checkout-field" placeholder="${translate('global.address')}"
                                                       colspan="2"
                                                       ${field(this.customerBinder.model.billingAddress.street)}></vaadin-text-field>

                                </vaadin-form-layout>
                            </div>`}


                        <div class="flex flex-col pb-s">
                            <vaadin-text-area theme="checkout-field" placeholder="${translate('checkout.order-note')} (Optional)"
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

                                <vaadin-radio-button
                                        theme="checkout-radio"
                                        value="${-1}">
                                    <div slot="label" class="flex flex-col">
                                        <div class="flex justify-between items-center">
                                                <span class="text-m">
                                                    Fundinn - Mua trước trả sau 0% lãi
                                                </span>
                                            <div>
                                                <svg xmlns="http://www.w3.org/2000/svg" width="69" height="16"
                                                     viewBox="0 0 69 16" fill="none">
                                                    <path fill-rule="evenodd" clip-rule="evenodd"
                                                          d="M2.56674 0H16.1034C17.2936 0.403476 17.7778 0.988516 17.6769 1.97703C17.576 2.9252 16.9103 3.53042 15.6797 3.55059C11.3222 3.59094 6.96463 3.57076 2.60709 3.55059C1.69927 3.55059 1.01336 2.80416 0.952838 1.97703C0.872143 0.8473 1.31597 0.302607 2.56674 0ZM26.8772 11.1177C26.8772 10.7815 26.875 10.4452 26.8727 10.109C26.8682 9.43655 26.8637 8.76409 26.8772 8.09163C26.9175 6.90138 27.7447 6.29616 28.834 6.71981C29.4191 6.94172 29.9033 6.90138 30.4681 6.69964C32.7679 5.91286 34.9467 7.24433 35.33 9.64501C35.5397 10.9195 35.4914 12.2069 35.443 13.4969C35.4309 13.82 35.4188 14.1433 35.4107 14.4666C35.3905 15.2533 34.8458 15.677 34.0994 15.7173C33.1512 15.7778 32.5662 15.2735 32.5259 14.406C32.5028 13.7608 32.5061 13.109 32.5094 12.4544C32.5119 11.9628 32.5143 11.4697 32.5057 10.9765L32.5056 10.9743C32.4855 10.1882 32.4643 9.36256 31.3558 9.34241C30.2866 9.30206 29.8427 9.76606 29.8024 10.9765C29.7867 11.4083 29.7924 11.8401 29.798 12.2707C29.8069 12.9466 29.8158 13.6196 29.7419 14.285C29.6007 15.5358 28.9147 15.9191 27.785 15.5963C27.0991 15.4147 26.8772 14.9507 26.8772 14.3253C26.8637 13.626 26.8682 12.9087 26.8727 12.1914C26.875 11.8327 26.8772 11.4741 26.8772 11.1177ZM24.5309 11.4965L24.5363 11.378C24.4981 10.518 24.4417 9.73036 24.3845 8.92941L24.3845 8.92935L24.3749 8.79575C24.3686 8.6637 24.3721 8.52578 24.3757 8.38686C24.3835 8.08008 24.3914 7.76846 24.2942 7.50463C24.0521 6.87924 23.5478 6.43542 22.8215 6.49594C21.9944 6.57663 21.5909 7.20202 21.5506 7.94845C21.5071 8.60022 21.5046 9.25198 21.5021 9.90375C21.5 10.4624 21.4978 11.0211 21.4699 11.5797C21.4094 12.4876 20.8848 12.9717 19.9367 12.9516C19.0289 12.9314 18.9078 12.2858 18.8271 11.5797C18.7617 11.0286 18.7785 10.4732 18.7954 9.91543C18.8149 9.26858 18.8346 8.6186 18.7262 7.96863C18.585 7.12133 18 6.45559 17.2536 6.51611C16.4063 6.59681 15.9826 7.10115 15.8817 7.96863C15.7203 9.38079 15.7809 10.7728 15.9019 12.185C16.144 14.8277 18.3026 16.3206 20.8445 15.554C21.4094 15.3926 21.9137 15.3724 22.4987 15.5338C23.689 15.8566 24.274 15.3724 24.3749 14.1418C24.452 13.2358 24.4923 12.3482 24.5309 11.4966L24.5309 11.4965ZM69 12.3267V13.9608C68.9911 14.0469 68.9848 14.1343 68.9785 14.222C68.942 14.7297 68.9049 15.2448 68.3544 15.5545C67.3861 16.079 66.2967 15.494 66.1555 14.3844C66.0655 13.6772 66.0902 12.97 66.1147 12.268C66.1287 11.8686 66.1426 11.4709 66.1353 11.0759C66.1151 9.88565 65.6511 9.28044 64.824 9.28044C63.9767 9.28044 63.3715 10.0067 63.3513 11.0759C63.3311 12.1855 63.3311 13.295 63.3311 14.4046C63.3311 15.3931 62.7057 15.6957 61.8988 15.7159C61.0717 15.7361 60.527 15.2519 60.5068 14.4449C60.4665 12.2662 60.4665 10.0874 60.5068 7.88845C60.527 6.9201 61.4146 6.35524 62.3628 6.67802C62.9277 6.87976 63.432 6.9201 64.017 6.71836C66.4782 5.85089 68.8588 7.48497 69 10.1076C68.9798 10.854 68.9798 11.5803 69 12.3267ZM10.4551 6.15293H6.72299C6.13509 6.16158 5.54719 6.15911 4.95929 6.15664H4.95922C4.17532 6.15334 3.39143 6.15005 2.60753 6.1731C1.55849 6.21345 0.933105 7.00023 0.933105 8.06944C0.933105 8.95709 1.61901 9.60265 2.6277 9.68335C5.43186 9.92543 8.2562 9.86491 11.0604 9.68335C12.0892 9.62282 12.6339 9.11848 12.7348 8.15014C12.8356 7.22214 12.3717 6.53623 11.4437 6.27397C11.1209 6.19328 10.7779 6.15293 10.4551 6.15293ZM49.3903 10.9752C49.3903 10.687 49.3936 10.3988 49.3969 10.1106C49.4051 9.39013 49.4134 8.66965 49.3702 7.94916C49.3298 7.12203 49.6929 6.65803 50.4797 6.57734C51.206 6.49664 51.8919 6.61769 52.2147 7.42464C52.3357 7.70707 52.376 7.9895 52.376 8.31229V14.0416C52.376 14.9898 51.7103 15.7564 50.9235 15.7564C50.1166 15.7564 49.4307 15.0503 49.4105 14.082C49.4004 13.5676 49.4004 13.0481 49.4004 12.5287V12.5281C49.4004 12.0088 49.4004 11.4895 49.3903 10.9752ZM57.8634 14.2033V11.2781C57.8634 10.923 57.8611 10.5656 57.8589 10.2075V10.2071V10.2067V10.2063V10.2059V10.2059V10.2058V10.2058V10.2058C57.8544 9.48629 57.8499 8.7638 57.8634 8.0503C57.8835 7.14248 57.3187 6.69865 56.5117 6.59778C55.6443 6.47674 54.9785 7.02143 54.9583 7.92925C54.918 10.0878 54.918 12.2464 54.9785 14.3849C55.0189 15.3734 55.6039 15.8172 56.4916 15.7365C57.3994 15.6558 57.8634 15.1313 57.8634 14.2033ZM4.62507 16.0007H2.76908C1.9823 15.8594 1.23587 15.577 1.01396 14.7297C0.832395 14.064 0.933264 13.3982 1.47796 12.8737C1.86126 12.5106 2.30508 12.3492 2.84977 12.3492C3.08576 12.3492 3.32174 12.3469 3.55697 12.3447H3.5571H3.55723H3.55736C4.02583 12.3402 4.49131 12.3358 4.94785 12.3492C6.27932 12.3895 6.96523 13.0149 7.00558 14.1648C7.02575 15.2341 6.33984 15.8393 5.02855 15.9401C4.93748 15.9662 4.84641 15.9754 4.76076 15.9841L4.76074 15.9841L4.76071 15.9841L4.76069 15.9841C4.71354 15.9889 4.66804 15.9935 4.62507 16.0007ZM50.8838 2.68345C49.9759 2.66327 49.5926 3.06675 49.5523 3.99474C49.4716 4.98326 50.1373 5.24552 50.8434 5.36656C51.5697 5.46743 52.2152 4.82187 52.2152 4.09561C52.2152 3.20797 51.7512 2.70362 50.8838 2.68345ZM56.4917 5.38707C55.8058 5.46776 55.1199 4.88272 55.0392 4.15646C54.9585 3.47055 55.5839 2.72412 56.2497 2.6636C56.9557 2.60308 57.6215 3.18812 57.682 3.8942C57.7425 4.64063 57.218 5.2862 56.4917 5.38707ZM47.0977 5.7015C47.0944 5.93206 47.0911 6.16262 47.0911 6.39319C47.0911 7.26066 47.0911 8.12814 47.1315 9.01578C47.1315 9.5403 47.1337 10.0648 47.1359 10.5893C47.1404 11.6384 47.1449 12.6874 47.1315 13.7365C47.1113 15.4714 46.3447 15.9757 44.8115 15.2495C44.4282 15.0881 44.1659 15.2091 43.8633 15.3504C41.6442 16.4196 39.2233 15.0679 38.4567 13.5952C37.3472 11.477 37.8313 8.59213 39.5663 7.28084C40.6153 6.49406 41.8056 6.27215 43.0765 6.63527C43.9238 6.87736 44.2466 6.67562 44.1457 5.74763C44.0852 5.14241 44.1256 4.5372 44.1659 3.93199C44.2264 3.06451 44.5896 2.4593 45.5781 2.4593C46.4859 2.4593 46.9902 2.9233 47.0709 3.97233C47.1142 4.54872 47.1059 5.12511 47.0977 5.7015ZM40.9583 11.0533C40.9583 12.0419 41.5433 12.6874 42.431 12.7076C43.4397 12.7278 43.7423 12.3646 43.7826 11.0533C43.7585 10.9407 43.7448 10.8136 43.7304 10.6809C43.673 10.1481 43.6057 9.52427 42.8143 9.37891C41.8661 9.21752 40.9583 10.1253 40.9583 11.0533Z"
                                                          fill="url(#paint0_linear_209_5469)"/>
                                                    <defs>
                                                        <linearGradient id="paint0_linear_209_5469" x1="42.3831"
                                                                        y1="-0.468546" x2="42.3367" y2="16.0004"
                                                                        gradientUnits="userSpaceOnUse">
                                                            <stop stop-color="#3DF3DB"/>
                                                            <stop offset="0.566882" stop-color="#5FB3E2"/>
                                                            <stop offset="1" stop-color="#4942AF"/>
                                                        </linearGradient>
                                                    </defs>
                                                </svg>
                                            </div>
                                        </div>
                                    </div>
                                </vaadin-radio-button>
                                <vaadin-radio-button
                                        theme="checkout-radio"
                                        value="${-1}">
                                    <div slot="label" class="flex flex-col">
                                        <div class="flex justify-between items-center">
                                                <span class="text-m">
                                                    VNPAY
                                                </span>
                                            <div>
                                                <svg xmlns="http://www.w3.org/2000/svg" width="75" height="16"
                                                     viewBox="0 0 75 16" fill="none">
                                                    <g clip-path="url(#clip0_209_5487)">
                                                        <path fill-rule="evenodd" clip-rule="evenodd"
                                                              d="M0.785156 0H5.80995L10.0414 11.6033L13.6116 1.98347C13.6777 1.61983 13.6116 1.4876 13.4794 1.15702C13.281 0.760331 13.0827 0.363636 12.8513 0H16.6199C16.4215 0.793388 16.0909 1.61983 15.7934 2.44628L10.9339 15.9669C9.6116 15.7025 8.15706 15.2066 7.00003 14.1488C6.14053 13.3554 5.84301 12.4959 5.41325 11.438L1.34714 1.15702C1.18185 0.727273 0.983503 0.363636 0.785156 0ZM20.8843 5.42149V13.719C20.8843 14.0496 20.9835 14.1157 21.1818 14.3802L22.1736 15.6033H17.4463C17.7108 15.2066 17.9752 14.8099 18.2397 14.4463C18.438 14.1157 18.5372 14.0165 18.5372 13.6198V2.04959L17.2149 0H22.1075L30.0414 9.78512V1.98347C30.0414 1.61983 29.9752 1.4876 29.7769 1.15702C29.5124 0.793388 29.2149 0.396694 28.9504 0H33.6777L32.686 1.22314C32.4546 1.4876 32.3885 1.55372 32.3885 1.8843V15.9669C30.5703 15.7355 28.9174 15.3058 27.4298 13.4876L20.8843 5.42149Z"
                                                              fill="#ED1C24"/>
                                                        <path d="M35.5951 13.2234V2.54574C35.5951 1.88459 35.529 1.38872 35.3637 1.05814C35.1984 0.727563 34.9339 0.396985 34.5703 0.132522V0.0664062H41.5786C42.934 0.0664062 43.9918 0.297811 44.7521 0.760621C45.5455 1.22343 46.0744 1.78541 46.3389 2.41351C46.6034 3.04161 46.7687 3.66971 46.7687 4.29781C46.7687 6.77715 45.3141 8.29781 42.405 8.85979L40.8844 8.99203C40.4546 8.92591 40.1571 8.89285 39.9918 8.89285C41.5455 8.23169 42.3389 7.07467 42.3389 5.38872C42.3389 3.37219 41.5125 2.3474 39.8596 2.3474V12.6945C39.8596 14.0168 40.2232 14.9424 40.9505 15.5044V15.6036H34.5703V15.5375C35.2645 15.1077 35.5951 14.3143 35.5951 13.2234Z"
                                                              fill="#005AAA"/>
                                                        <path d="M46.7686 12.0664L50.0082 2.87632C50.2066 2.24822 50.3058 1.78541 50.3058 1.48789C50.3058 0.992026 50.0082 0.529216 49.4463 0.0994641V0.0664062H55.2644L59.9256 12.397C60.1901 13.1904 60.4545 13.7854 60.719 14.1821C60.9835 14.6119 61.3801 15.0416 61.876 15.4714V15.5705H54.6363V15.4714C55.2975 15.1077 55.6281 14.678 55.6281 14.116C55.6281 13.7854 55.562 13.4548 55.4297 13.0912L54.6694 10.9094H49.9091L49.2149 12.8929C49.0496 13.3557 48.9504 13.7854 48.8843 14.2152C48.8843 14.4466 48.9504 14.6449 49.1157 14.8763C49.2479 15.1077 49.4793 15.3061 49.7768 15.5375V15.6367H44.8843V15.5375C45.3801 15.1077 45.7438 14.678 46.0082 14.1821C46.1405 13.9507 46.2396 13.6532 46.3719 13.3226C46.4711 12.992 46.6033 12.5623 46.7686 12.0664ZM50.6033 8.6945H53.876L52.1901 4.00029L50.6033 8.6945Z"
                                                              fill="#005AAA"/>
                                                        <path d="M64.6198 8.52921L60.0909 1.81847C59.7934 1.38872 59.5289 1.02508 59.2314 0.727563C59 0.496158 58.7355 0.297811 58.438 0.132522V0.0664062H64.2562L67.7934 5.68624L69.8099 2.84327C70.0082 2.54575 70.1735 2.21517 70.2727 1.85153C70.3388 1.58707 70.3719 1.35566 70.3388 1.15732C70.3058 0.727563 70.0082 0.396985 69.5124 0.132522V0.0664062H75L69.0826 8.52921V12.4962C69.0826 12.6614 69.0826 12.8267 69.1157 12.992C69.1157 13.1573 69.1487 13.2895 69.1487 13.3887C69.1487 13.554 69.2149 13.8185 69.314 14.1821C69.4463 14.678 69.7107 15.1077 70.2066 15.5044V15.6036H63.595V15.5044C64.2892 15.1738 64.6198 14.4135 64.6198 13.2895V8.52921Z"
                                                              fill="#005AAA"/>
                                                    </g>
                                                    <defs>
                                                        <clipPath id="clip0_209_5487">
                                                            <rect width="74.2149" height="16" fill="white"
                                                                  transform="translate(0.785156)"/>
                                                        </clipPath>
                                                    </defs>
                                                </svg>
                                            </div>

                                        </div>
                                    </div>
                                </vaadin-radio-button>

                                ${this.paymentMethods.map(method => {
                                    if (method.isCash) {
                                        return '';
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
                                                    ${method.isCashOnDelivery || method.bankTransfer ? html`
                                                        <div>
                                                            <svg xmlns="http://www.w3.org/2000/svg" width="32"
                                                                 height="20" viewBox="0 0 32 20" fill="none">
                                                                <path d="M29.5 0.5H2.5C1.83696 0.5 1.20107 0.763392 0.732233 1.23223C0.263392 1.70107 0 2.33696 0 3L0 17C0 17.663 0.263392 18.2989 0.732233 18.7678C1.20107 19.2366 1.83696 19.5 2.5 19.5H29.5C30.163 19.5 30.7989 19.2366 31.2678 18.7678C31.7366 18.2989 32 17.663 32 17V3C32 2.33696 31.7366 1.70107 31.2678 1.23223C30.7989 0.763392 30.163 0.5 29.5 0.5ZM1 3C1 2.60218 1.15804 2.22064 1.43934 1.93934C1.72064 1.65804 2.10218 1.5 2.5 1.5H4.483C4.81587 1.9294 4.99761 2.4567 5 3C5 3.66304 4.73661 4.29893 4.26777 4.76777C3.79893 5.23661 3.16304 5.5 2.5 5.5C1.9567 5.49761 1.4294 5.31587 1 4.983V3ZM4.483 18.5H2.5C2.10218 18.5 1.72064 18.342 1.43934 18.0607C1.15804 17.7794 1 17.3978 1 17V15.017C1.4294 14.6841 1.9567 14.5024 2.5 14.5C3.16304 14.5 3.79893 14.7634 4.26777 15.2322C4.73661 15.7011 5 16.337 5 17C4.99761 17.5433 4.81587 18.0706 4.483 18.5ZM31 17C31 17.3978 30.842 17.7794 30.5607 18.0607C30.2794 18.342 29.8978 18.5 29.5 18.5H27.517C27.1841 18.0706 27.0024 17.5433 27 17C27 16.337 27.2634 15.7011 27.7322 15.2322C28.2011 14.7634 28.837 14.5 29.5 14.5C30.0433 14.5024 30.5706 14.6841 31 15.017V17ZM31 13.855C30.533 13.6255 30.0203 13.5042 29.5 13.5C28.5717 13.5 27.6815 13.8687 27.0251 14.5251C26.3687 15.1815 26 16.0717 26 17C26.0042 17.5203 26.1255 18.033 26.355 18.5H5.645C5.87449 18.033 5.99583 17.5203 6 17C6 16.0717 5.63125 15.1815 4.97487 14.5251C4.3185 13.8687 3.42826 13.5 2.5 13.5C1.97968 13.5042 1.46699 13.6255 1 13.855V6.145C1.46699 6.37449 1.97968 6.49583 2.5 6.5C3.42826 6.5 4.3185 6.13125 4.97487 5.47487C5.63125 4.8185 6 3.92826 6 3C5.99583 2.47968 5.87449 1.96699 5.645 1.5H26.355C26.1255 1.96699 26.0042 2.47968 26 3C26 3.92826 26.3687 4.8185 27.0251 5.47487C27.6815 6.13125 28.5717 6.5 29.5 6.5C30.0203 6.49583 30.533 6.37449 31 6.145V13.855ZM31 4.983C30.5706 5.31587 30.0433 5.49761 29.5 5.5C28.837 5.5 28.2011 5.23661 27.7322 4.76777C27.2634 4.29893 27 3.66304 27 3C27.0024 2.4567 27.1841 1.9294 27.517 1.5H29.5C29.8978 1.5 30.2794 1.65804 30.5607 1.93934C30.842 2.22064 31 2.60218 31 3V4.983ZM15.5 7.5H16.5C16.7652 7.5 17.0196 7.60536 17.2071 7.79289C17.3946 7.98043 17.5 8.23478 17.5 8.5C17.5 8.63261 17.5527 8.75979 17.6464 8.85355C17.7402 8.94732 17.8674 9 18 9C18.1326 9 18.2598 8.94732 18.3536 8.85355C18.4473 8.75979 18.5 8.63261 18.5 8.5C18.5 7.96957 18.2893 7.46086 17.9142 7.08579C17.5391 6.71071 17.0304 6.5 16.5 6.5V6C16.5 5.86739 16.4473 5.74021 16.3536 5.64645C16.2598 5.55268 16.1326 5.5 16 5.5C15.8674 5.5 15.7402 5.55268 15.6464 5.64645C15.5527 5.74021 15.5 5.86739 15.5 6V6.5C14.9696 6.5 14.4609 6.71071 14.0858 7.08579C13.7107 7.46086 13.5 7.96957 13.5 8.5C13.5 9.03043 13.7107 9.53914 14.0858 9.91421C14.4609 10.2893 14.9696 10.5 15.5 10.5H16.5C16.7652 10.5 17.0196 10.6054 17.2071 10.7929C17.3946 10.9804 17.5 11.2348 17.5 11.5C17.5 11.7652 17.3946 12.0196 17.2071 12.2071C17.0196 12.3946 16.7652 12.5 16.5 12.5H15.5C15.2348 12.5 14.9804 12.3946 14.7929 12.2071C14.6054 12.0196 14.5 11.7652 14.5 11.5C14.5 11.3674 14.4473 11.2402 14.3536 11.1464C14.2598 11.0527 14.1326 11 14 11C13.8674 11 13.7402 11.0527 13.6464 11.1464C13.5527 11.2402 13.5 11.3674 13.5 11.5C13.5 12.0304 13.7107 12.5391 14.0858 12.9142C14.4609 13.2893 14.9696 13.5 15.5 13.5V14C15.5 14.1326 15.5527 14.2598 15.6464 14.3536C15.7402 14.4473 15.8674 14.5 16 14.5C16.1326 14.5 16.2598 14.4473 16.3536 14.3536C16.4473 14.2598 16.5 14.1326 16.5 14V13.5C17.0304 13.5 17.5391 13.2893 17.9142 12.9142C18.2893 12.5391 18.5 12.0304 18.5 11.5C18.5 10.9696 18.2893 10.4609 17.9142 10.0858C17.5391 9.71071 17.0304 9.5 16.5 9.5H15.5C15.2348 9.5 14.9804 9.39464 14.7929 9.20711C14.6054 9.01957 14.5 8.76522 14.5 8.5C14.5 8.23478 14.6054 7.98043 14.7929 7.79289C14.9804 7.60536 15.2348 7.5 15.5 7.5ZM16 3.5C14.7144 3.5 13.4577 3.88122 12.3888 4.59545C11.3199 5.30968 10.4868 6.32484 9.99478 7.51256C9.50281 8.70028 9.37409 10.0072 9.6249 11.2681C9.8757 12.529 10.4948 13.6872 11.4038 14.5962C12.3128 15.5052 13.471 16.1243 14.7319 16.3751C15.9928 16.6259 17.2997 16.4972 18.4874 16.0052C19.6752 15.5132 20.6903 14.6801 21.4046 13.6112C22.1188 12.5423 22.5 11.2856 22.5 10C22.4979 8.27674 21.8124 6.62467 20.5939 5.40614C19.3753 4.18762 17.7233 3.50212 16 3.5ZM16 15.5C14.9122 15.5 13.8488 15.1774 12.9444 14.5731C12.0399 13.9687 11.3349 13.1098 10.9187 12.1048C10.5024 11.0998 10.3935 9.9939 10.6057 8.927C10.8179 7.86011 11.3417 6.8801 12.1109 6.11091C12.8801 5.34172 13.8601 4.8179 14.927 4.60568C15.9939 4.39346 17.0998 4.50238 18.1048 4.91866C19.1098 5.33495 19.9687 6.03989 20.5731 6.94436C21.1774 7.84883 21.5 8.9122 21.5 10C21.4984 11.4582 20.9184 12.8562 19.8873 13.8873C18.8562 14.9184 17.4582 15.4984 16 15.5Z"
                                                                      fill="black"/>
                                                            </svg>
                                                        </div>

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
                                            <div class="flex gap-xs flex-col-xs">
                                                ${hasVariation ?
                                                        Object.keys(cartItem.variation?.itemAttrMap!).map((key) => {
                                                            const value = cartItem.variation?.itemAttrMap[key];
                                                            return html`
                                                                <div class="flex">
                                                                        <span class="text-m text-body mr-xs text-secondary">${key}
                                                                            :</span>
                                                                    <span class="text-m text-body mr-xs">${value}</span>
                                                                </div>`;
                                                        }) : html``}
                                                <div class="flex">
                                                    <span class="text-m text-body mr-xs text-secondary">${translate("global.quantity")}:</span>
                                                    <span class="text-m text-body mr-xs">${cartItem.quantity}</span>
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
                            <span class="text-l text-secondary">${shipping >= 0 ? ('Flat rate: ' + CommonUIUtils.formatToCurrencyStandard(shipping)) : ('Free Shipping: ' + CommonUIUtils.formatToCurrencyStandard(0))}</span>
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
                                    <vaadin-text-area class="flex-1" label="${translate("checkout.red-invoice-details")}"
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
                        <vaadin-button class="w-full h-xl" theme="bordered" @click=${() => this.placeOrder()}
                        >${translate('global.place-order')}
                        </vaadin-button
                        >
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
            let isAvailableForBackOrder = this.isAvailableForBackOrder(hasVariation ? cartItem.variation! : cartItem.product);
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

    isAvailableForBackOrder(product: Product) {
        if (product && product.backOrderDetails.allowBackOrders) {
            if (product.backOrderDetails.allowAllUsers) {
                return true;
            }

            if (isLoggedIn()) {
                for (let index = 0; index < product.backOrderDetails.backOrderAllowedList.length; index++) {
                    const allowdUser = product.backOrderDetails.backOrderAllowedList[index];
                    if (appStore.currentUser.id === allowdUser?.id) {
                        return true;
                    }
                }
            }

            return false;
        }

        return false;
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
                                this.showNewAddressDialog = false;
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

        const token = await this.recaptcha.execute('submit');
        let valid = await RecaptchaEndpoint.validateToken(token);
        if (!valid.result) {
            AppNotification.showError('Captcha validation failed, Please try again');
            this.processingOrder = false;
            return;
        }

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

        let result = undefined;
        if (this.currentCustomer) {
            if (!this.shippingMethod || this.shippingMethod.length <= 0) {
                AppNotification.showError('Please select shipping method', 4000)
                this.processingOrder = false;
                return;
            }


            if ((this.shippingMethod === SalesOrderShippingMethod.DELIVER_TO_ADDRESS) && !this.addressId || this.addressId <= 0) {
                AppNotification.showError('Please select delivery address', 4000)
                this.processingOrder = false;
                return;
            }

            result = await this.placeOrderLoggedIn();

            this.processingOrder = false;
        } else {
            this.shippingMethod = SalesOrderShippingMethod.DELIVER_TO_ADDRESS;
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
            this.orderNotes, this.redInvoiceNotes);
    }

    async placeOrderLoggedIn() {
        let selectedPM = this.getCurrentSelectedPaymentMethod();
        let pointsRedeemed = this.loyaltyPointsRedeemed ? this.loyaltyPointsRedeemed : 0;
        return await SalesOrderEndpoint.placeOrderForCurrentCart(this.addressId,
            warehouseStore.warehouseId, selectedPM!, this.enteredCouponCode, this.shippingMethod,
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
        if (selectedPM?.paymentMethod === CommonUIUtils.PAYMENT_METHOD_INSTAMOJO) {
            this.performInstamojoPayPayment(total, order);
        }
    }

    async performInstamojoPayPayment(total: number, order: SalesOrder) {
        let result = await SalesOrderEndpoint.createInstamojoOrder(total, order);
        if (!result.result) {
            let json = JSON.parse(result.message!);
            let message = json.phone && json.phone.length > 0 ? json.phone[0] : json;
            AppNotification.showError(message);
            this.orderError = true;
            await SalesOrderEndpoint.revertOrder(order, 'Invalid user details');
            return;
        }

        let updatedOrder = result.resultData as SalesOrder;

        //TODO Payment gateway related code here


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
}