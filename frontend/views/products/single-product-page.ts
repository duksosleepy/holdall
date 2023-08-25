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
import '@vaadin/tabsheet';
import '@vaadin/text-area';
import ProductGroup from 'Frontend/generated/com/xor/holdall/data/model/product/ProductGroup';
import ProductVariation from 'Frontend/generated/com/xor/holdall/data/model/product/ProductVariation';
import {CustomerWishListEndpoint, ProductGroupEndpoint, ProductReviewsEndpoint} from 'Frontend/generated/endpoints';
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
import '../../components/rating-display';
import '../landing/components/bread-crumb-component'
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
import ProductReview from "Frontend/generated/com/xor/holdall/data/model/product/reviews/ProductReview";
import {ProductItemListSlider} from "Frontend/views/products/product-items-list-slider";
import {translate} from "lit-translate";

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
    discount: string = '';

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

    @state()
    reviews: ProductReview[] = [];

    @state()
    averageRating: number = 0;

    @state()
    totalReviews: number = 0;

    private charLimit = 600;

    render() {
        if (!this.product) {
            return html`
                <div class="xorapp-page-loading-indicator"></div>`;
        }

        return html`
            <bread-crumb-component .crumbText="${'<a href="/shop">Shop</a> / Details'}"></bread-crumb-component>
            <div class="px-xl p-0-xs">
                <div class="px-xl flex gap-l mt-xl mb-xl flex-col-xs px-s-xs">
                    <div class="image-container flex-1">
                        <product-image .product=${this.product}
                                       .productVariation=${this.selectedImageVariation}></product-image>
                    </div>
                    <div class="product-data leading-m flex-1">
                        <div class="pb-m my-l border-b border-contrast-10">
                            <div>
                                <div class="flex justify-between flex-col-xs">
                                    <span class="text-xxl font-bold">${CommonUIUtils.getStringSafeCurrentLang(this.product.name, this.product.nameVN)}</span>
                                    <rating-display .rating=${this.averageRating}
                                                    .totalReviews="${this.totalReviews}"></rating-display>
                                </div>
                                ${this.product.brand ? html`
                                    <div class="category-breadcrumb ">
                                        <span class="text-secondary text-m">${CommonUIUtils.getStringSafeCurrentLang(this.product.brand.brandName, this.product.brand.brandNameVN)}</span>
                                    </div>` : html``}
                            </div>
                            <div class="flex gap-s flex-col-xs gap-0-xs">
                                ${this.oldPriceRange != this.priceRange ? html`
                                    <span class="text-xxl mb-xs mb-0-xs">${this.priceRange}</span>
                                    <span class="text-secondary text-xxl text-line-through">${this.oldPriceRange}</span>
                                ` : html`<h3 class="text-xxl mb-xs">${this.priceRange}</h3>`}
                            </div>
                            ${this.discount && this.discount.length > 0 ?
                                    html`
                                        <div><span class="text-success">${translate("global.discount")}
                                            : ${this.discount}</span></div>` :
                                    ''}
                        </div>

                        <div class="pb-m my-l border-b border-contrast-10">
                            ${this.hasVariations
                                    ? html`
                                        <div class="flex flex-col gap-m">
                                            ${this.product.selectedAttributes?.map(attrInfo => {
                                                return html`
                                                    <vaadin-radio-group
                                                            theme="horizontal"
                                                            class="relative p-0"
                                                            @value-changed=${(evt: RadioGroupValueChangedEvent) => this.attributeItemChanged(evt, attrInfo)}>
                                                        <slot name="label">
                                                            <div class="w-20 w-30-xs inline-block">
                                                                <span class="text-m">${CommonUIUtils.getStringSafeCurrentLang(attrInfo?.attribute?.name!, attrInfo?.attribute?.nameVN)}</span>
                                                            </div>
                                                        </slot>

                                                        ${attrInfo?.selectedAttributeItems?.map(item => {
                                                            if (item?.attributeItemType === ProductAttributeItemType.COLOR) {
                                                                return html`
                                                                    <vaadin-radio-button
                                                                            theme="product-variation-color"
                                                                            value="${item?.id!}">
                                                                        <slot name="label">
                                                                            <svg xmlns="http://www.w3.org/2000/svg"
                                                                                 width="32" height="32"
                                                                                 viewBox="0 0 32 32"
                                                                                 fill="none">
                                                                                <path d="M32 16C32 24.8366 24.8366 32 16 32C7.16344 32 0 24.8366 0 16C0 7.16344 7.16344 0 16 0C23.4583 0 32 0 32 0C32 0 32 7.45833 32 16Z"
                                                                                      fill="${item.typeValue}"/>
                                                                            </svg>
                                                                        </slot>
                                                                    </vaadin-radio-button>`;
                                                            } else {
                                                                return html`
                                                                    <vaadin-radio-button
                                                                            theme="product-variation"
                                                                            value="${item?.id!}"
                                                                    >
                                                                        <div slot="label">
                                                                            <div class="text-center px-m py-xs">
                                                                                <div>${item?.name}</div>
                                                                            </div>
                                                                        </div>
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
                                                        <div class="pt-l flex items-center">
                                                            <div class="w-20 w-30-xs">
                                                                <span class="text-m">${translate("global.quantity")}</span>
                                                            </div>
                                                            ${this.stockAvailable ?
                                                                    html`
                                                                        <vaadin-integer-field
                                                                                class="pt-0"
                                                                                value=${this.selectedQuantity}
                                                                                id="variable-product-quantity"
                                                                                has-controls
                                                                                min="0"
                                                                                max=${this.product.maxQuantitySingleOrder ? this.product.maxQuantitySingleOrder : 9999}
                                                                                @value-changed=${(evt: CustomEvent) => (this.selectedQuantity = evt.detail.value)}
                                                                        ></vaadin-integer-field>` :
                                                                    html`
                                                                        <div class="flex flex-col">
                                                                            <vaadin-integer-field
                                                                                    class="pt-0"
                                                                                    id="variable-product-quantity"
                                                                                    has-controls
                                                                                    disabled></vaadin-integer-field>
                                                                            <span class="text-l ${this.stockAvailable ? '' : 'text-error'}">${this.stockAvailable ? '' : 'Out of stock'}</span>
                                                                        </div>
                                                                    `}
                                                        </div>`
                                                    : html`
                                                        <div class="pt-l flex items-center">
                                                            <div class="w-20">
                                                                <span class="text-m">${translate("global.quantity")}</span>
                                                            </div>
                                                            <vaadin-integer-field
                                                                    id="variable-product-quantity"
                                                                    has-controls
                                                                    disabled></vaadin-integer-field>
                                                        </div>`
                                            }
                                        </div>`
                                    : html`
                                        <div>
                                            ${ProductUtils.isAvailableForBackOrder(this.product)
                                                    ? html`<h3>You can request quantity</h3>`
                                                    : !this.stockAvailable ? html`<h3 class="text-l text-error">
                                                        Out of stock</h3>` : ''}
                                        </div>
                                        <div class="flex items-center">
                                            <div class="w-20">
                                                <span class="text-m">${translate("global.quantity")}</span>
                                            </div>
                                            ${this.stockAvailable
                                                    ? html`
                                                        <vaadin-integer-field
                                                                value=${this.selectedQuantity}
                                                                has-controls
                                                                min="0"
                                                                max=${this.product.maxQuantitySingleOrder ? this.product.maxQuantitySingleOrder : 9999}
                                                                @value-changed=${(evt: CustomEvent) => (this.selectedQuantity = evt.detail.value)}
                                                        ></vaadin-integer-field>`
                                                    : html`${ProductUtils.isAvailableForBackOrder(this.product)
                                                            ? html`
                                                                <vaadin-integer-field
                                                                        value=${this.selectedQuantity}
                                                                        has-controls
                                                                        min="0"
                                                                        max="${this.product.maxQuantitySingleOrder ? this.product.maxQuantitySingleOrder : 9999}"
                                                                        @value-changed=${(evt: CustomEvent) => (this.selectedQuantity = evt.detail.value)}
                                                                ></vaadin-integer-field>`
                                                            : html``}`}
                                        </div>`}
                        </div>


                        <div class="pt-xl flex gap-l">
                            <vaadin-button theme="primary" class="w-120"
                                           @click=${() => this.addToCartAndBuy(this.product)}>
                                ${translate("global.buy-now")}
                            </vaadin-button>
                            <vaadin-button theme="bordered primary" class="capitalize"
                                           @click=${() => this.addToCart(this.product)}>
                                ${translate("global.add-to-cart")}
                            </vaadin-button>
                            <vaadin-button theme="bordered primary"
                                           class="pt-xs"
                                           @click=${() => this.addToWishList(this.product.id!)}>
                                <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24"
                                     fill="none">
                                    <path d="M12 20.25C12 20.25 2.625 15 2.625 8.62501C2.62519 7.49826 3.01561 6.40635 3.72989 5.53493C4.44416 4.66351 5.4382 4.06636 6.54299 3.84501C7.64778 3.62367 8.79514 3.79179 9.78999 4.32079C10.7848 4.84979 11.5658 5.70702 12 6.74673C12.4342 5.70701 13.2152 4.84979 14.21 4.32079C15.2049 3.79179 16.3522 3.62367 17.457 3.84501C18.5618 4.06636 19.5558 4.66351 20.2701 5.53493C20.9844 6.40635 21.3748 7.49826 21.375 8.62501C21.375 11.2103 19.8331 13.6107 18 15.5508C17.0195 16.5885 15.9558 17.4946 15 18.2269C13.3364 19.5016 12 20.25 12 20.25Z"
                                          stroke="#010626" stroke-linecap="round" stroke-linejoin="round"/>
                                    <path d="M16 6C16.8249 6.16098 17.5671 6.59527 18.1005 7.22903C18.6338 7.86279 18.9253 8.6569 18.9254 9.47636"
                                          stroke="#010626" stroke-linecap="round" stroke-linejoin="round"/>
                                </svg>
                            </vaadin-button>
                        </div>
                    </div>
                </div>
            </div>
            <div class="p-xl p-s-xs">
                <vaadin-tabsheet theme="homepage-tabs" class="border-b border-contrast-10">
                    <vaadin-tabs slot="tabs">

                        ${this.product.descriptions && this.product.descriptions.length > 0 ?
                                this.product.descriptions?.map((desc, index) => {
                                    return html`
                                        <vaadin-tab theme="homepage-tabs" id="description-tab-${index}">
                                            ${CommonUIUtils.getStringSafeCurrentLang(desc?.title!, desc?.titleVN)}
                                        </vaadin-tab>`;
                                }) : ''}
                        <vaadin-tab id="reviews-tab" theme="homepage-tabs">${translate("global.rating-and-review")}</vaadin-tab>
                        ${this.product.productFAQ && this.product.productFAQ.length > 0 ? html`
                            <vaadin-tab theme="homepage-tabs" id="faq-tab">FAQ's</vaadin-tab>` : html``}
                    </vaadin-tabs>


                    ${this.product.descriptions && this.product.descriptions.length > 0 ?
                            this.product.descriptions?.map((desc, index) => {
                                return html`
                                    <div tab="description-tab-${index}"
                                         class="py-xl">
                                        ${unsafeHTML(CommonUIUtils.getStringSafeCurrentLang(desc?.description!, desc?.descriptionVN))}
                                    </div>`;
                            }) : ''}

                    <div tab="reviews-tab">
                        <div class="container">
                            <div class="reviews-container p-l">
                                <product-reviews .product=${this.product} .reviews="${this.reviews}"></product-reviews>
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
            <div class="flex flex-col p-xl mb-xl">
                <div class="flex gap-m pb-xl">
                    <h1>Other Products</h1>
                    <span class="text-secondary pt-m text-s">Great products bring interesting travel</span>
                </div>
                ${this.relatedGroups && this.relatedGroups.length > 0 ? html`
                    <product-item-list-slider
                            .items="${this.relatedGroups}"
                            .type=${ProductItemListSlider.NONE}
                    ></product-item-list-slider>
                ` : html`
                    <product-item-list-slider
                            .type=${ProductItemListSlider.FEATURED_TYPE}
                    ></product-item-list-slider>
                `}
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
            this.priceRange = CommonUIUtils.formatToCurrencyStandard(this.selectedVariation.price.price);
            if (this.selectedVariation.price.oldPrice) {
                this.oldPriceRange = CommonUIUtils.formatToCurrencyStandard(this.selectedVariation.price.oldPrice);
            }

            if (this.selectedVariation.price.oldPrice) {
                const difference = this.selectedVariation.price.oldPrice - this.selectedVariation.price.price;
                if (difference > 0) {
                    this.discount = CommonUIUtils.roundUpTwoDecimals(((1 - (this.selectedVariation.price.price / this.selectedVariation.price.oldPrice)) * 100)) + "%";
                } else {
                    this.discount = "";
                }
            } else {
                this.discount = '';
            }

            this.stockAvailable = this.selectedVariation.availableStock! > 0;
        }
    }

    addToCartAndBuy(product: ProductGroup) {
        if (this.selectedQuantity <= 0) {
            AppNotification.showError('Please enter quantity');
            return;
        }

        customerCart.addToCart(product, this.selectedVariation, this.selectedQuantity).then(value => {
            if (value) {
                this.selectedQuantity = 1;
                Router.go("/checkout");
            }
        });
    }

    addToCart(product: ProductGroup) {
        if (this.selectedQuantity <= 0) {
            AppNotification.showError('Please enter quantity');
            return;
        }

        customerCart.addToCart(product, this.selectedVariation, this.selectedQuantity).then(value => {
            if (value) {
                this.selectedQuantity = 1;
            }
        });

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
            this.discount = CommonUIUtils.formatToCurrencyStandard(this.product.price.oldPrice - this.product.price.price);
        }
        this.relatedGroups = await ProductGroupEndpoint.getRelatedProductsById(this.product.id, warehouseStore.warehouseId);

        if (this.product.seoDetails && this.product.seoDetails.metaKeywords && this.product.seoDetails.metaKeywords.length > 0) {
            CommonUIUtils.addKeywordsToMeta(this.product.seoDetails.metaKeywords);
        }

        if (this.product.seoDetails && this.product.seoDetails.metaDescription && this.product.seoDetails.metaDescription.length > 0) {
            CommonUIUtils.addDescriptionToMeta(this.product.seoDetails.metaDescription);
        }

        this.reviews = await ProductReviewsEndpoint.getAllReviews(this.product!);
        if (this.reviews && this.reviews.length > 0) {
            this.averageRating = this.calculateAverageRating(this.reviews);
            this.totalReviews = this.reviews.length;
        } else {
            this.averageRating = 0;
            this.totalReviews = 0;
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

    private calculateAverageRating(reviews: ProductReview[]) {
        if (reviews.length <= 0) {
            return 0;
        }

        let totalRating = 0;
        for (let review of reviews) {
            totalRating += review.rating;
        }

        return totalRating / reviews.length;
    }

    async addToWishList(productId: number) {
        let result = await CustomerWishListEndpoint.addItemToWishListFromId(productId);
        if (result.result) {
            AppNotification.showSuccess("Product added to your wishlist!");
            appStore.updateWishListCount().then();
        } else {
            AppNotification.showError(result.message!);
        }
    }


    connectedCallback() {
        super.connectedCallback();
        this.classList.add("flex", "flex-col");
    }
}