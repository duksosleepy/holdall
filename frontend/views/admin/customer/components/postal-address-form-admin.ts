import {Binder, field} from '@hilla/form';
import '@vaadin/button';
import '@vaadin/combo-box';
import {ComboBoxDataProvider, ComboBoxRenderer, ComboBoxSelectedItemChangedEvent} from '@vaadin/combo-box';
import '@vaadin/number-field';
import '@vaadin/scroller';
import '@vaadin/text-field';
import '@vaadin/vertical-layout';
import PostalAddress from 'Frontend/generated/com/xor/holdall/data/model/postal/PostalAddress';
import PostalAddressModel from 'Frontend/generated/com/xor/holdall/data/model/postal/PostalAddressModel';
import {AdminCustomerEndpoint, PostalEndpoint} from 'Frontend/generated/endpoints';
import {appStore} from 'Frontend/stores/app-store';
import {AppNotification} from 'Frontend/utils/messages/show-notifications';
import {AppComponent} from 'Frontend/view';
import {html, render} from 'lit';
import {customElement, query, state} from 'lit/decorators.js';
import PostalWard from "Frontend/generated/com/xor/holdall/data/model/postal/PostalWard";
import {
    ComboBoxDataProviderCallback,
    ComboBoxDataProviderParams
} from "@vaadin/combo-box/src/vaadin-combo-box-data-provider-mixin";
import Pageable from "Frontend/generated/dev/hilla/mappedtypes/Pageable";
import {isLoggedIn} from "Frontend/login/auth";

@customElement('postal-address-form-admin')
export class PostalAddressFormAdmin extends AppComponent {
    public static ON_SAVE_EVENT = 'on-save';
    public static ON_CANCEL_EVENT = 'on-cancel';
    public static ON_ERROR_EVENT = 'on-error';
    public static ON_ERROR_RESET_EVENT = 'on-error-reset';

    @state()
    customerId: number = -1;

    @state()
    toEditAddress: PostalAddress = {} as PostalAddress;

    @state()
    editMode: boolean = false;

    @query('#ward-combo')
    wardCombo: any;

    @state()
    selectedPostalWard: PostalWard | null | undefined = undefined;

    savingAddress: boolean = false;

    private binder = new Binder<PostalAddress, PostalAddressModel>(this, PostalAddressModel);

    constructor() {
        super();
        this.setupBinder();
    }

    setupBinder() {
        this.binder.for(this.binder.model.customerName).addValidator({
            message: 'Please enter valid name',
            validate: async (value: string) => {
                return value ? value.length > 2 : false;
            },
            impliesRequired: true,
        });

        this.binder.for(this.binder.model.customerName).addValidator({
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
                var regex = /[=<>;]/;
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
                var regex = /[=<>;]/;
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
                var regex = /[=<>;]/;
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
                                ${field(this.binder.model.customerName)}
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
                        <vaadin-combo-box
                                id="ward-combo"
                                colspan="2"
                                item-label-path="wardWithCode"
                                label="Ward"
                                placeholder="Select Ward"
                                .selectedItem=${null}
                                .dataProvider="${this.wardDataProvider}"
                                ${field(this.binder.model.ward)}
                                .renderer="${this.rendererWard}"
                                @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<PostalWard>) => {
                                    this.selectedPostalWard = evt.detail.value;
                                }}"
                        ></vaadin-combo-box>
                        <div colspan="2">
                            ${this.selectedPostalWard ? this.selectedPostalWard.stringValue : ''}
                        </div>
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
        this.dispatchEvent(new Event(PostalAddressFormAdmin.ON_CANCEL_EVENT, {bubbles: true, cancelable: false}));
    }

    async saveAddress() {
        this.dispatchEvent(new Event(PostalAddressFormAdmin.ON_ERROR_RESET_EVENT, {bubbles: true, cancelable: false}));
        if (!isLoggedIn()) {
            throw new Error('Invalid usage, please set customer data');
        }

        if (this.savingAddress) {
            return;
        }

        this.savingAddress = true;
        try {
            const valid = await this.binder.validate();

            if (valid.length > 0) {
                this.dispatchEvent(new Event(PostalAddressFormAdmin.ON_ERROR_EVENT, {
                    bubbles: true,
                    cancelable: false
                }));
                AppNotification.showError('Please correct errors.');
                return;
            }

            const address = this.binder.value;
            if (this.editMode) {
                this.toEditAddress = address;
                const result = await AdminCustomerEndpoint.updateShippingAddress(this.toEditAddress, this.customerId);
                if (result) {
                    AppNotification.showSuccess('Address sucessfully added!');
                    var evt = new Event(PostalAddressFormAdmin.ON_SAVE_EVENT, {bubbles: true, cancelable: false});
                    this.dispatchEvent(evt);
                } else {
                }
            } else {
                const result = await AdminCustomerEndpoint.addNewShippingAddress(address, this.customerId);
                if (result) {
                    AppNotification.showSuccess('Address sucessfully added!');
                    var evt = new Event(PostalAddressFormAdmin.ON_SAVE_EVENT, {bubbles: true, cancelable: false});
                    this.dispatchEvent(evt);
                } else {
                }
            }
        } catch (e) {
            this.dispatchEvent(new Event(PostalAddressFormAdmin.ON_ERROR_EVENT, {bubbles: true, cancelable: false}));
            AppNotification.showError('Please correct errors.');
        }

        this.savingAddress = false;
        this.clearForm();
    }

    public setEditData(address: PostalAddress) {
        this.binder.read(address);
        this.editMode = true;
    }

    clearForm() {
        if (this.wardCombo) {
            (this.wardCombo as HTMLInputElement).value = '';
        }
        this.dispatchEvent(new Event(PostalAddressFormAdmin.ON_ERROR_RESET_EVENT, {bubbles: true, cancelable: false}));
        this.binder.clear();
    }

    async connectedCallback() {
        super.connectedCallback();
        this.clearForm();
        if (this.toEditAddress && this.toEditAddress.id && this.toEditAddress.id > 0) {
            this.setEditData(this.toEditAddress);
        } else {
            this.editMode = false;
        }
    }

    wardDataProvider: ComboBoxDataProvider<PostalWard> = async (
        params: ComboBoxDataProviderParams,
        callback: ComboBoxDataProviderCallback<PostalWard>
    ) => {
        let page: Pageable = {
            pageNumber: params.page,
            pageSize: params.pageSize,
            sort: {
                orders: [],
            },
        };

        let gridData = await PostalEndpoint.getPostalWardsPaged(params.filter, page);
        let itemCount = await PostalEndpoint.countPostalWards(params.filter);
        callback(gridData, itemCount);
    };

    protected firstUpdated() {
        // this.clearForm();
    }

    private rendererWard: ComboBoxRenderer<PostalWard> = (root, _, {item: ward}) => {
        render(html`
            <div style="display: flex;">${ward.wardName + " - " + ward.wardCode}</div>`, root);
    };
}