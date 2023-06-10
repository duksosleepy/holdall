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
    CustomerEndpoint,
    HomePageEndpoint,
    PaymentMethodEndpoint,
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
import {html, render} from 'lit';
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

declare let Instamojo: any;

@customElement('checkout-page')
export class CheckoutPage extends View implements BeforeEnterObserver {
    @state()
    currentCustomer: Customer = {} as Customer;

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

    selectedPaymentMethodId: number | undefined = undefined;

    @state()
    shippingMethod: SalesOrderShippingMethod | undefined = undefined;

    recaptcha: ReCaptchaInstance = {} as ReCaptchaInstance;

    private enteredCouponCode = "";

    @state()
    private warehouse: Warehouse | undefined = undefined;
    private paymentMethods: PaymentMethod[] = [];

    render() {
        if (this.loadingData) {
            return html`
                <div class="mt-xl"></div>
                <div class="xorapp-page-loading-indicator"></div>`;
        }

        if (!this.currentCustomer || !this.currentCustomer.id) {
            return html`
                <div class="container min-h-70vh flex items-center justify-center">
                    <div class="flex flex-row p-xl mt-xl">
                        <h2 class="text-error">Oops! Something went please logging out and logging in again</h2>
                    </div>
                </div>`;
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
                        <span class="text-success">Your Order is placed</span>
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
        let shipping = customerCart.calculateShipping();

        let totalTax = customerCart.calculateTotalTax();
        let total: number = subTotal + shipping + totalTax - discount;
        total = CommonUIUtils.roundUpTwoDecimals(total);

        let billingAddress = this.currentCustomer.parentBusiness
            ? this.currentCustomer.parentBusiness.billingAddress!
            : this.currentCustomer.billingAddress!;

        let gst = this.currentCustomer.parentBusiness ? this.currentCustomer.parentBusiness.gstNo! : '';

        // let shippingAddresses = this.currentCustomer.shippingAddresses?.filter((addr) => {
        //   return addr?.address.state === billingAddress.state;
        // });
        let shippingAddresses = this.currentCustomer.shippingAddresses!;
        console.log(shippingAddresses);

        return html`
            <div class="pt-xl"></div>
            <div class="container">
                <div class="flex flex-row p-xl pt-0 gap-xl">
                    <div class="address-details flex-1 mt-m">
                        <div class="billing-details">
                            <h4>BILLING DETAILS</h4>
                            <div class="flex text-m flex-col bg-contrast-10 p-s border border-contrast-20 mb-m">
                                ${gst && gst.length > 0
                                        ? CommonUIUtils.parsePostalAddressInStringHTML(billingAddress)
                                        : CommonUIUtils.parsePostalAddressInStringHTML(billingAddress)}
                            </div>
                        </div>
                        <div class="shipping-details">
                            <vaadin-radio-group
                                    label="Shipping Method"
                                    theme="horizontal"
                                    @value-changed="${(evt: CustomEvent) => {
                                        this.shippingMethod = evt.detail.value;
                                    }}">
                                <vaadin-radio-button
                                        value="${SalesOrderShippingMethod.SELF_PICKUP}"
                                        label="Self Pickup"
                                ></vaadin-radio-button>
                                <vaadin-radio-button
                                        value="${SalesOrderShippingMethod.DELIVER_TO_ADDRESS}"
                                        label="Ship to address"
                                ></vaadin-radio-button>
                            </vaadin-radio-group>

                            ${this.shippingMethod === SalesOrderShippingMethod.DELIVER_TO_ADDRESS ?
                                    html`
                                        <h4>SELECT SHIPPING ADDRESS</h4>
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
                                                                console.log(
                                                                        'Comparing 1::: ' + shippingAddr?.id + ' with 2:::' + this.selectedShippingAddressId
                                                                );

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
                                                                                class="address-card-container address-card-container-checkout flex flex-col border border-contrast-20 mr-s p-s"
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
                                                                                class="address-card-container address-card-container-checkout flex flex-col border border-contrast-20 mr-s p-s"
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
                                        <div class="billing-details">
                                            <h4>Please pick your order from below address.</h4>
                                            <div class="flex text-m flex-col bg-contrast-10 p-s border border-contrast-20 mb-m">
                                                <h4>${this.warehouse?.name}</h4>
                                                ${this.warehouse ? CommonUIUtils.parsePostalAddressInStringHTML(this.warehouse.address)
                                                        : ''}
                                            </div>
                                        </div>` : ''}

                        </div>
                    </div>
                    <div class="order-summary flex-1 bg-contrast-5 shadow-xs p-m mt-l">
                        <h4 class="text-center">Order Summary</h4>
                        <div class="p-m bg-base flex flex-col">
                            <vaadin-text-field label="Have a coupon?" theme="align-center"
                                               placeholder="Enter coupon code"
                                               @value-changed="${(evt: CustomEvent) => {
                                                   this.enteredCouponCode = evt.detail.value;
                                               }
                                               }"></vaadin-text-field>
                            <vaadin-button theme="primary" @click="${() => this.validateCoupon()}">Apply Coupon
                            </vaadin-button>
                        </div>
                        <div class="p-m bg-base">
                            <div class="cart-items border-b border-contrast-70 mt-0 pt-0 pb-m">
                                ${userCart.map((cartItem) => {
                                    let hasVariation = cartItem.variation != undefined;
                                    let salePrice = hasVariation
                                            ? cartItem.variation?.price.price!
                                            : cartItem.product.price.price!;

                                    if (hasVariation) {
                                        for (let index = 0; index < cartItem.variation!.attributeItems!.length; index++) {
                                            const attrItem = cartItem.variation!.attributeItems![index];
                                        }
                                    }


                                    return html`
                                        <div class="flex">
                                            <h5 class="flex-1 mt-xs">
                                                ${hasVariation ? cartItem.variation?.name : cartItem.product.name}
                                            </h5>
                                            <div>
                                                <span class="text-m text-primary mr-xs">${cartItem.quantity}</span><span
                                                    class="text-xs">x</span
                                            ><span class="text-m ml-xs">${CommonUIUtils.formatToCurrency(salePrice)}</span>
                                                =
                                                <span class="text-m ml-xs">${CommonUIUtils.formatToCurrency(salePrice * cartItem.quantity)}</span>
                                            </div>
                                        </div>
                                    `;
                                })}
                            </div>
                            <div class="flex flex-row mt-l border-b border-contrast-10 pb-s">
                                <h5 class="flex-1">Subtotal</h5>
                                <span class="text-m text-secondary">${CommonUIUtils.formatToCurrency(subTotal)}</span>
                            </div>
                            <div class="flex flex-row mt-l border-b border-contrast-10 pb-s">
                                <h5 class="flex-1">Discount</h5>
                                <span class="text-m text-secondary">${CommonUIUtils.formatToCurrency(discount)}</span>
                            </div>
                            <div class="flex flex-row mt-l border-b border-contrast-10 pb-s">
                                <h5 class="flex-1">Your Total</h5>
                                <span class="text-m text-secondary"
                                >${CommonUIUtils.formatToCurrency(subTotal - discount)}</span
                                >
                            </div>
                            <div class="flex flex-row mt-l border-b border-contrast-10 pb-s">
                                <h5 class="flex-1">Shipping</h5>
                                <span class="text-m text-secondary"
                                >${shipping >= 0 ? 'Flat rate: ₫' + shipping : 'Free Shipping: ₫0'}</span
                                >
                            </div>
                                <!--<div class="flex flex-row mt-l border-b border-contrast-10 pb-s">
                                <h5 class="flex-1">Total Tax</h5>
                                <span class="text-m text-secondary">₫${totalTax}</span>
                            </div>-->
                            <div class="flex flex-row mt-l border-b border-contrast-10 pb-s">
                                <h3 class="flex-1">Total</h3>
                                <span class="text-m text-primary">${CommonUIUtils.formatToCurrency(total)}</span>
                            </div>
                            <div class="flex flex-col mt-l border-b border-contrast-10 pb-s">
                                <vaadin-radio-group
                                        label="Payment Method"
                                        theme="horizontal"
                                        @value-changed="${(evt: CustomEvent) => {
                                            this.selectedPaymentMethodId = evt.detail.value;
                                        }}"
                                >
                                    ${this.paymentMethods.map(method => {
                                        if (method.isCash) {
                                            return '';
                                        }

                                        return html`
                                            <vaadin-radio-button
                                                    value="${method.id}"
                                                    label="${CommonUIUtils.upperCaseUnderscoreToHumanFriendly(method.paymentMethod)}"
                                            ></vaadin-radio-button>`;
                                    })}

                                </vaadin-radio-group>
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
                                <vaadin-checkbox
                                        @checked-changed=${(evt: CustomEvent) => (this.termsAccepted = evt.detail.value)}
                                        label="I have read and agree to the website terms and conditions"
                                ></vaadin-checkbox>
                                <vaadin-text-area label="Delivery Notes(If Any)"
                                                  @value-changed="${(evt: CustomEvent) => {
                                                      this.orderNotes = evt.detail.value;
                                                  }}"></vaadin-text-area>
                                <vaadin-checkbox
                                        @checked-changed=${(evt: CustomEvent) => (this.redInvoiceSelected = evt.detail.value)}
                                        label="Do you need red invoice?"
                                ></vaadin-checkbox>

                                ${this.redInvoiceSelected ? html`
                                    <vaadin-text-area label="Please add details required for red invoice"
                                                      @value-changed="${(evt: CustomEvent) => {
                                                          this.redInvoiceNotes = evt.detail.value;
                                                      }}"></vaadin-text-area>` : html``}
                            </div>
                            <div class="mt-l">
                                <vaadin-button class="w-full" theme="primary" @click=${() => this.placeOrder()}
                                >Place Order and Pay
                                </vaadin-button
                                >
                            </div>
                        </div>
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
                            .ward="${[this.currentCustomer.billingAddress?.ward]}"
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
                            .ward="${[this.currentCustomer.billingAddress?.ward]}"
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

        if (!this.selectedPaymentMethodId) {
            AppNotification.showError('Please select payment method', 4000)
            this.processingOrder = false;
            return;
        }

        console.warn(this.selectedPaymentMethodId);
        let selectedPM = this.getCurrentSelectedPaymentMethod();
        console.warn("Selected::");
        console.warn(selectedPM);
        if (!selectedPM) {
            AppNotification.showError('Please select payment method', 4000)
            this.processingOrder = false;
            return;
        }

        let result = await SalesOrderEndpoint.placeOrderForCurrentCart(this.addressId,
            warehouseStore.warehouseId, selectedPM!, this.enteredCouponCode, this.shippingMethod,
            this.orderNotes, this.redInvoiceNotes);
        if (result.result) {
            setTimeout(() => {
                this.orderPlaced = true;
            }, 4000);

            await customerCart.refreshCart();
            await this.performPayment(result.resultData!);
            this.processingOrder = false;
        } else {
            AppNotification.showError('Trouble communicating with server, please try after some time', 4000)
        }
        this.processingOrder = false;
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

        Instamojo.configure({
            handlers: {
                onOpen: (response: any) => {
                },
                onClose: (response: any) => {
                },
                onSuccess: (response: any) => {
                    // this.paymentSuccessInstamojo(response.paymentId, order);
                },
                onFailure: (response: any) => {
                    this.paymentFailedError(order, 'Payment failed');
                },
            },
        });
        Instamojo.open(updatedOrder.paymentInfo.paymentURL);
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
        this.paymentMethods = await PaymentMethodEndpoint.getAllPaymentMethods();
        await this.refreshCustomerData();
        this.checkoutPageConditions = await HomePageEndpoint.getCheckoutPageConditions();
        let siteKey = await RecaptchaEndpoint.getCaptchaSiteKey();
        this.recaptcha = await load(siteKey);

        this.warehouse = await WarehouseEndpoint.getById(warehouseStore.warehouseId);
    }

    async onBeforeEnter(_location: RouterLocation, _commands: PreventAndRedirectCommands, _router: Router) {
        if (!isLoggedIn()) {
            return _commands.redirect('/login-register/');
        }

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
}