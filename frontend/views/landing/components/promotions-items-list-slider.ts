import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, query, state} from 'lit/decorators.js';
import Swiper, {Autoplay, Navigation} from 'swiper';
import 'swiper/css';
import 'swiper/css/navigation';
import 'swiper/css/pagination';
import PromotionalCoupon from "Frontend/generated/com/xor/holdall/data/model/promotions/PromotionalCoupon";
import {PromotionsEndpoint} from "Frontend/generated/endpoints";
import {Router} from "@vaadin/router";

@customElement('promotions-item-list-slider')
export class PromotionsItemListSlider extends AnimationBase {
    @state()
    loadingData: boolean = false;

    @query('#slider-container')
    sliderContainer: any;

    private slider: any = undefined;

    @state()
    promotions: PromotionalCoupon[] = [];

    render() {
        if (this.loadingData) {
            return html`
                <div class="xorapp-page-loading-indicator"></div>`;
        }

        if (!this.promotions || this.promotions.length <= 0) {
            return html``;
        }

        return html`
            <div id="slider-container" class="swiper">
                <div class="swiper-wrapper">
                    ${this.promotions.map(promotion => {
                        return html`
                            <div class="swiper-slide cursor-pointer">
                                <div class="promotion flex flex-col items-center justify-center gap-s ${!promotion.showOverlayText ? 'no-overlay' : ''}"
                                     @click="${(evt: CustomEvent) => Router.go('/shop')}">
                                    ${promotion.promotionImage && promotion.promotionImage.mediaPath!.length > 0
                                            ? html`<img
                                                    src="${'app_uploads/media/' + promotion.promotionImage.mediaPath!.replace(/^.*[\\\/]/, '')}"
                                                    alt="${promotion.promotionName}"
                                            />`
                                            : html`<img src="/images/no-image.png" alt="${promotion.promotionName}"/>`}
                                    ${promotion.showOverlayText ? html`
                                        <h2 class="text-primary-contrast mb-0">${promotion.promotionName}</h2>
                                    ` : ''}

                                </div>
                            </div>`;
                    })}
                </div>
                <div class="swiper-button-prev"></div>
                <div class="swiper-button-next"></div>
                <div class="swiper-scrollbar"></div>
            </div>
        `;
    }

    updated(_changedProperties: any): void {
        this.initSlider();
    }

    initSlider() {
        if (this.sliderContainer && !this.slider) {
            let container = this.sliderContainer as HTMLElement;
            this.slider = new Swiper(container, {
                modules: [Navigation, Autoplay],
                loop: false,
                slidesPerView: 3,
                autoplay: {
                    delay: 3000,
                    disableOnInteraction: false,
                    pauseOnMouseEnter: true,
                },
                navigation: {
                    nextEl: '.swiper-button-next',
                    prevEl: '.swiper-button-prev',
                },
                scrollbar: {
                    el: '.swiper-scrollbar',
                },
                breakpoints: {
                    1440: {
                        slidesPerView: 3,
                    },
                    1024: {
                        slidesPerView: 2,
                    },
                    425: {
                        slidesPerView: 1,
                    },
                    768: {
                        slidesPerView: 2,
                    }
                },
            });
        }
    }

    async connectedCallback() {
        super.connectedCallback();
        this.promotions = await PromotionsEndpoint.getAllCoupons();
    }
}
