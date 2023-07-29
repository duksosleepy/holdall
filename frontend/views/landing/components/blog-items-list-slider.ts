import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, query, state} from 'lit/decorators.js';
import Swiper, {Autoplay, Navigation} from 'swiper';
import 'swiper/css';
import 'swiper/css/navigation';
import 'swiper/css/pagination';
import BlogData from "Frontend/generated/com/xor/holdall/data/model/blog/BlogData";
import {BlogEndpoint} from "Frontend/generated/endpoints";
import {DateFormatter} from "Frontend/utils/date-formatter";
import {Router} from "@vaadin/router";

@customElement('blog-item-list-slider')
export class BlogItemListSlider extends AnimationBase {
    @state()
    loadingData: boolean = false;

    @query('#slider-container')
    sliderContainer: any;

    @state()
    allBlogData: BlogData[] = [];

    @state()
    ignore: number = -1;

    private slider: any = undefined;

    render() {
        if (this.loadingData) {
            return html`
                <div class="xorapp-page-loading-indicator"></div>`;
        }

        if (!this.allBlogData || this.allBlogData.length <= 0) {
            return html``;
        }

        return html`
            <div id="slider-container" class="swiper">
                <div class="swiper-wrapper">
                    ${this.allBlogData.map(blogData => {
                        let bgImage = '/images/no-image.png';
                        if (blogData.featuredImage) {
                            bgImage = '/app_uploads/media/' + blogData.featuredImage.mediaPath!.replace(/^.*[\\\/]/, '')
                        }

                        return html`
                            <div class="swiper-slide">
                                <div class="flex flex-col relative rounded-l cursor-pointer w-240"
                                     @click="${() => Router.go("/blog-view/" + blogData.id)}">
                                    <img class="rounded-l object-fit-cover w-240 h-150"
                                         src="${bgImage}" alt="${blogData.title}">
                                    <div class="flex flex-col gap-xs py-l z-index-1 ">
                                        <h1 class="m-0">${blogData.title}</h1>
                                        <span class="text-secondary text-s">
                                                    ${DateFormatter.formatDateFromStr(blogData.creationDate!)}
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
            this.allBlogData = await BlogEndpoint.getAllBlogDataBut([this.ignore]);
        } else {
            this.allBlogData = await BlogEndpoint.getAllBlogData();
        }
    }
}