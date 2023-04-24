import '@vaadin/button';
import '@vaadin/dialog';
import '@vaadin/icon';
import '@vaadin/vaadin-lumo-styles/vaadin-iconset';
import '@vaadin/text-field';
import '@vaadin/vertical-layout';
import HomepageBannerMedia from 'Frontend/generated/com/xor/holdall/data/model/homepage/HomepageBannerMedia';
import HomepagePopup from 'Frontend/generated/com/xor/holdall/data/model/homepage/HomepagePopup';
import {HomePageEndpoint, ProductCategoryEndpoint, ProductGroupEndpoint} from 'Frontend/generated/endpoints';
import {appStore} from 'Frontend/stores/app-store';
import {AnimationBase} from 'Frontend/view';
import {html, render} from 'lit';
import {customElement, query, state} from 'lit/decorators.js';
import {guard} from 'lit/directives/guard.js';
import '../products/product-items-list';
import ProductGroupMinimalData
  from 'Frontend/generated/com/xor/holdall/data/model/product/minimaldata/ProductGroupMinimalData';
import HomepageProductsSlider from 'Frontend/generated/com/xor/holdall/data/model/homepage/HomepageProductsSlider';
import {ProductItemListSlider} from '../products/product-items-list-slider';
import '../products/product-items-list-slider';
import Swiper, {Autoplay, Navigation, Pagination} from 'swiper';
import 'swiper/css';
import 'swiper/css/navigation';
import 'swiper/css/pagination';

@customElement('landing-page')
export class LandingPage extends AnimationBase {
    @state()
    featuredCategoriesSize: number = 0;

    @state()
    homePageBanners: HomepageBannerMedia[] = [];

    @state()
    homePagePopup: HomepagePopup | undefined = undefined;

    @state()
    homePageSliders: HomepageProductsSlider[] = [];

    @state()
    items: ProductGroupMinimalData[] = [];

    @state()
    topSellingItems: ProductGroupMinimalData[] = [];

    @state()
    featuredItems: ProductGroupMinimalData[] = [];
    @query('#swiper')
    sliderContainer: any;
    @state()
    private dialogOpened = false;
    private slider: Swiper | undefined = undefined;

    render() {
        return html`
            <div class="container slider-container">
                <div class="p-l flex flex-row">
                    ${this.featuredCategoriesSize > 0 ? html`
                        <div class="featured-gap"></div>` : ''}
                    ${this.homePageBanners && this.homePageBanners.length > 0
                            ? this.homePageBanners.length > 1
                                    ? html`
                                        <div id="swiper" class="swiper">
                                            <div class="swiper-wrapper">
                                                ${this.homePageBanners.map(
                                                        (slide) => html` <img
                                                                class="swiper-slide"
                                                                src="${'app_uploads/media/' + slide.bannerImage.mediaPath!.replace(/^.*[\\\/]/, '')}"
                                                                alt="${slide.alternateText}"
                                                        />`
                                                )}
                                            </div>
                                            <div class="swiper-pagination"></div>
                                            <div class="swiper-button-prev"></div>
                                            <div class="swiper-button-next"></div>
                                        </div>`
                                    : html`<img
                                            src="${'app_uploads/media/' +
                                            this.homePageBanners[0].bannerImage.mediaPath!.replace(/^.*[\\\/]/, '')}"
                                            alt="Main Banner"
                                    />`
                            : html``}
                </div>
            </div>
            <div class="container featured-products">
                ${this.homePageSliders && this.homePageSliders.length > 0
                        ? this.homePageSliders.map((slider) => {
                            return html`
                                <div class="flex flex-col">
                                    <h4 class="tab-title">${slider.sliderName}</h4>
                                    <product-item-list-slider
                                            .type=${ProductItemListSlider.CATEGORIES_TYPE}
                                            .categories=${slider.categoriesToShow}
                                    ></product-item-list-slider>
                                </div>`;
                        })
                        : html`
                            <div class="flex flex-col">
                                <h4 class="tab-title">New Arrivals</h4>
                                <product-item-list .items=${this.items}></product-item-list>
                            </div>
                            <div class="flex flex-col">
                                <h4 class="tab-title">Top Selling</h4>
                                <product-item-list .items=${this.topSellingItems}></product-item-list>
                            </div>
                            <div class="flex flex-col">
                                <h4 class="tab-title">Featured</h4>
                                <product-item-list .items=${this.featuredItems}></product-item-list>
                            </div>`}
            </div>
            <vaadin-dialog
                    theme="no-padding"
                    .opened="${this.dialogOpened}"
                    @opened-changed="${(e: CustomEvent) => (this.dialogOpened = e.detail.value)}"
                    .renderer="${guard(this.homePagePopup, () => this.dialogRenderer)}"
            ></vaadin-dialog>`;
    }

    updated(_changedProperties: any): void {
        if (this.sliderContainer && !this.slider) {
            var container = this.sliderContainer as HTMLElement;
            this.slider = new Swiper(container, {
                modules: [Navigation, Pagination, Autoplay],
                autoplay: {
                    delay: 3000,
                    disableOnInteraction: false,
                    pauseOnMouseEnter: true,
                },
                loop: true,
                pagination: {
                    el: '.swiper-pagination',
                },
                navigation: {
                    nextEl: '.swiper-button-next',
                    prevEl: '.swiper-button-prev',
                },
                breakpoints: {
                    426: {
                        slidesPerView: 1,
                    },
                },
            });
        }
    }

    dialogRenderer = (root: HTMLElement) => {
        render(
            html`
                <div class="justify-end" style="width: 60vw; display:flex;">
                    <vaadin-button
                            class="absolute text-primary-contrast"
                            theme="tertiary large"
                            @click="${() => (this.dialogOpened = false)}"
                    >
                        <vaadin-icon icon="lumo:cross"></vaadin-icon>
                    </vaadin-button>

                    <img
                            class="w-full "
                            src="${'app_uploads/media/' + this.homePagePopup?.popUMedia.mediaPath!.replace(/^.*[\\\/]/, '')}"
                            alt="Main Banner"
                    />
                </div>
            `,
            root
        );
    };

    disconnectedCallback(): void {
        super.disconnectedCallback();
        appStore.expandedMenu = false;
    }

    async connectedCallback() {
        super.connectedCallback();
        this.homePageBanners = await HomePageEndpoint.getHomepageBanners();
        this.homePagePopup = await HomePageEndpoint.getActiveHomepagePopup();
        if (this.homePagePopup && appStore.shallDisplayPopup()) {
            this.dialogOpened = true;
            appStore.setPopupDisplayed(true);
        }
        this.homePageSliders = await HomePageEndpoint.getHomepageSliders();
        if (!this.homePageSliders || this.homePageSliders.length <= 0) {
            this.items = await ProductGroupEndpoint.getNewArrivals(appStore.warehouseId);
            this.topSellingItems = await ProductGroupEndpoint.getTopSellingProductsWithLimit(8, appStore.warehouseId);
            this.featuredItems = await ProductGroupEndpoint.getFeaturedProducts(appStore.warehouseId);
        }

        const cats = await ProductCategoryEndpoint.getFeaturedCategories();
        this.featuredCategoriesSize = cats ? cats.length : 0;
        appStore.expandedMenu = true;
    }
}
