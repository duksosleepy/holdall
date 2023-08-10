import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, query, state} from 'lit/decorators.js';
import Swiper, {Autoplay, Navigation} from 'swiper';
import 'swiper/css';
import 'swiper/css/navigation';
import 'swiper/css/pagination';
import BlogData from "Frontend/generated/com/xor/holdall/data/model/blog/BlogData";
import {BlogEndpoint, PromotionsEndpoint} from "Frontend/generated/endpoints";
import {DateFormatter} from "Frontend/utils/date-formatter";
import {Router} from "@vaadin/router";
import PromotionalCoupon from "Frontend/generated/com/xor/holdall/data/model/promotions/PromotionalCoupon";

@customElement('promotions-slider')
export class PromotionsSlider extends AnimationBase {
    @state()
    loadingData: boolean = false;

    @query('#slider-container')
    sliderContainer: any;

    @state()
    allPromotionsData: PromotionalCoupon[] = [];

    @state()
    ignore: number = -1;

    private slider: any = undefined;

    render() {
        if (this.loadingData) {
            return html`
                <div class="xorapp-page-loading-indicator"></div>`;
        }

        if (!this.allPromotionsData || this.allPromotionsData.length <= 0) {
            return html``;
        }

        return html`
            <div>
                <h1>Other Promotions</h1>
                <div id="slider-container" class="swiper">
                    <div class="swiper-wrapper">
                        ${this.allPromotionsData.map(coupon => {
                            let bgImage = '/images/no-image.png';
                            if (coupon.promotionImage) {
                                bgImage = '/app_uploads/media/' + coupon.promotionImage.mediaPath!.replace(/^.*[\\\/]/, '')
                            }

                            return html`
                                <div class="swiper-slide">
                                    <div class="flex flex-col relative rounded-l cursor-pointer w-240"
                                         @click="${() => Router.go("/blog-view/" + coupon.id)}">
                                        <img class="rounded-l object-fit-cover w-240 h-150"
                                             src="${bgImage}" alt="${coupon.promotionName}">
                                        <div class="flex flex-col gap-xs py-l z-index-1 ">
                                            <h1 class="m-0">${coupon.promotionName}</h1>
                                            <span class="text-secondary text-s">
                                                    ${DateFormatter.formatDateFromStr(coupon.creationDate!)}
                                                </span>
                                        </div>
                                    </div>
                                </div>`;
                        })}
                    </div>
                    <div class="swiper-button-prev">
                    </div>
                    <div class="swiper-button-next">
                    </div>
                </div>
            </div>
        `;
    }

    updated(_changedProperties: any): void {
        this.initSlider();
    }

    initSlider() {
        if (this.sliderContainer && !this.slider) {
            var container = this.sliderContainer as HTMLElement;
            this.slider = new Swiper(container, {
                modules: [Navigation, Autoplay],
                loop: false,
                slidesPerView: 4,
                autoplay: {
                    delay: 3000,
                    disableOnInteraction: false,
                    pauseOnMouseEnter: true,
                },
                navigation: {
                    nextEl: '.swiper-button-next',
                    prevEl: '.swiper-button-prev',
                },
                breakpoints: {
                    1440: {
                        slidesPerView: 4,
                    },
                    1024: {
                        slidesPerView: 4,
                    },
                    768: {
                        slidesPerView: 2,
                    },
                    300: {
                        slidesPerView: 1,
                    }
                },
            });
        }
    }

    async connectedCallback() {
        super.connectedCallback();
        if (this.ignore > 0) {
            this.allPromotionsData = await PromotionsEndpoint.getAllPromotionsDataBut([this.ignore]);
        } else {
            this.allPromotionsData = await PromotionsEndpoint.getAllCoupons();
        }
    }
}