import {customElement, query, state} from "lit/decorators.js";
import {View} from "Frontend/view";
import {html, render} from "lit";
import '@vaadin/icon';
import '@vaadin/icons';
import type {FormLayoutResponsiveStep} from '@vaadin/form-layout';
import '@vaadin/form-layout';
import {comboBoxRenderer} from "@vaadin/combo-box/lit.js";
import {ComboBox, ComboBoxDataProvider, ComboBoxRenderer, ComboBoxSelectedItemChangedEvent} from "@vaadin/combo-box";
import ProductMinimalData from "Frontend/generated/com/xor/holdall/data/model/product/minimaldata/ProductMinimalData";
import {
    ComboBoxDataProviderCallback,
    ComboBoxDataProviderParams
} from "@vaadin/combo-box/src/vaadin-combo-box-data-provider-mixin";
import Pageable from "Frontend/generated/dev/hilla/mappedtypes/Pageable";
import {
    AdminCustomerEndpoint,
    AdminSalesOrderEndpoint,
    CustomerEndpoint, PaymentMethodEndpoint,
    PostalEndpoint,
    ProductEndpoint
} from "Frontend/generated/endpoints";
import CustomerFilters from "Frontend/generated/com/xor/holdall/data/service/user/customer/CustomerFilters";
import {CommonUIUtils} from "Frontend/utils/common-ui-utils";
import {ComboBoxLitRenderer} from "@vaadin/combo-box/lit";
import Customer from "Frontend/generated/com/xor/holdall/data/model/user/customer/Customer";
import {Binder, field} from "@hilla/form";
import CustomerModel from "Frontend/generated/com/xor/holdall/data/model/user/customer/CustomerModel";
import Product from "Frontend/generated/com/xor/holdall/data/model/product/Product";
import SalesOrderItem from "Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrderItem";
import PostalWard from "Frontend/generated/com/xor/holdall/data/model/postal/PostalWard";
import ApprovalStatus from "Frontend/generated/com/xor/groundwork/domain/model/entities/ApprovalStatus";
import {AppNotification} from "Frontend/utils/messages/show-notifications";
import PostalAddress from "Frontend/generated/com/xor/holdall/data/model/postal/PostalAddress";
import {dialogRenderer} from "@vaadin/dialog/lit.js";
import '../../customer/components/postal-address-form-admin';
import SOShippingDetails from "Frontend/generated/com/xor/holdall/data/model/salesorder/SOShippingDetails";
import SOShippingDetailsModel from "Frontend/generated/com/xor/holdall/data/model/salesorder/SOShippingDetailsModel";
import {format} from "date-fns";
import DispatchCarrier from "Frontend/generated/com/xor/holdall/data/model/carrier/DispatchCarrier";
import {NumberField} from "@vaadin/number-field";
import {Router} from "@vaadin/router";
import PaymentMethod from "Frontend/generated/com/xor/holdall/data/model/settings/PaymentMethod";
import {DataProviders} from "Frontend/utils/data-providers";
import PostalDistrict from "Frontend/generated/com/xor/holdall/data/model/postal/PostalDistrict";
import PostalProvince from "Frontend/generated/com/xor/holdall/data/model/postal/PostalProvince";

@customElement('admin-new-order-view')
export class AdminNewSalesOrderOrderView extends View {

    orderCart: SalesOrderItem[] = [];

    @state()
    updateLayout = false;

    @query("#product-combo")
    productCombo: any;

    @query('#shipping-charges-field')
    shippingChargesField: any;

    @state()
    selectedShippingAddressId: number = -1;

    addressId: any;

    @state()
    currentEditShippingAddress: PostalAddress | undefined = undefined;

    @state()
    showShippingAddressDialog: boolean = false;

    @state()
    shippingDialogError = false;

    @state()
    dispatchCarriers: DispatchCarrier[] = [];

    private responsiveSteps: FormLayoutResponsiveStep[] = [
        // Use one column by default
        {minWidth: 0, columns: 1},
        // Use two columns, if layout's width exceeds 500px
        {minWidth: '300px', columns: 2},
    ];

    @state()
    private selectedCustomer: Customer | null | undefined = undefined;

    private shippingCharges = 0;
    private paymentMethod: PaymentMethod | null | undefined = undefined;
    private customerBinder = new Binder<Customer, CustomerModel>(this, CustomerModel);
    private processingData = false;
    private paymentMethods: PaymentMethod[] = [];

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

    private shippingDetailsBinder = new Binder<SOShippingDetails, SOShippingDetailsModel>(this, SOShippingDetailsModel);

    constructor() {
        super();

        this.customerBinder.for(this.customerBinder.model.firstName).addValidator({
            message: 'Please enter valid name',
            validate: async (value: string) => {
                return value ? value.length > 2 : false;
            },
            impliesRequired: true,
        });

        this.customerBinder.for(this.customerBinder.model.firstName).addValidator({
            message: 'Please enter address (=,<,> not allowed)',
            validate: async (value: string) => {
                var regex = /[=<>;`'~!@#$%^&*()-+=]/;
                const reg = new RegExp(regex);
                return value ? (value.length <= 0 ? true : !reg.test(value)) : true;
            },
            impliesRequired: true,
        });

        this.customerBinder.for(this.customerBinder.model.lastName).addValidator({
            message: 'Please enter valid name',
            validate: async (value: string) => {
                return value ? value.length > 2 : false;
            },
            impliesRequired: true,
        });

        this.customerBinder.for(this.customerBinder.model.lastName).addValidator({
            message: 'Please enter address (=,<,> not allowed)',
            validate: async (value: string) => {
                var regex = /[=<>;`'~!@#$%^&*()-+=]/;
                const reg = new RegExp(regex);
                return value ? (value.length <= 0 ? true : !reg.test(value)) : true;
            },
            impliesRequired: true,
        });

        this.customerBinder.for(this.customerBinder.model.mobileNo).addValidator({
            message: 'Please enter valid contact no (max 14 digits)',
            validate: async (value: string) => {
                var regex = /^\d+$/;
                const reg = new RegExp(regex);
                return value ? reg.test(value) && value.length <= 14 : false;
            },
            impliesRequired: true,
        });
    }

    render() {
        if (this.updateLayout) {
        }
        let subTotal: number = this.calculateSubtotal();
        let totalTax: number = this.calculateTax();
        let discount: number = this.calculateDiscount();
        let shipping: number = this.calculateShipping();
        let total: number = subTotal + totalTax + +shipping - discount;

        return html`
            <div class="flex flex-col flex-1 rounded-m gap-m">
                <div class="p-l flex flex-col rounded-m bg-base p-l shadow-s overflow-scroll">
                    <vaadin-combo-box
                            id="product-combo"
                            class="w-full"
                            item-label-path="sku"
                            placeholder="Search products by name, barcode"
                            clear-button-visible
                            .dataProvider="${DataProviders.PRODUCT_MINIMAL_DATA_PROVIDER}"
                            ${comboBoxRenderer(this.productMinDataRenderer, [])}
                            @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<ProductMinimalData>) => {
                                if (evt.detail.value) {
                                    this.productSelected(evt.detail.value);
                                }
                            }}">
                        <vaadin-icon slot="prefix" icon="vaadin:search"></vaadin-icon>
                    </vaadin-combo-box>
                </div>
                <div class="flex flex-1 order-items bg-base shadow-s overflow-scroll">
                    ${this.orderCart && this.orderCart.length > 0 ?
                            html`
                                <ul class="list-none flex-1 m-0 p-0">
                                    ${this.orderCart.map(item => {
                                        return html`
                                            <li class="flex flex-row gap-s p-m border-b border-contrast-10 items-center">
                                                <div class="flex-1 flex-col flex items-top gap-s">
                                                    <div class="flex gap-s">
                                                        <vaadin-avatar img="${
                                                                (item.purchasedProduct.featuredImage
                                                                        ? 'app_uploads/media/' + item.purchasedProduct.featuredImage!.mediaPath!.replace(/^.*[\\\/]/, '')
                                                                        : '/images/no-image.png')}"
                                                                       name="${item.purchasedProduct.name}"></vaadin-avatar>

                                                        <div class="flex-1 flex flex-col">
                                                            <h5>
                                                                ${item.purchasedProduct.name}
                                                            </h5>
                                                            <span class="text-secondary">
                                                            ${item.purchasedProduct.availableStock} available
                                                        </span>
                                                        </div>
                                                    </div>
                                                    <div>
                                                        <vaadin-button
                                                                theme="tertiary-inline error"
                                                                class="mt-s cursor-pointer"
                                                                @click=${() => {
                                                                    const index = this.orderCart.indexOf(item, 0);
                                                                    if (index > -1) {
                                                                        this.orderCart.splice(index, 1);
                                                                        this.updateLayoutC();
                                                                    }
                                                                }}>Delete Item
                                                        </vaadin-button>
                                                    </div>
                                                </div>
                                                <div class="text-right">
                                                    <vaadin-integer-field
                                                            label="Quantity"
                                                            class="mr-m"
                                                            value="${item.quantity}"
                                                            has-controls
                                                            min="0"
                                                            @value-changed=${(evt: CustomEvent) => {
                                                                if (+evt.detail.value != item.quantity) {
                                                                    item.quantity = +evt.detail.value;
                                                                }
                                                                this.updateLayoutC();
                                                            }}
                                                    ></vaadin-integer-field>
                                                </div>
                                                <div class="text-right">
                                                    <vaadin-number-field
                                                            label="Price"
                                                            class="mr-m"
                                                            value="${item.price}"
                                                            min="0"
                                                            @value-changed=${(evt: CustomEvent) => {
                                                                if (+evt.detail.value != item.quantity) {
                                                                    item.price = +evt.detail.value;
                                                                }
                                                                this.updateLayoutC();
                                                            }}

                                                            .value="${item.purchasedProduct.price.price}"
                                                    ></vaadin-number-field>
                                                </div>
                                                <div>
                                                    <vaadin-number-field
                                                            label="Discount (in %)"
                                                            class="mr-m"
                                                            value="${item.discount}"
                                                            min="0"
                                                            @value-changed=${(evt: CustomEvent) => {
                                                                if (+evt.detail.value != item.quantity) {
                                                                    item.discount = +evt.detail.value;
                                                                }
                                                                this.updateLayoutC();
                                                            }}

                                                            .value="${item.discount}"
                                                    ></vaadin-number-field>
                                                </div>
                                            </li>
                                        `;
                                    })}
                                </ul>` :
                            html`
                                <div class="flex-1 m-l">
                                    <div class="bg-error-50 border border-error-10 p-l rounded-m">
                                        <h4 class="text-error">Please add items to create order</h4>
                                    </div>
                                </div>
                            `}
                </div>
            </div>
            <div class="flex flex-col w-25 gap-m">
                <div class="customer-information flex flex-col rounded-m bg-base p-l shadow-s overflow-scroll">
                    <vaadin-combo-box
                            id="customer-combo"
                            item-label-path="fullName"
                            class="w-full"
                            placeholder="Search Customer"
                            clear-button-visible
                            .dataProvider="${DataProviders.CUSTOMER_DATA_PROVIDER}"
                            ${comboBoxRenderer(this.customerRenderer, [])}
                            @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<Customer>) => {
                                this.selectedCustomer = evt.detail.value;
                            }}">
                        >
                        <vaadin-icon slot="prefix" icon="vaadin:search"></vaadin-icon>
                    </vaadin-combo-box>

                    <div class="${this.selectedCustomer ? '' : 'hidden'}">
                        <div class="shipping-details">
                            <h4 class="mt-m">SHIP TO</h4>
                            <div class="shipping-details-data border-b border-contrast-10 pb-m mb-m flex">
                                <vaadin-radio-group
                                        theme="address-card-group"
                                        class="relative mb-m flex-1"
                                        @value-changed=${(evt: CustomEvent) => (this.addressId = evt.detail.value)}
                                >
                                    ${this.selectedCustomer?.shippingAddresses && this.selectedCustomer?.shippingAddresses.length > 0
                                            ? html`${this.selectedCustomer?.shippingAddresses.map((shippingAddr, index) => {
                                                let selectAddress = false;
                                                if (this.selectedShippingAddressId > 0) {
                                                    selectAddress = shippingAddr?.id == this.selectedShippingAddressId;
                                                } else if (index == 0) {
                                                    selectAddress = true;
                                                }
                                                if (selectAddress) {
                                                    return html`
                                                        <vaadin-radio-button theme="address-card"
                                                                             value="${shippingAddr?.id!}"
                                                                             checked>
                                                            <div
                                                                    slot="label"
                                                                    class="address-card-container admin-new-order-address-card-container-checkout flex flex-col border border-contrast-20 mr-s p-s"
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
                                                } else {
                                                    return html`
                                                        <vaadin-radio-button theme="address-card"
                                                                             value="${shippingAddr?.id!}">
                                                            <div
                                                                    slot="label"
                                                                    class="address-card-container admin-new-order-address-card-container-checkout flex flex-col border border-contrast-20 mr-s p-s"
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
                                                }
                                            })}`
                                            : html`
                                                <div class="p-m bg-error-10 text-l text-error">Please add
                                                    shipping address
                                                </div>`}
                                </vaadin-radio-group>
                            </div>
                            <vaadin-button theme="primary"
                                           @click="${() => (this.showShippingAddressDialog = true)}"
                            >
                                <vaadin-icon class="mb-xs mr-s" icon="lumo:plus"></vaadin-icon>
                                Create new shipping
                                address
                            </vaadin-button
                            >
                        </div>
                    </div>

                    <div class="${!this.selectedCustomer ? '' : 'hidden'}" }>
                        <h5 class="text-center mt-l">Or Enter Customer Details</h5>
                        <vaadin-form-layout .responsiveSteps="${this.responsiveSteps}" class="">
                            <vaadin-text-field label="First name" colSpan="2"
                                               ${field(this.customerBinder.model.firstName)}></vaadin-text-field>
                            <vaadin-text-field label="Last name" colSpan="2"
                                               ${field(this.customerBinder.model.lastName)}></vaadin-text-field>
                            <vaadin-email-field label="Email" colSpan="2" ${field(this.customerBinder.model.email)}
                                                error-message="Enter a valid email address"></vaadin-email-field>
                            <vaadin-text-field label="Phone No" colSpan="2"
                                               ${field(this.customerBinder.model.mobileNo)}></vaadin-text-field>

                            <vaadin-combo-box
                                    colspan="2"
                                    label="Select Province"
                                    id="province-district-combo"
                                    .items="${this.provinceData}"
                                    item-label-path="name"
                                    placeholder="Select Province"
                                    @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<PostalProvince>) => {
                                        this.selectedProvince = evt.detail.value;
                                        this.updateDistrictData().then();
                                    }}"
                            ></vaadin-combo-box>
                            <vaadin-combo-box
                                    colspan="2"
                                    ?disabled="${!this.selectedProvince}"
                                    id="postal-district-combo"
                                    label="Select District"
                                    .items="${this.districtData}"
                                    item-label-path="name"
                                    placeholder="Select District"
                                    @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<PostalDistrict>) => {
                                        this.selectedDistrict = evt.detail.value;
                                        this.updateWardData().then();
                                    }}"
                            ></vaadin-combo-box>
                            <vaadin-combo-box
                                    colspan="2"
                                    ?disabled="${!this.selectedDistrict}"
                                    id="postal-ward-combo"
                                    label="Select Ward"
                                    item-label-path="wardName"
                                    placeholder="Select Ward"
                                    .selectedItem=${null}
                                    .items="${this.wardsData}"
                                    ${field(this.customerBinder.model.billingAddress.ward)}
                                    @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<PostalWard>) => {
                                        this.selectedPostalWard = evt.detail.value;
                                    }}"
                            ></vaadin-combo-box>
                            <vaadin-text-field label="Landmark" colspan="2"
                                               ${field(this.customerBinder.model.billingAddress.street)}></vaadin-text-field>
                            <div colspan="2">
                                ${this.selectedPostalWard ? this.selectedPostalWard.stringValue : ''}
                            </div>
                        </vaadin-form-layout>
                        <vaadin-button class="mt-m" @click="${() => {
                            this.createCustomer();
                        }}">
                            Create Customer
                        </vaadin-button>
                    </div>
                </div>
            </div>

            <div class="flex flex-col w-20 gap-m">
                <div class="dispatch-information flex flex-col rounded-m bg-base p-l py-s shadow-s overflow-scroll">
                    <vaadin-combo-box
                            class="w-full"
                            placeholder="Select Dispatch Carrier"
                            .itemIdPath=${'id'}
                            .itemLabelPath=${'name'}
                            .items="${this.dispatchCarriers}"
                            ${comboBoxRenderer(this.dispatchCarrierRenderer, [])}
                            ${field(this.shippingDetailsBinder.model.carrier)}
                            @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<DispatchCarrier>) => {
                                if (this.shippingChargesField && evt.detail.value) {
                                    (this.shippingChargesField as NumberField).value = evt.detail.value.defaultShippingAmount + "";

                                }
                            }}">
                    </vaadin-combo-box>
                    <vaadin-number-field label="Shipping Charges" id="shipping-charges-field"
                                         @value-changed="${(evt: CustomEvent) => this.shippingCharges = evt.detail.value}"></vaadin-number-field>
                    <vaadin-text-field
                            label="Tracking No."
                            ${field(this.shippingDetailsBinder.model.trackingNo)}
                    ></vaadin-text-field>
                    <vaadin-date-time-picker
                            label="Shipment date"
                            ${field(this.shippingDetailsBinder.model.shipmentDate)}
                            .value=${format(Date.now(), "yyyy-MM-dd'T'HH:mm")}
                            .max=${format(Date.now(), "yyyy-MM-dd'T'HH:mm")}
                            readonly
                    >
                    </vaadin-date-time-picker>
                    <vaadin-text-field label="Notes"
                                       ${field(this.shippingDetailsBinder.model.notes)}></vaadin-text-field>

                </div>
                <div class="payment-information flex flex-col rounded-m bg-base p-l py-s shadow-s overflow-scroll">
                    <div class="order-summary flex flex-col">
                        <h4>Order Summary</h4>
                        <h5>Sub Total: ${CommonUIUtils.formatToCurrency(subTotal)}</h5>
                        <h5>Total Tax: ${CommonUIUtils.formatToCurrency(totalTax)}</h5>
                        <h5>Total Discount: ${CommonUIUtils.formatToCurrency(discount)}</h5>
                        <h5>Shipping: ${CommonUIUtils.formatToCurrency(shipping)}</h5>
                        <h5>Total: ${CommonUIUtils.formatToCurrency(total)}</h5>
                    </div>
                    <vaadin-combo-box
                            class="w-full"
                            placeholder="Select Payment Method"
                            clear-button-visible
                            item-label-path="paymentMethod"
                            .items="${this.paymentMethods}"
                            @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<PaymentMethod>) => {
                                this.paymentMethod = evt.detail.value;
                            }}"
                    "></vaadin-combo-box>
                    <vaadin-button theme="primary" @click="${() => this.placeOrder()}">
                        <vaadin-icon icon="vaadin:plus"></vaadin-icon>
                        Place Order
                    </vaadin-button>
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
                    ${dialogRenderer(
                            () => this.shippingDialogRenderer(),
                            [this.shippingDialogError, this.currentEditShippingAddress, this.showShippingAddressDialog]
                    )}
            ></vaadin-dialog>
        `;
    }

    shippingDialogRenderer = () => {
        if (!this.currentEditShippingAddress) {
            return html`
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
                        .customerId=${this.selectedCustomer?.id!}
                        .ward="${[this.selectedCustomer?.billingAddress?.ward]}"
                ></postal-address-form-admin>`;
        } else {
            return html`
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
                        .customerId=${this.selectedCustomer?.id!}
                        .ward="${[this.selectedCustomer?.billingAddress?.ward]}"
                ></postal-address-form-admin>`;
        }
    };

    editShippingAddress(shippingAddr: PostalAddress) {
        this.currentEditShippingAddress = shippingAddr;
        this.showShippingAddressDialog = true;
    }

    async deleteShippingAddress(address: PostalAddress) {
        let result = await AdminCustomerEndpoint.deleteShippingAddress(address, this.selectedCustomer?.id!);
        if (result) {
            await this.refreshCustomerData();
        }
    }
    async productSelected(value: ProductMinimalData) {
        let product = await ProductEndpoint.getProductInfo(value.id);
        if (product && !this.itemsContains(product)) {
            let soItem = {} as SalesOrderItem;
            soItem.purchasedProduct = product;
            soItem.quantity = 0;
            soItem.price = 0;
            soItem.tax = 0;

            this.orderCart.push(soItem);
            this.updateLayoutC();

            if (this.productCombo) {
                (this.productCombo as ComboBox).clear();
            }
        }
    }

    async createCustomer() {
        if (this.processingData) {
            return;
        }

        this.processingData = true;
        let validate = await this.customerBinder.validate();
        if (validate.length > 0) {
            this.processingData = false;
            return;
        }

        let customer = this.customerBinder.value;
        customer.approvalStatus = ApprovalStatus.APPROVED;

        let result = await CustomerEndpoint.update(customer);
        if (result.result) {
            AppNotification.showSuccess("Customer successfully created!")
            this.customerBinder.clear();
            if (this.wardCombo) {
                (this.wardCombo as ComboBox).clear();
            }
        } else {
            AppNotification.showError("Please correct errors")
        }

        this.processingData = false;
    }

    firstUpdated() {
        if (this.wardCombo) {
            (this.wardCombo as ComboBox).clear();
        }
    }

    async refreshCustomerData() {
        this.selectedCustomer = await AdminCustomerEndpoint.get(this.selectedCustomer!.id!);
        this.showShippingAddressDialog = false;
    }

    async connectedCallback() {
        super.connectedCallback();
        this.classList.add('w-full', 'flex', 'gap-m', 'p-m');
        this.provinceData = await PostalEndpoint.getProvinces();
        this.dispatchCarriers = await AdminSalesOrderEndpoint.getAllAvailableCarriers();
        this.paymentMethods = await PaymentMethodEndpoint.getAllPaymentMethods();
    }

    async placeOrder() {
        if (this.processingData) {
            return;
        }
        this.processingData = true;

        let valid = await this.shippingDetailsBinder.validate();
        if (valid.length > 0) {
            AppNotification.showError("Please add shipping details");
            this.processingData = false;
            return;
        }

        if (!this.shippingCharges) {
            this.shippingCharges = 0;
        }

        if (!this.orderCart || this.orderCart.length <= 0) {
            AppNotification.showError("Please add items");
            this.processingData = false;
            return;
        }

        if (!this.selectedCustomer) {
            AppNotification.showError("Please select customer");
            this.processingData = false;
            return;
        }

        if (!this.addressId || this.addressId <= 0) {
            AppNotification.showError("Please select customer address");
            this.processingData = false;
            return;
        }

        if (!this.paymentMethod) {
            AppNotification.showError("Please select payment method");
            this.processingData = false;
            return;
        }

        for (let i = this.orderCart.length - 1; i >= 0; i--) {
            if (this.orderCart[i].quantity <= 0) {
                AppNotification.showError("Please add quantity for " + (this.orderCart[i].purchasedProduct.name + "(" + this.orderCart[i].purchasedProduct.sku) + ")");
                this.processingData = false;
                return;
            }
            if (!this.orderCart[i].price || this.orderCart[i].price! <= 0) {
                AppNotification.showError("Please add price for " + (this.orderCart[i].purchasedProduct.name + "(" + this.orderCart[i].purchasedProduct.sku) + ")");
                this.processingData = false;
                return;
            }
        }


        let soShippingDetails = this.shippingDetailsBinder.value;
        let result = await AdminSalesOrderEndpoint.placeOrderAdmin(this.orderCart,
            this.selectedCustomer!.id!, this.addressId, this.paymentMethod, "", soShippingDetails, this.shippingCharges);
        if (result.result) {
            AppNotification.show("Order successfully created!", "top-stretch", "success", 4000);
            this.orderCart = [];
            this.selectedCustomer = undefined;
            this.addressId = -1;
            this.paymentMethod = undefined;
            this.shippingCharges = 0;
            this.shippingDetailsBinder.clear();
            this.updateLayoutC();

            Router.go("/secured/single-order-view/" + result.resultData.id);
        } else {
            AppNotification.showError(result.message!);
        }

        this.processingData = false;
    }

    private customerRenderer: ComboBoxLitRenderer<Customer> = (customer) => html`
        <div style="display: flex;">
            <div>
                ${customer.firstName + " " + customer.lastName}
                <div class="text-s text-secondary">
                    ${customer.email + ", " + customer.mobileNo}
                </div>
            </div>
        </div>
    `;

    private dispatchCarrierRenderer: ComboBoxLitRenderer<DispatchCarrier> = (carrier) => html`
        <div style="display: flex;">
            <div>
                ${carrier.name}
                <div class="text-m text-secondary">
                    ${CommonUIUtils.formatToCurrency(carrier.defaultShippingAmount)}
                </div>
            </div>
        </div>
    `;

    private updateLayoutC() {
        this.updateLayout = !this.updateLayout;
    }

    private productMinDataRenderer: ComboBoxLitRenderer<ProductMinimalData> = (product) => html`
        <div style="display: flex;">
            ${product.featuredImage && product.featuredImage.mediaPath!.length > 0
                    ? html`<img class="h-m mr-s rounded-l"
                                src="${'app_uploads/media/' + product.featuredImage.mediaPath!.replace(/^.*[\\\/]/, '')}"
                                alt="${product.name}"
                    />`
                    : html`<img class="h-m mr-s rounded-l"
                                src="/images/no-image.png" alt="${product.name}"/>`}
            <div>
                ${product.name} ( ${product.sku} )
                <div class="text-s text-secondary">
                    ${product.availableInventory} quantity available
                </div>
            </div>
        </div>
    `;

    private itemsContains(product: Product) {
        for (let item of this.orderCart.values()) {
            if (item.product && item.product.id === product.id) {
                return true;
            }
        }
        return false;
    }

    private calculateSubtotal() {
        let subTotal = 0;
        if (this.orderCart && this.orderCart.length > 0) {
            for (let i = this.orderCart.length - 1; i >= 0; i--) {
                let qty = this.orderCart[i].quantity;
                let price = this.orderCart[i].price;

                subTotal += (qty * (price ? price : 0));
            }
        }
        return subTotal;
    }

    private calculateTax() {
        let totalTax = 0;
        if (this.orderCart && this.orderCart.length > 0) {
            for (let i = this.orderCart.length - 1; i >= 0; i--) {
                let qty = this.orderCart[i].quantity;
                let price = this.orderCart[i].price;

                let total = (qty * (price ? price : 0));
                totalTax += total * ((this.orderCart[i].tax ? this.orderCart[i].tax! : 0) / 100);
            }
        }
        return totalTax;
    }

    private calculateDiscount() {
        let totalDiscount = 0;
        if (this.orderCart && this.orderCart.length > 0) {
            for (let i = this.orderCart.length - 1; i >= 0; i--) {
                let qty = this.orderCart[i].quantity;
                let price = this.orderCart[i].price;

                let total = (qty * (price ? price : 0));
                let dis = total * ((this.orderCart[i].discount ? this.orderCart[i].discount! : 0) / 100);
                totalDiscount += dis;
            }
        }
        return totalDiscount;
    }

    private calculateShipping() {
        return this.shippingCharges ? this.shippingCharges : 0;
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