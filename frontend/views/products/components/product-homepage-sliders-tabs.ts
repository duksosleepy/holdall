import {customElement, state} from 'lit/decorators.js';
import {AnimationBase} from "Frontend/view";
import HomepageProductsSlider from "Frontend/generated/com/xor/holdall/data/model/homepage/HomepageProductsSlider";
import {html} from "lit";
import {ApplicationSettingsEndpoint, HomePageEndpoint, ProductGroupEndpoint} from "Frontend/generated/endpoints";
import {ProductItemListSlider} from "Frontend/views/products/product-items-list-slider";
import '../product-items-list';
import '../product-items-list-slider';
import '@vaadin/tabs';
import '@vaadin/tabsheet';
import {warehouseStore} from "Frontend/stores/warehouse-store";
import ProductGroupMinimalData
    from "Frontend/generated/com/xor/holdall/data/model/product/minimaldata/ProductGroupMinimalData";
import ApplicationSettings from "Frontend/generated/com/xor/holdall/data/model/settings/ApplicationSettings";
import {translate} from "lit-translate";
import {CommonUIUtils} from "Frontend/utils/common-ui-utils";


@customElement('product-homepage-sliders-tabs')
export class ProductHomepageSlidersTabs extends AnimationBase {

    @state()
    homePageSliders: HomepageProductsSlider[] = [];

    @state()
    topSellingItems: ProductGroupMinimalData[] = [];

    private applicationSettings: ApplicationSettings | undefined = undefined;

    render() {
        return html`
            ${this.homePageSliders && this.homePageSliders.length > 0 ? html`
                <div class="p-l flex gap-l items-end flex-col-xs gap-0-xs items-start-xs">
                    <h1 class="m-0">${translate("landing.sliders.title")}</h1>
                    <span class="text-secondary text-m pb-s">${translate("landing.sliders.subtitle")}</span>
                </div>
                <vaadin-tabsheet theme="no-border-bg homepage-tabs">
                    <vaadin-tabs slot="tabs">
                        ${this.homePageSliders.map((slider) => {
                            return html`
                                <vaadin-tab theme="homepage-tabs" id="tab-${slider.id}">
                                    <span class="cursor-pointer text-m">${CommonUIUtils.getStringSafeCurrentLang(slider.sliderName, slider.sliderNameVN)}</span>
                                </vaadin-tab>`;
                        })}

                        ${this.applicationSettings && this.applicationSettings.showSystemGeneratedTopSellingProductSlider ? html`
                            <vaadin-tab theme="homepage-tabs" id="tab-top-selling">
                                <span class="cursor-pointer text-l">${translate("global.best-seller")}</span>
                            </vaadin-tab>` : html``}

                        ${this.applicationSettings && this.applicationSettings.showFeaturedProductSlider ? html`
                            <vaadin-tab theme="homepage-tabs" id="tab-featured">
                                <span class="cursor-pointer text-l">${translate("global.trending")}</span>
                            </vaadin-tab>` : html``}
                    </vaadin-tabs>

                    ${this.homePageSliders.map((slider) => {
                        return html`
                            <div tab="tab-${slider.id}">
                                <product-item-list-slider
                                        .maxSlidesPerView1024="${4}"
                                        .type=${ProductItemListSlider.CATEGORIES_TYPE}
                                        .categories=${slider.categoriesToShow}
                                ></product-item-list-slider>
                            </div>`;
                    })}

                    ${this.applicationSettings && this.applicationSettings.showSystemGeneratedTopSellingProductSlider ? html`
                        <div tab="tab-top-selling">
                            <product-item-list-slider
                                    .maxSlidesPerView1024="${4}"
                                    .items="${this.topSellingItems}"
                                    .type=${ProductItemListSlider.NONE}
                            ></product-item-list-slider>
                        </div>` : html``}

                    ${this.applicationSettings && this.applicationSettings.showFeaturedProductSlider ? html`
                        <div tab="tab-featured">
                            <product-item-list-slider
                                    .maxSlidesPerView1024="${4}"
                                    .type=${ProductItemListSlider.FEATURED_TYPE}
                            ></product-item-list-slider>
                        </div>` : html``}

                </vaadin-tabsheet>
            ` : html``}
        `;
    }

    async connectedCallback() {
        super.connectedCallback();
        this.homePageSliders = await HomePageEndpoint.getHomepageSliders();
        this.applicationSettings = await ApplicationSettingsEndpoint.getApplicationSettings();

        if (this.applicationSettings && this.applicationSettings?.showSystemGeneratedTopSellingProductSlider) {
            this.topSellingItems = await ProductGroupEndpoint.getTopSellingProductsWithLimit(8, warehouseStore.warehouseId);
        }
    }
}