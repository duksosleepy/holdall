import '@vaadin/avatar';
import '@vaadin/details';
import Product from 'Frontend/generated/com/xor/holdall/data/model/product/Product';
import {ProductReviewsEndpoint, RecaptchaEndpoint} from 'Frontend/generated/endpoints';
import {appStore} from 'Frontend/stores/app-store';
import {AppNotification} from 'Frontend/utils/messages/show-notifications';
import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, query, state} from 'lit/decorators.js';
import '../../../components/rating-input';
import {RatingInput} from '../../../components/rating-input';
import {load, ReCaptchaInstance} from 'recaptcha-v3';
import {isLoggedIn} from "Frontend/login/auth";

@customElement('product-new-reivew-input')
export class ProductNewReview extends AnimationBase {
  @state()
  private review = '';

  @state()
  private product: Product | undefined = undefined;

  @state()
  private rating: number = -1;

  private charLimit = 200;

  @query('#review-field')
  reviewField: any;

  @query('#rating-field')
  ratingField: any;

  recaptcha: ReCaptchaInstance = {} as ReCaptchaInstance;
  private communicating = false;

  render() {
    if (!this.product) {
      return html``;
    }

    return html` ${isLoggedIn() && appStore.currentCustomer
      ? html` <vaadin-details>
          <div slot="summary">Write a review</div>
          <div class="flex flex-col p-l bg-base shadow-xs rounded-l mb-m">
            <span class="text-s">Rating</span>
            <rating-input
              id="rating-field"
              @on-value-change=${(evt: CustomEvent) => {
                this.rating = evt.detail.value;
              }}
            ></rating-input>
            <vaadin-text-area
              id="review-field"
              .maxlength="${this.charLimit}"
              .value="${this.review}"
              label="Review"
              @value-changed="${(e: CustomEvent) => (this.review = e.detail.value)}"
              value=""
              .helperText="${`${this.review.length}/${this.charLimit}`}"
            ></vaadin-text-area>
            <div class="flex gap-l pt-l items-center">
              <vaadin-button theme="primary" @click="${() => this.submitReview()}">Submit your review</vaadin-button>
              <!-- <div class="flex items-center gap-s">
                <vaadin-avatar .name="${`${appStore.currentCustomer.firstName} ${appStore.currentCustomer.lastName}`}">
                </vaadin-avatar>
                <h5>${appStore.currentCustomer.firstName} ${appStore.currentCustomer.lastName}</h5>
              </div> -->
            </div>
          </div>
        </vaadin-details>`
      : html`<h3 class="mt-xl">Please login to submit your review</h3>`}`;
  }

  async submitReview() {
    if (this.communicating) {
      return;
    }
    this.communicating = true;

    const token = await this.recaptcha.execute('submit');
    var valid = await RecaptchaEndpoint.validateToken(token);
    if (!valid.result) {
      AppNotification.showError('Captcha validation failed, Please try again');
      this.communicating = false;
      return;
    }

    if (this.rating <= 0) {
      AppNotification.showError('Please select rating');
      this.communicating = false;
      return;
    }

    if (!this.review || this.review.length <= 0) {
      AppNotification.showError('Please enter your review');
      this.communicating = false;
      return;
    }

    var result = await ProductReviewsEndpoint.submitReview(this.rating, this.review, this.product!.id!);
    if (result.result) {
      AppNotification.showSuccess('Thank you for reviewing ' + this.product?.name);
    } else {
      AppNotification.showError(result.message!);
    }

    this.clearForm();
    this.communicating = false;
  }

  clearForm() {
    if (this.reviewField) {
      (this.reviewField as HTMLInputElement).value = '';
    }
    if (this.ratingField) {
      (this.ratingField as RatingInput).rating = 0;
    }
  }

  async connectedCallback() {
    super.connectedCallback();
    var siteKey = await RecaptchaEndpoint.getCaptchaSiteKey();
    this.recaptcha = await load(siteKey);
  }
}
