import {Binder, field} from '@hilla/form';
import '@vaadin/button';
import '@vaadin/combo-box';
import {ComboBoxRenderer} from '@vaadin/combo-box';
import '@vaadin/number-field';
import '@vaadin/scroller';
import '@vaadin/text-field';
import '@vaadin/vertical-layout';
import PostalAddress from 'Frontend/generated/com/xor/holdall/data/model/postal/PostalAddress';
import PostalAddressModel from 'Frontend/generated/com/xor/holdall/data/model/postal/PostalAddressModel';
import PostalState from 'Frontend/generated/com/xor/holdall/data/model/postal/PostalState';
import CustomerShippingAddress
  from 'Frontend/generated/com/xor/holdall/data/model/user/customer/CustomerShippingAddress';
import {CustomerEndpoint, PostalEndpoint} from 'Frontend/generated/endpoints';
import {appStore} from 'Frontend/stores/app-store';
import {CommonUIUtils} from 'Frontend/utils/common-ui-utils';
import {AppNotification} from 'Frontend/utils/messages/show-notifications';
import {AppComponent} from 'Frontend/view';
import {html, PropertyValueMap, render} from 'lit';
import {customElement, query, state} from 'lit/decorators.js';

@customElement('postal-address-form')
export class PostalAddressForm extends AppComponent {
    public static ON_SAVE_EVENT = 'on-save';
    public static ON_CANCEL_EVENT = 'on-cancel';
    public static ON_ERROR_EVENT = 'on-error';
    public static ON_ERROR_RESET_EVENT = 'on-error-reset';

    @state()
    toEditAddress: CustomerShippingAddress = {} as CustomerShippingAddress;

    @state()
    editMode: boolean = false;

    @query('#state-combo')
    stateCombo: any;

    savingAddress: boolean = false;
    postalStates: PostalState[] = [];
    private binder = new Binder<PostalAddress, PostalAddressModel>(this, PostalAddressModel);

    constructor() {
        super();
        this.setupBinder();
    }

    setupBinder() {
        this.binder.for(this.binder.model.addressAttention).addValidator({
            message: 'Please enter valid name',
            validate: async (value: string) => {
                return value ? value.length > 2 : false;
            },
            impliesRequired: true,
        });

        this.binder.for(this.binder.model.addressAttention).addValidator({
            message: 'Please enter address (=,<,> not allowed)',
            validate: async (value: string) => {
                var regex = /[=<>;`'~!@#$%^&*()-+=]/;
                const reg = new RegExp(regex);
                return value ? (value.length <= 0 ? true : !reg.test(value)) : true;
            },
            impliesRequired: true,
        });

        this.binder.for(this.binder.model.addressLine1).addValidator({
            message: 'Please enter address (=,<,> not allowed)',
            validate: async (value: string) => {
                var regex = /[=<>;`]/;
                const reg = new RegExp(regex);
                return value ? (value.length <= 0 ? true : !reg.test(value)) : true;
            },
            impliesRequired: true,
        });

        this.binder.for(this.binder.model.addressLine1).addValidator({
            message: 'Address line should be between 3 and 100 characters',
            validate: async (value: string) => {
                return value != undefined && value.length > 3 && value.length < 100;
            },
            impliesRequired: true,
        });

        this.binder.for(this.binder.model.addressLine2).addValidator({
            message: 'Please enter address (=,<,> not allowed)',
            validate: async (value: string) => {
                var regex = /[=<>;`]/;
                const reg = new RegExp(regex);
                return value ? (value.length <= 0 ? true : !reg.test(value)) : true;
            },
            impliesRequired: false,
        });

        this.binder.for(this.binder.model.addressLine2).addValidator({
            message: 'Address line should be less than 100 characters',
            validate: async (value: string) => {
                return value ? value.length < 100 : true;
            },
            impliesRequired: true,
        });

        this.binder.for(this.binder.model.landmark).addValidator({
            message: 'Please enter address (=,<,> not allowed)',
            validate: async (value: string) => {
                var regex = /[=<>;`]/;
                const reg = new RegExp(regex);
                return value ? (value.length <= 0 ? true : !reg.test(value)) : true;
            },
            impliesRequired: false,
        });

        this.binder.for(this.binder.model.landmark).addValidator({
            message: 'Landmark line should be less than 100 characters',
            validate: async (value: string) => {
                return value ? value.length < 100 : true;
            },
            impliesRequired: true,
        });

        this.binder.for(this.binder.model.city).addValidator({
            message: 'Please enter address (=,<,> not allowed)',
            validate: async (value: string) => {
                var regex = /[=<>;`]/;
                const reg = new RegExp(regex);
                return value ? (value.length <= 0 ? true : !reg.test(value)) : true;
            },
            impliesRequired: true,
        });

        this.binder.for(this.binder.model.addressPhoneNo).addValidator({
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
            validate: (value: PostalAddress) => {
                let pattern = /^[6789]\d{9}$/;
                if (!value.addressPhoneNo || !value.addressPhoneNo!.match(pattern)) {
                    return [{property: this.binder.model.addressPhoneNo}];
                }
                return [];
            },
            impliesRequired: true,
        });
    }

    render() {
        return html`
            <vaadin-vertical-layout style="align-items: stretch; height: 100%;">
                <header
                        class="draggable"
                        style="border-bottom: 1px solid var(--lumo-contrast-10pct); padding: var(--lumo-space-m) var(--lumo-space-l);"
                >
                    <h2
                            style="font-size: var(--lumo-font-size-xl); font-weight: 600; line-height: var(--lumo-line-height-xs); margin: 0;"
                    >
                        Create new shipping address
                    </h2>
                </header>
                <vaadin-scroller scroll-direction="vertical" style="padding: var(--lumo-space-l);">
                    <vaadin-vertical-layout
                            aria-labelledby="personal-title"
                            role="region"
                            style="align-items: stretch; margin-bottom: var(--lumo-space-m);"
                    >
                        <vaadin-text-field
                                colspan="2"
                                label="Name"
                                placeholder="e.g John Doe"
                                ${field(this.binder.model.addressAttention)}
                        ></vaadin-text-field>
                        <vaadin-number-field
                                class="w-full"
                                label="Mobile"
                                max="12"
                                ${field(this.binder.model.addressPhoneNo)}
                                helper-text="Please type your 10 digit mobile no here."
                        >
                            <div slot="prefix">+84</div>
                        </vaadin-number-field>
                        <vaadin-text-field
                                colspan="2"
                                label="Address Line 1"
                                ${field(this.binder.model.addressLine1)}
                        ></vaadin-text-field>
                        <vaadin-text-field
                                colspan="2"
                                label="Address Line 2"
                                ${field(this.binder.model.addressLine2)}
                        ></vaadin-text-field>
                        <vaadin-text-field colspan="2" label="Landmark"
                                           ${field(this.binder.model.landmark)}></vaadin-text-field>
                        <vaadin-text-field colspan="2" label="City"
                                           ${field(this.binder.model.city)}></vaadin-text-field>
                        <vaadin-combo-box
                                id="state-combo"
                                label="State"
                                placeholder="Select State"
                                .selectedItem=${null}
                                .items="${this.postalStates}"
                                colspan="2"
                                .renderer="${this.rendererPostal}"
                                ${field(this.binder.model.state)}
                                .value=${''}
                        ></vaadin-combo-box>
                        <vaadin-number-field
                                colspan="2"
                                class="w-full"
                                label="Pin Code"
                                ${field(this.binder.model.pin)}
                        ></vaadin-number-field>
                    </vaadin-vertical-layout>
                </vaadin-scroller>
                <footer
                        style="min-height: auto;height:auto;background-color: var(--lumo-contrast-5pct); padding: var(--lumo-space-s) var(--lumo-space-m); text-align: right;"
                >
                    <vaadin-button
                            theme="tertiary"
                            style="margin-inline-end: var(--lumo-space-m);"
                            @click="${() => this.canceled()}"
                    >
                        Cancel
                    </vaadin-button>
                    <vaadin-button theme="primary" @click="${() => this.saveAddress()}"> Save</vaadin-button>
                </footer>
            </vaadin-vertical-layout>`;
    }

    canceled() {
        this.clearForm();
        this.dispatchEvent(new Event(PostalAddressForm.ON_CANCEL_EVENT, {bubbles: true, cancelable: false}));
    }

    async saveAddress() {
        this.dispatchEvent(new Event(PostalAddressForm.ON_ERROR_RESET_EVENT, {bubbles: true, cancelable: false}));
        if (!appStore.loggedIn) {
            throw new Error('Invalid usage, please set customer data');
        }

        if (this.savingAddress) {
            return;
        }

        this.savingAddress = true;
        try {
            const valid = await this.binder.validate();

            if (valid.length > 0) {
                this.dispatchEvent(new Event(PostalAddressForm.ON_ERROR_EVENT, {bubbles: true, cancelable: false}));
                AppNotification.showError('Please correct errors.');
                return;
            }

            const address = this.binder.value;
            if (this.editMode) {
                this.toEditAddress.address = address;
                const result = await CustomerEndpoint.updateShippingAddress(this.toEditAddress);
                if (result) {
                    AppNotification.showSuccess('Address sucessfully added!');
                    var evt = new Event(PostalAddressForm.ON_SAVE_EVENT, {bubbles: true, cancelable: false});
                    this.dispatchEvent(evt);
                } else {
                }
            } else {
                const result = await CustomerEndpoint.addNewShippingAddress(address);
                if (result > 0) {
                    AppNotification.showSuccess('Address sucessfully added!');
                    var cevent = new CustomEvent(PostalAddressForm.ON_SAVE_EVENT, {
                        bubbles: true,
                        cancelable: false,
                        detail: {createdAddressId: result},
                    });
                    this.dispatchEvent(cevent);
                } else {
                }
            }
        } catch (e) {
            this.dispatchEvent(new Event(PostalAddressForm.ON_ERROR_EVENT, {bubbles: true, cancelable: false}));
            AppNotification.showError('Please correct errors.');
        }

        this.savingAddress = false;
        this.clearForm();
    }

    public setEditData(address: CustomerShippingAddress) {
        this.clearForm();
        this.binder.read(address.address);
        this.editMode = true;
    }

    clearForm() {
        if (this.stateCombo) {
            (this.stateCombo as HTMLInputElement).value = '';
        }
        this.binder.clear();
        this.dispatchEvent(new Event(PostalAddressForm.ON_ERROR_RESET_EVENT, {bubbles: true, cancelable: false}));
    }

    async connectedCallback() {
        super.connectedCallback();
        if (!this.postalStates || this.postalStates.length < 0) {
            this.postalStates = await PostalEndpoint.getStates();
        }
        this.clearForm();
        if (this.toEditAddress && this.toEditAddress.id && this.toEditAddress.id > 0) {
            this.setEditData(this.toEditAddress);
        } else {
            this.editMode = false;
        }
    }

    protected firstUpdated(_changedProperties: PropertyValueMap<any> | Map<PropertyKey, unknown>): void {
        if (
            (!this.binder.value.state || !this.binder.value.state.length || this.binder.value.state.length <= 0) &&
            this.stateCombo
        ) {
            if (this.postalStates.length == 1) {
                (this.stateCombo as HTMLInputElement).value = this.postalStates[0];
            } else {
                (this.stateCombo as HTMLInputElement).value = '';
            }
        }
    }

    private rendererPostal: ComboBoxRenderer<PostalState> = (root, _, {item: state}) => {
        render(html`
            <div style="display: flex;">${CommonUIUtils.upperCaseUnderscoreToHumanFriendly(state)}</div>`, root);
    };
}