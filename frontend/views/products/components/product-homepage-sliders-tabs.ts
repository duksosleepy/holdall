import {customElement, state} from 'lit/decorators.js';
import {AnimationBase} from "Frontend/view";
import HomepageProductsSlider from "Frontend/generated/com/xor/holdall/data/model/homepage/HomepageProductsSlider";
import ProductGroupMinimalData
    from "Frontend/generated/com/xor/holdall/data/model/product/minimaldata/ProductGroupMinimalData";
import {html} from "lit";
import {HomePageEndpoint, ProductGroupEndpoint} from "Frontend/generated/endpoints";
import {appStore} from "Frontend/stores/app-store";
import {ProductItemListSlider} from "Frontend/views/products/product-items-list-slider";
import '../product-items-list';
import '../product-items-list-slider';
import '@vaadin/tabs';
import '@vaadin/tabsheet';


@customElement('product-homepage-sliders-tabs')
export class ProductHomepageSlidersTabs extends AnimationBase {

    @state()
    homePageSliders: HomepageProductsSlider[] = [];

    @state()
    items: ProductGroupMinimalData[] = [];

    @state()
    topSellingItems: ProductGroupMinimalData[] = [];

    @state()
    featuredItems: ProductGroupMinimalData[] = [];

    render() {
        return html`
            ${this.homePageSliders && this.homePageSliders.length > 0 ? html`
                <vaadin-tabsheet theme="minimal centered no-border-bg">
                    <vaadin-tabs slot="tabs">
                        ${this.homePageSliders.map((slider) => {
                            return html`
                                <vaadin-tab id="tab-${slider.id}">
                                    <span class="cursor-pointer text-xl">${slider.sliderName}</span>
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
            ` : html`
                <vaadin-tabsheet theme="minimal centered no-border-bg">
                    <vaadin-tabs slot="tabs">
                        <vaadin-tab id="tab-new-arrivals">
                            <span class="cursor-pointer text-xl">New Arrivals</span>
                        </vaadin-tab>
                        <vaadin-tab id="tab-top-selling">
                            <span class="cursor-pointer text-xl">Top Selling</span>
                        </vaadin-tab>
                        <vaadin-tab id="tab-featured">
                            <span class="cursor-pointer text-xl">Featured</span>
                        </vaadin-tab>
                    </vaadin-tabs>
                    <div tab="tab-new-arrivals">
                        <product-item-list-slider
                                .type=${ProductItemListSlider.NEW_ARRIVAL_TYPE}
                        ></product-item-list-slider>
                    </div>
                    <div tab="tab-top-selling">
                        <product-item-list-slider
                                .items="${this.topSellingItems}"
                                .type=${ProductItemListSlider.NONE}
                        ></product-item-list-slider>
                    </div>
                    <div tab="tab-featured">
                        <product-item-list-slider
                                .type=${ProductItemListSlider.FEATURED_TYPE}
                        ></product-item-list-slider>
                    </div>
                </vaadin-tabsheet>
            `}
        `;
    }

    async connectedCallback() {
        super.connectedCallback();
        this.homePageSliders = await HomePageEndpoint.getHomepageSliders();
        if (!this.homePageSliders || this.homePageSliders.length <= 0) {
            this.items = await ProductGroupEndpoint.getNewArrivals(appStore.warehouseId);
            this.topSellingItems = await ProductGroupEndpoint.getTopSellingProductsWithLimit(8, appStore.warehouseId);
            this.featuredItems = await ProductGroupEndpoint.getFeaturedProducts(appStore.warehouseId);
        }
    }
}
