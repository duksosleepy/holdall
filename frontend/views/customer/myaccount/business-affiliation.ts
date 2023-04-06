import Business from 'Frontend/generated/com/xor/holdall/data/model/user/customer/business/Business';
import {CustomerEndpoint, UserInfoEndpoint} from 'Frontend/generated/endpoints';
import {ErrorMessages} from 'Frontend/utils/messages/error/error-messages';
import {AppNotification} from 'Frontend/utils/messages/show-notifications';
import {View} from 'Frontend/view';
import {html, render} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import {guard} from 'lit/directives/guard.js';
import '@vaadin/horizontal-layout';
import '@vaadin/button';
import '@vaadin/checkbox';
import '@vaadin/dialog';
import {CommonUIUtils} from 'Frontend/utils/common-ui-utils';
import Customer from 'Frontend/generated/com/xor/holdall/data/model/user/customer/Customer';

@customElement('business-affiliation-view')
export class BusinessAffiliation extends View {
  @state()
  customer: Customer = {} as Customer;

  @state()
  private foundBusiness: Business | undefined;

  @state()
  private invalidGSTNo = false;

  @state()
  private showGSTProcessing: boolean = false;

  enteredGST: string = '';

  @state()
  agreeToGSTUseageTerms: boolean = false;

  render() {
    if (this.customer && this.customer.parentBusiness) {
      return html`<div class="flex flex-col">
        <h3 class="flex-1">Business Information</h3>
        <span>Legal Name: <strong>${this.customer.parentBusiness.businessName}</strong> </span>
        <span>Trade Name: <strong>${this.customer.parentBusiness.tradeName}</strong> </span>
        <span>PAN No: <strong>${this.customer.parentBusiness.panNo}</strong> </span>
        <span
          >Address:
          <strong>${CommonUIUtils.parsePostalAddressInString(this.customer.parentBusiness.billingAddress!)}</strong>
        </span>
        <div>
          <span theme="badge ${this.customer.parentBusiness.stauts == 'Active' ? 'success' : 'error'}"
            >${this.customer.parentBusiness.stauts}</span
          >
        </div>
      </div>`;
    }

    return html`<div class="flex flex-col w-full">
        <div class="flex flex-row justify-center w-full gap-l flex">
          <vaadin-text-field
            placeholder="Enter GST No. to search"
            class="flex-1"
            @value-changed=${(evt: CustomEvent) => (this.enteredGST = evt.detail.value)}
          >
          </vaadin-text-field>
          <vaadin-button
            theme="primary"
            @click=${(evt: CustomEvent) => {
              this.searchBusiness();
            }}
            >Continue</vaadin-button
          >
        </div>
        <div class="mt-l flex flex-col gap-m">
          ${this.foundBusiness
            ? html`<div class="border p-m rounded-m flex flex-col">
                  <span>Legal Name: <strong>${this.foundBusiness.businessName}</strong> </span>
                  <span>Trade Name: <strong>${this.foundBusiness.tradeName}</strong> </span>
                  <span>PAN No: <strong>${this.foundBusiness.panNo}</strong> </span>
                  <span
                    >Address:
                    <strong>${CommonUIUtils.parsePostalAddressInString(this.foundBusiness.billingAddress!)}</strong>
                  </span>
                  <div>
                    <span theme="badge ${this.foundBusiness.stauts == 'Active' ? 'success' : 'error'}"
                      >${this.foundBusiness.stauts}</span
                    >
                  </div>
                </div>

                ${this.foundBusiness.stauts == 'Active'
                  ? html`<div class="bg-error-10 border border-error-50 p-m rounded-m text-error">
                      <h3 class="text-error">Please note:</h3>
                      <p class="leading-none text-m">
                        Once this business has been added to your account, You will not be able to change it.
                      </p>
                      <p class="leading-none text-m">Please confirm before you continue</p>
                    </div>`
                  : html`<div class="bg-error-10 border border-error-50 p-m rounded-m text-error">
                      <span>This GSTIN is inactive, you can not use this GSTIN</span>
                    </div>`}

                <div class="flex flex-col gap-s">
                  ${this.foundBusiness.stauts == 'Active'
                    ? html`<vaadin-checkbox
                          label="I accept the terms and conditions"
                          @checked-changed=${(evt: CustomEvent) => (this.agreeToGSTUseageTerms = evt.detail.value)}
                        ></vaadin-checkbox>

                        ${this.agreeToGSTUseageTerms
                          ? html`<vaadin-button
                              theme="primary"
                              @click=${(evt: CustomEvent) => {
                                this.updateCustomerBusiness();
                              }}
                              >Continue with above business</vaadin-button
                            >`
                          : html`<vaadin-button
                              theme="primary"
                              @click=${(evt: CustomEvent) => {
                                this.updateCustomerBusiness();
                              }}
                              disabled
                              >Continue with above business</vaadin-button
                            >`} `
                    : html``}
                </div>`
            : this.invalidGSTNo
            ? html`<div class="bg-error-10 border border-error-50 p-m rounded-m text-error">
                <span>Please enter valid GSTIN</span>
              </div>`
            : html`<div class="bg-primary-10 border border-primary-50 p-m rounded-m text-primary">
                <span>Enter GST No. in search field above and press continue.</span>
              </div>`}
        </div>
      </div>

      <vaadin-dialog
        aria-label="System maintenance notice"
        no-close-on-esc
        no-close-on-outside-click
        .opened="${this.showGSTProcessing}"
        @opened-changed="${(e: CustomEvent) => (this.showGSTProcessing = e.detail.value)}"
        .renderer="${guard([], () => (root: HTMLElement) => {
          render(
            html`
              <vaadin-vertical-layout theme="spacing" style="width: 300px; max-width: 100%; align-items: stretch;">
                <h2 class="m-0" style="margin: 0; font-size: 1.5em; font-weight: bold;">Please Wait</h2>
                <span>Communicating with server</span>
              </vaadin-vertical-layout>
            `,
            root
          );
        })}"
      ></vaadin-dialog>`;
  }

  async updateCustomerBusiness() {
    if (!this.agreeToGSTUseageTerms) {
      AppNotification.showError(ErrorMessages.ACCEPT_GST_TERS);
    }
    const result = await CustomerEndpoint.affiliateBusiness(this.customer.id!, this.foundBusiness?.gstNo!);
    if (result.result) {
      AppNotification.showSuccess('Business Details Updated');
      this.refreshCustomerData();
    } else {
      AppNotification.showError('Something went wrong, please try again');
    }
  }

  async searchBusiness() {
    if (this.showGSTProcessing) {
      return;
    }

    this.showGSTProcessing = true;
    if (!CommonUIUtils.checkGSTIN(this.enteredGST)) {
      this.invalidGSTNo = true;
      return;
    }

    var result = await CustomerEndpoint.findBusinessByGSTNo(this.enteredGST);
    if (result.result) {
      this.foundBusiness = result.resultData;
    } else {
      this.foundBusiness = undefined;
      this.invalidGSTNo = true;
    }

    this.showGSTProcessing = false;
  }

  clearForm() {
    this.foundBusiness = undefined;
    this.invalidGSTNo = false;
  }

  async refreshCustomerData() {
    this.customer = await UserInfoEndpoint.getCurrentCustomerInfo();
  }

  async connectedCallback() {
    super.connectedCallback();
    this.refreshCustomerData();
  }
}
