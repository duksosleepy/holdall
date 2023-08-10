import '@vaadin/button';
import '@vaadin/icon';
import '@vaadin/icons';
import '@vaadin/integer-field';
import {RadioGroupValueChangedEvent} from '@vaadin/radio-group';
import '@vaadin/tabs';
import '@vaadin/text-area';
import ProductGroup from 'Frontend/generated/com/xor/holdall/data/model/product/ProductGroup';
import ProductVariation from 'Frontend/generated/com/xor/holdall/data/model/product/ProductVariation';
import {customerCart} from 'Frontend/stores/customer-cart';
import {AppNotification} from 'Frontend/utils/messages/show-notifications';
import {ProductUtils} from 'Frontend/utils/product-utils';
import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, query, state} from 'lit/decorators.js';
import ProductAttributeItemType
    from "Frontend/generated/com/xor/holdall/data/model/product/attribute/ProductAttributeItemType";
import ProductGroupAttributeInformation
    from "Frontend/generated/com/xor/holdall/data/model/product/ProductGroupAttributeInformation";
import ProductAttribute from "Frontend/generated/com/xor/holdall/data/model/product/attribute/ProductAttribute";
import ProductAttributeItem from "Frontend/generated/com/xor/holdall/data/model/product/attribute/ProductAttributeItem";
import {CommonUIUtils} from "Frontend/utils/common-ui-utils";
import '@vaadin/avatar';
import {CustomerWishListEndpoint, ProductGroupEndpoint} from "Frontend/generated/endpoints";
import Product from "Frontend/generated/com/xor/holdall/data/model/product/Product";
import {warehouseStore} from "Frontend/stores/warehouse-store";

@customElement('wish-list-item')
export class WishListItem extends AnimationBase {
    public static ON_ITEM_REMOVED = 'on-item-removed-from-wishlist';

    @state()
    product: ProductGroup | undefined = undefined;

    @state()
    variations: ProductVariation[] = [];

    @state()
    productId: number = -1;

    @state()
    selectedQuantity: number = 1;

    @state()
    oldPriceRange: string = '';

    @state()
    amountSaved: string = '';

    @state()
    priceRange: string = '';

    @state()
    selectedVariation: ProductVariation | undefined = undefined;

    @state()
    selectedImageVariation: ProductVariation | undefined = undefined;

    @query('#variable-product-quantity')
    variableProductQuantityField: any;

    selectedAttributeInfo: Map<ProductAttribute, ProductAttributeItem> = new Map<ProductAttribute, ProductAttributeItem>();

    stockAvailable: boolean = false;
    hasVariations: boolean = false;
    private charLimit = 600;

    render() {
        if (!this.product) {
            return;
        }

        let imgSrc = '';
        let currentProduct: Product = this.product;
        if (this.selectedImageVariation && this.selectedImageVariation.featuredImage) {
            currentProduct = this.selectedImageVariation;
        }

        if (currentProduct.featuredImage) {
            imgSrc = '/app_uploads/media/' + currentProduct.featuredImage.mediaPath!.replace(/^.*[\\\/]/, '');
        }


        return html`
            <div class="container border-b border-contrast-30">
                <div class="flex gap-l mt-xl mb-xl">
                    <img class="image-m" src="${imgSrc}" alt="${this.product.name}"/>
                    <div class="product-data leading-m flex-1">
                        <h4 class="m-0">${this.product.name}</h4>
                        <div class="flex flex-col mb-xs">
                            ${this.oldPriceRange != this.priceRange ? html`
                                <span class="text-secondary text-line-through">MRP: ${this.oldPriceRange}</span>
                                <h6 class="text-primary mb-xs">Selling Price: ${this.priceRange}</h6>
                            ` : html`<h6 class="text-primary mb-xs">${this.priceRange}</h6>`}
                            ${this.amountSaved && this.amountSaved.length > 0 ?
                                    html`
                                        <div class=""><span theme="badge primary success"
                                                            class="">You save: ${this.amountSaved}</span></div>` :
                                    ''}

                        </div>
                        ${this.hasVariations
                                ? html`
                                    <div class="flex flex-col">
                                        ${this.product.selectedAttributes?.map(attrInfo => {
                                            return html`
                                                <vaadin-radio-group
                                                        label="Select ${attrInfo?.attribute?.name}"
                                                        theme="horizontal"
                                                        class="relative p-0"
                                                        @value-changed=${(evt: RadioGroupValueChangedEvent) => this.attributeItemChanged(evt, attrInfo)}
                                                >

                                                    ${attrInfo?.selectedAttributeItems?.map(item => {
                                                        if (item?.attributeItemType === ProductAttributeItemType.COLOR) {
                                                            let variationImage = '';

                                                            for (let i = this.product!.variations.length - 1; i >= 0; i--) {
                                                                let productVariation = this.product!.variations[i];
                                                                let variationAttrItems = productVariation.attributeItems!;
                                                                for (let j = variationAttrItems.length - 1; j >= 0; j--) {
                                                                    if (variationAttrItems[j]!.id! == item.id) {
                                                                        if (productVariation.featuredImage) {
                                                                            variationImage = 'app_uploads/media/' + productVariation.featuredImage.mediaPath!.replace(/^.*[\\\/]/, '');
                                                                            break;
                                                                        }
                                                                    }
                                                                }
                                                            }

                                                            if (variationImage && variationImage.length > 0) {
                                                                return html`
                                                                    <vaadin-radio-button
                                                                            theme="product-variation-image"
                                                                            value="${item?.id!}"
                                                                    >
                                                                        <slot name="label">
                                                                            <div class="text-center variation-details">
                                                                                <img class="variation-selection-image"
                                                                                     src="${variationImage}"
                                                                                     alt="${this.product!.name}"
                                                                                />
                                                                            </div>
                                                                        </slot>
                                                                    </vaadin-radio-button>`;
                                                            } else {
                                                                return html`
                                                                    <vaadin-radio-button
                                                                            theme="product-variation-color"
                                                                            value="${item?.id!}">
                                                                        <slot name="label">
                                                                            <div class="color-container rounded-50 h-s w-s"
                                                                                 style="background: ${item.typeValue}">
                                                                            </div>
                                                                        </slot>
                                                                    </vaadin-radio-button>`;
                                                            }
                                                        } else {
                                                            return html`
                                                                <vaadin-radio-button
                                                                        theme="product-variation"
                                                                        value="${item?.id!}"
                                                                >
                                                                    <slot name="label">
                                                                        <div class="text-center variation-details">
                                                                            <div>${item?.name}</div>
                                                                        </div>
                                                                    </slot>
                                                                </vaadin-radio-button>`;
                                                        }
                                                    })}
                                                </vaadin-radio-group>
                                            `;
                                        })}
                                    </div>
                                    <div class="flex flex-row gap-m">
                                        ${this.selectedVariation ? html`
                                            <vaadin-integer-field
                                                    value=${this.selectedQuantity}
                                                    id="variable-product-quantity"
                                                    has-controls
                                                    min="0"
                                                    max=${this.product.maxQuantitySingleOrder ? this.product.maxQuantitySingleOrder : 9999}
                                                    @value-changed=${(evt: CustomEvent) => (this.selectedQuantity = evt.detail.value)}
                                            ></vaadin-integer-field>` : html`
                                            <vaadin-integer-field
                                                    id="variable-product-quantity"
                                                    has-controls
                                                    disabled></vaadin-integer-field>`}

                                        <div>
                                            <vaadin-button theme="primary"
                                                           @click=${() => this.addToCart(this.product!)}>
                                                <vaadin-icon class="mb-xs" icon="vaadin:cart-o"></vaadin-icon>
                                                Add To Cart
                                            </vaadin-button
                                            >
                                        </div>
                                    </div>`
                                : html`
                                    <div>
                                        ${ProductUtils.isAvailableForBackOrder(this.product)
                                                ? html`<h3>You can request quantity</h3>`
                                                : html`<h3 class="text-l ${this.stockAvailable ? '' : 'text-error'}">
                                                    ${this.stockAvailable ? this.product.availableStock + ' in stock' : 'Out of stock'}
                                                </h3>`}
                                    </div>
                                    <div class="flex flex-row gap-m">
                                        ${this.stockAvailable
                                                ? html`
                                                    <vaadin-integer-field
                                                            value=${this.selectedQuantity}
                                                            has-controls
                                                            min="0"
                                                            max=${this.product.maxQuantitySingleOrder ? this.product.maxQuantitySingleOrder : 9999}
                                                            @value-changed=${(evt: CustomEvent) => (this.selectedQuantity = evt.detail.value)}
                                                    ></vaadin-integer-field>
                                                    <div>
                                                        <vaadin-button theme="primary"
                                                                       @click=${() => this.addToCart(this.product!)}>
                                                            <vaadin-icon class="mb-xs"
                                                                         icon="vaadin:cart-o"></vaadin-icon>
                                                            Add To Cart
                                                        </vaadin-button
                                                        >
                                                    </div>`
                                                : html`${ProductUtils.isAvailableForBackOrder(this.product)
                                                        ? html`
                                                            <vaadin-integer-field
                                                                    value=${this.selectedQuantity}
                                                                    has-controls
                                                                    min="0"
                                                                    max="${this.product.maxQuantitySingleOrder ? this.product.maxQuantitySingleOrder : 9999}"
                                                                    @value-changed=${(evt: CustomEvent) => (this.selectedQuantity = evt.detail.value)}
                                                            ></vaadin-integer-field>
                                                            <vaadin-button theme="primary"
                                                                           @click=${() => this.addToCart(this.product!)}>
                                                                <vaadin-icon class="mb-xs"
                                                                             icon="vaadin:cart-o"></vaadin-icon>
                                                                Add To Cart
                                                            </vaadin-button
                                                            >`
                                                        : html``}`}
                                    </div>`}
                    </div>
                    <div>
                        <vaadin-button theme="error" @click="${() => this.removeFromWishlist(true)}">Remove from
                            wishlist
                        </vaadin-button>
                    </div>
                </div>
            </div>
        `;
    }

    variableProductSelectionChanged() {
        if (!this.selectedVariation) {
            return;
        }

        if (this.selectedVariation && this.variableProductQuantityField) {
            if (this.selectedVariation.maxQuantitySingleOrder && this.selectedVariation.maxQuantitySingleOrder > 0) {
                (this.variableProductQuantityField as HTMLInputElement).setAttribute(
                    'max',
                    this.selectedVariation.maxQuantitySingleOrder.toString()
                );
            }
            (this.variableProductQuantityField as HTMLInputElement).value = 0 + '';
            this.priceRange = CommonUIUtils.formatToCurrency(this.selectedVariation.price.price);
            if (this.selectedVariation.price.oldPrice) {
                this.oldPriceRange = CommonUIUtils.formatToCurrency(this.selectedVariation.price.oldPrice);
            }

            if (this.selectedVariation.price.oldPrice) {
                this.amountSaved = CommonUIUtils.formatToCurrency(this.selectedVariation.price.oldPrice - this.selectedVariation.price.price);
            } else {
                this.amountSaved = '';
            }

        }
    }

    addToCart(product: ProductGroup) {
        if (this.selectedQuantity <= 0) {
            AppNotification.showError('Please enter quantity');
            return;
        }

        customerCart.addToCart(product, this.selectedVariation, this.selectedQuantity).then((value) => {
            if (value) {
                this.selectedQuantity = 0;
                this.removeFromWishlist(false).then();
            }
        })
    }

    async loadProduct() {
        this.product = await ProductGroupEndpoint.getProductFullInfo(this.productId, warehouseStore.warehouseId);
        this.variations = this.product.variations;
        this.hasVariations = ProductUtils.hasVariations(this.product);
        this.stockAvailable = ProductUtils.hasStock(this.product);
        this.oldPriceRange = ProductUtils.calculateOldPriceRange(this.product);
        this.priceRange = ProductUtils.calculatePriceRange(this.product);
        if (this.product.variations.length <= 0 && this.product.price.oldPrice && (this.product.price.oldPrice != this.product.price.price)) {
            this.amountSaved = CommonUIUtils.formatToCurrency(this.product.price.oldPrice - this.product.price.price);
        }
    }

    async connectedCallback() {
        super.connectedCallback();
        await this.loadProduct();
    }

    async removeFromWishlist(showSuccessNotice: boolean) {
        let result = await CustomerWishListEndpoint.removeItemFromWishList(this.product);
        if (result.result) {
            if (showSuccessNotice) {
                AppNotification.showSuccess(this.product!.name + " removed from your wishlist");
            }
            let evt = new Event(WishListItem.ON_ITEM_REMOVED, {bubbles: true, cancelable: false});
            this.dispatchEvent(evt);
        } else if (result && result.message) {
            AppNotification.showError(result.message);
        }
    }

    private attributeItemChanged(evt: RadioGroupValueChangedEvent, attrInfo: ProductGroupAttributeInformation | undefined) {
        let selectedId = evt.detail.value;
        for (let item of attrInfo?.selectedAttributeItems!) {
            if (item?.id == Number(selectedId)) {
                this.selectedAttributeInfo.set(attrInfo?.attribute!, item!);
            }
        }

        let foundVariation: ProductVariation | undefined = undefined;
        let foundForImage: ProductVariation | undefined = undefined;
        for (let variation of this.product!.variations) {
            let selectedAttributeItems = Array.from(this.selectedAttributeInfo.values());
            let matchesAll = variation.attributeItems?.every(variationAttrItem => {
                let includes = false;
                selectedAttributeItems.forEach(selected => {
                    if (selected.id == variationAttrItem!.id) {
                        includes = true;
                    }
                });
                return includes;
            });
            if (matchesAll) {
                foundVariation = variation;
            }

            for (let pAttrItem of variation.attributeItems!) {
                let includes = false;
                for (let selectedAttrItem of selectedAttributeItems) {
                    if (selectedAttrItem.id == pAttrItem!.id) {
                        includes = true;
                        break;
                    }
                }

                if (includes && variation.featuredImage) {
                    foundForImage = variation;
                    break;
                }
            }
        }

        if (foundVariation) {
            this.selectedVariation = foundVariation;
            this.variableProductSelectionChanged();
        }

        if (foundForImage) {
            this.selectedImageVariation = foundForImage;
        }
    }
}