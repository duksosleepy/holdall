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
                <vaadin-tabsheet theme="minimal centered no-border-bg">
                    <vaadin-tabs slot="tabs">
                        ${this.homePageSliders.map((slider) => {
                            return html`
                                <vaadin-tab id="tab-${slider.id}">
                                    <span class="cursor-pointer text-m">${slider.sliderName}</span>
                                </vaadin-tab>`;
                        })};
                    </vaadin-tabs>

                    ${this.homePageSliders.map((slider) => {
                        return html`
                            <div tab="tab-${slider.id}">
                                <product-item-list-slider
                                        .type=${ProductItemListSlider.CATEGORIES_TYPE}
                                        .categories=${slider.categoriesToShow}
                                ></product-item-list-slider>
                            </div>`;
                    })};
                </vaadin-tabsheet>
            ` : html``}

            <vaadin-tabsheet theme="minimal centered no-border-bg">
                <vaadin-tabs slot="tabs">
                    ${this.applicationSettings && this.applicationSettings.showSystemGeneratedNewArrivalsProductSlider ?
                            html`
                                <vaadin-tab id="tab-new-arrivals">
                                    <span class="cursor-pointer text-l">New Arrivals</span>
                                </vaadin-tab>` : html``}

                    ${this.applicationSettings && this.applicationSettings.showSystemGeneratedTopSellingProductSlider ? html`
                        <vaadin-tab id="tab-top-selling">
                            <span class="cursor-pointer text-l">Top Selling</span>
                        </vaadin-tab>` : html``}

                    ${this.applicationSettings && this.applicationSettings.showFeaturedProductSlider ? html`
                        <vaadin-tab id="tab-featured">
                            <span class="cursor-pointer text-l">Featured</span>
                        </vaadin-tab>` : html``}
                </vaadin-tabs>
                ${this.applicationSettings && this.applicationSettings.showSystemGeneratedNewArrivalsProductSlider ?
                        html`
                            <div tab="tab-new-arrivals">
                                <product-item-list-slider
                                        .type=${ProductItemListSlider.NEW_ARRIVAL_TYPE}
                                ></product-item-list-slider>
                            </div>` : html``}

                ${this.applicationSettings && this.applicationSettings.showSystemGeneratedTopSellingProductSlider ? html`
                    <div tab="tab-top-selling">
                        <product-item-list-slider
                                .items="${this.topSellingItems}"
                                .type=${ProductItemListSlider.NONE}
                        ></product-item-list-slider>
                    </div>` : html``}

                ${this.applicationSettings && this.applicationSettings.showFeaturedProductSlider ? html`
                    <div tab="tab-featured">
                        <product-item-list-slider
                                .type=${ProductItemListSlider.FEATURED_TYPE}
                        ></product-item-list-slider>
                    </div>` : html``}
            </vaadin-tabsheet>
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