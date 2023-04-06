import '@vaadin/button';
import '@vaadin/checkbox';
import '@vaadin/dialog';
import '@vaadin/grid';
import '@vaadin/text-field';
import '@vaadin/horizontal-layout';
import '@vaadin/vertical-layout';
import '@vaadin/icon';
import '@vaadin/icons';
import Business from 'Frontend/generated/com/xor/holdall/data/model/user/customer/business/Business';
import CompanyAccountBusiness
    from 'Frontend/generated/com/xor/holdall/data/model/user/customer/business/CompanyAccountBusiness';
import {CompanyAccountBusinessEndpoint} from 'Frontend/generated/endpoints';
import {CommonUIUtils} from 'Frontend/utils/common-ui-utils';
import {AppNotification} from 'Frontend/utils/messages/show-notifications';
import {View} from 'Frontend/view';
import {html, render} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import {guard} from 'lit/directives/guard.js';
import {GridItemModel} from '@vaadin/grid';

@customElement('company-business-account-registration-view')
export class CompanyAccountBusinessView extends View {
  filter = '';

  @state()
  private foundBusiness: Business | undefined;

  @state()
  private invalidGSTNo = false;

  @state()
  private showGSTProcessing: boolean = false;

  @state()
  private showNewCompanyAccount: boolean = false;

  @state()
  gridData: CompanyAccountBusiness[] = [];

  enteredGST: string = '';

  render() {
    return html` <div class="flex w-full">
        <div class="flex flex-col flex-1">
          <div class="top-bar p-l bg-base flex gap-l">
            <vaadin-text-field
              placeholder="Search"
              class="flex-1"
              @value-changed=${(evt: CustomEvent) => {
                this.filter = evt.detail.value;
                this.refreshGrid();
              }}
              clear-button-visible
            >
              <vaadin-icon slot="prefix" icon="vaadin:search"></vaadin-icon>
            </vaadin-text-field>
            <vaadin-button theme="primary" @click=${(evt: CustomEvent) => (this.showNewCompanyAccount = true)}
              >Create New</vaadin-button
            >
          </div>
          <div style="height: calc(100vh - 180px);">
            <vaadin-grid .items=${this.gridData} class="h-full">
              <vaadin-grid-column path="businessName" auto-width flex-grow="1"></vaadin-grid-column>
              <vaadin-grid-column path="tradeName" auto-width flex-grow="1"></vaadin-grid-column>
              <vaadin-grid-column path="gstNo" auto-width flex-grow="1"></vaadin-grid-column>
              <vaadin-grid-column
                path="billingAddress"
                .renderer="${this.addressRenderer}"
                auto-width
                flex-grow="1"
              ></vaadin-grid-column>
            </vaadin-grid>
          </div>
        </div>
        <div class="bg-base shadow-s p-l ${this.showNewCompanyAccount ? '' : 'hidden'}" style="width: 30%">
          <div class="flex flex-col w-full">
            <h3>Create new Company</h3>
            <div class="flex justify-center w-full gap-l flex">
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
                      ? html`<vaadin-button
                          theme="primary"
                          @click=${(evt: CustomEvent) => {
                            this.createCompanyBusiness();
                          }}
                          >Save This Business</vaadin-button
                        >`
                      : html`<div class="bg-error-10 border border-error-50 p-m rounded-m text-error">
                          <span>This GSTIN is inactive, you can not use this GSTIN</span>
                        </div>`}`
                : this.invalidGSTNo
                ? html`<div class="bg-error-10 border border-error-50 p-m rounded-m text-error">
                    <span>Please enter valid GSTIN</span>
                  </div>`
                : html`<div class="bg-primary-10 border border-primary-50 p-m rounded-m text-primary">
                    <span>Enter GST No. in search field above and press continue.</span>
                  </div>`}
            </div>
            <vaadin-button
              class="mt-l"
              theme="error"
              @click=${(evt: CustomEvent) => {
                this.showNewCompanyAccount = false;
              }}
              >Cancel</vaadin-button
            >
          </div>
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

  async refreshGrid() {
    this.gridData = await CompanyAccountBusinessEndpoint.list(this.filter);
  }

  private addressRenderer = (root: HTMLElement, _: HTMLElement, model: GridItemModel<Business>) => {
    const business = model.item;
    render(html` <span>${CommonUIUtils.parsePostalAddressInStringHTML(business.billingAddress!)} </span> `, root);
  };

  async createCompanyBusiness() {
    if (!this.foundBusiness) {
      return;
    }

    var result = await CompanyAccountBusinessEndpoint.createCompanyAccountBusiness(this.foundBusiness);
    if (result.result) {
      AppNotification.showSuccess('Company Account created.');
    }
    this.showNewCompanyAccount = false;
    this.refreshGrid();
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

    var result = await CompanyAccountBusinessEndpoint.findBusinessByGSTNo(this.enteredGST);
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

  async connectedCallback() {
    super.connectedCallback();
    this.classList.add('h-full', 'w-full', 'flex', 'flex-col');
    this.refreshGrid();
    this.clearForm();
  }
}
