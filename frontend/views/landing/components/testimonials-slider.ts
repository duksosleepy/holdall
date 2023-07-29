import {HomePageEndpoint} from 'Frontend/generated/endpoints';
import {AnimationBase} from 'Frontend/view';
import {html, PropertyValues} from 'lit';
import {customElement, query, state} from 'lit/decorators.js';
import 'swiper/css';
import 'swiper/css/navigation';
import 'swiper/css/pagination';
import './testimonial-component';
import ClientTestimonial from "Frontend/generated/com/xor/holdall/data/model/testimonial/ClientTestimonial";
import Swiper, {Autoplay, Navigation, Pagination} from "swiper";
@customElement('testimonials-slider')
export class TestimonialsSlider extends AnimationBase {
    @state()
    loadingData: boolean = false;

    @state()
    testimonials: ClientTestimonial[] = [];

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
                    ${this.testimonials && this.testimonials.length > 0
                            ? this.testimonials.map(
                                    (testimonial) => {
                                        return html`
                                            <div class="swiper-slide">
                                                <testimonial-component
                                                        .testimonial="${testimonial}"></testimonial-component>
                                            </div>`;
                                    }
                            )
                            : html``}
                </div>
                <div class="swiper-pagination"></div>
            </div>
        `;
    }

// <testimonial-component
// .testimonial="${testimonial}"></testimonial-component>

    updated(_changedProperties: any): void {
        this.initSlider();
    }

    initSlider() {
        if (this.sliderContainer && !this.slider) {
            let container = this.sliderContainer as HTMLElement;
            this.slider = new Swiper(container, {
                modules: [Navigation, Autoplay, Pagination],
                loop: true,
                slidesPerView: 1,
                autoplay: {
                    delay: 6000,
                    disableOnInteraction: false,
                    pauseOnMouseEnter: true,
                },
                pagination: {
                    el: '.swiper-pagination',
                    type: "bullets",
                    enabled: true
                }
            });
        }
    }

    async connectedCallback() {
        super.connectedCallback();
        this.testimonials = await HomePageEndpoint.getTestimonials();
        // this.initSlider();
    }
}