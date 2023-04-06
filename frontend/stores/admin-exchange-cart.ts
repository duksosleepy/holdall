import PostalState from 'Frontend/generated/com/xor/holdall/data/model/postal/PostalState';
import ProductGroup from 'Frontend/generated/com/xor/holdall/data/model/product/ProductGroup';
import ExchangeCartItem from 'Frontend/generated/com/xor/holdall/data/model/salesorder/exchange/ExchangeCartItem';
import SalesOrder from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrder';
import SalesOrderItem from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrderItem';
import CartItem from 'Frontend/generated/com/xor/holdall/data/model/user/customer/cart/CartItem';
import {CommonUIUtils} from 'Frontend/utils/common-ui-utils';
import {makeAutoObservable} from 'mobx';

export class AdminExchangeCart {
    adminExchangeCart: Set<ExchangeCartItem> = new Set();
    originalOrder: SalesOrder | undefined = undefined;
    isCompanyUser = false;

    constructor() {
        makeAutoObservable(this);
    }

    getCartQuantity(product: ProductGroup): number {
        let cartQuantity = 0;
        this.adminExchangeCart.forEach((exchangeCartItem) => {
            if (exchangeCartItem.exhnageItem.id === product.id) {
                cartQuantity = exchangeCartItem.quantity;
            }
        });

        return cartQuantity;
    }

    public addItemToCart(soItem: SalesOrderItem): boolean {
        console.log('Adding >> ' + soItem.id);

        let exchangeItem = {} as ExchangeCartItem;
        exchangeItem.selectedForExchange = false;
        exchangeItem.soItem = soItem;
        exchangeItem.quantity = 0;

        let cartItem: CartItem = {} as CartItem;
        cartItem.product = soItem.product;
        exchangeItem.exhnageItem = cartItem;

        this.adminExchangeCart.add(exchangeItem);

        return true;
    }

    updateCartItem(exchangeItemToUpdate: ExchangeCartItem) {
        let found = false;
        this.adminExchangeCart.forEach((exchangeItem) => {
            if (exchangeItem.soItem.id === exchangeItemToUpdate.soItem.id) {
                exchangeItem = exchangeItemToUpdate;
                if (!exchangeItemToUpdate.selectedForExchange) {
                    exchangeItem.quantity = 0;
                    exchangeItem.exhnageItem.variation = undefined;
                }
                found = true;
            }
        });

        if (found) {
            return true;
        }

        return false;
    }

    updateCartItemQuantity(exchangeItemToUpdate: ExchangeCartItem, quantity: number) {
        let found = false;

        this.adminExchangeCart.forEach((exchangeItem) => {
            if (exchangeItem.soItem.id === exchangeItemToUpdate.soItem.id) {
                exchangeItem.quantity = quantity;
                exchangeItem.exhnageItem.quantity = quantity;
                found = true;
            }
        });
    }

    resetCart(): void {
        this.originalOrder = undefined;
        this.adminExchangeCart = new Set();
    }

    calculateExchangeSubtotal(): number {
        let cartSubTotal = 0;
        this.adminExchangeCart.forEach((exchangeCartItem) => {
            if (exchangeCartItem.selectedForExchange) {
                let hasVariation = exchangeCartItem.exhnageItem.variation != undefined;
                let price = hasVariation ? exchangeCartItem.exhnageItem.variation?.price.price! : 0;
                cartSubTotal += price * exchangeCartItem.quantity;
            }
        });

        return cartSubTotal;
    }

    calculateExchangeDiscount(): number {
        if (this.originalOrder && this.isCompanyUser) {
            return 0;
        }

        let cartDiscount = 0;
        this.adminExchangeCart.forEach((exchangeCartItem) => {
            if (exchangeCartItem.selectedForExchange) {
                let soItem = exchangeCartItem.soItem;
                let taxAmount = 0;
                let currentState = exchangeCartItem.soItem.billingState;

                if (currentState === PostalState.MAHARASHTRA) {
                    let taxPercent = soItem.tax! / 2;
                    let itemTax: number = CommonUIUtils.roundUpTwoDecimals(soItem.price! * (taxPercent / 100));
                    taxAmount = itemTax + itemTax;
                } else {
                    let itemTax: number = soItem.price! * (soItem.tax! / 100);
                    taxAmount = CommonUIUtils.roundUpTwoDecimals(itemTax);
                }

                cartDiscount += (soItem.price! + taxAmount) * (exchangeCartItem.quantity ? exchangeCartItem.quantity : 0);
            }
        });

        return cartDiscount;
    }

    calculateExchangeTotalTax(includeShipping: boolean): number {
        if (!this.originalOrder) {
            return 0;
        }

        let totalsMap: Map<number, number> = new Map();
        let currentState = this.originalOrder.customer!.parentBusiness
            ? this.originalOrder.customer!.parentBusiness.billingAddress?.state
            : this.originalOrder.customer!.billingAddress?.state;

        this.adminExchangeCart.forEach((exchangeCartItem) => {
            if (!exchangeCartItem.selectedForExchange) {
                return;
            }

            let hasVariation = exchangeCartItem.exhnageItem.variation != undefined;
            let salePrice = 0;
            if (this.isCompanyUser) {
                salePrice = hasVariation ? exchangeCartItem.exhnageItem.variation?.price.price! : 0;
            } else {
                salePrice = hasVariation ? exchangeCartItem.exhnageItem.variation?.price.salePrice! : 0;
            }

            let tax = hasVariation
                ? exchangeCartItem.exhnageItem.variation?.price.taxClass!
                : exchangeCartItem.exhnageItem.product.price.taxClass!;

            let taxWiseTotal = totalsMap.get(tax.tax);
            if (taxWiseTotal) {
                taxWiseTotal += salePrice * exchangeCartItem.quantity;
            } else {
                taxWiseTotal = salePrice * exchangeCartItem.quantity;
            }

            totalsMap.set(tax.tax, taxWiseTotal);
        });

        if (includeShipping) {
            let total18 = totalsMap.get(18);
            if (total18) {
                total18 += this.calculateExchangeShipping();
            } else {
                total18 = this.calculateExchangeShipping();
            }
            totalsMap.set(18, total18);
        }

        let cartTax = 0;
        totalsMap.forEach((value: number, key: number) => {
            if (currentState === PostalState.MAHARASHTRA) {
                let taxPercent = key / 2;
                let keyTax: number = CommonUIUtils.roundUpTwoDecimals(value * (taxPercent / 100));
                cartTax += keyTax + keyTax;
            } else {
                let keyTax: number = value * (key / 100);
                cartTax += CommonUIUtils.roundUpTwoDecimals(keyTax);
            }
        });

        return cartTax;
    }

    calculateExchangeShipping(): number {
        if (this.isCompanyUser) {
            return 0;
        }

        return this.calculateExchangeSubtotal() > 0 ? 76.27 : 0;
    }


}

export const localAdminExchangeCart = new AdminExchangeCart();
