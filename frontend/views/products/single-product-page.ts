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
import Product from 'Frontend/generated/com/xor/holdall/data/model/product/Product';
import ProductGroup from 'Frontend/generated/com/xor/holdall/data/model/product/ProductGroup';
import ProductVariation from 'Frontend/generated/com/xor/holdall/data/model/product/ProductVariation';
import ApprovalStatus from 'Frontend/generated/com/xor/groundwork/domain/model/entities/ApprovalStatus';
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

@customElement('single-product-view')
export class SingleProductPage extends AnimationBase implements BeforeEnterObserver, AfterEnterObserver {
    @state()
    product: ProductGroup = {} as ProductGroup;

    @state()
    variations: ProductVariation[] = [];

    @state()
    productId: number = -1;

    @state()
    showReviews: boolean = true;

    @state()
    showSizeGuide: boolean = false;

    @state()
    selectedQuantity: number = 0;

    @state()
    priceRange: string = '';

    @state()
    selectedVariation: ProductVariation | undefined = undefined;

    @query('#variable-product-quantity')
    variableProductQuantityField: any;

    stockAvailable: boolean = false;
    hasVariations: boolean = false;
    private charLimit = 600;

    render() {
        return html`
            <div class="container">
                <div class="product-data-container mt-xl mb-xl">
                    <div class="image-container">
                        <product-image .product=${this.product}></product-image>
                    </div>
                    <div class="product-data leading-m">
                        <div class="category-breadcrumb ">
                            <span class="text-secondary text-s">${this.product.categoryStr}</span>
                        </div>
                        <h2 class="m-0 mb-l">${this.product.name}</h2>
                        <div class="flex flex-row mb-m">
                            <h3 class="ml-s text-primary">${this.priceRange}</h3>
                        </div>
                        <div class="mb-l">
                            <span class="text-tertiary text-m">${unsafeHTML(this.product.description)}</span>
                        </div>

                        ${this.hasVariations
                                ? html`
                                    <div class="flex flex-col">
                                        <vaadin-radio-group
                                                label="Select Size"
                                                theme="horizontal"
                                                class="relative mb-m"
                                                @value-changed=${(evt: RadioGroupValueChangedEvent) => this.variableProductSelectionChanged(evt)}
                                        >
                                            ${this.product.variations?.map((variation) => {
                                                if (variation!.attributeItems![0]!.doNotShowOnUi) {
                                                    return;
                                                }

                                                if (
                                                        variation.approvalStatus !== ApprovalStatus.APPROVED &&
                                                        variation.approvalStatus !== ApprovalStatus.ACTIVE
                                                ) {
                                                    return '';
                                                }
                                                var inStock: boolean =
                                                        variation && variation.availableStock && variation.availableStock! > 0 ? true : false;
                                                return html`
                                                    ${variation?.attributeItems?.map(
                                                            (attrItem) =>
                                                                    html`
                                                                        <vaadin-radio-button
                                                                                theme="product-variation"
                                                                                value="${variation.id!}"
                                                                                .disabled=${!(inStock || ProductUtils.isAvailableForBackOrder(this.product))}
                                                                        >
                                                                            <slot name="label">
                                                                                <div class="text-center variation-details">
                                                                                    <div>${attrItem?.name}</div>
                                                                                    <div>
                                                                                            (${inStock ? variation?.availableStock + ' in Stock' : 'Out of stock'}
                                                                                        )
                                                                                    </div>
                                                                                </div>
                                                                            </slot>
                                                                        </vaadin-radio-button> `
                                                    )}
                                                `;
                                            })}
                                        </vaadin-radio-group>
                                        <vaadin-integer-field
                                                value=${this.selectedQuantity}
                                                id="variable-product-quantity"
                                                has-controls
                                                min="0"
                                                max=${this.product.maxQuantitySingleOrder ? this.product.maxQuantitySingleOrder : 9999}
                                                @value-changed=${(evt: CustomEvent) => (this.selectedQuantity = evt.detail.value)}
                                        ></vaadin-integer-field>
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
                    </div>
                </div>
            </div>
            <div class="tabs-container">
                <vaadin-tabs
                        theme="centered "
                        class="text-xl"
                        @selected-changed=${(evt: CustomEvent) => {
                            this.showReviews =
                                    this.product.sizeGuide && this.product.sizeGuide!.length > 0
                                            ? evt.detail.value === 1
                                            : evt.detail.value === 0;
                            this.showSizeGuide =
                                    this.product.sizeGuide && this.product.sizeGuide!.length > 0 ? evt.detail.value === 0 : false;
                        }}
                >
                    ${this.product.sizeGuide && this.product.sizeGuide!.length > 0
                            ? html`
                                <vaadin-tab>SIZE GUIDE</vaadin-tab>`
                            : html``}
                    <vaadin-tab>REVIEWS</vaadin-tab>
                </vaadin-tabs>
            </div>
            <div class="bg-contrast-5">
                <div class="container">
                    <div class="${this.showSizeGuide ? '' : 'hidden'} size-guide-container p-l">
                        <div class="flex flex-col">
                            ${this.product.sizeGuide.map((media) => {
                                if (!media) {
                                    return html``;
                                }

                                return html`<img
                                        src="${'app_uploads/media/' + media!.mediaPath!.replace(/^.*[\\\/]/, '')}"
                                        alt="${this.product.name}"
                                />`;
                            })}
                        </div>
                    </div>
                    <div class="${this.showReviews ? '' : 'hidden'} reviews-container p-l">
                        <product-reviews .product=${this.product}></product-reviews>
                    </div>
                </div>
            </div>
            <hr class="m-0"/>
            <div class="container featured-products">
                <div class="flex flex-col mt-xl">
                        <!-- <h4 class="border-b border-success-50 pb-m">You may be intrested in...</h4>
          <product-item-list .type=${'FEATURED_TYPE'}></product-item-list> -->
                </div>
            </div>
        `;
    }

    variableProductSelectionChanged(evt: RadioGroupValueChangedEvent) {
        var variationId: number = Number.parseInt(evt.detail.value);
        var foundVariation = this.findVariationFromId(variationId);
        this.selectedVariation = foundVariation;

        if (foundVariation && this.variableProductQuantityField) {
            if (foundVariation.maxQuantitySingleOrder && foundVariation.maxQuantitySingleOrder > 0) {
                (this.variableProductQuantityField as HTMLInputElement).setAttribute(
                    'max',
                    foundVariation.maxQuantitySingleOrder.toString()
                );
            }
            (this.variableProductQuantityField as HTMLInputElement).value = 0 + '';
            this.priceRange = this.calculateVariationPrice(foundVariation);
        }
    }

    findVariationFromId(id: number) {
        var result: ProductVariation | undefined = undefined;

        for (let index = 0; index < this.product.variations!.length; index++) {
            const element = this.product.variations![index];
            if (element?.id === id) {
                result = element;
                break;
            }
        }

        return result;
    }

    addToCart(product: ProductGroup) {
        if (this.selectedQuantity <= 0) {
            AppNotification.showError('Please enter quantity');
            return;
        }
        if (customerCart.addToCart(product, this.selectedVariation, this.selectedQuantity)) {
            this.selectedQuantity = 0;
        }
    }

    calculateVariationPrice(product: Product): string {
        return '₫' + product.price.price;
    }

    async loadProduct() {
        this.product = await ProductGroupEndpoint.getProductFullInfo(this.productId, appStore.warehouseId);
        this.variations = this.product.variations;
        // if (this.variations && this.variations.length > 0) {
        //   this.variations.sort((a: ProductVariation, b: ProductVariation) => {
        //     const orderA = a.attributeItems && a.attributeItems[0]?.uiOrder;
        //     const orderB = b.attributeItems && b.attributeItems[0]?.uiOrder;

        //     if (!orderA) {
        //       return -1;
        //     }

        //     if (!orderB) {
        //       return 1;
        //     }

        //     return orderA - orderB;
        //   });
        // }

        this.hasVariations = ProductUtils.hasVariations(this.product);
        this.stockAvailable = ProductUtils.hasStock(this.product);
        this.priceRange = ProductUtils.calculatePriceRange(this.product);
    }

    async onBeforeEnter(_location: RouterLocation, _commands: PreventAndRedirectCommands, _router: Router) {
        this.productId = Number(_location.params.productId);
        await this.loadProduct();
    }

    onAfterEnter(_location: RouterLocation, _commands: EmptyCommands, _router: Router) {
        if (this.product && this.product.name) {
            document.title = this.product.name + ' | ' + appStore.applicationName;
        } else {
            document.title = appStore.applicationName;
        }

        this.updateComplete.then(() => {
            var outlet = document.getElementById('outlet');
            if (outlet) {
                outlet.scrollTo({
                    top: 0,
                    left: 0,
                    behavior: 'smooth',
                });
            }
        });
    }
}