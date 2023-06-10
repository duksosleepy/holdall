import {customElement, property, query, state} from "lit/decorators.js";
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
    PaymentMethodEndpoint,
    PostalEndpoint,
    ProductEndpoint,
    UserInfoEndpoint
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
import CustomerPayment from "Frontend/generated/com/xor/holdall/data/model/salesorder/payments/CustomerPayment";
import SalesInvoiceItem from "Frontend/generated/com/xor/holdall/data/model/salesinvoice/SalesInvoiceItem";
import CustomerPaymentStatus
    from "Frontend/generated/com/xor/holdall/data/model/salesorder/payments/CustomerPaymentStatus";
import {PdfUtils} from "Frontend/utils/pdf/PdfUtils";
import {TextFieldValueChangedEvent} from "@vaadin/text-field";
import PostalAddressModel from "Frontend/generated/com/xor/holdall/data/model/postal/PostalAddressModel";
import PaymentMethod from "Frontend/generated/com/xor/holdall/data/model/settings/PaymentMethod";
import CustomerPaymentModel
    from "Frontend/generated/com/xor/holdall/data/model/salesorder/payments/CustomerPaymentModel";
import SalesInvoice from "Frontend/generated/com/xor/holdall/data/model/salesinvoice/SalesInvoice";
import {Route, Router} from "@vaadin/router";

@customElement('invoice-editor')
export class InvoiceEditor extends View {
    public static INVOICE_NO_CHANGED = 'on-invoice-no-changed';

    orderCart: Array<SalesInvoiceItem | undefined> = [];

    @property({
        reflect: true,
    })
    invoiceId: any = '';

    @state()
    updateLayout = false;

    @query("#product-combo")
    productCombo: any;

    @query('#ward-combo')
    wardCombo: any;

    @query('#payment-method-combo')
    paymentModeCombo: any;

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

    dispatchCarriers: DispatchCarrier[] = [];

    @state()
    paymentMethods: PaymentMethod[] = [];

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

    private paymentMethod: PaymentMethod | null | undefined = undefined;
    private paymentDetails: Map<PaymentMethod, CustomerPayment> = new Map();

    private shippingCharges = 0;
    private customerBinder = new Binder<Customer, CustomerModel>(this, CustomerModel);
    private postalAddressBinder = new Binder<PostalAddress, PostalAddressModel>(this, PostalAddressModel);
    private processingData = false;

    private shippingDetailsBinder = new Binder<SOShippingDetails, SOShippingDetailsModel>(this, SOShippingDetailsModel);
    private paymentDetailsBinder = new Binder<CustomerPayment, CustomerPaymentModel>(this, CustomerPaymentModel);

    private orderTotal = 0;
    private invoiceNo = '';

    private invoice: SalesInvoice | undefined = undefined;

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
                if (value && value.paymentMethod.isCash) {
                    if (!value.cashPaidByCustomer || value.cashPaidByCustomer < this.orderTotal) {
                        return [{property: this.paymentDetailsBinder.model.cashPaidByCustomer}];
                    }
                }
                return [];
            },
        });

        this.customerBinder.for(this.customerBinder.model.email).addValidator({
            message: 'Oops, this email id is already registered!!',
            validate: async (emailId: string) => {
                return await UserInfoEndpoint.isUserNameUnique(emailId, this.customerBinder.value.id!);
            },
        });
    }

    render() {
        if (this.updateLayout) {
        }

        if (!this.invoice) {
            return html``;
        }


        let subTotal: number = this.calculateSubtotal();
        let totalTax: number = this.calculateTax();
        let discount: number = this.calculateDiscount();
        let shipping: number = this.calculateShipping();
        this.orderTotal = subTotal + totalTax + +shipping - discount;
        let returnToCustomer = this.amountPaid - this.orderTotal;
        returnToCustomer = returnToCustomer < 0 ? 0 : returnToCustomer;

        let cashSelected = this.paymentMethod && this.paymentMethod.isCash;

        return html`
            <div class="flex flex-col flex-1 rounded-m gap-s border rounded-s border-contrast-30">
                <div class="p-s flex flex-col rounded-m p-l overflow-scroll border-b border-contrast-30">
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
                <div class="flex flex-1 order-items overflow-scroll">
                    ${this.orderCart && this.orderCart.length > 0 ?
                            html`
                                <ul class="list-none flex-1 m-0 p-0">
                                    ${this.orderCart.map(item => {
                                        if (!item) {
                                            return '';
                                        }
                                        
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
                                        <h4 class="text-error">Please add items to create invoice</h4>
                                    </div>
                                </div>
                            `}
                </div>
            </div>
            <div class="flex flex-col w-40 gap-s border rounded-s border-contrast-30">
                <div class="customer-information flex flex-col rounded-m p-l overflow-scroll">
                    <vaadin-text-field label="Invoice No." required
                                       @value-changed="${(evt: TextFieldValueChangedEvent) => {
                                           this.invoiceNo = evt.detail.value;
                                           this.dispatchEvent(new CustomEvent<string>(InvoiceEditor.INVOICE_NO_CHANGED,
                                                   {
                                                       bubbles: true,
                                                       cancelable: false,
                                                       detail: this.invoiceNo
                                                   }));

                                       }}" class="mb-m">
                    </vaadin-text-field>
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
                        <div class="shipping-details flex flex-col">
                            <h5 class="mt-m">SHIP TO</h5>
                            <vaadin-combo-box .items="${this.selectedCustomer?.shippingAddresses}"
                                              item-label-path="addressAsString"
                                              ${comboBoxRenderer(this.addressRenderer, [])}
                                              @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<PostalAddress>) => {
                                                  this.addressId = evt.detail.value?.id!
                                              }}"
                                              .selectedItem="${(this.selectedCustomer && this.selectedCustomer.shippingAddresses && this.selectedCustomer.shippingAddresses.length > 0) ? this.selectedCustomer!.shippingAddresses[0] : undefined}">
                            </vaadin-combo-box>
                            <vaadin-button theme="primary"
                                           @click="${() => (this.showShippingAddressDialog = true)}"
                            >
                                <vaadin-icon class="mb-xs mr-s" icon="lumo:plus"></vaadin-icon>
                                Create new shipping address
                            </vaadin-button
                            >
                        </div>
                    </div>

                    <div class="${!this.selectedCustomer ? '' : 'hidden'} mt-m" }>
                        <vaadin-details theme="filled" opened>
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
                            </vaadin-form-layout>
                        </vaadin-details>
                        <vaadin-details theme="filled">
                            <div slot="summary" class="text-l font-bold">Address (not required)</div>
                            <vaadin-form-layout .responsiveSteps="${this.responsiveSteps}" class="">
                                <vaadin-text-field label="Address Line 1"
                                                   ${field(this.postalAddressBinder.model.addressLine1)}></vaadin-text-field>
                                <vaadin-text-field label="Address Line 2"
                                                   ${field(this.postalAddressBinder.model.addressLine2)}></vaadin-text-field>
                                <vaadin-text-field label="Landmark"
                                                   ${field(this.postalAddressBinder.model.landmark)}></vaadin-text-field>
                                <vaadin-combo-box
                                        id="ward-combo"
                                        item-label-path="wardWithCode"
                                        label="Ward"
                                        placeholder="Select Ward"
                                        .selectedItem=${null}
                                        .dataProvider="${this.wardDataProvider}"
                                        ${field(this.postalAddressBinder.model.ward)}
                                        .renderer="${this.rendererWard}"
                                        @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<PostalWard>) => {
                                            this.selectedPostalWard = evt.detail.value;
                                        }}"
                                ></vaadin-combo-box>
                                <div colspan="2">
                                    ${this.selectedPostalWard ? this.selectedPostalWard.stringValue : ''}
                                </div>
                            </vaadin-form-layout>
                        </vaadin-details>
                    </div>
                </div>
                <div class="dispatch-information flex flex-col rounded-m p-l py-m overflow-scroll">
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
                <div class="payment-information flex flex-col rounded-m p-l py-m overflow-scroll">
                    <div class="flex flex-col gap-m">
                        <div class="order-summary flex flex-col">
                            <span class="text-m">Sub Total: ${CommonUIUtils.formatToCurrency(subTotal, 2, "standard")}</span>
                            <span class="text-m">Total Tax: ${CommonUIUtils.formatToCurrency(totalTax, 2, "standard")}</span>
                            <span class="text-m">Total Discount: ${CommonUIUtils.formatToCurrency(discount, 2, "standard")}</span>
                            <span class="text-m">Shipping: ${CommonUIUtils.formatToCurrency(shipping, 2, "standard")}</span>
                            <span class="text-m">Total: ${CommonUIUtils.formatToCurrency(this.orderTotal, 2, "standard")}</span>
                        </div>
                        <div class="flex-1 flex flex-col pr-xl">
                            <vaadin-combo-box
                                    class="w-full"
                                    placeholder="Select Payment Method"
                                    item-label-path="paymentMethod"
                                    clear-button-visible
                                    .items="${this.paymentMethods}"
                                    @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<PaymentMethod>) => {
                                        this.paymentMethod = evt.detail.value;
                                    }}"
                                    ${field(this.paymentDetailsBinder.model.paymentMethod)}
                            "></vaadin-combo-box>
                            <vaadin-number-field class="${!cashSelected ? '' : 'hidden'} w-full"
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
                    </div>
                    <vaadin-button theme="primary" @click="${() => this.editInvoiceAndPrint()}">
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

    private addressRenderer: ComboBoxLitRenderer<PostalAddress> = (address) => html`
        <div style="display: flex;">
            ${CommonUIUtils.parsePostalAddressInStringHTML(address!)}
        </div>
    `;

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
            salesInvoiceItem.quantity = 1;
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
        let validate = await this.customerBinder.validate();
        if (validate.length > 0) {
            return;
        }

        let postalAddress = this.postalAddressBinder.value;
        let customer = this.customerBinder.value;
        if (postalAddress.addressLine1 && postalAddress.addressLine1.length > 0 && postalAddress.ward) {
            customer.billingAddress = postalAddress;
        }
        customer.approvalStatus = ApprovalStatus.APPROVED;

        let result = await CustomerEndpoint.update(customer);
        if (result.result) {
            this.customerBinder.clear();
            if (this.wardCombo) {
                (this.wardCombo as ComboBox).clear();
            }

            return result.resultData as Customer;
        } else {
            AppNotification.showError("Please correct errors")
        }

        return;
    }

    firstUpdated() {
        if (this.wardCombo) {
            (this.wardCombo as ComboBox).clear();
        }
        if (this.paymentModeCombo) {
            (this.paymentModeCombo as ComboBox).clear();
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
        this.paymentMethods = await PaymentMethodEndpoint.getAllPaymentMethods();
        this.paymentMethods = this.paymentMethods.filter(method => {
            return !method.isCashOnDelivery;
        })

        if (this.invoiceId) {
            this.invoice = await AdminSalesInvoiceEndpoint.get(this.invoiceId);
            if (CommonUIUtils.isPaidOrPartiallyPaid(this.invoice)) {
                AppNotification.showError("Invoice is paid , you can not edit it now!");
                Router.go("/secured/invoices-view");
            }
            this.orderCart = this.invoice.items!;
        }
        this.updateLayoutC();
    }

    async editInvoiceAndPrint() {
        if (this.processingData) {
            return;
        }
        this.processingData = true;

        if (!this.invoiceNo && this.invoiceNo.length < 0) {
            AppNotification.showError("Please enter invoice no");
            this.processingData = false;
            return;
        }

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
            let customerValidate = await this.customerBinder.validate();
            if (customerValidate.length <= 0) {
                let selectedCustomer = await this.createCustomer();
                if (selectedCustomer) {
                    this.selectedCustomer = selectedCustomer;
                }
            }
        }

        if (!this.selectedCustomer) {
            AppNotification.showError("Please select customer");
            this.processingData = false;
            return;
        }

        if (!this.addressId) {
            this.addressId = -1;
        }

        if (!this.paymentMethod) {
            AppNotification.showError("Please select payment method");
            this.processingData = false;
            return;
        }

        for (let i = this.orderCart.length - 1; i >= 0; i--) {

            if (this.orderCart[i]!.quantity <= 0) {
                AppNotification.showError("Please add quantity for " + (this.orderCart[i]!.product.name + "(" + this.orderCart[i]!.product.sku) + ")");
                this.processingData = false;
                return;
            }
            if (!this.orderCart[i]!.price || this.orderCart[i]!.price! <= 0) {
                AppNotification.showError("Please add price for " + (this.orderCart[i]!.product.name + "(" + this.orderCart[i]!.product.sku) + ")");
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
        let result = await AdminSalesInvoiceEndpoint.createDeliverySalesInvoice(this.invoiceNo, this.orderCart,
            this.selectedCustomer!.id!, this.addressId, "", soShippingDetails, this.shippingCharges, paymentDetails);

        if (result.result) {
            AppNotification.show("Invoice successfully created!", "top-stretch", "success", 4000);
            PdfUtils.printInvoice(result.resultData);
            this.orderCart = [];
            this.selectedCustomer = undefined;
            this.addressId = -1;
            this.paymentMethod = undefined;
            this.shippingCharges = 0;
            this.shippingDetailsBinder.clear();
            this.paymentDetails.clear();
            this.updateLayoutC();

            this.dispatchEvent(new Event(CommonUIUtils.ON_SAVED_EVENT,
                {bubbles: true, cancelable: false}));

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
            if (item && item.product && item.product.id === product.id) {
                return true;
            }
        }
        return false;
    }

    private calculateSubtotal() {
        let subTotal = 0;
        if (this.orderCart && this.orderCart.length > 0) {
            for (let i = this.orderCart.length - 1; i >= 0; i--) {
                let qty = this.orderCart[i]!.quantity;
                let price = this.orderCart[i]!.price;

                subTotal += (qty * (price ? price : 0));
            }
        }
        return subTotal;
    }

    private calculateTax() {
        let totalTax = 0;
        if (this.orderCart && this.orderCart.length > 0) {
            for (let i = this.orderCart.length - 1; i >= 0; i--) {
                let qty = this.orderCart[i]!.quantity;
                let price = this.orderCart[i]!.price;

                let total = (qty * (price ? price : 0));
                totalTax += total * ((this.orderCart[i]!.tax ? this.orderCart[i]!.tax! : 0) / 100);
            }
        }
        return totalTax;
    }

    private calculateDiscount() {
        let totalDiscount = 0;
        if (this.orderCart && this.orderCart.length > 0) {
            for (let i = this.orderCart.length - 1; i >= 0; i--) {
                let qty = this.orderCart[i]!.quantity;
                let price = this.orderCart[i]!.price;

                let total = (qty * (price ? price : 0));
                let dis = total * ((this.orderCart[i]!.discount ? this.orderCart[i]!.discount! : 0) / 100);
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