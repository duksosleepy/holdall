import '@vaadin/button';
import '@vaadin/form-layout';
import {FormLayoutResponsiveStep} from '@vaadin/form-layout';
import '@vaadin/text-area';
import '@vaadin/text-field';
import '@vaadin/upload';
import {Upload, UploadMaxFilesReachedChangedEvent} from '@vaadin/upload';
import '@vaadin/vertical-layout';
import ProductRequest from 'Frontend/generated/com/xor/holdall/data/model/productrequest/ProductRequest';
import {ProductRequestEndpoint, RecaptchaEndpoint} from 'Frontend/generated/endpoints';
import {appStore} from 'Frontend/stores/app-store';
import {AppNotification} from 'Frontend/utils/messages/show-notifications';
import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, query, state} from 'lit/decorators.js';
import {load, ReCaptchaInstance} from 'recaptcha-v3';
import {isLoggedIn} from "Frontend/login/auth";
import {CommonUIUtils} from "Frontend/utils/common-ui-utils";

@customElement('request-product-view')
export class RequestProductPage extends AnimationBase {
    @query('#product-name-field')
    productNameField: any;
    @query('#product-description-field')
    productDescriptionField: any;
    @query('#upload-field')
    uploadField: any;
    @state()
    maxFilesReached = false;
    recaptcha: ReCaptchaInstance = {} as ReCaptchaInstance;
    private responsiveSteps: FormLayoutResponsiveStep[] = [
        {minWidth: 0, columns: 1},
        {minWidth: '500px', columns: 1},
    ];
    private maxFileSizeInMB = 5;
    private maxFileSizeInBytes = this.maxFileSizeInMB * 1024 * 1024;
    private uploadedFileName = '';
    private productName = '';
    @state()
    private productDescription = '';
    @state()
    private expectedPrice: number = 0;
    private charLimit = 500;
    private communicating = false;

    render() {
        if (!isLoggedIn()) {
            return html` <div class="w-full bg-contrast-90 text-primary-contrast">
          <div class="container">
            <div class="w-full p-l">
              <h1 class="m-0 text-primary-contrast">Product Request</h1>
            </div>
          </div>
        </div>

        <div class="container">
          <div class="my-l p-l text-xl bg-primary-10 border border-primary rounded-s">
            We would like to hear from you of any suggestions you might have for products that we haven't thought of
            yet. Please place your request by filling the form below and if we like your idea, we'll create that
            product.<br />
            Thank You!
          </div>
          <div class="flex flex-col p-xl pt-0">
            <h2 class="my-m">Please login to register new product request</h2>
          </div>
        </div>`;
        }

        return html`<div class="w-full bg-contrast-90 text-primary-contrast">
        <div class="container">
          <div class="w-full p-l">
            <h1 class="m-0 text-primary-contrast">Product Request</h1>
          </div>
        </div>
      </div>
      <div class="container">
        <div class="my-l p-l text-xl bg-primary-10 border border-primary rounded-s">
          We would like to hear from you of any suggestions you might have for products that we haven't thought of yet.
          Please place your request by filling the form below and if we like your idea, we'll create that product.<br />
          Thank You!
        </div>
        <div class="flex flex-col p-l pt-0">
          <h2 class="my-m">New Product Request</h2>
          <vaadin-form-layout .responsiveSteps="${this.responsiveSteps}">
            <vaadin-text-field
              id="product-name-field"
              label="Product Name"
              clear-button-visible
              @value-changed="${(e: CustomEvent) => (this.productName = e.detail.value)}"
              required
            ></vaadin-text-field>
            <vaadin-text-area
              id="product-description-field"
              label="Product description"
              .maxlength="${this.charLimit}"
              .value="${this.productDescription}"
              @value-changed="${(e: CustomEvent) => (this.productDescription = e.detail.value)}"
              .helperText="${`${this.productDescription.length}/${this.charLimit}`}"
              required
            ></vaadin-text-area>
            <vaadin-number-field
              label="Expected Price"
              min="10"
              @value-changed="${(e: CustomEvent) => (this.expectedPrice = e.detail.value)}"
              class="mb-m"
            >
              <div slot="prefix">${CommonUIUtils.getCurrencySymbol()}</div>
            </vaadin-number-field>
            <vaadin-upload
              id="upload-field"
              target="/media/product-request"
              .nodrop="${false}"
              .maxFileSize=${this.maxFileSizeInBytes}
              .maxFiles=${1}
              @max-files-reached-changed="${(e: UploadMaxFilesReachedChangedEvent) =>
            (this.maxFilesReached = e.detail.value)}"
              accept="image/*"
              @upload-success="${(evt: CustomEvent) => this.processUploadSuccess(evt)}"
            >
              <vaadin-button slot="add-button" theme="" ?disabled="${this.maxFilesReached}">
                Upload Image
              </vaadin-button>
            </vaadin-upload>
            <div>
              <vaadin-button class="w-full my-l" theme="primary large" @click=${() => this.saveProductRequest()}>
                Save
              </vaadin-button>
            </div>
          </vaadin-form-layout>
        </div>
      </div> `;
    }

    async saveProductRequest() {
        if (this.communicating) {
            return;
        }

        this.communicating = true;
        var isError = false;

        const token = await this.recaptcha.execute('submit');
        var valid = await RecaptchaEndpoint.validateToken(token);
        if (!valid.result) {
            AppNotification.showError('Captcha validation failed, Please try again');
            this.communicating = false;
            return;
        }

        if (!this.productName || this.productName.length <= 0) {
            (this.productNameField as HTMLInputElement).setAttribute('invalid', 'true');
            isError = true;
        }

        if (!this.productDescription || this.productDescription.length <= 0) {
            (this.productDescriptionField as HTMLInputElement).setAttribute('invalid', 'true');
            isError = true;
        }

        if (isError) {
            this.communicating = false;
            return;
        } else {
            (this.productNameField as HTMLInputElement).removeAttribute('invalid');
            (this.productDescriptionField as HTMLInputElement).removeAttribute('invalid');
        }

        var expected = this.expectedPrice > 0 ? this.expectedPrice : 0;

        var productRequest = {} as ProductRequest;
        productRequest.productName = this.productName;
        productRequest.productDescription = this.productDescription;
        productRequest.expectedPrice = expected;
        productRequest.imagePath = this.uploadedFileName;

        var result = await ProductRequestEndpoint.createProductRequest(productRequest);
        if (result.result) {
            AppNotification.showSuccess(
                'Thank you for suggesting this product. Your request has been succusfully sent and will be taken into considration.'
            );
            this.clearForm();
        } else {
            if (result.message) {
                AppNotification.showError(result.message);
            }
        }

        this.communicating = false;
    }

    clearForm() {
        if (this.productNameField) {
            (this.productNameField as HTMLInputElement).value = '';
            (this.productNameField as HTMLInputElement).removeAttribute('invalid');
        }

        if (this.productDescriptionField) {
            (this.productDescriptionField as HTMLInputElement).value = '';
            (this.productDescriptionField as HTMLInputElement).removeAttribute('invalid');
        }

        if (this.uploadField) {
            (this.uploadField as Upload).files = [];
        }
    }

    processUploadSuccess(evt: CustomEvent<any>) {
        var response = JSON.parse(evt.detail.xhr.response);
        this.uploadedFileName = response.newFileName;
    }

    async connectedCallback() {
        super.connectedCallback();
        this.classList.add('w-full', 'h-full');
        var siteKey = await RecaptchaEndpoint.getCaptchaSiteKey();
        this.recaptcha = await load(siteKey);
    }
}
