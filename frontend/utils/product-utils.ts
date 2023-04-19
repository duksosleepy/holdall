import ProductGroup from 'Frontend/generated/com/xor/holdall/data/model/product/ProductGroup';
import {appStore} from 'Frontend/stores/app-store';

export class ProductUtils {
    public static calculatePriceRange(product: ProductGroup): string {
        var hasVariations = product.variations.length > 0;

        if (!hasVariations) {
            return '₹' + product.price.price;
        }

        var minPrice: number = 0;
        var maxPrice: number = 0;

        for (var i = 0; i < product.variations.length; i++) {
            if (minPrice == 0 || minPrice > product.variations[i]!.price.price!) {
                minPrice = product.variations[i]!.price.price;
            }
        }

        for (var i = 0; i < product.variations.length; i++) {
            if (maxPrice < product.variations[i]!.price.price!) {
                maxPrice = product.variations[i]!.price.price;
            }
        }

        if (minPrice == maxPrice) {
            return '₹' + maxPrice;
        }

        return '₹' + minPrice + ' - ₹' + maxPrice;
    }

    public static calculateSalePriceRange(product: ProductGroup): string {
        let hasVariations = product.variations.length > 0;

        if (!hasVariations) {
            return '₹' + product.price.price;
        }

        let minPrice: number = 0;
        let maxPrice: number = 0;

        for (let i = 0; i < product.variations.length; i++) {
            if (minPrice == 0 || minPrice > product.variations[i]!.price.price!) {
                minPrice = product.variations[i]!.price.price;
            }
        }

        for (let i = 0; i < product.variations.length; i++) {
            if (maxPrice < product.variations[i]!.price.price!) {
                maxPrice = product.variations[i]!.price.price;
            }
        }

        if (minPrice == maxPrice) {
            return '₹' + maxPrice;
        }

        return '₹' + minPrice + ' - ₹' + maxPrice;
    }

    public static hasStock(product: ProductGroup) {
        var hasVariations = product.variations.length > 0;

        if (hasVariations) {
            for (let index = 0; index < product.variations.length; index++) {
                const variation = product.variations[index];
                if (variation && variation.availableStock && variation.availableStock > 0) {
                    return true;
                }
            }

            return false;
        }

        return product.availableStock! > 0;
    }

    public static hasVariations(product: ProductGroup) {
        return product.variations.length > 0;
    }

    public static isAvailableForBackOrder(product: ProductGroup) {
        var hasVariations = product.variations.length > 0;

        if (hasVariations) {
            for (let index = 0; index < product.variations.length; index++) {
                const variation = product.variations[index];
                if (variation && variation.backOrderDetails.allowBackOrders) {
                    if (variation.backOrderDetails.allowAllUsers) {
                        return true;
                    }

                    if (appStore.loggedIn) {
                        for (let index = 0; index < variation.backOrderDetails.backOrderAllowedList.length; index++) {
                            const allowdUser = variation.backOrderDetails.backOrderAllowedList[index];
                            if (appStore.currentUser.id === allowdUser?.id) {
                                return true;
                            }
                        }
                    }
                }
            }

            return false;
        }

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
}