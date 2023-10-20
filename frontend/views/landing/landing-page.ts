import '@vaadin/button';
import '@vaadin/dialog';
import '@vaadin/icon';
import '@vaadin/vaadin-lumo-styles/vaadin-iconset.js';
import '@vaadin/icons';
import '@vaadin/text-field';
import '@vaadin/vertical-layout';
import HomepageBannerMedia from 'Frontend/generated/com/xor/holdall/data/model/homepage/HomepageBannerMedia';
import HomepagePopup from 'Frontend/generated/com/xor/holdall/data/model/homepage/HomepagePopup';
import {HomePageEndpoint, ProductCategoryEndpoint} from 'Frontend/generated/endpoints';
import {appStore} from 'Frontend/stores/app-store';
import {AnimationBase} from 'Frontend/view';
import {html, render} from 'lit';
import {customElement, query, state} from 'lit/decorators.js';
import {guard} from 'lit/directives/guard.js';
import './components/landing-featured-categories-component';
import './components/promotions-items-list-slider';
import './components/blog-items-list-slider';
import './components/brand-logo-slider';
import './components/testimonials-slider';
import '../products/components/product-homepage-sliders-tabs';
import '../products/components/landing-slider-new-arrival';
import Swiper, {Autoplay, Navigation, Pagination} from 'swiper';
import 'swiper/css';
import 'swiper/css/navigation';
import 'swiper/css/pagination';
import {Router} from "@vaadin/router";
import {warehouseStore} from "Frontend/stores/warehouse-store";
import {translate} from "lit-translate";

@customElement('landing-page')
export class LandingPage extends AnimationBase {
    @state()
    featuredCategoriesSize: number = 0;

    @state()
    homePageBanners: HomepageBannerMedia[] = [];

    @state()
    homePagePopup: HomepagePopup | undefined = undefined;

    @query('#swiper')
    sliderContainer: any;
    @state()
    private dialogOpened = false;
    private slider: Swiper | undefined = undefined;

    render() {
        return html`
            <section class="slider-container">
                <div class="flex flex-row">
                    ${this.homePageBanners && this.homePageBanners.length > 0
                            ? this.homePageBanners.length > 1
                                    ? html`
                                        <div id="swiper" class="swiper">
                                            <div class="swiper-wrapper">
                                                ${this.homePageBanners.map(
                                                        (slide) => html`<img @click="${() => Router.go("/shop")}"
                                                                             class="swiper-slide cursor-pointer"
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
            </section>
            <section class="pt-l pb-l pr-s">
                <landing-featured-categories-component></landing-featured-categories-component>
            </section>
            <section class="flex flex-col p-xxxl bg-grey">
                <promotions-item-list-slider></promotions-item-list-slider>
            </section>
            <section>
                <div class="container featured-products">
                    <div class="pb-xl mt-l">
                        ${warehouseStore.warehouseId && warehouseStore.warehouseId > 0 ? html`
                            <product-homepage-sliders-tabs></product-homepage-sliders-tabs>` : html``}
                    </div>
                </div>
            </section>
            <section>
                ${warehouseStore.warehouseId && warehouseStore.warehouseId > 0 ? html`
                    <landing-slider-new-arrival></landing-slider-new-arrival>` : html``}
            </section>

            <section class="flex flex-col p-xxxl bg-grey">
                <brand-logo-slider>
                </brand-logo-slider>
            </section>

            <section class="flex gap-l flex-col-reverse-xs p-xxxl bg-grey">
                <div class="flex flex-col gap-m">
                    <h1 class="mb-0">${translate("menus.about-us")}</h1>
                    <span>${translate("landing.brands.subtitle")}<br/>${translate("global.best-products")}</span>
                    <div>
                        <vaadin-button theme="primary primary-frontend" @click="${() => Router.go("/about-us/")}">
                            ${translate("menus.about-us")}
                        </vaadin-button>
                    </div>
                </div>
                <div class="flex items-center justify-center flex-1">
                    <img src="/images/landing-bg-about.png" alt="About Us" width="100%">
            </section>

            <section id="testimonial-bg" class="p-xxxl">
                <div class="flex flex-col gap-m">
                    <testimonials-slider></testimonials-slider>
                </div>
            </section>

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
                <div class="justify-end" style="height: 70vh; display:flex;">
                    <vaadin-button
                            class="absolute text-primary"
                            theme="tertiary large"
                            @click="${() => (this.dialogOpened = false)}"
                    >
                        <vaadin-icon icon="lumo:cross"></vaadin-icon>
                    </vaadin-button>

                    <img
                            class="w-full"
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
    }

    async connectedCallback() {
        super.connectedCallback();
        this.homePageBanners = await HomePageEndpoint.getHomepageBanners();
        this.homePagePopup = await HomePageEndpoint.getActiveHomepagePopup();
        if (this.homePagePopup && appStore.shallDisplayPopup()) {
            this.dialogOpened = true;
            appStore.setPopupDisplayed(true);
        }
        const cats = await ProductCategoryEndpoint.getFeaturedCategories();
        this.featuredCategoriesSize = cats ? cats.length : 0;
    }
}