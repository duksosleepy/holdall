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
import "../../components/rating-display";
import {CommonUIUtils} from "Frontend/utils/common-ui-utils";

@customElement('product-item-small')
export class ProductItemSmall extends AnimationBase {
    @state()
    product: ProductGroupMinimalData = {} as ProductGroupMinimalData;

    @state()
    variationImagePath = "";

    @state()
    showNewLabel = false;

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
                                                class="object-fit-cover"
                                                src="${'app_uploads/media/' + this.product.featuredImage.mediaPath!.replace(/^.*[\\\/]/, '')}"
                                                alt="${this.product.name}"
                                        />`
                                        : html`<img src="/images/no-image.png" alt="${this.product.name}"/>`}
                            </a>` :
                        html`
                            <a href=${'product-view/' + this.product.permanentLink}>
                                <img class="object-fit-cover"
                                     src="${this.variationImagePath}"
                                     alt="${this.product.name}"/>
                            </a>`}


                ${this.stockAvailable
                        ? html`${
                                this.showNewLabel ? html`
                                    <div class="product-labels labels-rounded">
                                        <div>
                                            <svg xmlns="http://www.w3.org/2000/svg" width="41" height="40" viewBox="0 0 41 40" fill="none">
                                                <path d="M17.079 0.243221L0.308715 16.9003C0.151573 17.0568 0.063451 17.2689 0.0638441 17.49L0.0638441 39.1442C0.063058 39.6041 0.437794 39.9777 0.900887 39.9785C1.12414 39.9789 1.33835 39.8908 1.49605 39.7338L40.0676 1.42255C40.2247 1.26608 40.3128 1.05392 40.3124 0.832882C40.3123 0.723724 40.2907 0.615585 40.2487 0.514706C40.119 0.203243 39.8133 8.39233e-05 39.4739 3.8147e-06L17.6726 3.8147e-06C17.4501 -0.000385284 17.2365 0.087059 17.079 0.243221Z" fill="#4FADE9"/>
                                            </svg>
                                            <div class="label-content text-white">
                                                New
                                            </div>
                                        </div>
                                    </div>` : this.discount > 0
                                        ? html`
                                            <div class="product-labels labels-rounded">
                                                <div>
                                                    <svg xmlns="http://www.w3.org/2000/svg" width="41" height="40"
                                                         viewBox="0 0 41 40" fill="none">
                                                        <path d="M17.079 0.243221L0.308715 16.9003C0.151573 17.0568 0.063451 17.2689 0.0638441 17.49L0.0638441 39.1442C0.063058 39.6041 0.437794 39.9777 0.900887 39.9785C1.12414 39.9789 1.33835 39.8908 1.49605 39.7338L40.0676 1.42255C40.2247 1.26608 40.3128 1.05392 40.3124 0.832882C40.3123 0.723724 40.2907 0.615585 40.2487 0.514706C40.119 0.203243 39.8133 8.39233e-05 39.4739 3.8147e-06L17.6726 3.8147e-06C17.4501 -0.000385284 17.2365 0.087059 17.079 0.243221Z"
                                                              fill="#F0506E"/>
                                                    </svg>
                                                    <div class="label-content text-white">
                                                        ${this.hasVariations ? '-' + this.discount : '-' + this.discount}
                                                            %
                                                    </div>
                                                </div>
                                            </div>`
                                        : ''}`
                        : html`
                            <div class="product-labels labels-rounded">
                                <span class="out-of-stock product-label">Out Of Stock</span>
                            </div>`}

                <div class="view-product-button pt-s pb-s flex flex-col items-center justify-center gap-m">
                    <vaadin-button theme="contrast round"
                                   @click=${() => Router.go('product-view/' + this.product.permanentLink)}>
                        <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none">
                            <path d="M12.8492 18.5005C12.2183 18.6634 11.5568 18.75 10.875 18.75C6.52576 18.75 3 15.2242 3 10.875C3 6.52576 6.52576 3 10.875 3C15.2242 3 18.75 6.52576 18.75 10.875C18.75 11.6115 18.6489 12.3244 18.4598 13.0005C18.2605 13.7131 17.9636 14.3849 17.5842 15.0005C17.3163 15.4352 17.0074 15.8419 16.6628 16.2152"
                                  stroke="#010626" stroke-linecap="round" stroke-linejoin="round"/>
                            <path d="M16.4431 16.4434L20.9994 20.9997" stroke="#010626" stroke-linecap="round"
                                  stroke-linejoin="round"/>
                        </svg>
                    </vaadin-button>
                    <vaadin-button theme="contrast round"
                                   @click=${() => this.addToWishList(this.product)}>
                        <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none">
                            <path d="M12 20.25C12 20.25 2.625 15 2.625 8.62501C2.62519 7.49826 3.01561 6.40635 3.72989 5.53493C4.44416 4.66351 5.4382 4.06636 6.54299 3.84501C7.64778 3.62367 8.79514 3.79179 9.78999 4.32079C10.7848 4.84979 11.5658 5.70702 12 6.74673C12.4342 5.70701 13.2152 4.84979 14.21 4.32079C15.2049 3.79179 16.3522 3.62367 17.457 3.84501C18.5618 4.06636 19.5558 4.66351 20.2701 5.53493C20.9844 6.40635 21.3748 7.49826 21.375 8.62501C21.375 11.2103 19.8331 13.6107 18 15.5508C17.0195 16.5885 15.9558 17.4946 15 18.2269C13.3364 19.5016 12 20.25 12 20.25Z"
                                  stroke="#010626" stroke-linecap="round" stroke-linejoin="round"/>
                            <path d="M16 6C16.8249 6.16098 17.5671 6.59527 18.1005 7.22903C18.6338 7.86279 18.9253 8.6569 18.9254 9.47636"
                                  stroke="#010626" stroke-linecap="round" stroke-linejoin="round"/>
                        </svg>
                    </vaadin-button
                    >
                </div>
            </div>
            <span class="text-l pl-m">
                <a class="text-body font-bold" href=${'product-view/' + this.product.permanentLink}>${CommonUIUtils.getStringSafeCurrentLang(this.product.name, this.product.nameVN)}</a>
            </span>
            <span class="text-m text-secondary pl-m">
                ${CommonUIUtils.getStringSafeCurrentLang(this.product.brandStr, this.product.brandStrVN)}
            </span>
            <div class="price-container flex flex-col mt-xs pl-m">
                <span
                        class="sale-price">${ProductUtils.calculateSalePriceRangeOfMinData(this.product)}</span>
                ${this.discount && this.discount > 0
                        ? html`<span
                                class="text-secondary text-line-through">${ProductUtils.calculateOldRangeOfMinData(this.product)}</span>`
                        : ''}
            </div>
            <div class="pl-m">
                <rating-display .rating=${this.product.averageRating}
                                .totalReviews="${this.product.totalReviews}"></rating-display>
            </div>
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