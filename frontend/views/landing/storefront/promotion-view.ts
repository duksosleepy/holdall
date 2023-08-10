import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import '@vaadin/details';
import {
    AfterEnterObserver,
    BeforeEnterObserver,
    EmptyCommands,
    PreventAndRedirectCommands,
    Router,
    RouterLocation
} from "@vaadin/router";
import "../components/bread-crumb-component";
import BlogData from "Frontend/generated/com/xor/holdall/data/model/blog/BlogData";
import {BlogEndpoint, PromotionsEndpoint} from "Frontend/generated/endpoints";
import {unsafeHTML} from "lit-html/directives/unsafe-html.js";
import {CommonUIUtils} from "Frontend/utils/common-ui-utils";
import {DateFormatter} from "Frontend/utils/date-formatter";
import PromotionalCoupon from "Frontend/generated/com/xor/holdall/data/model/promotions/PromotionalCoupon";

@customElement('promotion-view-page')
export class PromotionView extends AnimationBase implements AfterEnterObserver, BeforeEnterObserver {

    @state()
    promotionId: number = -1;

    @state()
    promotionCoupon: PromotionalCoupon | undefined = undefined;

    @state()
    loadingData: boolean = false;

    render() {
        if (this.loadingData) {
            return html`
                <div class="xorapp-page-loading-indicator"></div>`;
        }

        let isXSScreen = false;
        if (window.screen) {
            isXSScreen = window.screen.availWidth < 500;
        }

        if (!this.promotionCoupon) {
            return html`
                <div class="container flex gap-l">
                    <div class="flex flex-col mt-xl p-xl gap-l flex-1">
                        <div class="bg-error-10 border border-error-50 rounded-l p-l">
                            <h3 class="text-error">Unable to find promotion</h3>
                        </div>
                    </div>
                </div>
            `;
        }

        return html`
            <div class="container flex gap-l flex-col p-xxxl pt-xl p-0-xs">
                <div class="flex flex-col gap-m flex-1 px-xl mx-xl m-0-xs">
                    <span class="text-m text-secondary">${DateFormatter.formatDateFromStr(this.promotionCoupon.startDate!)}</span>
                    <h1 class="text-xxxl mb-0">${this.promotionCoupon.promotionName}</h1>
                    ${this.promotionCoupon.promotionImage && this.promotionCoupon.promotionImage.mediaPath!.length > 0
                            ? html`<img class="object-fit-cover rounded-l"
                                        src="${'app_uploads/media/' + this.promotionCoupon.promotionImage.mediaPath!.replace(/^.*[\\\/]/, '')}"
                                        alt="${this.promotionCoupon.promotionName}" height="${isXSScreen ? '300px': '500px'}"
                            />`
                            : html`<img src="/images/no-image.png"
                                        alt="${this.promotionCoupon.promotionImage}" height="${isXSScreen ? '300px': '500px'}"/>`}
                    <div class="pt-l">
                        ${unsafeHTML(this.promotionCoupon.promotionContent)}
                    </div>
                </div>
                <div class="p-xl my-xl">
                    <promotions-slider .ignore="${this.promotionCoupon.id}"></promotions-slider> 
                </div>
            </div>
        `;
    }

    onAfterEnter(_location: RouterLocation, _commands: EmptyCommands, _router: Router) {
        this.updateComplete.then(() => {
            let outlet = document.getElementById('outlet');
            if (outlet) {
                outlet.scrollTo({
                    top: 0,
                    left: 0,
                    behavior: 'smooth',
                });
            }
        });
    }

    async onBeforeEnter(_location: RouterLocation, _commands: PreventAndRedirectCommands, _router: Router) {
        this.promotionId = Number(_location.params.promotionId);
        await this.loadPromotion();
    }


    async connectedCallback() {
        super.connectedCallback();
    }

    private async loadPromotion() {
        this.loadingData = true;
        console.warn(this.promotionId);
        this.promotionCoupon = await PromotionsEndpoint.getById(this.promotionId);
        console.warn(this.promotionCoupon);
        this.loadingData = false;
    }
}
