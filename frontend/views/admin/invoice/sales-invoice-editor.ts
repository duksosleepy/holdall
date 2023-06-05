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
    AdminSalesInvoiceEndpoint,
    AdminSalesOrderEndpoint,
    CustomerEndpoint,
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
import PostalWard from "Frontend/generated/com/xor/holdall/data/model/postal/PostalWard";
import ApprovalStatus from "Frontend/generated/com/xor/groundwork/domain/model/entities/ApprovalStatus";
import {AppNotification} from "Frontend/utils/messages/show-notifications";
import PostalAddress from "Frontend/generated/com/xor/holdall/data/model/postal/PostalAddress";
import {dialogRenderer} from "@vaadin/dialog/lit.js";
import '../customer/components/postal-address-form-admin';
import SOShippingDetails from "Frontend/generated/com/xor/holdall/data/model/salesorder/SOShippingDetails";
import SOShippingDetailsModel from "Frontend/generated/com/xor/holdall/data/model/salesorder/SOShippingDetailsModel";
import DispatchCarrier from "Frontend/generated/com/xor/holdall/data/model/carrier/DispatchCarrier";
import {NumberField} from "@vaadin/number-field";
import {Router} from "@vaadin/router";
import CustomerPayment from "Frontend/generated/com/xor/holdall/data/model/salesorder/payments/CustomerPayment";
import CustomerPaymentModel
    from "Frontend/generated/com/xor/holdall/data/model/salesorder/payments/CustomerPaymentModel";
import SalesInvoiceItem from "Frontend/generated/com/xor/holdall/data/model/salesinvoice/SalesInvoiceItem";
import CustomerPaymentStatus
    from "Frontend/generated/com/xor/holdall/data/model/salesorder/payments/CustomerPaymentStatus";

@customElement('delivery-sales-invoice-editor')
export class SalesInvoiceEditor extends View {

    orderCart: SalesInvoiceItem[] = [];

    @state()
    updateLayout = false;

    @query("#product-combo")
    productCombo: any;

    @query('#ward-combo')
    wardCombo: any;

    @query('#shipping-charges-field')
    shippingChargesField: any;

    @state()
    showTrackingNoField = true;

    @state()
    selectedPostalWard: PostalWard | null | undefined = undefined;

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

    @state()
    amountPaid: number = -1;


    private responsiveSteps: FormLayoutResponsiveStep[] = [
        // Use one column by default
        {minWidth: 0, columns: 1},
        // Use two columns, if layout's width exceeds 500px
        {minWidth: '300px', columns: 2},
    ];

    @state()
    private selectedCustomer: Customer | null | undefined = undefined;

    @state()
    private paymentMethod: string | null | undefined = '';

    private shippingCharges = 0;
    private customerBinder = new Binder<Customer, CustomerModel>(this, CustomerModel);
    private processingData = false;

    private shippingDetailsBinder = new Binder<SOShippingDetails, SOShippingDetailsModel>(this, SOShippingDetailsModel);
    private paymentDetailsBinder = new Binder<CustomerPayment, CustomerPaymentModel>(this, CustomerPaymentModel);

    private orderTotal = 0;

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

        this.paymentDetailsBinder.addValidator({
            message: 'Please enter valid amount',
            validate: async (value) => {
                if (value && value.paymentMethod && value.paymentMethod.toLowerCase() === 'cash') {
                    if (!value.cashPaidByCustomer || value.cashPaidByCustomer < this.orderTotal) {
                        return [{property: this.paymentDetailsBinder.model.cashPaidByCustomer}];
                    }
                }
                return [];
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
        this.orderTotal = subTotal + totalTax + +shipping - discount;
        let returnToCustomer = this.amountPaid - this.orderTotal;
        returnToCustomer = returnToCustomer < 0 ? 0 : returnToCustomer;

        let cashSelected = this.paymentMethod && this.paymentMethod.toLowerCase() === "cash";
        let onlineSelected = this.paymentMethod && this.paymentMethod.toLowerCase() === "online";

        return html`
            <div class="flex flex-col flex-1 rounded-m gap-s">
                <div class="p-l flex flex-col rounded-m bg-base p-l shadow-s overflow-scroll">
                    <vaadin-combo-box
                            id="product-combo"
                            class="w-full"
                            item-label-path="sku"
                            placeholder="Search products by name, barcode"
                            clear-button-visible
                            .dataProvider="${this.productDataProvider}"
                            ${comboBoxRenderer(this.productMinDataRenderer, [])}
                            @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<ProductMinimalData>) => {
                                if (evt.detail.value) {
                                    if (evt.detail.value.availableInventory > 0) {
                                        this.productSelected(evt.detail.value);
                                    } else {
                                        AppNotification.showError("Product is out of stock");
                                        if (this.productCombo) {
                                            (this.productCombo as ComboBox).clear();
                                        }
                                    }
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
                                                                (item.product.featuredImage
                                                                        ? 'app_uploads/media/' + item.product.featuredImage!.mediaPath!.replace(/^.*[\\\/]/, '')
                                                                        : '/images/no-image.png')}"
                                                                       name="${item.product.name}"></vaadin-avatar>

                                                        <div class="flex-1 flex flex-col">
                                                            <h5>
                                                                ${item.product.name}
                                                            </h5>
                                                            <span class="text-secondary">
                                                            ${item.product.availableStock} available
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

                                                            .value="${item.product.price.price}"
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
                <div class="payment-information flex flex-col rounded-m bg-base p-l py-m shadow-s overflow-scroll">
                    <div class="flex gap-m">
                        <div class="flex-1 flex flex-col pr-xl">
                            <vaadin-combo-box
                                    class="w-full"
                                    placeholder="Select Payment Method"
                                    clear-button-visible
                                    .items="${CommonUIUtils.getAvailablePaymentMethods()}"
                                    @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<string>) => {
                                        this.paymentMethod = evt.detail.value;
                                    }}"
                                    ${field(this.paymentDetailsBinder.model.paymentMethod)}
                            "></vaadin-combo-box>
                            <vaadin-number-field class="${onlineSelected ? '' : 'hidden'} w-full"
                                                 ${field(this.paymentDetailsBinder.model.paymentId)}
                                                 placeholder="Transaction ID"></vaadin-number-field>
                            <vaadin-number-field class="${cashSelected ? '' : 'hidden'}  w-full"
                                                 .autoselect="${'ON'}"
                                                 .min="${this.orderTotal}"
                                                 @value-changed="${(evt: CustomEvent) => {
                                                     this.amountPaid = evt.detail.value;
                                                 }}"
                                                 ${field(this.paymentDetailsBinder.model.cashPaidByCustomer)}
                                                 placeholder="Amount Paid">
                                <div slot="prefix">Amount Paid:</div>
                                <div slot="suffix">₫</div>
                            </vaadin-number-field>
                            <span class="${cashSelected ? '' : 'hidden'} border border-dashed border-contrast-30 p-s">
                                Return to customer: ${CommonUIUtils.formatToCurrency(returnToCustomer, 2, "standard")}
                            </span>
                        </div>
                        <div class="order-summary flex flex-col justify-end items-end">
                            <span class="text-m">Sub Total: ${CommonUIUtils.formatToCurrency(subTotal, 2, "standard")}</span>
                            <span class="text-m">Total Tax: ${CommonUIUtils.formatToCurrency(totalTax, 2, "standard")}</span>
                            <span class="text-m">Total Discount: ${CommonUIUtils.formatToCurrency(discount, 2, "standard")}</span>
                            <span class="text-m">Shipping: ${CommonUIUtils.formatToCurrency(shipping, 2, "standard")}</span>
                            <span class="text-m">Total: ${CommonUIUtils.formatToCurrency(this.orderTotal, 2, "standard")}</span>
                        </div>
                    </div>
                    <vaadin-button theme="primary" @click="${() => this.placeOrder()}">
                        <vaadin-icon icon="vaadin:plus"></vaadin-icon>
                        Place Order
                    </vaadin-button>
                </div>
            </div>
            <div class="flex flex-col w-40 gap-s">
                <div class="customer-information flex flex-col rounded-m bg-base p-l shadow-s overflow-scroll">
                    <vaadin-combo-box
                            id="customer-combo"
                            item-label-path="fullName"
                            class="w-full"
                            placeholder="Search Customer"
                            clear-button-visible
                            .dataProvider="${this.customerDataProvider}"
                            ${comboBoxRenderer(this.customerRenderer, [])}
                            @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<Customer>) => {
                                this.selectedCustomer = evt.detail.value;
                            }}">
                        >
                        <vaadin-icon slot="prefix" icon="vaadin:search"></vaadin-icon>
                    </vaadin-combo-box>

                    <div class="${this.selectedCustomer ? '' : 'hidden'}">
                        <div class="shipping-details">
                            <h5 class="mt-m">SHIP TO</h5>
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

                    <div class="${!this.selectedCustomer ? '' : 'hidden'} mt-m" }>
                        <vaadin-details theme="filled">
                            <div slot="summary" class="text-l font-bold">Or Create New Customer</div>

                            <vaadin-form-layout .responsiveSteps="${this.responsiveSteps}" class="">
                                <vaadin-text-field label="First name"
                                                   ${field(this.customerBinder.model.firstName)}></vaadin-text-field>
                                <vaadin-text-field label="Last name"
                                                   ${field(this.customerBinder.model.lastName)}></vaadin-text-field>
                                <vaadin-email-field label="Email" ${field(this.customerBinder.model.email)}
                                                    error-message="Enter a valid email address"></vaadin-email-field>
                                <vaadin-text-field label="Phone No"
                                                   ${field(this.customerBinder.model.mobileNo)}></vaadin-text-field>
                                <vaadin-text-field label="Address Line 1"
                                                   ${field(this.customerBinder.model.billingAddress.addressLine1)}></vaadin-text-field>
                                <vaadin-text-field label="Address Line 2"
                                                   ${field(this.customerBinder.model.billingAddress.addressLine2)}></vaadin-text-field>
                                <vaadin-text-field label="Landmark"
                                                   ${field(this.customerBinder.model.billingAddress.landmark)}></vaadin-text-field>
                                <vaadin-combo-box
                                        id="ward-combo"
                                        item-label-path="wardWithCode"
                                        label="Ward"
                                        placeholder="Select Ward"
                                        .selectedItem=${null}
                                        .dataProvider="${this.wardDataProvider}"
                                        ${field(this.customerBinder.model.billingAddress.ward)}
                                        .renderer="${this.rendererWard}"
                                        @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<PostalWard>) => {
                                            this.selectedPostalWard = evt.detail.value;
                                        }}"
                                ></vaadin-combo-box>
                                <div colspan="2">
                                    ${this.selectedPostalWard ? this.selectedPostalWard.stringValue : ''}
                                </div>
                            </vaadin-form-layout>
                            <vaadin-button class="mt-m" @click="${() => {
                                this.createCustomer();
                            }}">
                                Create Customer
                            </vaadin-button>
                        </vaadin-details>
                    </div>
                </div>
                <div class="dispatch-information flex flex-col rounded-m bg-base p-l py-m shadow-s overflow-scroll">
                    <h5>Dispatch Information</h5>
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
                                    this.showTrackingNoField = evt.detail.value.hasTracking;
                                }
                            }}">
                    </vaadin-combo-box>
                    <vaadin-number-field label="Shipping Charges" id="shipping-charges-field" class="w-full"
                                         @value-changed="${(evt: CustomEvent) => this.shippingCharges = evt.detail.value}"></vaadin-number-field>
                    <vaadin-text-field class="${this.showTrackingNoField ? '' : 'hidden'}" label="Tracking No."
                                       ${field(this.shippingDetailsBinder.model.trackingNo)}></vaadin-text-field>
                    <vaadin-text-field label="Notes"
                                       ${field(this.shippingDetailsBinder.model.notes)}></vaadin-text-field>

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

    productDataProvider: ComboBoxDataProvider<ProductMinimalData> = async (
        params: ComboBoxDataProviderParams,
        callback: ComboBoxDataProviderCallback<ProductMinimalData>
    ) => {
        let page: Pageable = {
            pageNumber: params.page,
            pageSize: params.pageSize,
            sort: {
                orders: [],
            },
        };

        let gridData = await ProductEndpoint.getMinProductsPaged(params.filter, page);
        let itemCount = await ProductEndpoint.countProductsPaged(params.filter);
        callback(gridData, itemCount);
    };

    customerDataProvider: ComboBoxDataProvider<Customer> = async (
        params: ComboBoxDataProviderParams,
        callback: ComboBoxDataProviderCallback<Customer>
    ) => {
        let page: Pageable = {
            pageNumber: params.page,
            pageSize: params.pageSize,
            sort: {
                orders: [],
            },
        };

        let filters = {} as CustomerFilters;
        filters.searchTerm = params.filter;

        let gridData = await CustomerEndpoint.listPageable(filters, page);
        let itemCount = await CustomerEndpoint.count(filters);
        callback(gridData, itemCount);
    };

    async productSelected(value: ProductMinimalData) {
        let product = await ProductEndpoint.getProductInfo(value.id);
        if (product && !this.itemsContains(product)) {
            let salesInvoiceItem = {} as SalesInvoiceItem;
            salesInvoiceItem.product = product;
            salesInvoiceItem.quantity = 0;
            salesInvoiceItem.price = 0;
            salesInvoiceItem.tax = 0;
            salesInvoiceItem.discount = 0;
            salesInvoiceItem.couponCodeApplied = "";

            this.orderCart.push(salesInvoiceItem);
            this.updateLayoutC();

            if (this.productCombo) {
                (this.productCombo as ComboBox).clear();
            }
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
        this.classList.add('w-full', 'flex', 'gap-s', 'p-s');
        this.dispatchCarriers = await AdminSalesOrderEndpoint.getAllAvailableCarriers();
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

        if (!this.paymentMethod || this.paymentMethod.length < 0) {
            AppNotification.showError("Please select payment method");
            this.processingData = false;
            return;
        }

        for (let i = this.orderCart.length - 1; i >= 0; i--) {
            if (this.orderCart[i].quantity <= 0) {
                AppNotification.showError("Please add quantity for " + (this.orderCart[i].product.name + "(" + this.orderCart[i].product.sku) + ")");
                this.processingData = false;
                return;
            }
            if (!this.orderCart[i].price || this.orderCart[i].price! <= 0) {
                AppNotification.showError("Please add price for " + (this.orderCart[i].product.name + "(" + this.orderCart[i].product.sku) + ")");
                this.processingData = false;
                return;
            }
        }

        let validPayment = await this.paymentDetailsBinder.validate();
        if (validPayment.length > 8) {
            AppNotification.showError("Please add payment details");
            this.processingData = false;
            return;
        }

        let paymentDetails = this.paymentDetailsBinder.value;
        let returnToCustomer = this.amountPaid - this.orderTotal;
        returnToCustomer = returnToCustomer < 0 ? 0 : returnToCustomer;

        paymentDetails.approvalStatus = ApprovalStatus.APPROVED;
        paymentDetails.cashReturned = returnToCustomer;
        paymentDetails.amount = this.orderTotal;
        paymentDetails.paymentURL = "";
        paymentDetails.fees = 0;
        paymentDetails.totalTaxes = 0;
        paymentDetails.payoutStatus = CustomerPaymentStatus.PENDING_PAYOUT;

        let soShippingDetails = this.shippingDetailsBinder.value;
        let result = await AdminSalesInvoiceEndpoint.createDeliverySalesInvoice(this.orderCart,
            this.selectedCustomer!.id!, this.addressId, "", soShippingDetails, this.shippingCharges, paymentDetails);

        if (result.result) {
            AppNotification.show("Invoice successfully created!", "top-stretch", "success", 4000);
            this.orderCart = [];
            this.selectedCustomer = undefined;
            this.addressId = -1;
            this.paymentMethod = undefined;
            this.shippingCharges = 0;
            this.shippingDetailsBinder.clear();
            this.paymentDetailsBinder.clear();
            this.updateLayoutC();

            // Router.go("/secured/single-order-view/" + result.resultData.id);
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

    private rendererWard: ComboBoxRenderer<PostalWard> = (root, _, {item: ward}) => {
        render(html`
            <div style="display: flex;">
                ${(ward.wardName ? ward.wardName + " - " : '') + (ward.wardCode ? ward.wardCode : '')}
            </div>`, root);
    };
}