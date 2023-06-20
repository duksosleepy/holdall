import '@vaadin/button';
import '@vaadin/checkbox';
import '@vaadin/integer-field';
import {BeforeEnterObserver, PreventAndRedirectCommands, Router, RouterLocation} from '@vaadin/router';
import '@vaadin/select';
import {SelectItem} from '@vaadin/select';
import Product from 'Frontend/generated/com/xor/holdall/data/model/product/Product';
import ProductVariation from 'Frontend/generated/com/xor/holdall/data/model/product/ProductVariation';
import SalesOrder from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrder';
import ApprovalStatus from 'Frontend/generated/com/xor/groundwork/domain/model/entities/ApprovalStatus';
import {ProductEndpoint, SalesOrderEndpoint} from 'Frontend/generated/endpoints';
import {isLoggedIn} from 'Frontend/login/auth';
import {appStore} from 'Frontend/stores/app-store';
import {localExchangeCart} from 'Frontend/stores/exchange-cart';
import {CommonUIUtils} from 'Frontend/utils/common-ui-utils';
import {ProductUtils} from 'Frontend/utils/product-utils';
import {View} from 'Frontend/view';
import {html} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import ExchangeCartItem from "Frontend/generated/com/xor/holdall/data/model/saleexchange/ExchangeCartItem";

@customElement('exhange-cart-view')
export class ExchangeCartView extends View implements BeforeEnterObserver {
    @state()
    loadingData = true;

    @state()
    salesOrderToExchange: SalesOrder | undefined = undefined;

    @state()
    cartValid = true;

    @state()
    invalidCartMessage: string[] = [];

    render() {
        if (this.loadingData) {
            return html`
                <div class="xorapp-page-loading-indicator"></div>`;
        }

        if (!this.salesOrderToExchange) {
            return html`
                <div class="container">
                    <div class="m-xl">
                        <h3>Requested order not found</h3>
                    </div>
                </div>`;
        }

        if (!localExchangeCart.exchangeCart.size || localExchangeCart.exchangeCart.size <= 0) {
            return html`
                <div class="container">
                    <div class="m-xl">
                        <h3>NO PRODUCTS IN THE CART.</h3>
                    </div>
                </div>`;
        }

        var userCart = Array.from(localExchangeCart.exchangeCart.values());
        var subTotal: number = localExchangeCart.calculateExchangeSubtotal();
        var discount: number = localExchangeCart.calculateExchangeDiscount();
        var shipping: number = localExchangeCart.calculateExchangeShipping();
        var totalTax: number = localExchangeCart.calculateExchangeTotalTax();
        var total: number = subTotal + shipping + totalTax - discount;
        total = CommonUIUtils.roundUpTwoDecimals(total);

        return html`
            <div
                    class="container featured-products ${!this.cartValid && this.invalidCartMessage.length > 0 ? '' : 'hidden'}"
            >
                <div class="flex flex-col p-l bg-error-10 mt-xl text-error border border-error-50">
                    <h4 class="text-error m-0">
                        ${this.invalidCartMessage.length > 1
                                ? 'Some of items you selected are not available'
                                : 'One of item you selected is not available'}
                    </h4>
                    <ul class="pl-l">
                        ${this.invalidCartMessage.map((msg) => html`
                            <li>${msg}</li>`)}
                    </ul>
                </div>
            </div>
            <div class="container">
                <div class="flex flex-row p-l gap-xl">
                    <div class="cart-items-container flex-1">
                        <ul class="list-none p-0">
                            <li class="flex flex-row cart-item-container gap-l p-s border-b border-contrast-10">
                                <h3>Exchange Request for order #${this.salesOrderToExchange.orderNo}</h3>
                            </li>
                            <!-- <li class="flex flex-row cart-item-container gap-l p-s border-b border-contrast-10">
                              <span class="flex-1">Orignal Order</span>
                              <span class="flex-1">Exchange Details</span>
                            </li> -->
                            ${userCart.map((exchangeCartItem) => {
                                var salesOrderItem = exchangeCartItem.soItem;
                                var exchangeItem = exchangeCartItem.exhnageItem;
                                var hasVariation = salesOrderItem.variation != undefined;
                                var soItemSalePrice = hasVariation
                                        ? salesOrderItem.variation?.price.price!
                                        : salesOrderItem.product.price.price!;

                                var exchangeItemSalePrice =
                                        exchangeItem.variation != undefined ? exchangeItem.variation?.price.price! : -1;
                                var exchangeFinalPrice =
                                        exchangeItemSalePrice > 0 && exchangeItem.quantity > 0
                                                ? html`<span
                                                        class="text-l text-primary mr-xs">${exchangeItem.quantity}</span
                                                ><span class="text-xs">x</span><span
                                                        class="text-l ml-xs">₫${exchangeItemSalePrice}</span>
                                                =
                                                <span class="text-l ml-xs">₫${exchangeItemSalePrice * exchangeItem.quantity}</span>
                                                <br/>`
                                                : exchangeItem.quantity <= 0
                                                        ? html`<span class="text-s">Please add quantity</span>`
                                                        : html`<span class="text-s">Please select size</span>`;

                                var variationNames = '';
                                if (hasVariation) {
                                    for (let index = 0; index < salesOrderItem.variation!.attributeItems!.length; index++) {
                                        const attrItem = salesOrderItem.variation!.attributeItems![index];
                                        variationNames += attrItem?.attribute?.name + ': ' + attrItem?.name;
                                        if (index + 1 < salesOrderItem.variation!.attributeItems!.length) {
                                            variationNames += ', ';
                                        }
                                    }
                                }

                                var availableVariations: SelectItem[] = [];
                                var isNonExchangeable = salesOrderItem.product.nonExchangeable;
                                if (hasVariation && !isNonExchangeable) {
                                    var productVariations = Array.from(salesOrderItem.product.variations);
                                    productVariations.forEach((variation) => {
                                        if (salesOrderItem.variation!.id === variation.id) {
                                            return;
                                        }

                                        if (variation!.attributeItems![0]!.doNotShowOnUi) {
                                            return;
                                        }

                                        if (
                                                variation.approvalStatus !== ApprovalStatus.APPROVED &&
                                                variation.approvalStatus !== ApprovalStatus.ACTIVE
                                        ) {
                                            return;
                                        }

                                        var inStock: boolean =
                                                variation && variation.availableStock && variation.availableStock! > 0 ? true : false;
                                        inStock = inStock || ProductUtils.isAvailableForBackOrder(salesOrderItem.product);

                                        var variationDesc = '';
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
                                            disabled: !inStock,
                                        });
                                    });
                                }

                                return html`
                                    <li
                                            class="flex flex-row cart-item-container gap-l p-m border-b border-contrast-10 items-center"
                                    >
                                        <vaadin-checkbox
                                                @checked-changed="${(evt: CustomEvent) => {
                                                    this.exchangeItemExchangeSelectionChanged(exchangeCartItem, evt.detail.value);
                                                }}"
                                                value="${exchangeCartItem.selectedForExchange}"
                                        ></vaadin-checkbox>
                                        <a href=${'/product-view/' + salesOrderItem.product.seoDetails.permanentLink} target="_blank"
                                           rel="noopener noreferrer">
                                            <img
                                                    src="${'app_uploads/media/' +
                                                    (salesOrderItem.product.featuredImage
                                                            ? salesOrderItem.product.featuredImage!.mediaPath!.replace(/^.*[\\\/]/, '')
                                                            : '/images/no-image.png')}"
                                                    alt=""
                                            />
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
                              class="text-l ${exchangeCartItem.selectedForExchange ? 'text-primary' : 'text-disabled'} mr-xs"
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
                                                            label="Exchage Quantity"
                                                            class="mr-m pt-0"
                                                            has-controls
                                                            min="0"
                                                            max=${salesOrderItem.quantity}
                                                            @value-changed=${(evt: CustomEvent) => {
                                                                localExchangeCart.updateCartItemQuantity(exchangeCartItem, +evt.detail.value);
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
                                                            class="text-right ${exchangeCartItem.selectedForExchange ? 'text-primary' : 'text-disabled'}"
                                                    >
                                                        ${exchangeFinalPrice}
                                                    </div>`
                                                : html`<span>This product is not exchangable</span>`}
                                    </li>`;
                            })}
                        </ul>
                    </div>
                    <div class="cart-totals-container shadow-xs p-l">
                        <h3>EXCHANGE TOTALS</h3>
                        <div class="flex flex-row mt-l border-b border-contrast-10 pb-s">
                            <h5 class="flex-1">Subtotal</h5>
                            <span class="text-m text-secondary">₫${CommonUIUtils.createTrimmedDisplayAmount(subTotal)}</span>
                        </div>
                        <div class="flex flex-row mt-l border-b border-contrast-10 pb-s">
                            <h5 class="flex-1">Credit</h5>
                            <span class="text-m text-s econdary">-₫${CommonUIUtils.createTrimmedDisplayAmount(discount)}</span>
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
                                ${shipping <= 0 ? ('Free Shipping: ' + CommonUIUtils.formatToCurrencyStandard(0)) : ('Flat rate: ' + CommonUIUtils.formatToCurrencyStandard(shipping))}
                            </span>
                        </div>
                        <div class="flex flex-row mt-l border-b border-contrast-10 pb-s">
                            <h5 class="flex-1">Total Tax</h5>
                            <span class="text-m text-secondary">${CommonUIUtils.formatToCurrencyStandard(totalTax)}</span>
                        </div>
                        <div class="flex flex-row mt-l pb-s">
                            <h3 class="flex-1">Total</h3>
                                <!-- <span class="text-m text-primary">${CommonUIUtils.formatToCurrencyStandard(total)}
                                </span> -->
                            <span class="text-m text-primary">${CommonUIUtils.formatToCurrencyStandard(total)}</span>
                        </div>
                        <vaadin-button
                                class="w-full mt-l rounded-l"
                                theme="primary"
                                .disabled="${!this.cartValid}"
                                @click=${() => Router.go('/exchange-checkout')}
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

    exchangeItemExchangeSelectionChanged(exchangeCartItem: ExchangeCartItem, selected: boolean) {
        exchangeCartItem.selectedForExchange = selected;
        localExchangeCart.updateCartItem(exchangeCartItem);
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
        localExchangeCart.updateCartItem(exchangeCartItem);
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

    async checkIfExchangeCartValid() {
        var exhangeCart = Array.from(localExchangeCart.exchangeCart.values());
        var totalExchanges = 0;
        var valid = true;
        var invlidMessages = [];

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

                var isAvailableForBackOrder = this.isAvailableForBackOrder(exchangeCartItem.exhnageItem.variation);
                var currentStock = await this.fetchProductStock(exchangeCartItem.exhnageItem.variation.id!);

                if (!isAvailableForBackOrder && currentStock < exchangeCartItem.quantity) {
                    valid = false;
                    invlidMessages.push(
                        'Quantity available for ' + exchangeCartItem.exhnageItem.variation.name + ' is ' + currentStock
                    );
                }
            }
        }

        if (totalExchanges <= 0) {
            valid = false;
        }

        this.invalidCartMessage = invlidMessages;
        this.cartValid = valid;
    }

    async loadOrderForExchange() {
        localExchangeCart.resetCart();
        if (!this.salesOrderToExchange) {
            return;
        }

        localExchangeCart.orignalOrderId = this.salesOrderToExchange.id!;
        var items = this.salesOrderToExchange.items!;
        for (let index = 0; index < items.length; index++) {
            const soItem = items[index]!;
            localExchangeCart.addItemToCart(soItem);
        }
    }

    async onBeforeEnter(_location: RouterLocation, _commands: PreventAndRedirectCommands, _router: Router) {
        if (!isLoggedIn()) {
            Router.go('/login-register');
            return;
        }
        this.loadingData = true;
        if (!_location.params.soId) {
            return;
        }
        if (isNaN(+_location.params.soId)) {
            return;
        } else {
            const orderId = Number(_location.params.soId);
            this.salesOrderToExchange = await SalesOrderEndpoint.getOrderForCurrentUserByOrderId(orderId);
        }

        await this.loadOrderForExchange();
        await this.checkIfExchangeCartValid();
        this.loadingData = false;
    }
}