import '@vaadin/button';
import '@vaadin/integer-field';
import {BeforeEnterObserver, PreventAndRedirectCommands, Router, RouterLocation} from '@vaadin/router';
import Product from 'Frontend/generated/com/xor/holdall/data/model/product/Product';
import {ProductEndpoint} from 'Frontend/generated/endpoints';
import {appStore} from 'Frontend/stores/app-store';
import {customerCart} from 'Frontend/stores/customer-cart';
import {CommonUIUtils} from 'Frontend/utils/common-ui-utils';
import {View} from 'Frontend/view';
import {html} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import {isLoggedIn} from "Frontend/login/auth";
import "../landing/components/bread-crumb-component";
import {warehouseStore} from "Frontend/stores/warehouse-store";
import {translate} from "lit-translate";

@customElement('cart-view')
export class CartView extends View implements BeforeEnterObserver {
    @state()
    cartValid = false;

    @state()
    invalidCartMessage: string[] = [];

    render() {
        if (!customerCart.userCart.size || customerCart.userCart.size <= 0) {
            return html`
                <div class="mt-xl pt-xl">
                    <div class="container">
                        <div class="mt-xl"></div>
                        <div class="m-xl p-xl border border-contrast-30 rounded-m">
                            <h3>NO PRODUCTS IN THE CART.</h3>
                        </div>
                    </div>
                </div>`;
        }

        let userCart = Array.from(customerCart.userCart.values());
        let subTotal: number = customerCart.calculateCartSubtotal();
        let discount: number = customerCart.calculateCartDiscount();
        let shipping: number = customerCart.shippingCharges;
        let totalTax: number = customerCart.calculateTotalTax();
        let total: number = subTotal + shipping + totalTax - discount;
        total = CommonUIUtils.roundUpTwoDecimals(total);

        let invalidMessage = Array.from(this.invalidCartMessage.values());

        return html`
            <bread-crumb-component .crumbText="${'View Cart'}"></bread-crumb-component>
            <div class="container featured-products ${this.cartValid ? 'hidden' : ''}">
                <div class="flex flex-col p-l bg-error-10 mt-xl text-error border border-error-50">
                    <h4 class="text-error m-0">
                        ${invalidMessage.length > 1
                                ? 'Some of items you selected are not available'
                                : 'One of item you selected is not available'}
                    </h4>
                    <ul class="pl-l">
                        ${invalidMessage.map((msg) => html`
                            <li>${msg}</li>`)}
                    </ul>
                </div>
            </div>
            <section class="flex items-center justify-center p-xl p-0-xs">
                <div class="w-700">
                    <div class="flex flex-col p-l gap-m">
                        <h1 class="text-40 font-normal m-0">${translate("global.product-info")}</h1>
                        <div class="cart-items-container flex-1">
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
                                        <li class="flex justify-between cart-item-container gap-l py-m border-b border-contrast-10 gap-xs-xs">
                                            <a href=${'/product-view/' + cartItem.product.seoDetails.permanentLink}
                                               target="_blank"
                                               rel="noopener noreferrer">
                                                <img
                                                        src="${
                                                                (cartItem.product.featuredImage
                                                                        ? 'app_uploads/media/' + cartItem.product.featuredImage!.mediaPath!.replace(/^.*[\\\/]/, '')
                                                                        : '/images/no-image.png')}"
                                                        alt=""
                                                />
                                            </a>
                                            <div class="cart-item-details flex-1 flex flex-col gap-s">
                                                <span class="text-xl">
                                                    <a class="text-body font-semibold"
                                                       href=${'/product-view/' + cartItem.product.seoDetails.permanentLink}
                                                       target="_blank"
                                                       rel="noopener noreferrer"
                                                    >${hasVariation
                                                            ? CommonUIUtils.getStringSafeCurrentLang(cartItem.variation?.name!, cartItem.variation?.nameVN)
                                                            : CommonUIUtils.getStringSafeCurrentLang(cartItem.product.name, cartItem.product.nameVN)}</a
                                                    >
                                                </span>
                                                <div class="grid grid-cols-2 gap-s grid-cols-1-xs gap-0-xs">
                                                    <div class="flex">
                                                        <span class="text-l text-body mr-s pt-xs text-secondary">${translate("global.quantity")}:</span>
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

                                                        <!--<span class="text-l text-body mr-xs">${cartItem.quantity}</span>-->
                                                    </div>
                                                </div>
                                                <div class="flex gap-s">
                                                    <span class="text-xl ml-xs font-bold">${CommonUIUtils.formatToCurrencyStandard(salePrice)}</span>
                                                    ${oldPrice && oldPrice > 0 ? html`<span
                                                            class="text-l ml-xs text-line-through text-secondary">
                                                        ${CommonUIUtils.formatToCurrencyStandard(oldPrice)}</span>` : html``}
                                                </div>
                                            </div>
                                            <div class="text-right">
                                                <div>
                                                    <vaadin-button
                                                            theme="tertiary-inline"
                                                            class="mt-s cursor-pointer"
                                                            @click=${() => customerCart.removeItemFromCart(cartItem)}
                                                    >
                                                        <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24"
                                                             viewBox="0 0 24 24" fill="none">
                                                            <path d="M4 4L20 20" stroke="#4B4B4B"
                                                                  stroke-linecap="round"/>
                                                            <path d="M4 20L20 4" stroke="#4B4B4B"
                                                                  stroke-linecap="round"/>
                                                        </svg>
                                                    </vaadin-button
                                                    >
                                                </div>
                                            </div>
                                        </li>`;
                                })}
                            </ul>
                        </div>
                        <div class="cart-totals-container pb-l">
                            <div class="flex justify-between items-center gap-m">
                                <span class="text-xxl">${translate("global.subtotal")}</span>
                                <span class="text-xxl">${CommonUIUtils.formatToCurrencyStandard(subTotal)}</span>
                            </div>
                            <vaadin-button
                                    class="w-full mt-l rounded-l uppercase"
                                    theme="primary primary-frontend"
                                    .disabled="${!this.cartValid}"
                                    @click=${() => (Router.go('/checkout'))}
                            >${translate("global.proceed-to-checkout")}
                            </vaadin-button
                            >
                        </div>
                        <div class="py-xl flex flex-col">
                            <span class="text-xl">We Accept</span>
                            <div class="flex items-center">
                                <ul class="list-none flex gap-s p-0">
                                    <li><img class="w-s" src="/icons/pm_visa.png" alt="VISA"></li>
                                    <li><img class="w-s" src="/icons/pm_master_card.png" alt="Master Card"></li>
                                    <li><img class="w-s" src="/icons/pm_paypal.png" alt="PayPal"></li>
                                    <li><img class="w-s" src="/icons/pm_apple_pay.png" alt="ApplePay"></li>
                                    <li><img class="w-s" src="/icons/pm_discover.png" alt="Discover"></li>
                                </ul>
                            </div>

                        </div>
                    </div>
                </div>
            </section>
        `;
    }

    async checkIfCartValid() {
        let userCart = Array.from(customerCart.userCart.values());
        let valid = true;
        this.invalidCartMessage = [];

        for (let index = 0; index < userCart.length; index++) {
            const cartItem = userCart[index];
            let hasVariation = cartItem.variation != undefined;
            let product = hasVariation ? cartItem.variation! : cartItem.product;
            let isAvailableForBackOrder = this.isAvailableForBackOrder(hasVariation ? cartItem.variation! : cartItem.product);
            let currentStock = await this.fetchProductStock(hasVariation ? cartItem.variation?.id! : cartItem.product.id!);

            if (product.maxQuantitySingleOrder && product.maxQuantitySingleOrder > 0) {
                if (cartItem.quantity > product.maxQuantitySingleOrder) {
                    valid = false;
                    this.invalidCartMessage.push(
                        'Maximum of ' + product.maxQuantitySingleOrder + ' quantity allowed for ' + cartItem.product.name + ' in single order'
                    );
                }
            }

            if (valid && !isAvailableForBackOrder && currentStock < cartItem.quantity) {
                valid = false;
                this.invalidCartMessage.push(
                    cartItem.quantity +
                    ' quantity for ' +
                    cartItem.product.name +
                    ' is not available, ' +
                    currentStock +
                    ' items available.'
                );
            }
        }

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

    async onBeforeEnter(_location: RouterLocation, _commands: PreventAndRedirectCommands, _router: Router) {
        await this.checkIfCartValid();
    }

    connectedCallback() {
        super.connectedCallback();
        this.scrollToTop();
    }
}