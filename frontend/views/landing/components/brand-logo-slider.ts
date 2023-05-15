import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, query, state} from 'lit/decorators.js';
import Swiper, {Autoplay, Navigation} from 'swiper';
import 'swiper/css';
import 'swiper/css/navigation';
import 'swiper/css/pagination';
import Brand from "Frontend/generated/com/xor/holdall/data/model/product/masters/Brand";
import {BrandEndpoint} from "Frontend/generated/endpoints";

@customElement('brand-logo-slider')
export class BrandLogoSlider extends AnimationBase {
    @state()
    loadingData: boolean = false;

    @query('#slider-container')
    sliderContainer: any;
    @state()
    allBrandData: Brand[] = [];
    private slider: any = undefined;

    render() {
        if (this.loadingData) {
            return html`
                <div class="xorapp-page-loading-indicator"></div>`;
        }

        if (!this.allBrandData || this.allBrandData.length <= 0) {
            return html``;
        }

        return html`
            <div id="slider-container" class="swiper">
                <div class="swiper-wrapper">
                    ${this.allBrandData.map(brandData => {
                        return html`${brandData.brandImage && brandData.brandImage.mediaPath!.length > 0
                                ? html`
                                    <div class="swiper-slide">
                                        <img class="image-m"
                                             src="${'app_uploads/media/' + brandData.brandImage.mediaPath!.replace(/^.*[\\\/]/, '')}"
                                             alt="${brandData.brandName}"
                                        /></div>`
                                : html`
                                    <div class="swiper-slide">
                                        <img class="image-m" src="/images/no-image.png"
                                             alt="${brandData.brandName}"/>
                                    </div>`}`;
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
            var container = this.sliderContainer as HTMLElement;
            this.slider = new Swiper(container, {
                modules: [Autoplay, Navigation],
                loop: false,
                slidesPerView: 4,
                autoplay: {
                    delay: 3000,
                    disableOnInteraction: false,
                    pauseOnMouseEnter: true,
                },
                scrollbar: {
                    el: '.swiper-scrollbar',
                },
                navigation: {
                    nextEl: '.swiper-button-next',
                    prevEl: '.swiper-button-prev',
                },
                breakpoints: {
                    1439: {
                        slidesPerView: 8,
                    },
                    1019: {
                        slidesPerView: 6,
                    },
                    300: {
                        slidesPerView: 3,
                    },
                    768: {
                        slidesPerView: 4,
                    },
                },
            });
        }
    }

    async connectedCallback() {
        super.connectedCallback();
        this.allBrandData = await BrandEndpoint.getAllFeatured('');
    }
}