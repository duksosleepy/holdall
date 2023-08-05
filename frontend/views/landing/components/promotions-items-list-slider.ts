import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement} from 'lit/decorators.js';
import "@vaadin/button";
import {Route, Router} from "@vaadin/router";

@customElement('promotions-item-list-slider')
export class PromotionsItemListSlider extends AnimationBase {
    private slider: any = undefined;

    render() {
        return html`
            <div id="promotions-section" class="flex flex-col-xs gap-l bg-grey flex-wrap">
                <div>
                    <h1 class="mb-l">Enjoy the trip with <br/> many promotions</h1>
                    <vaadin-button theme="outlined primary" 
                                   @click="${() => Router.go("/promotions")}">See more</vaadin-button>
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
        `;
    }

    async connectedCallback() {
        super.connectedCallback();
    }
}