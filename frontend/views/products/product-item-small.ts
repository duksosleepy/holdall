import {Router} from '@vaadin/router';
import ProductGroupMinimalData
    from 'Frontend/generated/com/xor/holdall/data/model/product/minimaldata/ProductGroupMinimalData';
import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import {ProductUtils} from "Frontend/utils/product-utils";
import {CustomerWishListEndpoint} from "Frontend/generated/endpoints";
import {AppNotification} from "Frontend/utils/messages/show-notifications";
import {appStore} from "Frontend/stores/app-store";

@customElement('product-item-small')
export class ProductItemSmall extends AnimationBase {
    @state()
    product: ProductGroupMinimalData = {} as ProductGroupMinimalData;

    @state()
    variationImagePath = "";

    private hasVariations: boolean = false;
    private stockAvailable: boolean = false;
    private discount: number = 0;

    render() {
        if (!this.product) {
            return html``;
        }

        this.hasVariations = this.product.hasVariations;
        this.stockAvailable = this.product.hasStock;
        this.discount = this.product.discount;
        this.discount = Math.round(this.discount);
        return html`
            <div class="image-container mb-m flex items-center">
                ${!this.variationImagePath || this.variationImagePath.length <= 0 ?
                        html`
                            <a
                                    href=${'product-view/' + this.product.permanentLink}>
                                ${this.product.featuredImage && this.product.featuredImage.mediaPath!.length > 0
                                        ? html`<img
                                                src="${'app_uploads/media/' + this.product.featuredImage.mediaPath!.replace(/^.*[\\\/]/, '')}"
                                                alt="${this.product.name}"
                                        />`
                                        : html`<img src="/images/no-image.png" alt="${this.product.name}"/>`}
                            </a>` :
                        html`
                            <a href=${'product-view/' + this.product.permanentLink}>
                                <img src="${this.variationImagePath}"
                                     alt="${this.product.name}"/>
                            </a>`}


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
                <div class="view-product-button pt-s pb-s flex items-center justify-center gap-m">
                    <vaadin-button theme="contrast round"
                                   @click=${() => Router.go('product-view/' + this.product.permanentLink)}>
                        <vaadin-icon icon="lumo:eye" class="text-m"></vaadin-icon>
                    </vaadin-button>
                    <vaadin-button theme="contrast round"
                                   @click=${() => this.addToWishList(this.product)}
                    >
                        <vaadin-icon icon="vaadin:heart" class="text-m"></vaadin-icon>
                    </vaadin-button
                    >
                </div>
            </div>
            <span class="text-center font-size-xs uppercase font-bold"><a class="text-body"
                                                                          href=${'product-view/' + this.product.permanentLink}>${this.product.name}</a>
            </span>
            <div class="price-container flex mt-xs gap-s">
                ${this.discount && this.discount > 0
                        ? html`<span
                                class="sale-price">${ProductUtils.calculateSalePriceRangeOfMinData(this.product)}</span>`
                        : html`<span
                                class="sale-price">${ProductUtils.calculateOldRangeOfMinData(this.product)}</span>`}
            </div>
            ${this.product.variationColors ?
                    html`
                        <div class="flex gap-s mt-s">
                            ${this.product.variationColors.map(colorData => {
                                if (colorData.itemColor.length > 0) {
                                    return html`
                                        <div class="rounded-50 p-s border border-contrast-40 cursor-pointer"
                                             style="background: ${colorData.itemColor}; border-width: 3px"
                                             @click="${() => {
                                                 this.changeVariationImageIfValid(colorData.featuredImagePath);
                                             }}"></div>`;
                                }

                                return '';
                            })}
                        </div>` :
                    html``}

        `;
    }

    async addToWishList(product: ProductGroupMinimalData) {
        let result = await CustomerWishListEndpoint.addItemToWishListFromId(product.id);
        if (result.result) {
            AppNotification.showSuccess("Product added to your wishlist!");
            appStore.updateWishListCount().then();
        } else {
            AppNotification.showError(result.message!);
        }
    }

    connectedCallback() {
        super.connectedCallback();
        this.changeVariationImageIfValid('');
    }

    private changeVariationImageIfValid(imagePath: string) {
        if (!imagePath || imagePath.length <= 0) {
            return;
        }

        this.variationImagePath = "app_uploads/media/" + imagePath.replace(/^.*[\\\/]/, '');
    }
}