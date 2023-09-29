import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, query, state} from 'lit/decorators.js';
import Brand from "Frontend/generated/com/xor/holdall/data/model/product/masters/Brand";
import {BrandEndpoint} from "Frontend/generated/endpoints";
import {translate} from "lit-translate";

@customElement('brand-logo-slider')
export class BrandLogoSlider extends AnimationBase {
    @state()
    loadingData: boolean = false;

    @state()
    allBrandData: Brand[] = [];

    render() {
        if (this.loadingData) {
            return html`
                <div class="xorapp-page-loading-indicator"></div>`;
        }

        if (!this.allBrandData || this.allBrandData.length <= 0) {
            return html``;
        }

        return html`
            <div class="container">
                <div class="flex gap-m flex-col-xs gap-0-xs items-start-xs">
                    <h1 class="m-0">${translate("global.brands")}</h1>
                    <span class="text-secondary pt-m text-m pt-0-xs">${translate("landing.brands.subtitle")}<br/>${translate("global.best-products")}</span>
                </div>
                <div class="pt-xl grid grid-cols-5 grid-cols-2-xs gap-m">
                    ${this.allBrandData.map(brandData => {
                        return html`${brandData.brandImage && brandData.brandImage.mediaPath!.length > 0
                                ? html`
                                    <div class="flex justify-center">
                                        <img width="100%" src="${'app_uploads/media/' + brandData.brandImage.mediaPath!.replace(/^.*[\\\/]/, '')}"
                                             alt="${brandData.brandName}"
                                        /></div>`
                                : html`
                                    <div class="flex justify-center">
                                        <img class="" src="/images/no-image.png"
                                             alt="${brandData.brandName}"/>
                                    </div>`}`;
                    })}
                </div>
            </div>
        `;
    }

    async connectedCallback() {
        super.connectedCallback();
        this.allBrandData = await BrandEndpoint.getAllFeatured('');
    }
}