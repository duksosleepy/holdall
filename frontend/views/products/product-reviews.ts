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

    @state()
    totalReviews: number = 0;

    private sortBy: string = '';
    private ratingFilter: string = '';

    render() {
        if (!this.product) {
            return;
        }

        return html`
            <div class="flex gap-l flex-col-xs">
                <product-new-reivew-input .product="${this.product}" class="flex-1"></product-new-reivew-input>
                <div class="flex flex-col flex-1">
                    <div class="flex flex-col border-b border-contrast-30 py-s gap-s">
                        <span class="text-xl font-bold ">Total ${this.totalReviews} reviews</span>
                        <div class="flex gap-m">
                            <vaadin-combo-box theme="transparent small"
                                              clear-button-visible
                                              .items="${["Highest Rated", "Lowest Rated"]}"
                                              placeholder="Sort By"
                                              @selected-item-changed="${(evt: CustomEvent) => {
                                                  this.sortBy = evt.detail.value;
                                                  this.loadReviews().then();
                                              }}"
                            ></vaadin-combo-box>
                            <vaadin-combo-box theme="transparent small"
                                              clear-button-visible
                                              .items="${["1 Star", "2 Star", "3 Star", "4 Star", "5 Star"]}"
                                              placeholder="Filter"
                                              @selected-item-changed="${(evt: CustomEvent) => {
                                                  this.ratingFilter = evt.detail.value;
                                                  this.loadReviews().then();
                                              }}"
                            ></vaadin-combo-box>
                        </div>
                    </div>
                    ${this.reviews && this.reviews.length > 0 ? html`
                        <ul class="reviews-container list-none p-0 m-0">
                            ${this.reviews.map((review, index) => {
                                let difference = differenceInHours(Date.now(), DateFormatter.getDateFromStr(review.creationDate!)!);
                                let reviewDate = '';
                                if (difference < 1) {
                                    let differenceInMins = differenceInMinutes(Date.now(), DateFormatter.getDateFromStr(review.creationDate!)!);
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
                                        reviewDate = DateFormatter.formatUsingDateFns(DateFormatter.getDateFromStrNoTime(review.creationDate!));
                                    }
                                }

                                return html`
                                    <li class="p-m mb-m ${index >= (this.reviews.length - 1) ? '' : 'border-b border-contrast-10'}">
                                        <div class="flex gap-l">
                                            <div class="flex-1 flex flex-col">
                                                <div class="flex flex-col">
                                                    <rating-display .rating=${review.rating}></rating-display>
                                                    <span class="text-body">${unsafeHTML(review.review)}</span>
                                                    <div class="flex gao-m">
                                                <span class="text-m">${review.fromCustomer.firstName}
                                                    ${review.fromCustomer.lastName}&nbsp;&nbsp;</span>
                                                        <span class="leading-s text-tertiary"> ${reviewDate}</span>
                                                    </div>
                                                </div>
                                            </div>
                                        </div>
                                    </li>`;
                            })}
                        </ul>` : this.ratingFilter && this.ratingFilter.length > 0 ? html`
                        <div class="mt-m p-l bg-error-10">
                            <h2 class="text-error">No reviews found with these filters</h2>
                        </div>` : html`
                        <div class="mt-m p-l bg-contrast-5">
                            <h2 class="text-body">No reviews yet</h2>
                        </div>`}
                    
                </div>
            </div>
        `;
    }

    async connectedCallback() {
        super.connectedCallback();
        await this.loadReviews();
    }

    private async loadReviews() {
        let ratingFilter = -1;
        if (this.ratingFilter == "1 Star") {
            ratingFilter = 1;
        }
        if (this.ratingFilter == "2 Star") {
            ratingFilter = 2;
        }
        if (this.ratingFilter == "3 Star") {
            ratingFilter = 3;
        }
        if (this.ratingFilter == "4 Star") {
            ratingFilter = 4;
        }
        if (this.ratingFilter == "5 Star") {
            ratingFilter = 5;
        }

        this.reviews = await ProductReviewsEndpoint.getAllReviewsWithFilters(this.product!,
            ratingFilter, this.sortBy);

        this.totalReviews = await ProductReviewsEndpoint.getTotalNoReviews(this.product!);
    }
}
