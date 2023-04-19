import {Binder, field} from '@hilla/form';
import '@vaadin/combo-box';
import {ComboBoxRenderer, ComboBoxSelectedItemChangedEvent} from '@vaadin/combo-box';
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
import PostalState from 'Frontend/generated/com/xor/holdall/data/model/postal/PostalState';
import Customer from 'Frontend/generated/com/xor/holdall/data/model/user/customer/Customer';
import CustomerGender from 'Frontend/generated/com/xor/holdall/data/model/user/customer/CustomerGender';
import CustomerModel from 'Frontend/generated/com/xor/holdall/data/model/user/customer/CustomerModel';
import CustomerShippingAddress
    from 'Frontend/generated/com/xor/holdall/data/model/user/customer/CustomerShippingAddress';
import {AdminCustomerEndpoint, PostalEndpoint, UserInfoEndpoint} from 'Frontend/generated/endpoints';
import {CommonUIUtils} from 'Frontend/utils/common-ui-utils';
import {AppNotification} from 'Frontend/utils/messages/show-notifications';
import {View} from 'Frontend/view';
import {html, render} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import {guard} from 'lit/directives/guard.js';
import './components/business-affiliation-admin';
import './components/postal-address-form-admin';

@customElement('admin-customer-profile-view')
export class CustomerProfileView extends View {
    @state()
    customer: Customer = {} as Customer;
    @state()
    shippingDialogError = false;
    @state()
    showShippingAddressDialog: boolean = false;
    @state()
    currentEditShippingAddress: CustomerShippingAddress | undefined = undefined;
    @state()
    showBuesinessAffiliation: boolean = false;
    @state()
    showProfileInfo: boolean = false;
    @state()
    showOtherField: boolean = false;
    @state()
    showCompanyCode: boolean = false;
    postalStates: PostalState[] = [];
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
                var regex = /^\d+$/;
                const reg = new RegExp(regex);
                return value ? reg.test(value) && value.length == 10 : false;
            },
            impliesRequired: true,
        });

        this.binder.addValidator({
            message: 'Please enter valid mobile no',
            validate: (value: Customer) => {
                let pattern = /^[6789]\d{9}$/;
                if (!value.mobileNo.match(pattern)) {
                    return [{property: this.binder.model.mobileNo}];
                }
                return [];
            },
            impliesRequired: true,
        });

        this.binder.for(this.binder.model.mobileNo).addValidator({
            message: 'Oops, we already have account with this contact no!!',
            validate: async (contactNo: string) => {
                return await UserInfoEndpoint.isContactNoUnique(contactNo, this.binder.value.id!);
            },
        });

        this.binder.for(this.binder.model.username).addValidator({
            message: 'Oops, this email id is already registred!!',
            validate: async (emailId: string) => {
                return await UserInfoEndpoint.isUserNameUnique(emailId, this.binder.value.id!);
            },
        });

        this.billingAddressBinder.for(this.billingAddressBinder.model.addressLine1).addValidator({
            message: 'Please enter address (=,<,> not allowed)',
            validate: async (value: string) => {
                var regex = /[=<>;]/;
                const reg = new RegExp(regex);
                return value ? (value.length <= 0 ? true : !reg.test(value)) : true;
            },
            impliesRequired: true,
        });

        this.billingAddressBinder.for(this.billingAddressBinder.model.addressLine1).addValidator({
            message: 'Address line should be between 3 and 100 characters',
            validate: async (value: string) => {
                return value != undefined && value.length > 3 && value.length < 100;
            },
            impliesRequired: true,
        });

        this.billingAddressBinder.for(this.billingAddressBinder.model.addressLine2).addValidator({
            message: 'Please enter address (=,<,> not allowed)',
            validate: async (value: string) => {
                var regex = /[=<>;]/;
                const reg = new RegExp(regex);
                return value ? (value.length <= 0 ? true : !reg.test(value)) : true;
            },
            impliesRequired: true,
        });

        this.billingAddressBinder.for(this.billingAddressBinder.model.addressLine2).addValidator({
            message: 'Address line should be less than 100 characters',
            validate: async (value: string) => {
                return value ? value.length < 100 : true;
            },
            impliesRequired: true,
        });

        this.billingAddressBinder.for(this.billingAddressBinder.model.landmark).addValidator({
            message: 'Please enter address (=,<,> not allowed)',
            validate: async (value: string) => {
                var regex = /[=<>;]/;
                const reg = new RegExp(regex);
                return value ? (value.length <= 0 ? true : !reg.test(value)) : true;
            },
            impliesRequired: true,
        });

        this.billingAddressBinder.for(this.billingAddressBinder.model.landmark).addValidator({
            message: 'Landmark line should be less than 100 characters',
            validate: async (value: string) => {
                return value ? value.length < 100 : true;
            },
            impliesRequired: true,
        });

        this.billingAddressBinder.for(this.billingAddressBinder.model.city).addValidator({
            message: 'Please enter address (=,<,> not allowed)',
            validate: async (value: string) => {
                var regex = /[=<>;]/;
                const reg = new RegExp(regex);
                return value ? (value.length <= 0 ? true : !reg.test(value)) : true;
            },
            impliesRequired: true,
        });

        this.billingAddressBinder.for(this.billingAddressBinder.model.pin).addValidator({
            message: 'Please enter valid pin code (max 6 digits)',
            validate: async (value: string) => {
                var regex = /^\d+$/;
                const reg = new RegExp(regex);
                return value ? reg.test(value) && value.length == 6 : false;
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
                                    label="First Name"
                                    placeholder="e.g John"
                                    required
                                    ${field(this.binder.model.firstName)}
                            >
                            </vaadin-text-field>
                            <vaadin-text-field
                                    label="Last Name"
                                    placeholder="e.g Smith"
                                    required
                                    ${field(this.binder.model.lastName)}
                            >
                            </vaadin-text-field>
                            <vaadin-email-field
                                    label="Email"
                                    placeholder="e.g abc@gmail.com"
                                    required
                                    ${field(this.binder.model.username)}
                            >
                            </vaadin-email-field>
                            <vaadin-number-field
                                    label="Mobile"
                                    max="12"
                                    ${field(this.binder.model.mobileNo)}
                                    helper-text="Please type your 10 digit mobile no here."
                            >
                                <div slot="prefix">+84</div>
                            </vaadin-number-field>
                            <vaadin-combo-box
                                    label="Gender"
                                    .items="${[CustomerGender.Male, CustomerGender.Female]}"
                                    ${field(this.binder.model.gender)}
                            ></vaadin-combo-box>
                            <vaadin-date-picker label="Birth date"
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
                                    <div class="flex gap-s">
                                        <h4 class="">No business affiliated yet.</h4>
                                        <span
                                                @click="${() => {
                                                    this.showBuesinessAffiliation = true;
                                                }}"
                                                class="${this.showBuesinessAffiliation ? 'hidden' : ''} cursor-pointer text-primary"
                                        >Affiliate Business</span
                                        >

                                        <span
                                                @click="${() => {
                                                    this.showBuesinessAffiliation = false;
                                                }}"
                                                class="${this.showBuesinessAffiliation ? '' : 'hidden'} cursor-pointer text-error"
                                        >Cancel</span
                                        >
                                    </div>
                                    <div class="${this.showBuesinessAffiliation ? '' : 'hidden'} mb-l">
                                        <business-affiliation-view-admin
                                                .customer=${this.customer}
                                                @on-save=${() => {
                                                    this.showBuesinessAffiliation = false;
                                                    this.refreshCustomerData();
                                                }}
                                        ></business-affiliation-view-admin>
                                    </div>

                                    <div class="flex">
                                        <h3 class="flex-1">Billing Address</h3>
                                    </div>

                                    <div>
                                        <vaadin-form-layout .responsiveSteps="${this.responsiveSteps}">
                                            <vaadin-text-field
                                                    label="Name"
                                                    placeholder="e.g John Doe"
                                                    ${field(this.billingAddressBinder.model.addressAttention)}
                                            ></vaadin-text-field>
                                            <vaadin-number-field
                                                    class="w-full"
                                                    label="Mobile"
                                                    max="12"
                                                    ${field(this.billingAddressBinder.model.addressPhoneNo)}
                                                    helper-text="Please type your 10 digit mobile no here."
                                            >
                                                <div slot="prefix">+84</div>
                                            </vaadin-number-field>
                                            <vaadin-text-field
                                                    label="Address Line 1"
                                                    ${field(this.billingAddressBinder.model.addressLine1)}
                                            ></vaadin-text-field>
                                            <vaadin-text-field
                                                    label="Address Line 2"
                                                    ${field(this.billingAddressBinder.model.addressLine2)}
                                            ></vaadin-text-field>
                                            <vaadin-text-field
                                                    label="Landmark"
                                                    ${field(this.billingAddressBinder.model.landmark)}
                                            ></vaadin-text-field>
                                            <vaadin-text-field label="City"
                                                               ${field(this.billingAddressBinder.model.city)}></vaadin-text-field>
                                            <vaadin-combo-box
                                                    id="state-combo"
                                                    label="State"
                                                    placeholder="Select State"
                                                    .selectedItem=${null}
                                                    .items="${this.postalStates}"
                                                    .renderer="${this.rendererPostal}"
                                                    ${field(this.billingAddressBinder.model.state)}
                                            ></vaadin-combo-box>
                                            <vaadin-number-field
                                                    label="Pin Code"
                                                    ${field(this.billingAddressBinder.model.pin)}
                                            ></vaadin-number-field>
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
                    <h3 class="flex-1">Shipping Address</h3>
                    <vaadin-button theme="" @click="${() => (this.showShippingAddressDialog = true)}"
                    >
                        <vaadin-icon class="mb-xs mr-s" icon="lumo:plus"></vaadin-icon>
                        Create new shipping address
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
                                                                        ${CommonUIUtils.parseAddressInStringHTML(shippingAddr!)}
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
                            .postalStates="${[this.customer.billingAddress?.state]}"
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
                            .postalStates="${[this.customer.billingAddress?.state]}"
                    ></postal-address-form-admin>`,
                root
            );
        }
    };

    async deleteShippingAddress(address: CustomerShippingAddress) {
        var result = await AdminCustomerEndpoint.deleteShippingAddress(address, this.customer.id!);
        if (result) {
            this.refreshCustomerData();
        }
    }

    editShippingAddress(shippingAddr: CustomerShippingAddress) {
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
        this.binder.read(customer);
        this.billingAddressBinder.read(customer.billingAddress!);
    }

    async connectedCallback() {
        super.connectedCallback();
        this.postalStates = await PostalEndpoint.getStates();
        this.setBinderData(this.customer);
    }

    private rendererPostal: ComboBoxRenderer<PostalState> = (root, _, {item: state}) => {
        render(html`
            <div style="display: flex;">${CommonUIUtils.upperCaseUnderscoreToHumanFriendly(state)}</div>`, root);
    };
}