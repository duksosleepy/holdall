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
import "@tinymce/tinymce-webcomponent";

@customElement('product-new-reivew-input')
export class ProductNewReview extends AnimationBase {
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
      ? html`
                <div class="flex flex-col p-l bg-base mb-m">
                    <rating-input
                            id="rating-field"
                            @on-value-change=${(evt: CustomEvent) => {
                                this.rating = evt.detail.value;
                            }}
                    ></rating-input>
                    <label for="review-field" class="font-s text-body mt-m">Your Comment</label>
                    <tinymce-editor id="review-field" colSpan="4"
                                    menubar="false"
                                    plugins="preview importcss searchreplace autolink autosave save directionality code visualblocks visualchars image link media table charmap pagebreak nonbreaking insertdatetime advlist lists wordcount help charmap quickbars emoticons"
                                    toolbar="undo redo | bold italic underline strikethrough | fontsize blocks | alignleft aligncenter alignright alignjustify | outdent indent |  numlist bullist | forecolor backcolor removeformat | pagebreak | charmap emoticons | fullscreen  preview | insertfile image media link table"
                                    api-key="m12h9zbat5awntgj90ivib9q29746fyak2fb3b1za0653lfw"></tinymce-editor>
                    <div class="flex gap-l pt-l items-center">
                        <vaadin-button theme="primary" @click="${() => this.submitReview()}">Submit your review
                        </vaadin-button>
                            <!-- <div class="flex items-center gap-s">
                <vaadin-avatar .name="${`${appStore.currentCustomer.firstName} ${appStore.currentCustomer.lastName}`}">
                </vaadin-avatar>
                <h5>${appStore.currentCustomer.firstName} ${appStore.currentCustomer.lastName}</h5>
              </div> -->
                    </div>
                </div>`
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

    if (!this.reviewField) {
      AppNotification.showError('Unable to post your review now, please try again after sometime');
      this.communicating = false;
      return;
    }

    let tinyE = this.reviewField as HTMLInputElement;
    let review = tinyE.value;

    if (!review || review.length <= 0) {
      AppNotification.showError('Please enter your review');
      this.communicating = false;
      return;
    }

    let result = await ProductReviewsEndpoint.submitReview(this.rating, review, this.product!.id!);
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
