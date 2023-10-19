import {Binder, field} from '@hilla/form';
import '@vaadin/combo-box';
import {ComboBox, ComboBoxSelectedItemChangedEvent} from '@vaadin/combo-box';
import '@vaadin/dialog';
import '@vaadin/email-field';
import {FormLayoutResponsiveStep} from '@vaadin/form-layout';
import '@vaadin/icon';
import '@vaadin/number-field';
import '@vaadin/text-field';
import '@vaadin/vaadin-lumo-styles/vaadin-iconset';
import '@vaadin/vertical-layout';
import PostalAddress from 'Frontend/generated/com/xor/holdall/data/model/postal/PostalAddress';
import PostalAddressModel from 'Frontend/generated/com/xor/holdall/data/model/postal/PostalAddressModel';
import Customer from 'Frontend/generated/com/xor/holdall/data/model/user/customer/Customer';
import CustomerGender from 'Frontend/generated/com/xor/holdall/data/model/user/customer/CustomerGender';
import CustomerModel from 'Frontend/generated/com/xor/holdall/data/model/user/customer/CustomerModel';
import {AdminCustomerEndpoint, PostalEndpoint} from 'Frontend/generated/endpoints';
import {CommonUIUtils} from 'Frontend/utils/common-ui-utils';
import {AppNotification} from 'Frontend/utils/messages/show-notifications';
import {View} from 'Frontend/view';
import {html, render} from 'lit';
import {customElement, query, state} from 'lit/decorators.js';
import {guard} from 'lit/directives/guard.js';
import './components/postal-address-form-admin';
import PostalWard from "Frontend/generated/com/xor/holdall/data/model/postal/PostalWard";
import PostalDistrict from "Frontend/generated/com/xor/holdall/data/model/postal/PostalDistrict";
import PostalProvince from "Frontend/generated/com/xor/holdall/data/model/postal/PostalProvince";
import { translate } from 'lit-translate';

@customElement('admin-customer-profile-view')
export class CustomerProfileView extends View {
    @state()
    customer: Customer = {} as Customer;
    @state()
    shippingDialogError = false;
    @state()
    showShippingAddressDialog: boolean = false;
    @state()
    currentEditShippingAddress: PostalAddress | undefined = undefined;

    @state()
    showProfileInfo: boolean = false;
    @state()
    showOtherField: boolean = false;

    @state()
    showCompanyCode: boolean = false;

    @state()
    selectedProvince: PostalProvince | null | undefined = undefined;

    @state()
    selectedDistrict: PostalDistrict | null | undefined = undefined;

    @state()
    selectedPostalWard: PostalWard | null | undefined = undefined;

    @query("#province-district-combo")
    provinceCombo: any;

    @query("#postal-district-combo")
    districtCombo: any;

    @query("#postal-ward-combo")
    wardCombo: any;

    @state()
    provinceData: PostalProvince[] = [];

    @state()
    districtData: PostalDistrict[] = [];

    @state()
    wardsData: PostalWard[] = [];

    private responsiveSteps: FormLayoutResponsiveStep[] = [
        {minWidth: 0, columns: 1},
        {minWidth: '500px', columns: 2},
    ];
    private binder = new Binder<Customer, CustomerModel>(this, CustomerModel);
    private billingAddressBinder = new Binder<PostalAddress, PostalAddressModel>(this, PostalAddressModel);

    constructor() {
        super();
        this.setupBinder();
    }

    setupBinder() {
        this.binder.for(this.binder.model.firstName).addValidator({
            message: 'Please enter valid name',
            validate: async (value: string) => {
                return value ? value.length > 2 : false;
            },
            impliesRequired: true,
        });
        this.binder.for(this.binder.model.lastName).addValidator({
            message: 'Please enter valid name',
            validate: async (value: string) => {
                return value ? value.length > 2 : false;
            },
            impliesRequired: true,
        });

        this.binder.for(this.binder.model.mobileNo).addValidator({
            message: 'Please enter valid contact no (max 10 digits)',
            validate: async (value: string) => {
                return value ? value.length <= 12 : false;
            },
            impliesRequired: true,
        });

        this.binder.for(this.binder.model.mobileNo).addValidator({
            message: 'Oops, we already have account with this contact no!!',
            validate: async (contactNo: string) => {
                return await AdminCustomerEndpoint.isContactNoUnique(contactNo, this.binder.value.id!);
            },
        });

        this.binder.for(this.binder.model.email).addValidator({
            message: 'Oops, this email id is already registered!!',
            validate: async (emailId: string) => {
                return await AdminCustomerEndpoint.isUserNameUnique(emailId, this.binder.value.id!);
            },
        });

        this.billingAddressBinder.for(this.billingAddressBinder.model.street).addValidator({
            message: 'Please enter address (=,<,> not allowed)',
            validate: async (value: string) => {
                var regex = /[=<>;]/;
                const reg = new RegExp(regex);
                return value ? (value.length <= 0 ? true : !reg.test(value)) : true;
            },
            impliesRequired: true,
        });

        this.billingAddressBinder.for(this.billingAddressBinder.model.street).addValidator({
            message: 'Address line should be between 3 and 100 characters',
            validate: async (value: string) => {
                return value != undefined && value.length > 3 && value.length < 100;
            },
            impliesRequired: true,
        });
    }

    render() {
        if (!this.customer || !this.customer.id || this.customer.id < 0) {
            return html``;
        }

        return html`
            <div class="flex gap-m">
                <div class="flex-1 flex flex-col">
                    <div class="personla-info flex flex-col shadow-xs bg-base p-l flex-1">
                        <vaadin-form-layout .responsiveSteps="${this.responsiveSteps}">
                            <vaadin-text-field
                                    label=${translate('customer.first-name')}
                                    placeholder="e.g John"
                                    required
                                    ${field(this.binder.model.firstName)}
                            >
                            </vaadin-text-field>
                            <vaadin-text-field
                                    label=${translate('customer.last-name')}
                                    placeholder="e.g Smith"
                                    required
                                    ${field(this.binder.model.lastName)}
                            >
                            </vaadin-text-field>
                            <vaadin-email-field
                                    label=${translate('customer.email')}
                                    placeholder="e.g abc@gmail.com"
                                    required
                                    ${field(this.binder.model.email)}
                            >
                            </vaadin-email-field>
                            <vaadin-number-field
                                    label=${translate('customer.mobile')}
                                    ${field(this.binder.model.mobileNo)}
                                    helper-text="Please type your 10 digit mobile no here."
                            >
                                <div slot="prefix">+84</div>
                            </vaadin-number-field>
                            <vaadin-combo-box
                                    label=${translate('customer.gender')}
                                    .items="${[CustomerGender.Male, CustomerGender.Female]}"
                                    ${field(this.binder.model.gender)}
                            ></vaadin-combo-box>
                            <vaadin-date-picker label=${translate('customer.birth-date')}
                                                ${field(this.binder.model.birthDate)}></vaadin-date-picker>

                            <div class="flex justify-end mt-l" colspan="2">
                                <vaadin-button theme="" @click="${() => this.updateCustomer()}">Update</vaadin-button>
                            </div>
                        </vaadin-form-layout>
                    </div>
                </div>
                <div class="flex-1 flex flex-col">
                    ${this.customer.parentBusiness
                            ? html`
                                <div class="personla-info bg-base shadow-xs flex flex-col flex-1 p-l">
                                    <div>
                                        <business-affiliation-view-admin
                                                .customer=${this.customer}
                                                @on-save=${() => {
                                                    this.refreshCustomerData();
                                                }}
                                        ></business-affiliation-view-admin>
                                    </div>
                                </div>`
                            : html`
                                <div class="personla-info flex flex-col shadow-xs bg-base p-l flex-1">
                                    <div class="flex">
                                        <h3 class="flex-1">${translate('customer.billing-address')}</h3>
                                    </div>

                                    <div>
                                        <vaadin-form-layout .responsiveSteps="${this.responsiveSteps}">
                                            <vaadin-text-field
                                                    label=${translate('customer.name')}
                                                    placeholder="e.g John Doe"
                                                    ${field(this.billingAddressBinder.model.customerName)}
                                            ></vaadin-text-field>
                                            <vaadin-number-field
                                                    class="w-full"
                                                    label=${translate('customer.mobile')}
                                                    max="12"
                                                    ${field(this.billingAddressBinder.model.addressPhoneNo)}
                                                    helper-text="Please type your 10 digit mobile no here."
                                            >
                                                <div slot="prefix">+84</div>
                                            </vaadin-number-field>

                                            <vaadin-combo-box
                                                    colspan="2"
                                                    label=${translate('customer.select-province')}
                                                    id="province-district-combo"
                                                    .items="${this.provinceData}"
                                                    item-label-path="name"
                                                    placeholder=${translate('customer.select-province')}
                                                    @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<PostalProvince>) => {
                                                        this.selectedProvince = evt.detail.value;
                                                        this.updateDistrictData().then();
                                                    }}"
                                            ></vaadin-combo-box>
                                            <vaadin-combo-box
                                                    colspan="2"
                                                    ?disabled="${!this.selectedProvince}"
                                                    id="postal-district-combo"
                                                    label=${translate('customer.select-district')}
                                                    .items="${this.districtData}"
                                                    item-label-path="name"
                                                    placeholder=${translate('customer.select-district')}
                                                    @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<PostalDistrict>) => {
                                                        this.selectedDistrict = evt.detail.value;
                                                        this.updateWardData().then();
                                                    }}"
                                            ></vaadin-combo-box>
                                            <vaadin-combo-box
                                                    colspan="2"
                                                    ?disabled="${!this.selectedDistrict}"
                                                    id="postal-ward-combo"
                                                    label=${translate('customer.select-ward')}
                                                    item-label-path="wardName"
                                                    placeholder=${translate('customer.select-ward')}
                                                    .selectedItem=${null}
                                                    .items="${this.wardsData}"
                                                    ${field(this.billingAddressBinder.model.ward)}
                                                    @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<PostalWard>) => {
                                                        this.selectedPostalWard = evt.detail.value;
                                                    }}"
                                            ></vaadin-combo-box>
                                            <div colspan="2">
                                                ${this.selectedPostalWard ? this.selectedPostalWard.stringValue : ''}
                                            </div>
                                            <vaadin-text-field
                                                    colspan="2"
                                                    label=${translate('customer.street')}
                                                    ${field(this.billingAddressBinder.model.street)}
                                            ></vaadin-text-field>

                                            <div class="flex justify-end mt-l" colspan="2">
                                                <vaadin-button theme="" @click="${() => this.updateBillingAddress()}">
                                                    Update
                                                </vaadin-button>
                                            </div>
                                        </vaadin-form-layout>
                                    </div>
                                </div>`}
                </div>
            </div>

            <div class="personla-info flex flex-col mt-l shadow-xs bg-base p-l">
                <div class="flex gap-l">
                    <h3 class="flex-1">${translate('customer.shipping-address')}</h3>
                    <vaadin-button theme="" @click="${() => (this.showShippingAddressDialog = true)}"
                    >
                        <vaadin-icon class="mb-xs mr-s" icon="lumo:plus"></vaadin-icon>
                        ${translate('customer.create-new-shipping')}
                    </vaadin-button
                    >
                </div>

                <div class="flex text-l">
                    <div class="shipping-details-data pb-m mb-m w-full">
                        ${this.customer.shippingAddresses && this.customer.shippingAddresses.length > 0
                                ? html`
                                    <vaadin-radio-group theme="address-card-group" class="relative mb-m flex-1">
                                        ${this.customer.shippingAddresses && this.customer.shippingAddresses.length > 0
                                                ? html`${this.customer.shippingAddresses.map((shippingAddr) => {
                                                    return html`
                                                        <vaadin-radio-button theme="address-card"
                                                                             value="${shippingAddr?.id!}">
                                                            <div
                                                                    slot="label"
                                                                    class="address-card-container flex flex-col bg-contrast-10 border border-contrast-20 mr-s p-s"
                                                            >
                                                                <div class="address-details h-full">
                                                                    <div>
                                                                        ${CommonUIUtils.parsePostalAddressInStringHTML(shippingAddr!)}
                                                                    </div>
                                                                </div>
                                                                <div class="flex gap-s buttons-container z-index-3 justify-end">
                                                                    <vaadin-button
                                                                            theme="tertiary small"
                                                                            @click="${() => this.editShippingAddress(shippingAddr!)}"
                                                                    >Edit
                                                                    </vaadin-button
                                                                    >
                                                                    <vaadin-button
                                                                            theme="error tertiary small"
                                                                            @click="${() => this.deleteShippingAddress(shippingAddr!)}"
                                                                    >Delete
                                                                    </vaadin-button
                                                                    >
                                                                </div>
                                                            </div>
                                                        </vaadin-radio-button>
                                                    `;
                                                })}`
                                                : ''}
                                    </vaadin-radio-group>`
                                : ''}
                    </div>
                </div>
            </div>

            <vaadin-dialog
                    theme="no-padding"
                    aria-label="Create new shipping address"
                    .opened="${this.showShippingAddressDialog}"
                    @opened-changed="${(e: CustomEvent) => {
                        this.showShippingAddressDialog = e.detail.value;
                        if (e.detail.value == false) {
                            this.currentEditShippingAddress = undefined;
                        }
                    }}"
                    .renderer="${guard([this.shippingDialogError, this.currentEditShippingAddress], () => this.dialogRenderer)}"
            ></vaadin-dialog>
        `;
    }

    async updateBillingAddress() {
        const valid = await this.binder.validate();
        if (valid.length > 0) {
            return;
        }

        var updatedData = this.billingAddressBinder.value;

        var result = await AdminCustomerEndpoint.updateCustomerBillingAddress(updatedData, this.customer.id!);
        if (result) {
            AppNotification.showSuccess('Address successfully updated');
            this.refreshCustomerData();
        }
    }

    async updateCustomer() {
        const valid = await this.binder.validate();
        if (valid.length > 0) {
            return;
        }

        var updatedData = this.binder.value;
        var result = await AdminCustomerEndpoint.updateCustomerData(updatedData);
        if (result) {
            AppNotification.showSuccess('Customer Data successfully updated');
            this.refreshCustomerData();
        }
    }

    roleCaomboValueChanged(evt: ComboBoxSelectedItemChangedEvent<String>) {
        if (evt.detail.value) {
            this.showCompanyCode = true;
            this.showOtherField = evt.detail.value === 'Other';
        } else {
            this.showOtherField = false;
            this.showCompanyCode = false;
        }
    }

    dialogRenderer = (root: HTMLElement) => {
        if (!this.currentEditShippingAddress) {
            return render(
                html`
                    <postal-address-form-admin
                            @on-error=${() => {
                                this.shippingDialogError = true;
                            }}
                            @on-error-reset=${() => {
                                this.shippingDialogError = false;
                            }}
                            @on-save=${() => {
                                this.refreshCustomerData();
                                this.currentEditShippingAddress = undefined;
                                this.showShippingAddressDialog = false;
                            }}
                            @on-cancel=${() => {
                                this.showShippingAddressDialog = false;
                                this.currentEditShippingAddress = undefined;
                            }}
                            .customerId=${this.customer.id!}
                            .ward="${[this.customer.billingAddress?.ward]}"
                    ></postal-address-form-admin>`,
                root
            );
        } else {
            return render(
                html`
                    <postal-address-form-admin
                            .toEditAddress=${this.currentEditShippingAddress}
                            @on-error=${() => {
                                this.shippingDialogError = true;
                            }}
                            @on-error-reset=${() => {
                                this.shippingDialogError = false;
                            }}
                            @on-save=${() => {
                                this.refreshCustomerData();
                                this.currentEditShippingAddress = undefined;
                                this.showShippingAddressDialog = false;
                            }}
                            @on-cancel=${() => {
                                this.currentEditShippingAddress = undefined;
                                this.showShippingAddressDialog = false;
                            }}
                            .customerId=${this.customer.id!}
                            .ward="${[this.customer.billingAddress?.ward]}"
                    ></postal-address-form-admin>`,
                root
            );
        }
    };

    async deleteShippingAddress(address: PostalAddress) {
        var result = await AdminCustomerEndpoint.deleteShippingAddress(address, this.customer.id!);
        if (result) {
            this.refreshCustomerData();
        }
    }

    editShippingAddress(shippingAddr: PostalAddress) {
        this.currentEditShippingAddress = shippingAddr;
        this.showShippingAddressDialog = true;
    }

    async refreshCustomerData() {
        var custId = this.customer.id!;
        this.clearForm();
        this.customer = await AdminCustomerEndpoint.get(custId);
        this.setBinderData(this.customer);
        this.showShippingAddressDialog = false;
    }

    clearForm() {
        this.binder.clear();
        this.billingAddressBinder.clear();
    }

    setBinderData(customer: Customer) {
        let ward = customer.billingAddress?.ward;
        if (this.provinceCombo) {
            (this.provinceCombo as ComboBox<PostalProvince>).selectedItem = ward?.district?.province;
        }
        if (this.districtCombo) {
            (this.districtCombo as ComboBox<PostalDistrict>).selectedItem = ward?.district;
        }

        this.binder.read(customer);
        this.billingAddressBinder.read(customer.billingAddress!);
    }

    async connectedCallback() {
        super.connectedCallback();
        this.provinceData = await PostalEndpoint.getProvinces();
        this.setBinderData(this.customer);
    }

    private async updateDistrictData() {
        if (!this.selectedProvince) {
            this.districtData = [];
            return;
        }

        this.districtData = await PostalEndpoint.getDistricts(this.selectedProvince.id!);
    }

    private async updateWardData() {
        if (!this.selectedDistrict) {
            this.wardsData = [];
            return;
        }

        this.wardsData = await PostalEndpoint.getWards(this.selectedDistrict.id!);
    }
}