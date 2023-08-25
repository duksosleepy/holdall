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
import Product from 'Frontend/generated/com/xor/holdall/data/model/product/Product';
import SalesOrder from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrder';
import Customer from 'Frontend/generated/com/xor/holdall/data/model/user/customer/Customer';
import {
    AdminSalesOrderEndpoint,
    CustomerEndpoint,
    HomePageEndpoint, PaymentMethodEndpoint,
    ProductEndpoint,
    RecaptchaEndpoint,
    SalesOrderEndpoint,
    UserInfoEndpoint,
} from 'Frontend/generated/endpoints';
import {appStore} from 'Frontend/stores/app-store';
import {localExchangeCart} from 'Frontend/stores/exchange-cart';
import {CommonUIUtils} from 'Frontend/utils/common-ui-utils';
import {AppNotification} from 'Frontend/utils/messages/show-notifications';
import {View} from 'Frontend/view';
import {html, render} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import {guard} from 'lit/directives/guard.js';
import {PmtFailedResponse} from 'razorpay-checkout';
import {load, ReCaptchaInstance} from 'recaptcha-v3';
import './components/postal-address-form';
import {dialogRenderer} from '@vaadin/dialog/lit.js';
import PostalAddress from "Frontend/generated/com/xor/holdall/data/model/postal/PostalAddress";
import CheckoutPageConditions from "Frontend/generated/com/xor/holdall/data/model/homepage/CheckoutPageConditions";
import {isLoggedIn} from "Frontend/login/auth";
import {ProductUtils} from "Frontend/utils/product-utils";
import PaymentMethod from "Frontend/generated/com/xor/holdall/data/model/settings/PaymentMethod";
import {languageStore} from "Frontend/stores/language-store";
import {translate} from "lit-translate";

@customElement('exchange-checkout-page')
export class ExchangeCheckoutPage extends View implements BeforeEnterObserver {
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
    addressId: any;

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
    selectedPaymentMethodId: number | undefined = undefined;
    private paymentMethods: PaymentMethod[] = [];

    recaptcha: ReCaptchaInstance = {} as ReCaptchaInstance;

    render() {
        if (this.loadingData) {
            return html`
                <div class="xorapp-page-loading-indicator"></div>`;
        }

        if (!this.currentCustomer || !this.currentCustomer.id) {
            return html`
                <div class="container">
                    <div class="flex flex-row p-xl">
                        <h2 class="text-error">Oops! Something went please logging out and logging in again</h2>
                    </div>
                </div>`;
        }

        if (this.orderError) {
            return html`
                <div class="container min-h-70vh">
                    <div class="flex flex-col content-center items-center p-l m-l">
                        <h1 class="m-0 mb-m text-error">
                            <vaadin-icon icon="vaadin:close-circle"></vaadin-icon>
                        </h1>
                        <h2 class="text-error">Your order can not be processed, Please check your mobile no</h2>
                        <span class="text-error">Unable to process order</span>
                    </div>
                </div>`;
        }

        if (this.orderPlaced) {
            return html`
                <div class="container min-h-70vh">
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
                <div class="container min-h-70vh">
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

        var exchangeCart = Array.from(localExchangeCart.exchangeCart.values());
        if (exchangeCart.length <= 0) {
            return html`
                <div class="container min-h-70vh">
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

        var subTotal = localExchangeCart.calculateExchangeSubtotal();
        var discount = localExchangeCart.calculateExchangeDiscount();
        var shipping = localExchangeCart.calculateExchangeShipping();

        var totalTax = localExchangeCart.calculateExchangeTotalTax();
        var total: number = subTotal + shipping + totalTax - discount;
        total = CommonUIUtils.roundUpTwoDecimals(total);

        var billingAddress = this.currentCustomer.parentBusiness
            ? this.currentCustomer.parentBusiness.billingAddress!
            : this.currentCustomer.billingAddress!;

        var gst = this.currentCustomer.parentBusiness ? this.currentCustomer.parentBusiness.gstNo! : '';

        // var shippingAddresses = this.currentCustomer.shippingAddresses?.filter((addr) => {
        //   return addr?.address.state === billingAddress.state;
        // });
        var shippingAddresses = this.currentCustomer.shippingAddresses!;

        return html`
            <div class="container">
                <div class="flex flex-row p-xl pt-0 gap-xl">
                    <div class="address-details flex-1 mt-xl">
                        <div class="billing-details">
                            <h2>BILLING DETAILS</h2>
                            <div class="flex text-l flex-col bg-contrast-10 p-m border border-contrast-20 mb-m">
                                ${gst && gst.length > 0
                                        ? CommonUIUtils.parsePostalAddressInStringHTML(billingAddress)
                                        : CommonUIUtils.parsePostalAddressInStringHTML(billingAddress)}
                            </div>
                        </div>
                        <div class="shipping-details">
                            <h2>SELECT SHIPPING ADDRESS</h2>
                            <div class="shipping-details-data border-b border-contrast-10 pb-m mb-m flex">
                                <vaadin-radio-group
                                        theme="address-card-group"
                                        class="relative mb-m flex-1"
                                        @value-changed=${(evt: CustomEvent) => (this.addressId = evt.detail.value)}
                                >
                                    ${shippingAddresses && shippingAddresses.length > 0
                                            ? html`${shippingAddresses.map((shippingAddr, index) => {
                                                var selectAddress = false;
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
                                                                             value="${shippingAddr?.id!}" checked>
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
                                                <div class="p-m bg-error-10 text-l text-error">Please add shipping
                                                    address
                                                </div>`}
                                </vaadin-radio-group>
                            </div>
                            <vaadin-button theme="primary" @click="${() => (this.showNewAddressDialog = true)}"
                            >
                                <vaadin-icon class="mb-xs mr-s" icon="lumo:plus"></vaadin-icon>
                                Create new shipping
                                address
                            </vaadin-button
                            >
                        </div>
                    </div>
                    <div class="order-summary flex-1 bg-contrast-5 shadow-xs p-m  mt-l">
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
                            <div class="flex flex-row mt-l border-b border-contrast-10 pb-s">
                                <h5 class="flex-1">Shipping</h5>
                                <span class="text-m text-secondary">
                                    ${shipping <= 0 ? ('Free Shipping: ' + CommonUIUtils.formatToCurrencyStandard(0)) : (CommonUIUtils.formatToCurrencyStandard(shipping))}
                                </span>
                            </div>
                            <div class="flex flex-row mt-l border-b border-contrast-10 pb-s">
                                <h5 class="flex-1">Total Tax</h5>
                                <span class="text-m text-secondary">₫${totalTax}</span>
                            </div>
                            <div class="flex flex-row mt-l border-b border-contrast-10 pb-s">
                                <h3 class="flex-1">${total > 0 ? 'Total' : 'Total Refund'}</h3>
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
                            </div>
                            <div class="mt-l">
                                <vaadin-button class="w-full" theme="primary" @click=${() => this.placeExchangeOrder()}
                                >${total == 0
                                        ? 'Place Exchange Order'
                                        : total > 0
                                                ? 'Place Exchange Order and Pay'
                                                : 'Place Exchange Order and get refund'}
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
                    ${dialogRenderer(
                            () => html`
                                <vaadin-vertical-layout theme="spacing"
                                                        style="width: 300px; max-width: 100%; align-items: stretch;">
                                    <span>Please Wait while your order is being processed</span>
                                </vaadin-vertical-layout>
                            `,
                            []
                    )}
            ></vaadin-dialog>`;
    }

    async checkIfCartValid() {
        var exhangeCart = Array.from(localExchangeCart.exchangeCart.values());
        var totalExchanges = 0;
        var valid = true;

        for (let index = 0; index < exhangeCart.length; index++) {
            const exchangeCartItem = exhangeCart[index];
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

                let isAvailableForBackOrder = ProductUtils.isProductAvailableForBackOrder(exchangeCartItem.exhnageItem.variation);
                let currentStock = await this.fetchProductStock(exchangeCartItem.exhnageItem.variation.id!);

                if (!isAvailableForBackOrder && currentStock < exchangeCartItem.quantity) {
                    valid = false;
                }
            }
        }

        if (totalExchanges <= 0) {
            valid = false;
        }
        this.cartValid = valid;
    }

    async fetchProductStock(id: number) {
        let originalOrder = await AdminSalesOrderEndpoint.get(localExchangeCart.orignalOrderId);
        let current = 0;
        if (originalOrder) {
            let current = await ProductEndpoint.getAvailableQuantity(id, originalOrder.warehouse?.id!);
        }
        return current ? current : 0;
    }

    async deleteShippingAddress(address: PostalAddress) {
        var result = await CustomerEndpoint.deleteShippingAddress(address, this.currentCustomer.id!);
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
                                console.log(this.selectedShippingAddressId);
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
                                console.log(this.selectedShippingAddressId);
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

        if (!this.termsAccepted) {
            AppNotification.showError('Please accept terms and conditions');
            this.processingOrder = false;
            return;
        }

        if (!this.addressId || this.addressId <= 0) {
            AppNotification.showError('Please select delivery address', 4000)

            this.processingOrder = false;
            return;
        }

        var subTotal = localExchangeCart.calculateExchangeSubtotal();
        var discount = localExchangeCart.calculateExchangeDiscount();
        var shipping = localExchangeCart.calculateExchangeShipping();

        var totalTax = localExchangeCart.calculateExchangeTotalTax();
        var total: number = subTotal + shipping + totalTax - discount;
        total = CommonUIUtils.roundUpTwoDecimals(total);

        var exchangeCart = Array.from(localExchangeCart.exchangeCart.values());
        var result = await SalesOrderEndpoint.placeExchangeOrder(
            localExchangeCart.orignalOrderId,
            this.addressId,
            exchangeCart,
            total
        );

        if (result.result) {
            setTimeout(() => {
                this.orderPlaced = true;
            }, 4000);

            localExchangeCart.resetCart();

            if (total > 0) {
                await this.performPayment(result.resultData!, total);
            } else if (total == 0) {
                Router.go('/order-confirmation/');
            } else {
                Router.go('/order-confirmation/');
            }
            this.processingOrder = false;
        } else {
            this.addressId = -1;
            this.termsAccepted = false;
            AppNotification.showError('Trouble communicating with server, please try after some time', 4000)
        }
        this.processingOrder = false;
    }

    async performPayment(order: SalesOrder, total: number) {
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
        if (selectedPM.paymentGatewayVnPay) {
            window.open(updatedOrder.paymentInfo.paymentURL);
        }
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
        await this.refreshCustomerData();
        this.paymentMethods = await PaymentMethodEndpoint.getAllCheckoutPaymentMethods();
        this.checkoutPageConditions = await HomePageEndpoint.getCheckoutPageConditions();
        let siteKey = await RecaptchaEndpoint.getCaptchaSiteKey();
        this.recaptcha = await load(siteKey);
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

    private getCurrentSelectedPaymentMethod(): PaymentMethod | undefined {
        let selectedPM: PaymentMethod | undefined = undefined;
        for (let paymentMethod of this.paymentMethods) {
            if (paymentMethod.id == this.selectedPaymentMethodId) {
                selectedPM = paymentMethod;
            }
        }

        return selectedPM;
    }

}