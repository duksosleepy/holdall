import '@vaadin/button';
import '@vaadin/checkbox';
import '@vaadin/combo-box';
import '@vaadin/dialog';
import '@vaadin/icon';
import '@vaadin/icons';
import '@vaadin/radio-group';
import '@vaadin/password-field';
import {BeforeEnterObserver, PreventAndRedirectCommands, Router, RouterLocation} from '@vaadin/router';
import '@vaadin/vertical-layout';
import {addDays} from 'date-fns';
import {showNotification} from 'Frontend/../target/flow-frontend/a-notification';
import Product from 'Frontend/generated/com/xor/holdall/data/model/product/Product';
import Customer from 'Frontend/generated/com/xor/holdall/data/model/user/customer/Customer';
import CustomerShippingAddress from 'Frontend/generated/com/xor/holdall/data/model/user/customer/CustomerShippingAddress';
import {
    CustomerEndpoint,
    ProductEndpoint,
    RecaptchaEndpoint,
    SalesOrderEndpoint,
    UserInfoEndpoint,
} from 'Frontend/generated/endpoints';
import {isLoggedIn} from 'Frontend/login/auth';
import {appStore} from 'Frontend/stores/app-store';
import {localCart} from 'Frontend/stores/local-cart';
import {CommonUIUtils} from 'Frontend/utils/common-ui-utils';
import {DateFormatter} from 'Frontend/utils/date-formatter';
import {AppNotification} from 'Frontend/utils/messages/show-notifications';
import {View} from 'Frontend/view';
import {html, render} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import {guard} from 'lit/directives/guard.js';
import {load, ReCaptchaInstance} from 'recaptcha-v3';
import '../customer/components/postal-address-form';

@customElement('checkout-page-rm')
export class CheckoutPageRm extends View implements BeforeEnterObserver {
  @state()
  currentCustomer: Customer = {} as Customer;

  @state()
  isBusiness: boolean = false;

  @state()
  showNewAddressDialog: boolean = false;

  @state()
  processingOrder = false;

  @state()
  errorMessage = '';

  termsAccepted: boolean = false;
  addressId: any;

  @state()
  loadingData: boolean = false;

  @state()
  shippingDialogError = false;

  @state()
  currentEditShippingAddress: CustomerShippingAddress | undefined = undefined;

  @state()
  cartValid = false;

  @state()
  isBackOrder = false;

  @state()
  otpSent = false;

  @state()
  sentOTP: string = '';

  enteredOTP: string = '';
  validOtps: string[] = [];

  recaptcha: ReCaptchaInstance = {} as ReCaptchaInstance;

  render() {
    if (this.loadingData) {
      return html`<div class="xorapp-page-loading-indicator"></div>`;
    }

    if (!this.currentCustomer || !this.currentCustomer.id) {
      return html`<div class="container">
        <div class="flex flex-row p-xl">
          <h2 class="text-error">Oops! Something went please logging out and logging in again</h2>
        </div>
      </div>`;
    }

    var billingAddress = this.currentCustomer.parentBusiness
      ? this.currentCustomer.parentBusiness.billingAddress!
      : this.currentCustomer.billingAddress!;

    var userCart = Array.from(localCart.userCart.values());
    var subTotal = localCart.calculateCartSubtotal();
    var shipping = localCart.calculateShipping();
    var totalTax = localCart.calculateTotalTax();
    var total = subTotal + shipping + totalTax;

    return html`<div class="container">
        <div class="flex flex-row p-xl pt-0 gap-xl">
          <div class="address-details flex-1 mt-xl">
            <div class="billing-details">
              <h2>BILLING DETAILS</h2>
              <div class="flex text-l flex-col bg-contrast-10 p-m border border-contrast-20 mb-m">
                ${CommonUIUtils.parsePostalAddressInStringHTML(billingAddress)}
              </div>
            </div>
            <div class="shipping-details">
              <h2>SELECT SHIPPING ADDRESS</h2>
              <div class="shipping-details-data border-b border-contrast-10 pb-m mb-m">
                <vaadin-radio-group
                  theme="address-card-group"
                  class="relative mb-m flex-1"
                  @value-changed=${(evt: CustomEvent) => (this.addressId = evt.detail.value)}
                >
                  ${this.currentCustomer.shippingAddresses && this.currentCustomer.shippingAddresses.length > 0
                    ? html`${this.currentCustomer.shippingAddresses.map((shippingAddr) => {
                        return html`
                          <vaadin-radio-button theme="address-card" value="${shippingAddr?.id!}">
                            <div
                              slot="label"
                              class="address-card-container-checkout flex flex-col bg-contrast-10 border border-contrast-20 mr-s p-s"
                            >
                              <div class="address-details h-full">
                                <div>${CommonUIUtils.parseAddressInStringHTML(shippingAddr!)}</div>
                              </div>
                              <div class="flex gap-s buttons-container z-index-3 justify-end">
                                <vaadin-button
                                  theme="tertiary small"
                                  @click="${() => this.editShippingAddress(shippingAddr!)}"
                                  >Edit</vaadin-button
                                >
                                <vaadin-button
                                  theme="error tertiary small"
                                  @click="${() => this.deleteShippingAddress(shippingAddr!)}"
                                  >Delete</vaadin-button
                                >
                              </div>
                            </div>
                          </vaadin-radio-button>
                        `;
                      })}`
                    : ''}
                </vaadin-radio-group>
              </div>
              <vaadin-button theme="primary" @click="${() => (this.showNewAddressDialog = true)}"
                ><vaadin-icon class="mb-xs mr-s" icon="lumo:plus"></vaadin-icon>Create new shipping
                address</vaadin-button
              >
            </div>
          </div>
          <div class="order-summary flex-1 bg-contrast-5 shadow-xs p-m  mt-l">
            <h2 class="text-center">Order Summary</h2>
            <div class="p-m bg-base">
              <div class="cart-items">
                ${userCart.map((cartItem) => {
                  var salePrice = 0;
                  if (appStore.isCompanyUser) {
                    salePrice =
                      cartItem.variation != undefined
                        ? cartItem.variation?.price.price!
                        : cartItem.product.price.price!;
                  } else {
                    salePrice =
                      cartItem.variation != undefined
                        ? cartItem.variation?.price.salePrice!
                        : cartItem.product.price.salePrice!;
                  }

                  return html`
                    <div class="border-b border-contrast-10 pb-m">
                      <h5>${cartItem.product.name}</h5>
                      <div>
                        <span class="text-m text-primary mr-xs">${cartItem.quantity}</span><span class="text-xs">x</span
                        ><span class="text-m ml-xs">₹${salePrice}</span> =
                        <span class="text-m ml-xs">₹${salePrice * cartItem.quantity}</span>
                      </div>
                    </div>
                  `;
                })}
              </div>
              <div class="flex flex-row mt-l border-b border-contrast-10 pb-s">
                <h5 class="flex-1">Subtotal</h5>
                <span class="text-m text-secondary">₹${subTotal}</span>
              </div>
              <div class="flex flex-row mt-l border-b border-contrast-10 pb-s">
                <h5 class="flex-1">Shipping</h5>
                <span class="text-m text-secondary"
                  >${shipping >= 0 ? 'Flat rate: ₹' + shipping : 'Free Shipping: ₹0'}</span
                >
              </div>
              <div class="flex flex-row mt-l border-b border-contrast-10 pb-s">
                <h5 class="flex-1">Total GST</h5>
                <span class="text-m text-secondary">₹${totalTax}</span>
              </div>
              <div class="flex flex-row mt-l border-b border-contrast-10 pb-s">
                <h3 class="flex-1">Total</h3>
                <span class="text-m text-primary">${'₹' + total}</span>
              </div>
              ${this.isBackOrder
                ? html`<div class="flex flex-col mt-l border-b border-contrast-10 pb-s">
                    <h5 class="flex-1">Expected delivery date</h5>
                    <span class="text-m text-secondary pt-s">Please contact our representative for delivery date</span>
                  </div>`
                : html`<div class="flex flex-row mt-l border-b border-contrast-10 pb-s">
                    <h5 class="flex-1">Expected delivery date</h5>
                    <span class="text-m text-secondary">${DateFormatter.formatDate(addDays(new Date(), 15))}</span>
                  </div>`}

              <div class="mt-l">
                <vaadin-checkbox
                  @checked-changed=${(evt: CustomEvent) => (this.termsAccepted = evt.detail.value)}
                  label="I have read and agree to the website terms and conditions"
                ></vaadin-checkbox>
              </div>

              <!-- ${appStore.isCompanyUser && total >= 45000
                ? html`<div class="p-l">
                    <h4 class="text-error text-center">
                      Your account has a limit of ₹45000 per transaction, please remove some items from cart to continue
                    </h4>
                  </div>`
                : ''} -->

              ${this.otpSent
                ? html`
                    <div class="mt-l">
                      <p class="font-semibold p-0">
                        A One Time Password(OTP) has been sent to ${appStore.currentCustomer.username}. Please enter OTP
                        below to place order
                      </p>
                    </div>
                    <vaadin-number-field
                      id="otp-field"
                      label="Enter OTP"
                      class="w-full pt-0"
                      .max=${9999}
                      @value-changed=${(evt: CustomEvent) => (this.enteredOTP = evt.detail.value)}
                      @keypress=${(evt: KeyboardEvent) => {
                        if (evt.code === 'Enter' || evt.code === 'NumpadEnter') {
                          this.placeOrder();
                        }
                      }}
                    >
                    </vaadin-number-field>
                    <vaadin-button class="w-full" theme="primary" @click=${() => this.placeOrder()}
                      >Place Order</vaadin-button
                    >
                  `
                : html`<div class="mt-l">
                    <vaadin-button class="w-full" theme="primary" @click=${() => this.getOTP()}>Get OTP</vaadin-button>
                  </div>`}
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
              <vaadin-vertical-layout theme="spacing" style="width: 300px; max-width: 100%; align-items: stretch;">
                <span>Please Wait while your order is being processed</span>
              </vaadin-vertical-layout>
            `,
            root
          );
        })}"
      ></vaadin-dialog>`;
  }

  async checkIfCartValid() {
    var userCart = Array.from(localCart.userCart.values());
    var valid = true;
    var backOrder = false;

    for (let index = 0; index < userCart.length; index++) {
      const cartItem = userCart[index];
      var hasVariation = cartItem.variation != undefined;
      var isAvailableForBackOrder = this.isAvailableForBackOrder(hasVariation ? cartItem.variation! : cartItem.product);
      var currentStock = await this.fetchProductStock(hasVariation ? cartItem.variation?.id! : cartItem.product.id!);

      if (!isAvailableForBackOrder && currentStock < cartItem.quantity) {
        valid = false;
      } else if (isAvailableForBackOrder) {
        backOrder = true;
      }
    }

    this.isBackOrder = backOrder;
    this.cartValid = valid;
  }

  async fetchProductStock(id: number) {
    var current = await ProductEndpoint.getAvailableQuantity(id);
    return current ? current : 0;
  }

  isAvailableForBackOrder(product: Product) {
    if (product && product.backOrderDetails.allowBackOrders) {
      if (product.backOrderDetails.allowAllUsers) {
        return true;
      }

      if (appStore.loggedIn) {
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

  async deleteShippingAddress(address: CustomerShippingAddress) {
    var result = await CustomerEndpoint.deleteShippingAddress(address, this.currentCustomer.id!);
    if (result) {
      this.refreshCustomerData();
    }
  }

  editShippingAddress(shippingAddr: CustomerShippingAddress) {
    this.currentEditShippingAddress = shippingAddr;
    this.showNewAddressDialog = true;
  }

  dialogRenderer = (root: HTMLElement) => {
    if (!this.currentEditShippingAddress) {
      return render(
        html`<postal-address-form
          @on-error=${() => {
            this.shippingDialogError = true;
          }}
          @on-error-reset=${() => {
            this.shippingDialogError = false;
          }}
          @on-save=${() => {
            this.refreshCustomerData();
            this.currentEditShippingAddress = undefined;
            this.showNewAddressDialog = false;
          }}
          @on-cancel=${() => {
            this.showNewAddressDialog = false;
            this.currentEditShippingAddress = undefined;
          }}
          .currentCustomer=${this.currentCustomer}
          .postalStates="${[this.currentCustomer.billingAddress?.state]}"
        ></postal-address-form>`,
        root
      );
    } else {
      return render(
        html`<postal-address-form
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
            this.showNewAddressDialog = false;
          }}
          @on-cancel=${() => {
            this.showNewAddressDialog = false;
            this.currentEditShippingAddress = undefined;
          }}
          .currentCustomer=${this.currentCustomer}
          .postalStates="${[this.currentCustomer.billingAddress?.state]}"
        ></postal-address-form>`,
        root
      );
    }
  };

  async getOTP() {
    if (!this.cartValid) {
      AppNotification.showError('Some items from your cart are not available, please try again');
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
      showNotification('Please accept terms and conditions', {
        position: 'middle',
        theme: 'error',
        duration: 4000,
      });

      this.processingOrder = false;
      return;
    }

    if (!this.addressId || this.addressId <= 0) {
      showNotification('Please select delivery address', {
        position: 'middle',
        theme: 'error',
        duration: 4000,
      });

      this.processingOrder = false;
      return;
    }

    if (appStore.loggedIn) {
      var OTP = await UserInfoEndpoint.sendOTPMail(this.currentCustomer.firstName, this.currentCustomer.username);
      this.sentOTP = OTP;
      this.otpSent = true;
      this.validOtps.push(OTP);
    }

    this.processingOrder = false;
  }

  validateOTP(): boolean {
    return this.validOtps.includes(this.enteredOTP + '');
  }

  async placeOrder() {
    if (!this.cartValid) {
      AppNotification.showError('Some items from your cart are not available, please try again');
      return;
    }

    if (!this.validateOTP()) {
      AppNotification.showError('Please enter valid OTP');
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
      showNotification('Please accept terms and conditions', {
        position: 'middle',
        theme: 'error',
        duration: 4000,
      });

      this.processingOrder = false;
      return;
    }

    if (!this.addressId || this.addressId <= 0) {
      showNotification('Please select delivery address', {
        position: 'middle',
        theme: 'error',
        duration: 4000,
      });

      this.processingOrder = false;
      return;
    }

    if (appStore.isCompanyUser) {
      var subTotal = localCart.calculateCartSubtotal();
      var discount = localCart.calculateCartDiscount();
      var shipping = localCart.calculateShipping();
      var totalTax = localCart.calculateTotalTax();
      var total = subTotal + shipping + totalTax - discount;

      // if (total > 45000) {
      //   showNotification(
      //     'Your account has a limit of ₹45000 per transaction, please remove some items from cart to continue',
      //     {
      //       position: 'middle',
      //       theme: 'error',
      //       duration: 4000,
      //     }
      //   );

      //   this.processingOrder = false;
      //   return;
      // }
    }

    var result = await SalesOrderEndpoint.placeOrderForCurrentCart(this.addressId);
    if (result.result) {
      this.addressId = -1;
      this.termsAccepted = false;
      await SalesOrderEndpoint.paymentSuccessfullRM(result.resultData);
      this.processingOrder = false;
      this.otpSent = false;
      this.validOtps = [];
      Router.go('/order-confirmation/');
    } else {
      this.addressId = -1;
      this.termsAccepted = false;

      this.processingOrder = false;
      showNotification('Trouble communicating with server, please try after some time', {
        position: 'middle',
        theme: 'error',
        duration: 4000,
      });
    }

    this.processingOrder = false;
  }

  async refreshCustomerData() {
    this.loadingData = true;
    if (isLoggedIn()) {
      this.currentCustomer = await UserInfoEndpoint.getCurrentCustomerInfo();
      this.isBusiness = await UserInfoEndpoint.isCurrentUserBusinessOwner();
    }
    this.loadingData = false;
  }

  async connectedCallback() {
    super.connectedCallback();
    this.refreshCustomerData();
    var siteKey = await RecaptchaEndpoint.getCaptchaSiteKey();
    this.recaptcha = await load(siteKey);
  }

  async onBeforeEnter(_location: RouterLocation, _commands: PreventAndRedirectCommands, _router: Router) {
    if (!isLoggedIn()) {
      return _commands.redirect('/login-register/');
    }

    await this.checkIfCartValid();
    return;
  }
}
