import {Router} from '@vaadin/router';
import ProductGroupMinimalData
  from 'Frontend/generated/com/xor/holdall/data/model/product/minimaldata/ProductGroupMinimalData';
import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, state} from 'lit/decorators.js';

@customElement('product-item-small')
export class ProductItemSmall extends AnimationBase {
    @state()
    product: ProductGroupMinimalData = {} as ProductGroupMinimalData;

    hasVariations: boolean = false;
    stockAvailable: boolean = false;
    discount: number = 0;

    render() {
        if (!this.product) {
            return html``;
        }

        this.hasVariations = this.product.hasVariations;
        this.stockAvailable = this.product.hasStock;
        this.discount = this.product.discount;
        this.discount = Math.round(this.discount);

        return html`
            <div class="image-container">
                <a href=${'product-view/' + this.product.id}>
                    ${this.product.featuredImage && this.product.featuredImage.mediaPath!.length > 0
                            ? html`<img
                                    src="${'app_uploads/media/' + this.product.featuredImage.mediaPath!.replace(/^.*[\\\/]/, '')}"
                                    alt="${this.product.name}"
                            />`
                            : html`<img src="/images/no-image.png" alt="${this.product.name}"/>`}
                </a>

                ${this.stockAvailable
                        ? html`${this.discount > 0
                                ? html`
                                    <div class="product-labels labels-rounded">
                  <span class="onsale product-label">
                    ${this.hasVariations ? '-' + this.discount : '-' + this.discount}%
                  </span>
                                    </div>`
                                : ''}`
                        : html`
                            <div class="product-labels labels-rounded">
                                <span class="out-of-stock product-label">Out Of Stock</span>
                            </div>`}
            </div>
            <h5><a href=${'product-view/' + this.product.id}>${this.product.name}</a></h5>
            <span class="category">${this.product.categoryStr}</span>
            <div class="price-container">
                ${this.discount && this.discount > 0
                        ? html`<span class="price">${this.calculatePriceRange(this.product)}</span>
                        <span class="sale-price">${this.calculateSalePriceRange(this.product)}</span>`
                        : html`<span class="sale-price">${this.calculatePriceRange(this.product)}</span>`}
            </div>
            <div class="view-product-button">
                <vaadin-button theme="primary" @click=${() => Router.go('product-view/' + this.product.id)}
                >View Product
                </vaadin-button
                >
            </div>
        `;
    }

    calculatePriceRange(product: ProductGroupMinimalData): string {
        if (!this.hasVariations) {
            return '₫' + product.minPrice;
        }

        return product.minPrice === product.maxPrice
            ? '₫' + product.minPrice
            : '₫' + product.minPrice + ' - ₫' + product.maxPrice;
    }

    calculateSalePriceRange(product: ProductGroupMinimalData): string {
        if (!this.hasVariations) {
            return '₫' + product.minSalePrice;
        }

        return product.minSalePrice === product.maxSalePrice
            ? '₫' + product.minSalePrice
            : '₫' + product.minSalePrice + ' - ₫' + product.maxSalePrice;
    }
}
