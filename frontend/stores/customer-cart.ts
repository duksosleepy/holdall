import ProductGroup from 'Frontend/generated/com/xor/holdall/data/model/product/ProductGroup';
import ProductVariation from 'Frontend/generated/com/xor/holdall/data/model/product/ProductVariation';
import CartItem from 'Frontend/generated/com/xor/holdall/data/model/user/customer/cart/CartItem';
import {CustomerCartEndpoint, ProductEndpoint} from 'Frontend/generated/endpoints';
import {isLoggedIn} from 'Frontend/login/auth';
import {CommonUIUtils} from 'Frontend/utils/common-ui-utils';
import {ErrorMessages} from 'Frontend/utils/messages/error/error-messages';
import {InfoMessages} from 'Frontend/utils/messages/info/info-messages';
import {AppNotification} from 'Frontend/utils/messages/show-notifications';
import {ProductUtils} from 'Frontend/utils/product-utils';
import {makeAutoObservable} from 'mobx';
import PromotionalCoupon from "Frontend/generated/com/xor/holdall/data/model/promotions/PromotionalCoupon";
import {warehouseStore} from "Frontend/stores/warehouse-store";

export class CustomerCart {
    userCart: Set<CartItem> = new Set();
    private CART_KEY = 'USER_CART';
    private _shippingCharges = 0;

    constructor() {
        makeAutoObservable(this);
        this.userCart = this.getLocalStorageCart();
    }

    async refreshCart() {
        if (isLoggedIn()) {
            let crt = await CustomerCartEndpoint.getCurrentUserCart();
            if (!crt || !crt.items) {
                this.setCart([]);
            } else {
                this.setCart(crt.items!);
            }
        } else {
            this.setCart([]);
        }
    }

    async synchronizeCart() {
        if (isLoggedIn()) {
            let updatedCart = await CustomerCartEndpoint.updateCart(
                this.userCart.size > 0 ? Array.from(this.userCart.values()) : []
            );
            if (updatedCart) {
                this.setCart(updatedCart.items);
            }
        } else {
            this.updateLocalStorageCart(this.userCart);
        }

        this.userCart.forEach((cartItem) => {
            let hasVariation = cartItem.variation != undefined;
            let product = hasVariation ? cartItem.variation! : cartItem.product;
            ProductEndpoint.getAvailableQuantity(product.id!, warehouseStore.warehouseId).then(available => {
                product.availableStock = available;
            })
        });
    }

    setCart(cartItems: CartItem[]) {
        let nCart = new Set<CartItem>();
        if (cartItems.length > 0) {
            cartItems.map((cartItem) => {
                nCart.add(cartItem);
            });
        }

        this.updateLocalStorageCart(nCart);
        this.userCart = this.getLocalStorageCart();
    }

    getCartQuantity(product: ProductGroup): number {
        let cartQuantity = 0;
        this.userCart.forEach((cartItem) => {
            if (cartItem.product.id === product.id) {
                cartQuantity = cartItem.quantity;
            }
        });

        return cartQuantity;
    }

    getVariationCartQuantity(product: ProductGroup, variation: ProductVariation): number {
        let cartQuantity = 0;
        this.userCart.forEach((cartItem) => {
            if (cartItem.product.id === product.id) {
                if (cartItem.variation && variation.id === cartItem.variation.id) {
                    cartQuantity = cartItem.quantity;
                }
            }
        });

        return cartQuantity;
    }

    updateCartItem(cartitemToUpdate: CartItem, quantity: number) {
        let found = false;
        if (quantity == 0) {
            this.removeItemFromCart(cartitemToUpdate);
            return;
        }

        this.userCart.forEach((cartItem) => {
            if (cartItem.variation) {
                if (cartitemToUpdate.variation && cartItem.variation!.id === cartitemToUpdate.variation!.id) {
                    cartItem.quantity = quantity;
                    found = true;
                }
            } else if (!cartitemToUpdate.variation && cartItem.product.id === cartitemToUpdate.product.id) {
                cartItem.quantity = quantity;
                found = true;
            }
        });

        if (found && isLoggedIn()) {
            CustomerCartEndpoint.updateItemQuantity(cartitemToUpdate, quantity);
        }
        this.updateLocalStorageCart(this.userCart);
    }

    removeItemFromCart(cartitem: CartItem): boolean {
        let result = this.userCart.delete(cartitem);
        if (result) {
            this.updateLocalStorageCart(this.userCart);
            if (isLoggedIn()) {
                CustomerCartEndpoint.removeItem(cartitem);
            }
        }
        return result;
    }

    getLocalStorageCart(): Set<CartItem> {
        if (!localStorage.getItem(this.CART_KEY)) {
            if (this.userCart && this.userCart.size > 0) {
                localStorage.setItem(this.CART_KEY, JSON.stringify(Array.from(this.userCart.values())));
            } else {
                if (!this.userCart) {
                    return new Set<CartItem>();
                }
            }
        }

        let localCart: CartItem[] = JSON.parse(localStorage.getItem(this.CART_KEY)!);
        if (!localCart) {
            return new Set<CartItem>();
        }

        let cart: Set<CartItem> = new Set<CartItem>();
        if (localCart.length > 0) {
            localCart.map((lCartItem) => {
                cart.add(lCartItem);
            });
        }

        return cart;
    }

    resetCart(): void {
        this.userCart = new Set();
        if (localStorage.getItem(this.CART_KEY)) {
            localStorage.removeItem(this.CART_KEY);
        }
    }

    updateLocalStorageCart(cart: Set<CartItem>): void {
        localStorage.setItem(this.CART_KEY, JSON.stringify(Array.from(cart.values())));
    }

    async addToCart(product: ProductGroup, variation: ProductVariation | undefined, quantity: number) {
        let stockAvailable = ProductUtils.hasStock(product);
        let hasVariations = ProductUtils.hasVariations(product);
        let isAvailableForBackOrder = ProductUtils.isAvailableForBackOrder(product);

        if (!stockAvailable && !isAvailableForBackOrder) {
            AppNotification.showError(ErrorMessages.PRODUCT_NOT_AVAILABLE_MESSAGE);
            return false;
        }

        if (hasVariations) {
            if (!variation) {
                AppNotification.showError(ErrorMessages.INVALID_VARIATION_MESSAGE);
                return false;
            }

            let cartQuantity = this.getVariationCartQuantity(product, variation);

            if (!isAvailableForBackOrder && quantity > variation.availableStock!) {
                AppNotification.showError(ErrorMessages.INVALID_QUANTIY_MESSAGE);
                return false;
            }

            if (!isAvailableForBackOrder && quantity > variation.availableStock! - cartQuantity) {
                AppNotification.showError(ErrorMessages.ALREADY_IN_CART_MESSAGE);
                return false;
            }

            if (await this.addVariableItemToCart(product, variation, quantity)) {
                AppNotification.showSuccess(quantity + ' ' + InfoMessages.QUANTITY_ADDED);
                return true;
            }
        } else {
            let cartQuantity = this.getCartQuantity(product);

            if (!isAvailableForBackOrder && quantity > product.availableStock!) {
                AppNotification.showError(ErrorMessages.INVALID_QUANTIY_MESSAGE);
                return false;
            }

            if (!isAvailableForBackOrder && quantity > product.availableStock! - cartQuantity) {
                AppNotification.showError(ErrorMessages.ALREADY_IN_CART_MESSAGE);
                return false;
            }

            if (this.addItemToCart(product, quantity)) {
                AppNotification.showSuccess(quantity + ' ' + InfoMessages.QUANTITY_ADDED);
                return true;
            }
        }

        return false;
    }

    calculateCartSubtotal(): number {
        let cartSubTotal = 0;
        this.userCart.forEach((cartItem) => {
            let hasVariation = cartItem.variation != undefined;
            let price = hasVariation ? cartItem.variation?.price.price! : cartItem.product.price.price;
            cartSubTotal += price * cartItem.quantity;
        });

        return cartSubTotal;
    }

    calculateCartDiscount(): number {
        let cartDiscount = 0;
        this.userCart.forEach((cartItem) => {
            let hasVariation = cartItem.variation != undefined;
            let discount = cartItem.discount ? cartItem.discount : 0;
            if (discount > 0) {
                cartDiscount += discount * cartItem.quantity;
            }
        });

        return cartDiscount;
    }

    calculateLoyaltyDiscount(): number {
        let loyaltyDiscount = 0;
        this.userCart.forEach((cartItem) => {
            let discount = cartItem.loyaltyPointsDiscount ? cartItem.loyaltyPointsDiscount : 0;
            if (discount > 0) {
                loyaltyDiscount += discount * cartItem.quantity;
            }
        });

        return loyaltyDiscount;
    }

    calculateTotalTax(): number {
        let totalsMap: Map<number, number> = new Map();
        this.userCart.forEach((cartItem) => {
            let hasVariation = cartItem.variation != undefined;
            let salePrice = hasVariation ? cartItem.variation?.price.price! : cartItem.product.price.price!;
            let discount = cartItem.discount ? cartItem.discount : 0;
            let loyaltyDiscount = cartItem.loyaltyPointsDiscount ? cartItem.loyaltyPointsDiscount : 0;
            salePrice = salePrice - discount - loyaltyDiscount;

            let tax = hasVariation ? cartItem.variation?.price.taxClass! : cartItem.product.price.taxClass!;

            let taxWiseTotal = totalsMap.get(tax.tax);
            if (taxWiseTotal) {
                taxWiseTotal += salePrice * cartItem.quantity;
            } else {
                taxWiseTotal = salePrice * cartItem.quantity;
            }

            totalsMap.set(tax.tax, taxWiseTotal);
        });

        let total18 = totalsMap.get(18);
        if (total18) {
            total18 += this.shippingCharges;
        } else {
            total18 = this.shippingCharges;
        }
        totalsMap.set(18, total18);

        let cartTax = 0;
        totalsMap.forEach((value: number, key: number) => {
            let keyTax: number = value * (key / 100);
            cartTax += CommonUIUtils.roundUpTwoDecimals(keyTax);
        });

        return cartTax;
    }

    get shippingCharges(): number {
        return this._shippingCharges;
    }

    set shippingCharges(value: number) {
        this._shippingCharges = value;
    }

    applyLoyaltyPointsToCurrentCart(loyaltyPoints: number) {
        let singlePointDiscount = loyaltyPoints / (this.userCart.size);
        this.userCart.forEach((cartItem) => {
            cartItem.loyaltyPointsDiscount = singlePointDiscount;
        });
    }

    applyCouponToCurrentCart(coupon: PromotionalCoupon) {
        let totalDiscount = 0;
        let appliedOnTotal = 0;
        this.userCart.forEach((cartItem) => {
            let hasVariation = cartItem.variation != undefined;
            let price = hasVariation ? cartItem.variation?.price.price! : cartItem.product.price.price;
            let product = hasVariation ? cartItem.variation! : cartItem.product;
            let couponDiscount = 0;
            if (coupon.allProducts) {
                couponDiscount = CommonUIUtils.roundUpTwoDecimals((price * (coupon.discount / 100)));
            } else if (coupon.products && coupon.products.length > 0) {
                for (let i = 0; i < coupon.products.length; i++) {
                    if (coupon.products[i]?.id! === product.id) {
                        couponDiscount = CommonUIUtils.roundUpTwoDecimals((price * (coupon.discount / price)));
                    }
                }
            }

            if (couponDiscount > 0) {
                cartItem.discount = couponDiscount;
                cartItem.couponCodeApplied = coupon.couponCode;
                appliedOnTotal++;
                totalDiscount += couponDiscount;
            }
        });

        if (coupon.maxDiscountAmount > 0 && totalDiscount > coupon.maxDiscountAmount) {
            totalDiscount = 0;
            let discountPerItem = coupon.maxDiscountAmount / appliedOnTotal;

            this.userCart.forEach((cartItem) => {
                let couponDiscount = 0;
                if (cartItem.discount && cartItem.discount > 0) {
                    couponDiscount = discountPerItem;
                }

                if (couponDiscount > 0) {
                    cartItem.discount = couponDiscount;
                    cartItem.couponCodeApplied = coupon.couponCode;
                    totalDiscount += couponDiscount;
                }
            });
        }

        return totalDiscount;
    }

    private addItemToCart(product: ProductGroup, quantity: number): boolean {
        let cItem = {} as CartItem;
        cItem.product = product;
        cItem.quantity = quantity;
        cItem.loyaltyPointsDiscount = 0;
        cItem.discount = 0;
        cItem.couponCodeApplied = "";

        let found = false;
        this.userCart.forEach((cartItem) => {
            if (cartItem.product.id === product.id) {
                cartItem.quantity = +cartItem.quantity + +quantity;
                if (found && isLoggedIn()) {
                    CustomerCartEndpoint.updateItemQuantity(cartItem, cartItem.quantity);
                }
                found = true;
            }
        });

        if (!found) {
            this.userCart.add(cItem);
            if (isLoggedIn()) {
                CustomerCartEndpoint.updateItemQuantity(cItem, quantity);
            }
        }

        this.updateLocalStorageCart(this.userCart);
        return true;
    }

    private async addVariableItemToCart(product: ProductGroup, variation: ProductVariation, quantity: number) {
        let cItem = {} as CartItem;
        cItem.product = product;
        cItem.variation = variation;
        cItem.quantity = quantity;

        let found = false;
        this.userCart.forEach((cartItem) => {
            if (cartItem.product.id === product.id) {
                if (cartItem.variation && variation.id === cartItem.variation.id) {
                    cartItem.quantity = +cartItem.quantity + +quantity;
                    if (isLoggedIn()) {
                        CustomerCartEndpoint.updateItemQuantity(cartItem, cartItem.quantity);
                    }
                    found = true;
                }
            }
        });

        if (!found) {
            cItem.variation.itemAttrMap = await ProductEndpoint.getAttrItemMap(variation.id!);
            this.userCart.add(cItem);
            if (isLoggedIn()) {
                await CustomerCartEndpoint.updateItemQuantity(cItem, quantity);
            }
        }

        this.updateLocalStorageCart(this.userCart);
        return true;
    }
}

export const customerCart = new CustomerCart();