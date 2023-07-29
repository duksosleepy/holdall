import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import {CommonUIUtils} from "Frontend/utils/common-ui-utils";

@customElement('rating-display')
export class RatingDisplay extends AnimationBase {
    @state()
    rating: number = 0;

    @state()
    totalReviews: number | undefined = undefined;

    render() {
        return html`
            <div class="flex gap-s">
                <div id="stars-display">
                    ${this.rating >= 1 ? html`<span class="fa fa-star checked"></span>` : html`<span
                            class="fa fa-star"></span>`}
                    ${this.rating >= 2 ? html`<span class="fa fa-star checked"></span>` : html`<span
                            class="fa fa-star"></span>`}
                    ${this.rating >= 3 ? html`<span class="fa fa-star checked"></span>` : html`<span
                            class="fa fa-star"></span>`}
                    ${this.rating >= 4 ? html`<span class="fa fa-star checked"></span>` : html`<span
                            class="fa fa-star"></span>`}
                    ${this.rating >= 5 ? html`<span class="fa fa-star checked"></span>` : html`<span
                            class="fa fa-star"></span>`}
                </div>
                ${this.totalReviews ? html`<span
                        class="text-secondary">(${CommonUIUtils.formatNumberToK(this.totalReviews)})</span>` : ''}
            </div>
        `;
    }
}
