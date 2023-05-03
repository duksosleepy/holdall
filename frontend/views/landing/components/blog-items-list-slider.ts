import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, query, state} from 'lit/decorators.js';
import Swiper, {Autoplay, Navigation} from 'swiper';
import 'swiper/css';
import 'swiper/css/navigation';
import 'swiper/css/pagination';
import BlogData from "Frontend/generated/com/xor/holdall/data/model/blog/BlogData";
import {BlogEndpoint} from "Frontend/generated/endpoints";
import {CommonUIUtils} from "Frontend/utils/common-ui-utils";
import {DateFormatter} from "Frontend/utils/date-formatter";

@customElement('blog-item-list-slider')
export class BlogItemListSlider extends AnimationBase {
    @state()
    loadingData: boolean = false;

    @query('#slider-container')
    sliderContainer: any;

    private slider: any = undefined;

    @state()
    allBlogData: BlogData[] = [];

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
                        return html`
                            <div class="swiper-slide">
                                <div class="flex flex-col blog-container gap-m px-s">
                                    <a href="/blog-view/${blogData.id}">
                                        ${blogData.featuredImage && blogData.featuredImage.mediaPath!.length > 0
                                                ? html`<img
                                                        src="${'app_uploads/media/' + blogData.featuredImage.mediaPath!.replace(/^.*[\\\/]/, '')}"
                                                        alt="${blogData.title}"
                                                />`
                                                : html`<img src="/images/no-image.png"
                                                            alt="${blogData.title}"/>`}
                                    </a>
                                    <div class="flex flex-col gap-xs cursor-pointer">
                                        <h5 class="m-0"><a href="/blog-view/${blogData.id}">${blogData.title}</a></h5>
                                        <span class="text-body">By: ${blogData.authorName}</span>
                                        ${blogData.creationDate ? html`<span
                                                class="text-secondary">${DateFormatter.formatDateFromStr(blogData.creationDate!)}</span>` : ''}
                                        
                                    </div>
                                </div>
                            </div>`;
                    })}
                </div>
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
                modules: [Autoplay],
                loop: false,
                slidesPerView: 3,
                autoplay: {
                    delay: 3000,
                    disableOnInteraction: false,
                    pauseOnMouseEnter: true,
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
                    768: {
                        slidesPerView: 2,
                    },
                    425: {
                        slidesPerView: 1,
                    }
                },
            });
        }
    }

    async connectedCallback() {
        super.connectedCallback();
        this.allBlogData = await BlogEndpoint.getAllBlogData();
    }
}
