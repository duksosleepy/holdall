import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement} from 'lit/decorators.js';
import "@vaadin/button";
import {Router} from "@vaadin/router";
import {translate} from "lit-translate";

@customElement('promotions-item-list-slider')
export class PromotionsItemListSlider extends AnimationBase {
    private slider: any = undefined;

    render() {
        return html`
            <div id="promotions-section" class="bg-grey">
                <div class="container flex flex-col-xs gap-l ">
                    <div>
                        <h1 class="mb-l mr-l">${translate("landing.promotions.title")}</h1>
                        <vaadin-button theme="outlined primary shop-page"
                                       @click="${() => Router.go("/promotions")}">${translate("global.see-more")}
                        </vaadin-button>
                    </div>
                    <div class="pt-xl pb-xl flex flex-col gap-xl flex-1 items-center justify-center">
                        <div class="flex flex-col-xs gap-xl">
                            <img class="pb-xl pb-0-xs" src="/images/promotion_images/promotion-1.png" alt="Promotion 1">
                            <img class="pt-xl pt-0-xs" src="/images/promotion_images/promotion-2.png" alt="Promotion 2">
                        </div>
                        <div class="flex flex-col-xs gap-xl">
                            <img class="pb-xl pb-0-xs" src="/images/promotion_images/promotion-3.png" alt="Promotion 3">
                            <img class="pt-xl pt-0-xs" src="/images/promotion_images/promotion-4.png" alt="Promotion 4">
                        </div>
                    </div>
                </div>
            </div>
        `;
    }

    async connectedCallback() {
        super.connectedCallback();
    }
}