import Product from 'Frontend/generated/com/xor/holdall/data/model/product/Product';
import ProductReview from 'Frontend/generated/com/xor/holdall/data/model/product/reviews/ProductReview';
import {ProductReviewsEndpoint} from 'Frontend/generated/endpoints';
import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import './components/product-review-component';
import '@vaadin/avatar';
import {differenceInHours, differenceInMinutes} from 'date-fns';
import {DateFormatter} from 'Frontend/utils/date-formatter';
import '../../components/rating-display';
import {unsafeHTML} from "lit-html/directives/unsafe-html.js";

@customElement('product-reviews')
export class ProductReviews extends AnimationBase {
    @state()
    product: Product | undefined = undefined;

    @state()
    reviews: ProductReview[] = [];

    render() {
        if (!this.product) {
            return;
        }

        if (!this.reviews || this.reviews.length <= 0) {
            return html`
                <product-new-reivew-input .product="${this.product}"></product-new-reivew-input>`;
        }

        return html`
            <div class="flex gap-l flex-col-xs">
                <product-new-reivew-input .product="${this.product}"></product-new-reivew-input>
                <ul class="reviews-container list-none p-0">
                    ${this.reviews.map((review) => {
                        var difference = differenceInHours(Date.now(), DateFormatter.getDateFromStr(review.creationDate!)!);
                        var reviewDate = '';
                        if (difference < 1) {
                            var differenceInMins = differenceInMinutes(Date.now(), DateFormatter.getDateFromStr(review.creationDate!)!);
                            if (differenceInMins < 0) {
                                reviewDate = 'Few Seconds ago';
                            } else {
                                reviewDate = differenceInMins + 'mins ago';
                            }
                        } else {
                            if (difference < 24) {
                                reviewDate = difference + 'hours ago';
                            } else if (difference < 48) {
                                reviewDate = 'Yesterday';
                            } else {
                                reviewDate = DateFormatter.formatDate(DateFormatter.getDateFromStrNoTime(review.creationDate!));
                            }
                        }

                        return html`
                            <li class="p-m bg-base shadow-xs rounded-l mb-m">
                                <div class="flex gap-l">
                                    <vaadin-avatar
                                            theme="xlarge"
                                            .name="${`${review.fromCustomer.firstName} ${review.fromCustomer.lastName}`}"
                                    >
                                    </vaadin-avatar>
                                    <div class="flex-1 flex flex-col">
                                        <div class="flex items-center">
                                            <h5 class="m-0">${review.fromCustomer.firstName}
                                                ${review.fromCustomer.lastName}&nbsp;&nbsp;</h5>
                                            <span class="leading-s text-tertiary"> - ${reviewDate}</span>
                                            <div class="flex-1 flex justify-end">
                                                <rating-display .rating=${review.rating}></rating-display>
                                            </div>
                                        </div>
                                        <span class="text-secondary">${unsafeHTML(review.review)}</span>
                                    </div>
                                </div>
                            </li>`;
                    })}
                </ul>
            </div>
        `;
    }

    async connectedCallback() {
        super.connectedCallback();
        if (this.product && (!this.reviews || this.reviews.length <= 0)) {
            this.reviews = await ProductReviewsEndpoint.getAllReviews(this.product!);
        }
    }
}
