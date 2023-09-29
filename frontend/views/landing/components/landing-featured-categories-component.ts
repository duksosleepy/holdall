import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import {ProductCategoryEndpoint} from "Frontend/generated/endpoints";
import ProductCategory from "Frontend/generated/com/xor/holdall/data/model/product/masters/ProductCategory";
import {Router} from "@vaadin/router";
import {translate} from "lit-translate";
import {CommonUIUtils} from "Frontend/utils/common-ui-utils";

@customElement('landing-featured-categories-component')
export class LandingFeaturedCategoriesComponent extends AnimationBase {
    @state()
    loadingData: boolean = false;

    @state()
    featuredCategories: ProductCategory[] = [];
    private slider: any = undefined;

    render() {
        if (this.loadingData) {
            return html`
                <div class="xorapp-page-loading-indicator"></div>`;
        }

        if (!this.featuredCategories || this.featuredCategories.length <= 0) {
            return html``;
        }

        return html`
            <div id="featured-categories-container" class="p-xl">
                <div class="container">
                    <div class="flex px-xl gap-m gap-0-xs flex-col-xs">
                        <h1 class="m-0">${translate("global.categories")}</h1>
                        <span class="text-secondary pt-m pt-0-xs text-m">
                        ${translate("landing.featured-cats.subtitle")}<br/>
                        ${translate("global.best-products")}</span>
                    </div>
                    <div class="p-xl gap-l grid grid-cols-3 grid-cols-2-xs">
                        ${this.featuredCategories.map((cat, index) => {
                            return html`
                            <div @click="${() => {
                                Router.go("/shop/" + cat.id);
                            }}"
                                 class="flex-1 flex flex-col-xs bg-grey bg-grey-hover rounded-l p-l items-center gap-l cursor-pointer">
                                <div class="icon-container">
                                    <img src="${'app_uploads/media/' + cat.catIcon?.mediaPath!.replace(/^.*[\\\/]/, '')}"
                                         alt="${cat.category}">
                                </div>
                                <span class="text-l font-semibold text-center-xs">${CommonUIUtils.getStringSafeCurrentLang(cat.category, cat.categoryVN)}</span>
                            </div>`;
                        })}
                    </div>

                </div>
            </div>
            
        `;
    }

    async connectedCallback() {
        super.connectedCallback();
        this.featuredCategories = await ProductCategoryEndpoint.getTopSixFeaturedCategories();
    }
}