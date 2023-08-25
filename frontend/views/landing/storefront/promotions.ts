import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import "../components/bread-crumb-component";
import PromotionalCoupon from "Frontend/generated/com/xor/holdall/data/model/promotions/PromotionalCoupon";
import {PromotionsEndpoint} from "Frontend/generated/endpoints";
import {ProductItemListSlider} from "Frontend/views/products/product-items-list-slider";
import {Router} from "@vaadin/router";
import {translate} from "lit-translate";

@customElement('promotions-page')
export class Promotions extends AnimationBase {

    @state()
    coupons: PromotionalCoupon[] = [];

    render() {
        return html`
            <div class="px-xl p-m-xs" id="featured-categories-container-other">
                <img class="object-fit-cover w-full rounded-l main-banner"
                     src="/images/page-headers/promotions-header.jpg"
                     alt="Promotions">
                <div class="py-xl my-xl flex justify-between items-start p-0-xs m-0-xs">
                    <div class="flex-1 flex px-xl gap-m mt-xl">
                        <h1 class="m-0-xs font-size-landing">${translate("menus.promotion")}</h1>
                        <span class="text-secondary pt-m text-s">${translate("landing.promotions.title")}.</span>
                    </div>
                </div>

                ${this.coupons && this.coupons.length > 0 ?
                        html`
                            <div class="grid grid-cols-3 gap-l py-xl my-xl grid-cols-1-xs">
                                ${this.coupons.map(coupon => {
                                    let bgImage = '/images/no-image.png';
                                    if (coupon.promotionImage) {
                                        bgImage = '/app_uploads/media/' + coupon.promotionImage.mediaPath!.replace(/^.*[\\\/]/, '')
                                    }
                                    return html`
                                        <div class="cursor-pointer flex flex-col relative w-360 h-360 shadow-xs rounded-l"
                                             @click="${() => {
                                                 Router.go("/promotion-view/" + coupon.id);
                                             }}">
                                            <img class="rounded-l absolute top-0 w-360 h-360 object-fit-cover"
                                                 src="${bgImage}" alt="${coupon.promotionName}">
                                            <div class="p-l z-index-1 ">
                                                <h1 class="text-primary-contrast">${coupon.promotionName}</h1>
                                            </div>
                                        </div>`;
                                })}
                            </div>` :
                        html``}

            </div>
            <div class="flex flex-col gap-xl p-l my-xl">
                <div class="p-l flex gap-l items-end flex-col-xs gap-0-xs items-start-xs">
                    <h1 class="m-0 font-size-landing">${translate("global.new-arrival")}</h1>
                    <span class="text-secondary text-m pt-s">${translate("landing.new-arrival.subtitle")}</span>
                </div>
                <product-item-list-slider
                        .type=${ProductItemListSlider.NEW_ARRIVAL_TYPE}
                ></product-item-list-slider>
                <div class="my-xl"></div>
            </div>
        `;
    }

    async connectedCallback() {
        super.connectedCallback();
        this.coupons = await PromotionsEndpoint.getAllCoupons();
        this.scrollToTop();
    }
}