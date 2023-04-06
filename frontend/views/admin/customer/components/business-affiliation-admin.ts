import '@vaadin/button';
import '@vaadin/checkbox';
import '@vaadin/dialog';
import '@vaadin/horizontal-layout';
import Business from 'Frontend/generated/com/xor/holdall/data/model/user/customer/business/Business';
import Customer from 'Frontend/generated/com/xor/holdall/data/model/user/customer/Customer';
import {CustomerEndpoint} from 'Frontend/generated/endpoints';
import {CommonUIUtils} from 'Frontend/utils/common-ui-utils';
import {AppNotification} from 'Frontend/utils/messages/show-notifications';
import {View} from 'Frontend/view';
import {html, render} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import {guard} from 'lit/directives/guard.js';

@customElement('business-affiliation-view-admin')
export class BusinessAffiliationAdmin extends View {
  public static ON_SAVE_EVENT = 'on-save';
  public static ON_ERROR_EVENT = 'on-error';
  public static ON_ERROR_RESET_EVENT = 'on-error-reset';

  @state()
  customer: Customer = {} as Customer;

  @state()
  private foundBusiness: Business | undefined;

  @state()
  private invalidGSTNo = false;

  @state()
  private showGSTProcessing: boolean = false;

  @state()
  editMode: boolean = false;

  @state()
  showConfirmRemove: boolean = false;

  enteredGST: string = '';

  render() {
    if (!this.editMode && this.customer && this.customer.parentBusiness) {
      return html`<div class="flex flex-col">
          <div class="flex gap-m">
            <h3 class="flex-1">Business Information</h3>
            <vaadin-button
              theme=""
              @click=${() => {
                this.editMode = true;
              }}
              class="${this.editMode ? 'hidden' : ''}"
              >Change</vaadin-button
            >
            <vaadin-button
              theme="error"
              @click=${() => {
                this.showConfirmRemove = true;
              }}
              class="${this.editMode ? 'hidden' : ''}"
              >Remove</vaadin-button
            >
          </div>
          <span>Legal Name: <strong>${this.customer.parentBusiness.businessName}</strong> </span>
          <span>Trade Name: <strong>${this.customer.parentBusiness.tradeName}</strong> </span>
          <span>GST No.: <strong>${this.customer.parentBusiness.gstNo}</strong> </span>
          <span>PAN No: <strong>${this.customer.parentBusiness.panNo}</strong> </span>
          <span
            >Address:
            <strong
              >${CommonUIUtils.parsePostalAddressInStringHTML(this.customer.parentBusiness.billingAddress!)}</strong
            >
          </span>
          <div>
            <span theme="badge ${this.customer.parentBusiness.stauts == 'Active' ? 'success' : 'error'}"
              >${this.customer.parentBusiness.stauts}</span
            >
          </div>
        </div>
        <vaadin-dialog
          aria-label="Mark as ready for dispatch"
          .opened="${this.showConfirmRemove}"
          @opened-changed="${(e: CustomEvent) => {
            this.showConfirmRemove = e.detail.value;
          }}"
          .renderer="${guard([], () => (root: HTMLElement) => {
            render(
              html`
                <vaadin-vertical-layout style="align-items: stretch; width: 30rem; max-width: 100%;">
                  <h3 style="mt-0">Are you sure you want remove the GSTIN?</h3>
                  <vaadin-horizontal-layout
                    theme="spacing"
                    style="justify-content: flex-end; margin-top: var(--lumo-space-m);"
                  >
                    <vaadin-button @click="${() => (this.showConfirmRemove = false)}"> No </vaadin-button>
                    <vaadin-button theme="primary" @click="${() => this.removeBusinessAffiliation()}">
                      Yes
                    </vaadin-button>
                  </vaadin-horizontal-layout>
                </vaadin-vertical-layout>
              `,
              root
            );
          })}"
        ></vaadin-dialog>`;
    }

    return html`<div class="flex flex-col w-full">
        <div class="flex justify-center w-full gap-s flex">
          <vaadin-text-field
            placeholder="Enter GST No. to search"
            class="flex-1"
            @value-changed=${(evt: CustomEvent) => (this.enteredGST = evt.detail.value)}
          >
          </vaadin-text-field>
          <vaadin-button
            theme="success"
            @click=${(evt: CustomEvent) => {
              this.searchBusiness();
            }}
            >Continue</vaadin-button
          >
          <vaadin-button
            theme="error"
            @click=${() => {
              this.editMode = false;
            }}
            class="${this.editMode ? '' : 'hidden'}"
            >Cancel</vaadin-button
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
                  ? html``
                  : html`<div class="bg-error-10 border border-error-50 p-m rounded-m text-error">
                      <span>This GSTIN is inactive, you can not use this GSTIN</span>
                    </div>`}

                <div class="flex flex-col gap-s">
                  ${this.foundBusiness.stauts == 'Active'
                    ? html` <vaadin-button
                        theme="primary"
                        @click=${(evt: CustomEvent) => {
                          this.updateCustomerBusiness();
                        }}
                        >Continue with above business</vaadin-button
                      >`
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
      ></vaadin-dialog> `;
  }

  async removeBusinessAffiliation() {
    const result = await CustomerEndpoint.removeAffiliatedBusiness(this.customer.id!);
    if (result.result) {
      AppNotification.showSuccess('Business Details Updated');
      this.dispatchEvent(new Event(BusinessAffiliationAdmin.ON_SAVE_EVENT, { bubbles: true, cancelable: false }));
      this.editMode = false;
    } else {
      AppNotification.showError('Something went wrong, please try again');
      this.dispatchEvent(new Event(BusinessAffiliationAdmin.ON_ERROR_EVENT, { bubbles: true, cancelable: false }));
    }
  }

  async updateCustomerBusiness() {
    const result = await CustomerEndpoint.affiliateBusiness(this.customer.id!, this.foundBusiness?.gstNo!);
    if (result.result) {
      AppNotification.showSuccess('Business Details Updated');
      this.dispatchEvent(new Event(BusinessAffiliationAdmin.ON_SAVE_EVENT, { bubbles: true, cancelable: false }));
      this.editMode = false;
    } else {
      AppNotification.showError('Something went wrong, please try again');
      this.dispatchEvent(new Event(BusinessAffiliationAdmin.ON_ERROR_EVENT, { bubbles: true, cancelable: false }));
    }
  }

  async searchBusiness() {
    if (this.showGSTProcessing) {
      return;
    }

    if (!this.enteredGST || this.enteredGST.length <= 0) {
      this.invalidGSTNo = true;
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
}
