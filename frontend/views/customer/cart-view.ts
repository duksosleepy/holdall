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

@customElement('cart-view')
export class CartView extends View implements BeforeEnterObserver {
    @state()
    cartValid = false;

    @state()
    invalidCartMessage: string[] = [];

    render() {
        if (!customerCart.userCart.size || customerCart.userCart.size <= 0) {
            return html`
                <div class="container">
                    <div class="m-xl">
                        <h3>NO PRODUCTS IN THE CART.</h3>
                    </div>
                </div>`;
        }

        let userCart = Array.from(customerCart.userCart.values());
        let subTotal: number = customerCart.calculateCartSubtotal();
        let discount: number = customerCart.calculateCartDiscount();
        let shipping: number = customerCart.calculateShipping();
        let totalTax: number = customerCart.calculateTotalTax();
        let total: number = subTotal + shipping + totalTax - discount;
        total = CommonUIUtils.roundUpTwoDecimals(total);

        let invalidMessage = Array.from(this.invalidCartMessage.values());

        return html`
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
            <div class="container">
                <div class="flex flex-row p-l gap-xl">
                    <div class="cart-items-container flex-1">
                        <ul class="list-none">
                            ${userCart.map((cartItem) => {
                                let hasVariation = cartItem.variation != undefined;
                                let salePrice = 0;
                                salePrice =
                                        cartItem.variation != undefined ? cartItem.variation?.price.price! : cartItem.product.price.price!;
                                let tax = hasVariation ? cartItem.variation?.price.taxClass! : cartItem.product.price.taxClass!;

                                let variationNames = '';
                                if (hasVariation) {
                                    for (let index = 0; index < cartItem.variation!.attributeItems!.length; index++) {
                                        const attrItem = cartItem.variation!.attributeItems![index];
                                        variationNames += attrItem?.attribute?.name + ': ' + attrItem?.name;
                                        if (index + 1 < cartItem.variation!.attributeItems!.length) {
                                            variationNames += ', ';
                                        }
                                    }
                                }

                                return html`
                                    <li class="flex flex-row cart-item-container gap-l p-m border-b border-contrast-10">
                                        <a href=${'/product-view/' + cartItem.product.id} target="_blank"
                                           rel="noopener noreferrer">
                                            <img
                                                    src="${
                                                            (cartItem.product.featuredImage
                                                                    ? 'app_uploads/media/' + cartItem.product.featuredImage!.mediaPath!.replace(/^.*[\\\/]/, '')
                                                                    : '/images/no-image.png')}"
                                                    alt=""
                                            />
                                        </a>
                                        <div class="cart-item-details flex-1">
                                            <h5>
                                                <a href=${'/product-view/' + cartItem.product.id} target="_blank"
                                                   rel="noopener noreferrer"
                                                >${hasVariation
                                                        ? cartItem.variation?.name + ' (' + variationNames + ')'
                                                        : cartItem.product.name}</a
                                                >
                                            </h5>
                                            <vaadin-integer-field
                                                    class="mr-m"
                                                    value="${cartItem.quantity}"
                                                    has-controls
                                                    min="0"
                                                    @value-changed=${(evt: CustomEvent) => {
                                                        if (+evt.detail.value != cartItem.quantity) {
                                                            customerCart.updateCartItem(cartItem, +evt.detail.value);
                                                            this.checkIfCartValid();
                                                        }
                                                    }}
                                            ></vaadin-integer-field>
                                            <div>
                                                <vaadin-button
                                                        theme="tertiary-inline error"
                                                        class="mt-s cursor-pointer"
                                                        @click=${() => customerCart.removeItemFromCart(cartItem)}
                                                >Delete Item
                                                </vaadin-button
                                                >
                                            </div>
                                        </div>
                                        <div class="text-right">
                                            <span class="text-l text-primary mr-xs">${cartItem.quantity}</span><span
                                                class="text-xs">x</span
                                        ><span class="text-l ml-xs">₫${salePrice}</span>
                                            =
                                            <span class="text-l ml-xs">₫${salePrice * cartItem.quantity}</span>
                                            <br/>
                                                <!-- <span class="text-s ml-xs text-secondary"
                      >Including GST at ${tax.tax}% =
                      ₫${salePrice * cartItem.quantity + salePrice * cartItem.quantity * (tax.tax / 100)}</span
                    > -->
                                        </div>
                                    </li>`;
                            })}
                        </ul>
                    </div>
                    <div class="cart-totals-container shadow-xs p-l">
                        <h3>CART TOTALS</h3>
                        <div class="flex flex-row mt-l border-b border-contrast-10 pb-s">
                            <h5 class="flex-1">Subtotal</h5>
                            <span class="text-m text-secondary">₫${CommonUIUtils.createTrimmedDisplayAmount(subTotal)}</span>
                        </div>
                            <!-- <div class="flex flex-row mt-l border-b border-contrast-10 pb-s">
              <h5 class="flex-1">Discount</h5>
              <span class="text-m text-secondary">₫${CommonUIUtils.createTrimmedDisplayAmount(discount)}</span>
            </div> -->
                            <!-- <div class="flex flex-row mt-l border-b border-contrast-10 pb-s">
              <h5 class="flex-1">Your Total</h5>
              <span class="text-m text-secondary"
                >₫${CommonUIUtils.createTrimmedDisplayAmount(subTotal - discount)}</span
              >
            </div> -->
                        <div class="flex flex-row mt-l border-b border-contrast-10 pb-s">
                            <h5 class="flex-1">Shipping</h5>
                            <span class="text-m text-secondary"
                            >${shipping <= 0 ? 'Free Shipping: ₫0' : 'Flat rate: ₫' + shipping}</span
                            >
                        </div>
                            <!--<div class="flex flex-row mt-l border-b border-contrast-10 pb-s">
                            <h5 class="flex-1">Total Tax</h5>
                            <span class="text-m text-secondary">₫${CommonUIUtils.createTrimmedDisplayAmount(totalTax)}</span>
                        </div>-->
                        <div class="flex flex-row mt-l pb-s">
                            <h3 class="flex-1">Total</h3>
                                <!-- <span class="text-m text-primary">${'₫' + CommonUIUtils.createTrimmedDisplayAmount(total)}
                                </span> -->
                            <span class="text-m text-primary">${'₫' + total}</span>
                        </div>
                        <vaadin-button
                                class="w-full mt-l rounded-l"
                                theme="primary"
                                .disabled="${!this.cartValid}"
                                @click=${() => (Router.go('/checkout'))}
                        >PROCEED TO CHECKOUT
                        </vaadin-button
                        >
                    </div>
                </div>
                <div class="min-h-20vh"></div>
                    <!-- <div class="container featured-products mt-xl">
          <div class="flex flex-col">
            <h4 class="border-b border-success-50 pb-m">You may be intrested in...</h4>
            <product-item-list .type=${'FEATURED_TYPE'}></product-item-list>
          </div>
        </div> -->
            </div>`;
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
        let current = await ProductEndpoint.getAvailableQuantity(id, appStore.warehouseId);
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

    async onBeforeEnter(_location: RouterLocation, _commands: PreventAndRedirectCommands, _router: Router) {
        await this.checkIfCartValid();
    }
}