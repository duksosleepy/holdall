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
import './components/promotions-items-list-slider';
import './components/blog-items-list-slider';
import './components/brand-logo-slider';
import '../products/components/product-homepage-sliders-tabs';
import Swiper, {Autoplay, Navigation, Pagination} from 'swiper';
import 'swiper/css';
import 'swiper/css/navigation';
import 'swiper/css/pagination';
import {Router} from "@vaadin/router";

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

        let sliderHeightClass = "max-h-60vh";
        if (window.screen.width > 1024 && window.screen.width < 1500) {
            sliderHeightClass = "max-h-65vh";
        } if (window.screen.width > 1500 && window.screen.width < 2000) {
            sliderHeightClass = "max-h-72vh";
        } else if (window.screen.width > 2000) {
            sliderHeightClass = "max-h-100vh";
        }

        return html`
            <section class="slider-container ${sliderHeightClass}">
                <div class="flex flex-row">
                    ${this.homePageBanners && this.homePageBanners.length > 0
                            ? this.homePageBanners.length > 1
                                    ? html`
                                        <div id="swiper" class="swiper">
                                            <div class="swiper-wrapper">
                                                ${this.homePageBanners.map(
                                                        (slide) => html` <img @click="${() => Router.go("/shop")}"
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
                <section class="flex p-l border-t border-b border-contrast-30">
                    <div class="container flex flex-1 ">
                        <div class="flex flex-1 gap-m justify-between">
                            <div class="flex gap-m items-center justify-center">
                                <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24"
                                     width="32" height="32" fill="#00000040">
                                    <path fill="none" d="M0 0H24V24H0z"></path>
                                    <path d="M12 13c1.657 0 3 1.343 3 3 0 .85-.353 1.616-.92 2.162L12.17 20H15v2H9v-1.724l3.693-3.555c.19-.183.307-.438.307-.721 0-.552-.448-1-1-1s-1 .448-1 1H9c0-1.657 1.343-3 3-3zm6 0v4h2v-4h2v9h-2v-3h-4v-6h2zM4 12c0 2.527 1.171 4.78 3 6.246v2.416C4.011 18.933 2 15.702 2 12h2zm8-10c5.185 0 9.449 3.947 9.95 9h-2.012C19.446 7.054 16.08 4 12 4 9.25 4 6.824 5.387 5.385 7.5H8v2H2v-6h2V6c1.824-2.43 4.729-4 8-4z"></path>
                                </svg>
                                <span class="text-body text-m font-semibold mt-xs"> 24/7 customer support </span>
                            </div>
                            <div class="flex gap-m items-center justify-center">
                                <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" width="36" height="36"
                                     fill="#00000040">
                                    <path fill="none" d="M0 0h24v24H0z"></path>
                                    <path d="M8.965 18a3.5 3.5 0 0 1-6.93 0H1V6a1 1 0 0 1 1-1h14a1 1 0 0 1 1 1v2h3l3 4.056V18h-2.035a3.5 3.5 0 0 1-6.93 0h-5.07zM15 7H3v8.05a3.5 3.5 0 0 1 5.663.95h5.674c.168-.353.393-.674.663-.95V7zm2 6h4v-.285L18.992 10H17v3zm.5 6a1.5 1.5 0 1 0 0-3.001 1.5 1.5 0 0 0 0 3.001zM7 17.5a1.5 1.5 0 1 0-3 0 1.5 1.5 0 0 0 3 0z"></path>
                                </svg>

                                <span class="text-body text-m font-semibold mt-xs"> Free shipping </span>
                            </div>
                            <div class="flex gap-m items-center justify-center">
                                <svg viewBox="0 0 24 24" width="32" height="32"
                                     fill="#00000040">
                                    <path fill="none" d="M0 0h24v24H0z"></path>
                                    <path d="M5.828 7l2.536 2.536L6.95 10.95 2 6l4.95-4.95 1.414 1.414L5.828 5H13a8 8 0 1 1 0 16H4v-2h9a6 6 0 1 0 0-12H5.828z"></path>
                                </svg>

                                <span class="text-body text-m font-semibold mt-xs"> Free returns up to 30 days </span>
                            </div>
                            <div class="flex gap-m items-center justify-end">
                                <svg viewBox="0 0 24 24" width="36" height="36"
                                     fill="#00000040">
                                    <path fill="none" d="M0 0h24v24H0z"></path>
                                    <path d="M11 2l7.298 2.28a1 1 0 0 1 .702.955V7h2a1 1 0 0 1 1 1v2H9V8a1 1 0 0 1 1-1h7V5.97l-6-1.876L5 5.97v7.404a4 4 0 0 0 1.558 3.169l.189.136L11 19.58 14.782 17H10a1 1 0 0 1-1-1v-4h13v4a1 1 0 0 1-1 1l-3.22.001c-.387.51-.857.96-1.4 1.33L11 22l-5.38-3.668A6 6 0 0 1 3 13.374V5.235a1 1 0 0 1 .702-.954L11 2z"></path>
                                </svg>

                                <span class="text-body text-m font-semibold mt-xs"> Secure & worry-free shopping </span>
                            </div>
                        </div>
                    </div>
                </section>
            </section>

            <section class="pt-l pb-l pr-s">
                <promotions-item-list-slider></promotions-item-list-slider>
            </section>
            <section>
                <div class="container featured-products">
                    <div class="pb-xl mt-l">
                        <product-homepage-sliders-tabs></product-homepage-sliders-tabs>
                    </div>
                </div>
            </section>

            <section class="border-t border-contrast-30 flex flex-col gap-m mt-l mb-xl">
                <h2 class="uppercase my-l mx-s text-center">Latest Posts</h2>
                <blog-item-list-slider>
                </blog-item-list-slider>
            </section>

            <section class="border-t border-contrast-30 flex flex-col mt-l">
                <h2 class="uppercase mt-l mb-0 mx-s text-center">Brands</h2>
                <brand-logo-slider>
                </brand-logo-slider>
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
                <div class="justify-end" style="width: 60vw; display:flex;">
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
