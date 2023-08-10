import ProductCategory from 'Frontend/generated/com/xor/holdall/data/model/product/masters/ProductCategory';
import ProductGroupMinimalData
    from 'Frontend/generated/com/xor/holdall/data/model/product/minimaldata/ProductGroupMinimalData';
import {ProductGroupEndpoint} from 'Frontend/generated/endpoints';
import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, property, query, state} from 'lit/decorators.js';
import Swiper, {Autoplay, Navigation} from 'swiper';
import 'swiper/css';
import 'swiper/css/navigation';
import 'swiper/css/pagination';
import './product-item-small';
import {warehouseStore} from "Frontend/stores/warehouse-store";

@customElement('product-item-list-slider')
export class ProductItemListSlider extends AnimationBase {
    public static NEW_ARRIVAL_TYPE = 'NEW_ARRIVALS';
    public static FEATURED_TYPE = 'FEATURED_TYPE';
    public static CATEGORIES_TYPE = 'CATEGORIES_TYPE';
    public static NONE = 'NONE';

    @property()
    type: 'NEW_ARRIVALS' | 'FEATURED_TYPE' | 'CATEGORIES_TYPE' | 'NONE' = 'NONE';

    @state()
    maxSlidesPerView300: number = 2;

    @state()
    maxSlidesPerView425: number = 2;

    @state()
    maxSlidesPerView768: number = 4;

    @state()
    maxSlidesPerView1024: number = 5;

    @state()
    maxSlidesPerView1440: number = 6;

    @state()
    loadingData: boolean = false;

    @state()
    items: ProductGroupMinimalData[] = [];

    @state()
    categories: (ProductCategory | undefined)[] = [];

    @query('#slider-container')
    sliderContainer: any;

    private slider: any = undefined;

    render() {
        if (this.loadingData) {
            return html`
                <div class="xorapp-page-loading-indicator"></div>`;
        }

        return html`
            <div id="slider-container" class="swiper">
                <div class="swiper-wrapper">
                    ${this.items && this.items.length > 0
                            ? this.items.map(
                                    (item) =>
                                            html`
                                                <div class="swiper-slide">
                                                    <product-item-small .showNewLabel="${this.type === "NEW_ARRIVALS"}" class="pl-s pr-s"
                                                                        .product=${item}></product-item-small>
                                                </div>`
                            )
                            : html``}
                </div>
                <div class="swiper-button-prev">
                </div>
                <div class="swiper-button-next">
                </div>
                <div class="swiper-scrollbar"></div>
            </div>
        `;
    }

    async refreshProductsData() {
        if (this.type == ProductItemListSlider.NONE) {
            return;
        }

        this.loadingData = true;
        if (this.type == ProductItemListSlider.NEW_ARRIVAL_TYPE) {
            this.items = await ProductGroupEndpoint.getNewArrivals(warehouseStore.warehouseId);
        } else if (this.type == ProductItemListSlider.FEATURED_TYPE) {
            this.items = await ProductGroupEndpoint.getFeaturedProducts(warehouseStore.warehouseId);
        } else if (this.type == ProductItemListSlider.CATEGORIES_TYPE) {
            this.items = await ProductGroupEndpoint.getByCategories(this.categories, warehouseStore.warehouseId);
        }
        this.loadingData = false;
        this.initSlider();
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
                slidesPerView: 1,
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
                    300: {
                        slidesPerView: this.maxSlidesPerView300,
                    },
                    425: {
                        slidesPerView: this.maxSlidesPerView425,
                    },
                    768: {
                        slidesPerView: this.maxSlidesPerView768,
                    },
                    1024: {
                        slidesPerView: this.maxSlidesPerView1024,
                    },
                    1440: {
                        slidesPerView: this.maxSlidesPerView1440,
                    },
                },
            });
        }
    }

    connectedCallback(): void {
        super.connectedCallback();
        this.refreshProductsData();
    }
}