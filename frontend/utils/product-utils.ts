import ProductGroup from 'Frontend/generated/com/xor/holdall/data/model/product/ProductGroup';
import {appStore} from 'Frontend/stores/app-store';
import {CommonUIUtils} from "Frontend/utils/common-ui-utils";
import ProductGroupMinimalData
    from "Frontend/generated/com/xor/holdall/data/model/product/minimaldata/ProductGroupMinimalData";
import {isLoggedIn} from "Frontend/login/auth";

export class ProductUtils {
    public static calculateOldPriceRange(product: ProductGroup): string {
        let hasVariations = product.variations.length > 0;

        if (!hasVariations) {
            return product.price.oldPrice ?
                CommonUIUtils.formatToCurrency(product.price.oldPrice) :
                CommonUIUtils.formatToCurrency(product.price.price);
        }

        let minPrice: number = 0;
        let maxPrice: number = 0;

        for (let i = 0; i < product.variations.length; i++) {
            let oldVariationMinPrice = product.variations[i]!.price.oldPrice;
            if (!oldVariationMinPrice) {
                continue;
            }

            if (minPrice == 0 || minPrice > oldVariationMinPrice) {
                minPrice = oldVariationMinPrice;
            }
        }

        for (let i = 0; i < product.variations.length; i++) {
            let oldVariationMaxPrice = product.variations[i]!.price.oldPrice;
            if (!oldVariationMaxPrice) {
                continue;
            }

            if (maxPrice < oldVariationMaxPrice) {
                maxPrice = oldVariationMaxPrice;
            }
        }

        if (minPrice == maxPrice) {
            return CommonUIUtils.formatToCurrency(maxPrice);
        }

        return CommonUIUtils.formatToCurrency(minPrice) + ' - ' + CommonUIUtils.formatToCurrency(maxPrice);
    }

    public static calculatePriceRange(product: ProductGroup): string {
        let hasVariations = product.variations.length > 0;

        if (!hasVariations) {
            return CommonUIUtils.formatToCurrency(product.price.price);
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
            return CommonUIUtils.formatToCurrency(maxPrice);
        }

        return CommonUIUtils.formatToCurrency(minPrice) + ' - ' + CommonUIUtils.formatToCurrency(maxPrice);
    }

    public static calculateOldRangeOfMinData(product: ProductGroupMinimalData): string {
        if (!product.hasVariations) {
            return CommonUIUtils.formatToCurrency(product.minOldPrice);
        }

        return product.minOldPrice === product.maxOldPrice
            ? CommonUIUtils.formatToCurrency(product.minOldPrice)
            : CommonUIUtils.formatToCurrency(product.minOldPrice) + ' - ' + CommonUIUtils.formatToCurrency(product.minOldPrice);
    }

    public static calculateSalePriceRangeOfMinData(product: ProductGroupMinimalData): string {
        if (!product.hasVariations) {
            return CommonUIUtils.formatToCurrency(product.minSalePrice);
        }

        return product.minSalePrice === product.maxSalePrice
            ? CommonUIUtils.formatToCurrency(product.minSalePrice)
            : CommonUIUtils.formatToCurrency(product.minSalePrice) + ' - ' + CommonUIUtils.formatToCurrency(product.maxSalePrice);
    }

    public static hasStock(product: ProductGroup) {
        let hasVariations = product.variations.length > 0;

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
        let hasVariations = product.variations.length > 0;

        if (hasVariations) {
            for (let index = 0; index < product.variations.length; index++) {
                const variation = product.variations[index];
                if (variation && variation.backOrderDetails.allowBackOrders) {
                    if (variation.backOrderDetails.allowAllUsers) {
                        return true;
                    }

                    if (isLoggedIn()) {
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
}