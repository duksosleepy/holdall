import PostalState from 'Frontend/generated/com/xor/holdall/data/model/postal/PostalState';
import ProductGroup from 'Frontend/generated/com/xor/holdall/data/model/product/ProductGroup';
import ProductVariation from 'Frontend/generated/com/xor/holdall/data/model/product/ProductVariation';
import CartItem from 'Frontend/generated/com/xor/holdall/data/model/user/customer/cart/CartItem';
import {CustomerCartEndpoint} from 'Frontend/generated/endpoints';
import {isLoggedIn} from 'Frontend/login/auth';
import {CommonUIUtils} from 'Frontend/utils/common-ui-utils';
import {ErrorMessages} from 'Frontend/utils/messages/error/error-messages';
import {InfoMessages} from 'Frontend/utils/messages/info/info-messages';
import {AppNotification} from 'Frontend/utils/messages/show-notifications';
import {ProductUtils} from 'Frontend/utils/product-utils';
import {makeAutoObservable} from 'mobx';
import {appStore} from './app-store';

export class LocalCart {
  private CART_KEY = 'USER_CART';
  userCart: Set<CartItem> = new Set();

  constructor() {
    makeAutoObservable(this);
    this.userCart = this.getLocalStrageCart();
  }

  async refreshCart() {
    var crt = await CustomerCartEndpoint.getCurrentUserCart();
    if (!crt || !crt.items) {
      this.setCart([]);
    } else {
      this.setCart(crt.items!);
    }
  }

  async synchronizeCart() {
    if (isLoggedIn()) {
      var updatedCart = await CustomerCartEndpoint.updateCart(
        this.userCart.size > 0 ? Array.from(this.userCart.values()) : []
      );
      if (updatedCart) {
        this.setCart(updatedCart.items);
      }
    } else {
      this.updateLocalStrageCart(this.userCart);
    }
  }

  setCart(cartItems: CartItem[]) {
    var nCart = new Set<CartItem>();
    if (cartItems.length > 0) {
      cartItems.map((cartItem) => {
        nCart.add(cartItem);
      });
    }

    this.updateLocalStrageCart(nCart);
    this.userCart = this.getLocalStrageCart();
  }

  getCartQuantity(product: ProductGroup): number {
    var cartQuantity = 0;
    this.userCart.forEach((cartItem) => {
      if (cartItem.product.id === product.id) {
        cartQuantity = cartItem.quantity;
      }
    });

    return cartQuantity;
  }

  private addItemToCart(product: ProductGroup, quantity: number): boolean {
    var cItem = {} as CartItem;
    cItem.product = product;
    cItem.quantity = quantity;

    var found = false;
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

    this.updateLocalStrageCart(this.userCart);
    return true;
  }

  getVariationCartQuantity(product: ProductGroup, variation: ProductVariation): number {
    var cartQuantity = 0;
    this.userCart.forEach((cartItem) => {
      if (cartItem.product.id === product.id) {
        if (cartItem.variation && variation.id === cartItem.variation.id) {
          cartQuantity = cartItem.quantity;
        }
      }
    });

    return cartQuantity;
  }

  private addVariableItemToCart(product: ProductGroup, variation: ProductVariation, quantity: number): boolean {
    var cItem = {} as CartItem;
    cItem.product = product;
    cItem.variation = variation;
    cItem.quantity = quantity;

    var found = false;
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
      this.userCart.add(cItem);
      if (isLoggedIn()) {
        CustomerCartEndpoint.updateItemQuantity(cItem, quantity);
      }
    }

    this.updateLocalStrageCart(this.userCart);
    return true;
  }

  updateCartItem(cartitemToUpdate: CartItem, quantity: number) {
    var found = false;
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
    this.updateLocalStrageCart(this.userCart);
  }

  removeItemFromCart(cartitem: CartItem): boolean {
    var result = this.userCart.delete(cartitem);
    if (result) {
      this.updateLocalStrageCart(this.userCart);
      if (isLoggedIn()) {
        CustomerCartEndpoint.removeItem(cartitem);
      }
    }
    return result;
  }

  getLocalStrageCart(): Set<CartItem> {
    if (!localStorage.getItem(this.CART_KEY)) {
      if (this.userCart && this.userCart.size > 0) {
        localStorage.setItem(this.CART_KEY, JSON.stringify(Array.from(this.userCart.values())));
      } else {
        if (!this.userCart) {
          return new Set<CartItem>();
        }
      }
    }

    var localCart: CartItem[] = JSON.parse(localStorage.getItem(this.CART_KEY)!);
    if (!localCart) {
      return new Set<CartItem>();
    }

    var cart: Set<CartItem> = new Set<CartItem>();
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

  updateLocalStrageCart(cart: Set<CartItem>): void {
    localStorage.setItem(this.CART_KEY, JSON.stringify(Array.from(cart.values())));
  }

  addToCart(product: ProductGroup, variation: ProductVariation | undefined, quantity: number): boolean {
    var stockAvailable = ProductUtils.hasStock(product);
    var hasVariations = ProductUtils.hasVariations(product);
    var isAvailableForBackOrder = ProductUtils.isAvailableForBackOrder(product);

    if (!stockAvailable && !isAvailableForBackOrder) {
      AppNotification.showError(ErrorMessages.PRODUCT_NOT_AVAILABLE_MESSAGE);
      return false;
    }

    if (hasVariations) {
      if (!variation) {
        AppNotification.showError(ErrorMessages.INVALID_VARIATION_MESSAGE);
        return false;
      }

      var cartQuantity = this.getVariationCartQuantity(product, variation);

      if (!isAvailableForBackOrder && quantity > variation.availableStock!) {
        AppNotification.showError(ErrorMessages.INVALID_QUANTIY_MESSAGE);
        return false;
      }

      if (!isAvailableForBackOrder && quantity > variation.availableStock! - cartQuantity) {
        AppNotification.showError(ErrorMessages.ALREADY_IN_CART_MESSAGE);
        return false;
      }

      if (this.addVariableItemToCart(product, variation, quantity)) {
        AppNotification.showSuccess(quantity + ' ' + InfoMessages.QUANTITY_ADDED);
        return true;
      }
    } else {
      var cartQuantity = this.getCartQuantity(product);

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
    var cartSubTotal = 0;
    this.userCart.forEach((cartItem) => {
      var hasVariation = cartItem.variation != undefined;
      var price = hasVariation ? cartItem.variation?.price.price! : cartItem.product.price.price;
      cartSubTotal += price * cartItem.quantity;
    });

    return cartSubTotal;
  }

  calculateCartDiscount(): number {
    if (appStore.isCompanyUser) {
      return 0;
    }
    var cartDiscount = 0;
    this.userCart.forEach((cartItem) => {
      var hasVariation = cartItem.variation != undefined;
      var price = hasVariation ? cartItem.variation?.price.price! : cartItem.product.price.price;
      var salePrice = hasVariation ? cartItem.variation?.price.salePrice! : cartItem.product.price.salePrice;
      cartDiscount += (price - salePrice) * cartItem.quantity;
    });

    return cartDiscount;
  }

  calculateTotalTax(): number {
    var totalsMap: Map<number, number> = new Map();
    var currentState = appStore.currentCustomer.parentBusiness
      ? appStore.currentCustomer.parentBusiness.billingAddress?.state
      : appStore.currentCustomer.billingAddress?.state;

    this.userCart.forEach((cartItem) => {
      var hasVariation = cartItem.variation != undefined;
      var salePrice = 0;
      if (appStore.isCompanyUser) {
        salePrice = hasVariation ? cartItem.variation?.price.price! : cartItem.product.price.price!;
      } else {
        salePrice = hasVariation ? cartItem.variation?.price.salePrice! : cartItem.product.price.salePrice!;
      }

      var tax = hasVariation ? cartItem.variation?.price.taxClass! : cartItem.product.price.taxClass!;

      var taxWiseTotal = totalsMap.get(tax.tax);
      if (taxWiseTotal) {
        taxWiseTotal += salePrice * cartItem.quantity;
      } else {
        taxWiseTotal = salePrice * cartItem.quantity;
      }

      totalsMap.set(tax.tax, taxWiseTotal);
    });

    var total18 = totalsMap.get(18);
    if (total18) {
      total18 += this.calculateShipping();
    } else {
      total18 = this.calculateShipping();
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

  calculateShipping(): number {
    if (appStore.isCompanyUser) {
      return 0;
    }

    // return this.calculateCartSubtotal() - this.calculateCartDiscount() >= 2000 ? 0 : 169.49;
    return 0;
  }
}

export const localCart = new LocalCart();
