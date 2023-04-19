import PostalState from 'Frontend/generated/com/xor/holdall/data/model/postal/PostalState';
import ProductGroup from 'Frontend/generated/com/xor/holdall/data/model/product/ProductGroup';
import ExchangeCartItem from 'Frontend/generated/com/xor/holdall/data/model/salesorder/exchange/ExchangeCartItem';
import SalesOrderItem from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrderItem';
import CartItem from 'Frontend/generated/com/xor/holdall/data/model/user/customer/cart/CartItem';
import {CommonUIUtils} from 'Frontend/utils/common-ui-utils';
import {makeAutoObservable} from 'mobx';
import {appStore} from './app-store';

export class ExchageCart {
    exchangeCart: Set<ExchangeCartItem> = new Set();
    orignalOrderId: number = -1;
    private EXCHANGE_CART_KEY = 'USER_EXCHANGE_CART';

    constructor() {
        makeAutoObservable(this);
        this.exchangeCart = this.getLocalStrageExhangeCart();
    }

    getCartQuantity(product: ProductGroup): number {
        var cartQuantity = 0;
        this.exchangeCart.forEach((exchangeCartItem) => {
            if (exchangeCartItem.exhnageItem.id === product.id) {
                cartQuantity = exchangeCartItem.quantity;
            }
        });

        return cartQuantity;
    }

    public addItemToCart(soItem: SalesOrderItem): boolean {
        var exchangeItem = {} as ExchangeCartItem;
        exchangeItem.selectedForExchange = false;
        exchangeItem.soItem = soItem;
        exchangeItem.quantity = 0;

        var cartItem: CartItem = {} as CartItem;
        cartItem.product = soItem.product;
        exchangeItem.exhnageItem = cartItem;

        this.exchangeCart.add(exchangeItem);
        this.updateLocalStrageCart(this.exchangeCart);

        return true;
    }

    updateCartItem(exchangeItemToUpdate: ExchangeCartItem) {
        var found = false;
        this.exchangeCart.forEach((exhangeItem) => {
            if (exhangeItem.soItem.id === exchangeItemToUpdate.soItem.id) {
                exhangeItem = exchangeItemToUpdate;
                if (!exchangeItemToUpdate.selectedForExchange) {
                    exhangeItem.quantity = 0;
                    exhangeItem.exhnageItem.variation = undefined;
                }
                found = true;
            }
        });

        if (found) {
            this.updateLocalStrageCart(this.exchangeCart);
            return true;
        }

        return false;
    }

    updateCartItemQuantity(exchangeItemToUpdate: ExchangeCartItem, quantity: number) {
        var found = false;

        this.exchangeCart.forEach((exhangeItem) => {
            if (exhangeItem.soItem.id === exchangeItemToUpdate.soItem.id) {
                exhangeItem.quantity = quantity;
                exhangeItem.exhnageItem.quantity = quantity;
                found = true;
            }
        });

        this.updateLocalStrageCart(this.exchangeCart);
    }

    getLocalStrageExhangeCart(): Set<ExchangeCartItem> {
        if (!localStorage.getItem(this.EXCHANGE_CART_KEY)) {
            if (this.exchangeCart && this.exchangeCart.size > 0) {
                localStorage.setItem(this.EXCHANGE_CART_KEY, JSON.stringify(Array.from(this.exchangeCart.values())));
            } else {
                if (!this.exchangeCart) {
                    return new Set<ExchangeCartItem>();
                }
            }
        }

        var localCart: ExchangeCartItem[] = JSON.parse(localStorage.getItem(this.EXCHANGE_CART_KEY)!);
        if (!localCart) {
            return new Set<ExchangeCartItem>();
        }

        var cart: Set<ExchangeCartItem> = new Set<ExchangeCartItem>();
        if (localCart.length > 0) {
            localCart.map((lCartItem) => {
                cart.add(lCartItem);
            });
        }

        return cart;
    }

    resetCart(): void {
        this.orignalOrderId = -1;
        this.exchangeCart = new Set();
        if (localStorage.getItem(this.EXCHANGE_CART_KEY)) {
            localStorage.removeItem(this.EXCHANGE_CART_KEY);
        }
    }

    updateLocalStrageCart(cart: Set<ExchangeCartItem>): void {
        localStorage.setItem(this.EXCHANGE_CART_KEY, JSON.stringify(Array.from(cart.values())));
    }

    calculateExchangeSubtotal(): number {
        var cartSubTotal = 0;
        this.exchangeCart.forEach((exchangeCartItem) => {
            if (exchangeCartItem.selectedForExchange) {
                var hasVariation = exchangeCartItem.exhnageItem.variation != undefined;
                var price = hasVariation ? exchangeCartItem.exhnageItem.variation?.price.price! : 0;
                cartSubTotal += price * exchangeCartItem.quantity;
            }
        });

        return cartSubTotal;
    }

    calculateExchangeDiscount(): number {
        var cartDiscount = 0;
        this.exchangeCart.forEach((exchangeCartItem) => {
            if (exchangeCartItem.selectedForExchange) {
                var soItem = exchangeCartItem.soItem;
                var taxAmount = 0;
                var currentState = exchangeCartItem.soItem.billingState;

                if (currentState === PostalState.MAHARASHTRA) {
                    var taxPercent = soItem.tax! / 2;
                    var itemTax: number = CommonUIUtils.roundUpTwoDecimals(soItem.price! * (taxPercent / 100));
                    taxAmount = itemTax + itemTax;
                } else {
                    var itemTax: number = soItem.price! * (soItem.tax! / 100);
                    taxAmount = CommonUIUtils.roundUpTwoDecimals(itemTax);
                }

                cartDiscount += (soItem.price! + taxAmount) * (exchangeCartItem.quantity ? exchangeCartItem.quantity : 0);
            }
        });

        return cartDiscount;
    }

    calculateExchangeTotalTax(): number {
        var totalsMap: Map<number, number> = new Map();
        var currentState = appStore.currentCustomer.parentBusiness
            ? appStore.currentCustomer.parentBusiness.billingAddress?.state
            : appStore.currentCustomer.billingAddress?.state;

        this.exchangeCart.forEach((exchangeCartItem) => {
            if (!exchangeCartItem.selectedForExchange) {
                return;
            }

            var hasVariation = exchangeCartItem.exhnageItem.variation != undefined;
            var salePrice = hasVariation ? exchangeCartItem.exhnageItem.variation?.price.price! : 0;

            var tax = hasVariation
                ? exchangeCartItem.exhnageItem.variation?.price.taxClass!
                : exchangeCartItem.exhnageItem.product.price.taxClass!;

            var taxWiseTotal = totalsMap.get(tax.tax);
            if (taxWiseTotal) {
                taxWiseTotal += salePrice * exchangeCartItem.quantity;
            } else {
                taxWiseTotal = salePrice * exchangeCartItem.quantity;
            }

            totalsMap.set(tax.tax, taxWiseTotal);
        });

        var total18 = totalsMap.get(18);
        if (total18) {
            total18 += this.calculateExchangeShipping();
        } else {
            total18 = this.calculateExchangeShipping();
        }
        totalsMap.set(18, total18);

        var cartTax = 0;
        totalsMap.forEach((value: number, key: number) => {
            if (currentState === PostalState.MAHARASHTRA) {
                var taxPercent = key / 2;
                var keyTax: number = CommonUIUtils.roundUpTwoDecimals(value * (taxPercent / 100));
                cartTax += keyTax + keyTax;
            } else {
                var keyTax: number = value * (key / 100);
                cartTax += CommonUIUtils.roundUpTwoDecimals(keyTax);
            }
        });

        return cartTax;
    }

    calculateExchangeShipping(): number {
        return this.calculateExchangeSubtotal() > 0 ? 76.27 : 0;
    }
}

export const localExchangeCart = new ExchageCart();