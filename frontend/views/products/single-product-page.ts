import '@vaadin/button';
import '@vaadin/icon';
import '@vaadin/icons';
import '@vaadin/integer-field';
import {RadioGroupValueChangedEvent} from '@vaadin/radio-group';
import {
    AfterEnterObserver,
    BeforeEnterObserver,
    EmptyCommands,
    PreventAndRedirectCommands,
    Router,
    RouterLocation,
} from '@vaadin/router';
import '@vaadin/tabs';
import '@vaadin/text-area';
import ProductGroup from 'Frontend/generated/com/xor/holdall/data/model/product/ProductGroup';
import ProductVariation from 'Frontend/generated/com/xor/holdall/data/model/product/ProductVariation';
import {ProductGroupEndpoint} from 'Frontend/generated/endpoints';
import {appStore} from 'Frontend/stores/app-store';
import {customerCart} from 'Frontend/stores/customer-cart';
import {AppNotification} from 'Frontend/utils/messages/show-notifications';
import {ProductUtils} from 'Frontend/utils/product-utils';
import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {unsafeHTML} from 'lit-html/directives/unsafe-html.js';
import {customElement, query, state} from 'lit/decorators.js';
import './product-image';
import './product-reviews';
import ProductAttributeItemType
    from "Frontend/generated/com/xor/holdall/data/model/product/attribute/ProductAttributeItemType";
import ProductGroupAttributeInformation
    from "Frontend/generated/com/xor/holdall/data/model/product/ProductGroupAttributeInformation";
import ProductAttribute from "Frontend/generated/com/xor/holdall/data/model/product/attribute/ProductAttribute";
import ProductAttributeItem from "Frontend/generated/com/xor/holdall/data/model/product/attribute/ProductAttributeItem";
import {CommonUIUtils} from "Frontend/utils/common-ui-utils";
import '@vaadin/details';
import '@vaadin/accordion';
import ProductGroupMinimalData
    from "Frontend/generated/com/xor/holdall/data/model/product/minimaldata/ProductGroupMinimalData";
import {warehouseStore} from "Frontend/stores/warehouse-store";

@customElement('single-product-view')
export class SingleProductPage extends AnimationBase implements BeforeEnterObserver, AfterEnterObserver {
    @state()
    product: ProductGroup = {} as ProductGroup;

    @state()
    variations: ProductVariation[] = [];

    @state()
    productPermanentLink: string | undefined = undefined;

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

    @state()
    relatedGroups: ProductGroupMinimalData[] = [];

    @query('#variable-product-quantity')
    variableProductQuantityField: any;

    selectedAttributeInfo: Map<ProductAttribute, ProductAttributeItem> = new Map<ProductAttribute, ProductAttributeItem>();

    stockAvailable: boolean = false;
    hasVariations: boolean = false;
    private charLimit = 600;

    render() {
        if (!this.product) {
            return html`
                <div class="xorapp-page-loading-indicator"></div>`;
        }

        return html`
            <section class=" pt-xl"></section>
            <div class="container">
                <div class="flex gap-l mt-xl mb-xl flex-col-xs">
                    <div class="image-container flex-1">
                        <product-image .product=${this.product}
                                       .productVariation=${this.selectedImageVariation}></product-image>
                    </div>
                    <div class="product-data leading-m flex-1">
                        ${this.product.brand ? html`
                            <div class="category-breadcrumb ">
                                <span class="text-secondary text-m">${this.product.brand?.brandName}</span>
                            </div>` : html``}
                        <h2 class="m-0 mb-s">${this.product.name}</h2>
                        <div class="flex flex-col mb-xl">
                            ${this.oldPriceRange != this.priceRange ? html`
                                <span class="ml-s text-secondary text-line-through">MRP: ${this.oldPriceRange}</span>
                                <h3 class="ml-s text-primary mb-xs">Selling Price: ${this.priceRange}</h3>
                            ` : html`<h3 class="ml-s text-primary mb-xs">${this.priceRange}</h3>`}
                            ${this.amountSaved && this.amountSaved.length > 0 ?
                                    html`
                                        <div class="ml-s"><span theme="badge primary success"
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

                                                            for (let i = this.product.variations.length - 1; i >= 0; i--) {
                                                                let productVariation = this.product.variations[i];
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
                                                                                     alt="${this.product.name}"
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
                                    <div class="flex flex-col">
                                        ${this.selectedVariation ?
                                                html`
                                                    <div class="mt-l">
                                                        <h3 class="text-l ${this.stockAvailable ? '' : 'text-error'}">
                                                            ${this.selectedVariation ? this.selectedVariation.availableStock + ' in stock' : 'Out of stock'}
                                                        </h3>
                                                    </div>
                                                    ${this.stockAvailable ?
                                                            html`
                                                                <vaadin-integer-field
                                                                        class="pt-0"
                                                                        label="Select Quantity"
                                                                        value=${this.selectedQuantity}
                                                                        id="variable-product-quantity"
                                                                        has-controls
                                                                        min="0"
                                                                        max=${this.product.maxQuantitySingleOrder ? this.product.maxQuantitySingleOrder : 9999}
                                                                        @value-changed=${(evt: CustomEvent) => (this.selectedQuantity = evt.detail.value)}
                                                                ></vaadin-integer-field>` :
                                                            html`
                                                                <vaadin-integer-field
                                                                        class="pt-0"
                                                                        label="Select Quantity"
                                                                        id="variable-product-quantity"
                                                                        has-controls
                                                                        disabled></vaadin-integer-field>`}`
                                                : html`
                                                    <vaadin-integer-field
                                                            label="Select Quantity"
                                                            id="variable-product-quantity"
                                                            has-controls
                                                            disabled></vaadin-integer-field>`
                                        }

                                        <div>
                                            <vaadin-button theme="primary" @click=${() => this.addToCart(this.product)}>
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
                                                                       @click=${() => this.addToCart(this.product)}>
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
                                                                           @click=${() => this.addToCart(this.product)}>
                                                                <vaadin-icon class="mb-xs"
                                                                             icon="vaadin:cart-o"></vaadin-icon>
                                                                Add To Cart
                                                            </vaadin-button
                                                            >`
                                                        : html``}`}
                                    </div>`}
                        <hr/>
                        <div class="my-l">
                            ${this.product.descriptions && this.product.descriptions.length > 0 ?
                                    html`
                                        <vaadin-accordion>
                                            ${this.product.descriptions?.map(desc => {
                                                return html`
                                                    <vaadin-accordion-panel class="border border-contrast-30 px-m">
                                                        <h5 class="uppercase mb-0" slot="summary">
                                                            ${desc?.title}
                                                        </h5>
                                                        <span class="text-body text-m">${unsafeHTML(desc?.description!)}</span>
                                                    </vaadin-accordion-panel>`;
                                            })}

                                        </vaadin-accordion>` : ''}
                        </div>
                    </div>
                </div>
            </div>
            <div class="px-xl">

                <vaadin-tabsheet>
                    <vaadin-tabs slot="tabs"
                                 class="text-xl">
                        <vaadin-tab id="reviews-tab">Reviews</vaadin-tab>
                        ${this.product.productFAQ && this.product.productFAQ.length > 0 ? html`
                            <vaadin-tab id="faq-tab">FAQ's</vaadin-tab>` : html``}
                    </vaadin-tabs>

                    <div tab="reviews-tab" class="bg-contrast-5 border-b border-contrast-30">
                        <div class="container">
                            <div class="reviews-container p-l">
                                <product-reviews .product=${this.product}></product-reviews>
                            </div>
                        </div>
                    </div>

                    ${this.product.productFAQ && this.product.productFAQ.length > 0 ?
                            html`
                                <div tab="faq-tab" class="">
                                    <div class="container">
                                        <vaadin-accordion>
                                            ${this.product.productFAQ?.map(faq => {
                                                return html`
                                                    <vaadin-accordion-panel theme="filled">
                                                        <h5 class="uppercase mb-0" slot="summary">
                                                            ${faq?.question}
                                                        </h5>
                                                        <span class="text-body text-m">${unsafeHTML(faq?.answer!)}</span>
                                                    </vaadin-accordion-panel>`;
                                            })}

                                        </vaadin-accordion>
                                    </div>
                                </div>
                            ` : html``}
                </vaadin-tabsheet>


            </div>

            <div class="container featured-products">
                <div class="flex flex-col my-xl">
                    <h4 class="border-b border-contrast-50 pb-m uppercase">You may be interested in...</h4>
                    ${this.relatedGroups && this.relatedGroups.length > 0 ? html`
                        <product-item-list .items=${this.relatedGroups}></product-item-list>` : html`
                        <product-item-list .type=${'FEATURED_TYPE'}></product-item-list>`}

                </div>
            </div>
        `;
    }

    private variableProductSelectionChanged() {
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
            (this.variableProductQuantityField as HTMLInputElement).value = 1 + '';
            this.priceRange = CommonUIUtils.formatToCurrency(this.selectedVariation.price.price);
            if (this.selectedVariation.price.oldPrice) {
                this.oldPriceRange = CommonUIUtils.formatToCurrency(this.selectedVariation.price.oldPrice);
            }

            if (this.selectedVariation.price.oldPrice) {
                this.amountSaved = CommonUIUtils.formatToCurrency(this.selectedVariation.price.oldPrice - this.selectedVariation.price.price);
            } else {
                this.amountSaved = '';
            }

            this.stockAvailable = this.selectedVariation.availableStock! > 0;
        }
    }

    addToCart(product: ProductGroup) {
        if (this.selectedQuantity <= 0) {
            AppNotification.showError('Please enter quantity');
            return;
        }
        if (customerCart.addToCart(product, this.selectedVariation, this.selectedQuantity)) {
            this.selectedQuantity = 1;
        }
    }

    async loadProduct() {
        if (!this.productPermanentLink) {
            return;
        }

        this.product = await ProductGroupEndpoint.getProductFullInfoByPermanentLink(this.productPermanentLink, warehouseStore.warehouseId);
        this.variations = this.product.variations;
        this.hasVariations = ProductUtils.hasVariations(this.product);
        this.stockAvailable = ProductUtils.hasStock(this.product);
        this.oldPriceRange = ProductUtils.calculateOldPriceRange(this.product);
        this.priceRange = ProductUtils.calculatePriceRange(this.product);
        if (this.product.variations.length <= 0 && this.product.price.oldPrice && (this.product.price.oldPrice != this.product.price.price)) {
            this.amountSaved = CommonUIUtils.formatToCurrency(this.product.price.oldPrice - this.product.price.price);
        }
        this.relatedGroups = await ProductGroupEndpoint.getRelatedProductsById(this.product.id, warehouseStore.warehouseId);

        if (this.product.seoDetails && this.product.seoDetails.metaKeywords && this.product.seoDetails.metaKeywords.length > 0) {
            CommonUIUtils.addKeywordsToMeta(this.product.seoDetails.metaKeywords);
        }

        if (this.product.seoDetails && this.product.seoDetails.metaDescription && this.product.seoDetails.metaDescription.length > 0) {
            CommonUIUtils.addDescriptionToMeta(this.product.seoDetails.metaDescription);
        }
    }

    async onBeforeEnter(_location: RouterLocation, _commands: PreventAndRedirectCommands, _router: Router) {
        this.productPermanentLink = _location.params.productPermanentLink.toString();
        await this.loadProduct();
    }

    onAfterEnter(_location: RouterLocation, _commands: EmptyCommands, _router: Router) {
        if (this.product && this.product.name) {
            document.title = this.product.name + ' | ' + appStore.applicationName;
        } else {
            document.title = appStore.applicationName;
        }

        this.updateComplete.then(() => {
            let outlet = document.getElementById('outlet');
            if (outlet) {
                outlet.scrollTo({
                    top: 0,
                    left: 0,
                    behavior: 'smooth',
                });
            }
        });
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
        for (let variation of this.product.variations) {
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
            this.selectedImageVariation = foundVariation;
            this.variableProductSelectionChanged();
        } else if (foundForImage) {
            this.selectedImageVariation = foundForImage;
        }
    }
}