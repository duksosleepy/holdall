import {customElement, query, state} from "lit/decorators.js";
import {View} from "Frontend/view";
import {html} from "lit";
import '@vaadin/icon';
import '@vaadin/icons';
import type {FormLayoutResponsiveStep} from '@vaadin/form-layout';
import '@vaadin/form-layout';
import {comboBoxRenderer} from "@vaadin/combo-box/lit.js";
import {ComboBox, ComboBoxSelectedItemChangedEvent} from "@vaadin/combo-box";
import ProductMinimalData from "Frontend/generated/com/xor/holdall/data/model/product/minimaldata/ProductMinimalData";
import {
    AdminCustomerEndpoint,
    AdminSalesInvoiceEndpoint,
    AdminSalesInvoiceVoucherEndpoint,
    AdminSalesOrderEndpoint,
    ApplicationSettingsEndpoint,
    CustomerEndpoint,
    CustomerLoyaltyPointEndpoint,
    PaymentMethodEndpoint,
    PostalEndpoint,
    ProductEndpoint
} from "Frontend/generated/endpoints";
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
import {dialogFooterRenderer, dialogRenderer} from "@vaadin/dialog/lit.js";
import '../customer/components/postal-address-form-admin';
import SOShippingDetails from "Frontend/generated/com/xor/holdall/data/model/salesorder/SOShippingDetails";
import SOShippingDetailsModel from "Frontend/generated/com/xor/holdall/data/model/salesorder/SOShippingDetailsModel";
import DispatchCarrier from "Frontend/generated/com/xor/holdall/data/model/carrier/DispatchCarrier";
import {NumberField, NumberFieldValueChangedEvent} from "@vaadin/number-field";
import CustomerPayment from "Frontend/generated/com/xor/holdall/data/model/salesorder/payments/CustomerPayment";
import SalesInvoiceItem from "Frontend/generated/com/xor/holdall/data/model/salesinvoice/SalesInvoiceItem";
import CustomerPaymentStatus
    from "Frontend/generated/com/xor/holdall/data/model/salesorder/payments/CustomerPaymentStatus";
import {PdfUtils} from "Frontend/utils/pdf/PdfUtils";
import PostalAddressModel from "Frontend/generated/com/xor/holdall/data/model/postal/PostalAddressModel";
import PaymentMethod from "Frontend/generated/com/xor/holdall/data/model/settings/PaymentMethod";
import CustomerPaymentModel
    from "Frontend/generated/com/xor/holdall/data/model/salesorder/payments/CustomerPaymentModel";
import {DataProviders} from "Frontend/utils/data-providers";
import {BinderUtils} from "Frontend/utils/binder-utils";
import {DialogOpenedChangedEvent} from "@vaadin/dialog";
import SalesInvoiceVoucher from "Frontend/generated/com/xor/holdall/data/model/salesinvoice/SalesInvoiceVoucher";
import {TextAreaValueChangedEvent} from "@vaadin/text-area";
import PostalProvince from "Frontend/generated/com/xor/holdall/data/model/postal/PostalProvince";
import PostalDistrict from "Frontend/generated/com/xor/holdall/data/model/postal/PostalDistrict";
import {CheckboxCheckedChangedEvent} from "@vaadin/checkbox";
import { translate } from "lit-translate";

@customElement('delivery-sales-invoice-editor')
export class NewSalesInvoiceEditor extends View {
    public static INVOICE_NO_CHANGED = 'on-invoice-no-changed';

    orderCart: SalesInvoiceItem[] = [];

    @state()
    updateLayout = false;

    @query("#product-combo")
    productCombo: any;

    @query("#customer-combo")
    customerCombo: any;

    @query('#payment-method-combo')
    paymentModeCombo: any;

    @query('#shipping-charges-field')
    shippingChargesField: any;

    @state()
    showTrackingNoField = true;

    @state()
    selectedShippingAddressId: number = -1;

    addressId: any;

    @state()
    currentEditShippingAddress: PostalAddress | undefined = undefined;

    @state()
    showNewCustomerDialog: boolean = false;

    @state()
    showShippingAddressDialog: boolean = false;

    @state()
    shippingDialogError = false;

    @state()
    newCustomerAddressFieldChanged = false;

    private defaultDispatchCarrier: DispatchCarrier | undefined = undefined;
    dispatchCarriers: DispatchCarrier[] = [];
    availableVoucher: SalesInvoiceVoucher[] = [];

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

    @state()
    private loyaltyPointsRedeemed: number = 0;
    private maxLoyaltyPointsRedemption: number = 0;

    @state()
    private maxLoyaltyPointsCanRedeem: number = 0;

    private loyaltyPoints: number = 0;

    private selectedVoucherCode: SalesInvoiceVoucher | null | undefined = undefined;

    private redInvoiceDetails = "";

    @state()
    private paymentMethod: PaymentMethod | null | undefined = undefined;

    private shippingCharges = 0;
    private customerBinder = new Binder<Customer, CustomerModel>(this, CustomerModel);
    private postalAddressBinder = new Binder<PostalAddress, PostalAddressModel>(this, PostalAddressModel);
    private processingData = false;

    private shippingDetailsBinder = new Binder<SOShippingDetails, SOShippingDetailsModel>(this, SOShippingDetailsModel);
    private paymentDetailsBinder = new Binder<CustomerPayment, CustomerPaymentModel>(this, CustomerPaymentModel);

    private orderTotal = 0;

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

    @state()
    private showRedInvoice: boolean = false;

    @state()
    private showDispatchInfoSelection: boolean = false;

    constructor() {
        super();
        BinderUtils.setupCustomerBinder(this.customerBinder);
        this.paymentDetailsBinder.addValidator({
            message: 'Please enter valid amount',
            validate: async (value) => {
                if (value && value.paymentMethod && value.paymentMethod.isCash) {
                    if (!value.cashPaidByCustomer || value.cashPaidByCustomer < this.orderTotal) {
                        return [{
                            property: this.paymentDetailsBinder.model.cashPaidByCustomer,
                            message: "Please enter valid amount"
                        }];
                    }
                }
                return [];
            },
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

        let cashSelected = this.paymentMethod && this.paymentMethod.isCash;

        return html`
            <div class="flex flex-col rounded-m gap-s border rounded-s border-contrast-30 w-50">
                <div class="p-s flex flex-col rounded-m p-l border-b border-contrast-30">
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
                <div class="customer-information flex flex-col rounded-m p-l overflow-scroll gap-m">
                    <div class="flex gap-s">
                        <vaadin-combo-box
                                id="customer-combo"
                                item-label-path="fullName"
                                class="w-full"
                                placeholder="Search Customer"
                                clear-button-visible
                                .dataProvider="${DataProviders.CUSTOMER_DATA_PROVIDER}"
                                ${comboBoxRenderer(this.customerRenderer, [])}
                                @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<Customer>) => {
                                    this.customerSelected(evt.detail.value);
                                }}">
                            >
                            <vaadin-icon slot="prefix" icon="vaadin:search"></vaadin-icon>
                        </vaadin-combo-box>
                        <vaadin-button theme="tertiary" class="border-contrast-30 border" @click="${() => {
                            this.showNewCustomerDialog = true;
                        }}">
                            <vaadin-icon icon="lumo:plus"></vaadin-icon>
                        </vaadin-button>
                    </div>
                    <div class="${this.selectedCustomer ? '' : 'hidden'}">
                        <div class="shipping-details flex flex-col">
                            <h5 class="mt-m">SHIP TO</h5>
                            <vaadin-combo-box
                                    id="customer-combo"
                                    .items="${this.selectedCustomer?.shippingAddresses}"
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
                                New address
                            </vaadin-button
                            >
                        </div>
                    </div>
                </div>
                <div class="flex flex-col p-l py-m border-t border-contrast-30">
                    <div class="flex gap-s">
                        <vaadin-checkbox @checked-changed="${(evt: CheckboxCheckedChangedEvent) => {
                            this.showDispatchInfoSelection = evt.detail.value;
                        }}"></vaadin-checkbox>
                        <h4 class="pt-xs">${translate('newInvoice.add-dispatch')}</h4>
                    </div>

                    <div class="${this.showDispatchInfoSelection ? '' : 'hidden'} flex flex-col">
                        <h4>Dispatch Information</h4>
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

                <div class="flex flex-col p-l py-m border-t border-b border-contrast-30">
                    <div class="flex gap-s">
                        <vaadin-checkbox @checked-changed="${(evt: CheckboxCheckedChangedEvent) => {
                            this.showRedInvoice = evt.detail.value;
                        }}"></vaadin-checkbox>
                        <h4 class="pt-xs">${translate('newInvoice.add-red-invoice')}</h4>
                    </div>

                    <div class="${this.showRedInvoice ? '' : 'hidden'} flex flex-col">
                        <h5 class="mt-m">Red Invoice Details (if any)</h5>
                        <vaadin-text-area placeholder="Enter red invoice details here"
                                          @value-changed="${(evt: TextAreaValueChangedEvent) => {
                                              this.redInvoiceDetails = evt.detail.value;
                                          }}"></vaadin-text-area>
                    </div>
                </div>
            </div>
            <div class="flex flex-col gap-s border rounded-s border-contrast-30 flex-1 ">
                <div class="flex flex-col order-items overflow-scroll"
                     style="height: calc(100vh - ${this.loyaltyPoints > 0 ? "450px" : "380px"});">
                    ${this.orderCart && this.orderCart.length > 0 ?
                            html`
                                <ul class="list-none flex-1 m-0 p-0">
                                    ${this.orderCart.map(item => {
                                        return html`
                                            <li class="flex flex-row gap-s p-m px-0 border-b border-contrast-10 items-center">
                                                <div class="flex-1 flex-col flex items-top gap-s">
                                                    <div class="flex gap-s pl-m">
                                                        <vaadin-avatar img="${
                                                                (item.product.featuredImage
                                                                        ? 'app_uploads/media/' + item.product.featuredImage!.mediaPath!.replace(/^.*[\\\/]/, '')
                                                                        : '/images/no-image.png')}"
                                                                       name="${item.product.name}"
                                                                       theme="large"
                                                        ></vaadin-avatar>
                                                        <div class="flex-1 flex flex-col">
                                                            <h4 class="m-0">
                                                                ${item.product.name}
                                                            </h4>
                                                            <span class="text-secondary">
                                                            ${item.quantity + " X " + CommonUIUtils.formatToCurrencyStandard(item.price!)}
                                                        </span>
                                                        </div>
                                                    </div>
                                                </div>
                                                <div class="text-right flex flex-col pt-s">
                                                    <span class="text-l font-bold text-primary">${CommonUIUtils.formatToCurrencyStandard(item.quantity * item.price!)}</span>
                                                </div>
                                                <div class="px-m">
                                                    <vaadin-button
                                                            theme="tertiary-inline error"
                                                            class="mt-s cursor-pointer"
                                                            @click=${() => {
                                                                const index = this.orderCart.indexOf(item, 0);
                                                                if (index > -1) {
                                                                    this.orderCart.splice(index, 1);
                                                                    this.updateLoyaltyPointDiscount();
                                                                    this.updateLayoutC();
                                                                }
                                                            }}>
                                                        <vaadin-icon icon="vaadin:trash"></vaadin-icon>
                                                    </vaadin-button>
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
                <div class="flex flex-col">
                    ${this.loyaltyPoints > 0 ? html`
                        <div class="flex gap-m border-t border-contrast-30 ">
                            <div class="flex flex-col p-m justify-center">
                                <span class="text-primary text-s">Available Points</span>
                                <span class="font-bold text-l">${CommonUIUtils.roundUpTwoDecimals(this.loyaltyPoints)}</span>
                            </div>
                            <div class="flex-1 p-xs px-m border-l border-contrast-30">
                                <vaadin-number-field placeholder="Points to redeem" class="w-full"
                                                     .max="${this.maxLoyaltyPointsCanRedeem}"
                                                     .value="${this.loyaltyPointsRedeemed}"
                                                     @value-changed="${(evt: NumberFieldValueChangedEvent) => {
                                                         this.updateLoyaltyPoints(+evt.detail.value)
                                                     }}"
                                                     label="Points to redeem">
                                    <vaadin-button slot="suffix" class="text-primary-contrast" theme="primary small"
                                                   @click="${() => {
                                                       if (this.loyaltyPoints > this.maxLoyaltyPointsRedemption) {
                                                           this.updateLoyaltyPoints(this.maxLoyaltyPointsRedemption)
                                                       } else {
                                                           this.updateLoyaltyPoints(this.loyaltyPoints)
                                                       }
                                                   }}">Max
                                    </vaadin-button>
                                </vaadin-number-field>
                            </div>
                        </div>` : html``}
                    <div class="p-m border-t border-b border-contrast-30 ">
                        <vaadin-combo-box
                                id="voucher-combo"
                                item-label-path="voucherCode"
                                ${comboBoxRenderer(this.voucherCodeRenderer, [])}
                                class="w-full"
                                placeholder="Select voucher code"
                                clear-button-visible
                                .items="${this.availableVoucher}"
                                @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<SalesInvoiceVoucher>) => {
                                    this.selectedVoucherCode = evt.detail.value;
                                    this.voucherSelected();
                                }}">
                            >
                            <vaadin-icon slot="prefix" icon="vaadin:search"></vaadin-icon>
                        </vaadin-combo-box>
                    </div>
                </div>
                <div class="payment-information flex flex-col rounded-m p-l py-m">
                    <div class="flex gap-l">
                        <div class="flex flex-col flex-1">
                            <vaadin-combo-box
                                    placeholder="Select Payment Method"
                                    item-label-path="paymentMethod"
                                    clear-button-visible
                                    .items="${this.paymentMethods}"
                                    @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<PaymentMethod>) => {
                                        this.paymentMethod = evt.detail.value;
                                    }}"
                                    ${field(this.paymentDetailsBinder.model.paymentMethod)}></vaadin-combo-box>
                            <vaadin-number-field class="${!cashSelected ? '' : 'hidden'} w-full"
                                                 ${field(this.paymentDetailsBinder.model.paymentId)}
                                                 placeholder="Transaction ID"></vaadin-number-field>

                            <vaadin-number-field class="${cashSelected ? '' : 'hidden'} w-full"
                                                 .autoselect="${'ON'}"
                                                 .min="${this.orderTotal}"
                                                 .value="${this.orderTotal}"
                                                 @value-changed="${(evt: CustomEvent) => {
                                                     this.amountPaid = evt.detail.value;
                                                 }}"
                                                 ${field(this.paymentDetailsBinder.model.cashPaidByCustomer)}
                                                 ${field(this.paymentDetailsBinder.model.amount)}
                                                 placeholder="Enter Amount Paid">
                                <div slot="prefix">Paid:</div>
                                <div slot="suffix">${CommonUIUtils.getCurrencySymbol()}</div>
                            </vaadin-number-field>
                            <h5 class="${cashSelected ? '' : 'hidden'} border border-dashed border-contrast-30 p-s">
                                Return to customer:
                                ${CommonUIUtils.formatToCurrency(returnToCustomer, 2, "standard")} </h5>
                        </div>
                        <div class="order-summary flex flex-col text-right">
                            <span class="text-m">Total Tax: ${CommonUIUtils.formatToCurrency(totalTax, 2, "standard")}</span>
                            <span class="text-m">Total Discount: ${CommonUIUtils.formatToCurrency(discount, 2, "standard")}</span>
                            <span class="text-m">Shipping: ${CommonUIUtils.formatToCurrency(shipping, 2, "standard")}</span>
                            <span class="text-xl font-bold text-primary">Total: ${CommonUIUtils.formatToCurrency(this.orderTotal, 2, "standard")}</span>
                        </div>
                    </div>
                    <vaadin-button theme="primary" @click="${() => this.createInvoiceAndPrint()}">
                        <vaadin-icon icon="vaadin:plus"></vaadin-icon>
                        Create Invoice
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

            <vaadin-dialog
                    header-title="New Customer"
                    .opened="${this.showNewCustomerDialog}"
                    @opened-changed="${(event: DialogOpenedChangedEvent) => {
                        this.showNewCustomerDialog = event.detail.value;
                    }}"
                    no-close-on-esc
                    no-close-on-outside-click
                    ${dialogRenderer(this.renderNewCustomerDialog, [this.districtData, this.wardsData])}
                    ${dialogFooterRenderer(this.renderFooter, [])}
            ></vaadin-dialog>
        `;
    }


    private renderNewCustomerDialog = () => {
        return html`
            <vaadin-form-layout .responsiveSteps="${this.responsiveSteps}"
                                style="align-items: stretch; width: 18rem; max-width: 100%;">

                <vaadin-text-field label="First name"
                                   ${field(this.customerBinder.model.firstName)}></vaadin-text-field>
                <vaadin-text-field label="Last name"
                                   ${field(this.customerBinder.model.lastName)}></vaadin-text-field>
                <vaadin-email-field label="Email" ${field(this.customerBinder.model.email)}
                                    error-message="Enter a valid email address"></vaadin-email-field>
                <vaadin-text-field label="Phone No"
                                   ${field(this.customerBinder.model.mobileNo)}></vaadin-text-field>
                <vaadin-combo-box
                        colspan="2"
                        label="Select Province"
                        id="postal-province-combo"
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
                        ${field(this.postalAddressBinder.model.ward)}
                        @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<PostalWard>) => {
                            this.selectedPostalWard = evt.detail.value;
                        }}"
                ></vaadin-combo-box>
                <div colspan="2">
                    ${this.selectedPostalWard ? this.selectedPostalWard.stringValue : ''}
                </div>
                <vaadin-text-field label="Street"
                                   ${field(this.postalAddressBinder.model.street)}></vaadin-text-field>

            </vaadin-form-layout>`;
    };


    private renderFooter = () => {
        this.clearWardCombo();
        return html`
            <vaadin-button @click="${() => {
                this.customerBinder.clear();
                this.postalAddressBinder.clear();
                this.showNewCustomerDialog = false;
                this.clearAllAddressCombo();
            }}">Cancel
            </vaadin-button>
            <vaadin-button theme="primary" @click="${() => this.createCustomer()}">Add</vaadin-button>
        `
    };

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

    voucherSelected() {
        for (let item of this.orderCart.values()) {
            if (item.product && this.selectedVoucherCode) {
                item.discount = this.selectedVoucherCode.discountInPercent ? this.selectedVoucherCode.discountInPercent : 0;
            } else {
                item.discount = 0;
            }
        }
        this.updateLayoutC();
    }

    async productSelected(value: ProductMinimalData) {
        let product = await ProductEndpoint.getProductInfo(value.id);
        if (!product) {
            return;
        }


        if (!this.itemsContains(product)) {
            let salesInvoiceItem = {} as SalesInvoiceItem;
            salesInvoiceItem.product = product;
            salesInvoiceItem.quantity = 1;
            salesInvoiceItem.price = product.price.price;
            salesInvoiceItem.tax = product.price.taxClass ? product.price.taxClass.tax : 0;
            if (this.selectedVoucherCode) {
                salesInvoiceItem.discount = this.selectedVoucherCode.discountInPercent ? this.selectedVoucherCode.discountInPercent : 0;
            } else {
                salesInvoiceItem.discount = 0;
            }
            salesInvoiceItem.loyaltyPointsDiscount = 0;
            salesInvoiceItem.couponCodeApplied = "";

            this.orderCart.push(salesInvoiceItem);
        } else {
            for (let item of this.orderCart.values()) {
                if (item.product && item.product.id === product.id) {
                    item.quantity += 1;
                }
            }
        }

        if (this.productCombo) {
            (this.productCombo as ComboBox).clear();
        }
        this.updateLoyaltyPointDiscount();
        this.updateLayoutC();
    }

    async createCustomer() {
        let validate = await this.customerBinder.validate();
        if (validate.length > 0) {
            return;
        }

        let postalAddress = this.postalAddressBinder.value;
        let customer = this.customerBinder.value;
        if (postalAddress.street && postalAddress.street.length > 0 && postalAddress.ward) {
            customer.billingAddress = postalAddress;
        }
        customer.approvalStatus = ApprovalStatus.APPROVED;

        let result = await CustomerEndpoint.update(customer);
        if (result.result) {
            this.customerBinder.clear();
            return result.resultData as Customer;
        } else {
            AppNotification.showError("Please correct errors")
        }

        return;
    }

    firstUpdated() {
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
        this.classList.add('w-full', 'flex', 'gap-s');
        this.provinceData = await PostalEndpoint.getProvinces();
        this.dispatchCarriers = await AdminSalesOrderEndpoint.getAllAvailableCarriers();

        let appSettings = await ApplicationSettingsEndpoint.getApplicationSettings();
        if (appSettings && appSettings.maxLoyaltyPointsRedemptionSingleOrderCustomer) {
            this.maxLoyaltyPointsRedemption = appSettings.maxLoyaltyPointsRedemptionSingleOrderCustomer;
            this.maxLoyaltyPointsCanRedeem = this.maxLoyaltyPointsRedemption;
            this.defaultDispatchCarrier = appSettings.defaultDispatchCarrier;

            if (this.defaultDispatchCarrier) {
                let defaultShippingDetails: SOShippingDetails = {
                    carrier: this.defaultDispatchCarrier,
                    notes: ''
                };
                this.shippingDetailsBinder.read(defaultShippingDetails);
            }
        } else {
            this.maxLoyaltyPointsRedemption = 0;
        }

        this.availableVoucher = await AdminSalesInvoiceVoucherEndpoint.getAvailableVouchers();
        this.paymentMethods = await PaymentMethodEndpoint.getAllPaymentMethods();
        this.paymentMethods = this.paymentMethods.filter(method => {
            return !method.isCashOnDelivery;
        });
        this.updateLayoutC();
    }

    async createInvoiceAndPrint() {
        if (this.processingData) {
            return;
        }

        this.processingData = true;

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

        let valid = await this.shippingDetailsBinder.validate();
        if (valid.length > 0) {
            AppNotification.showError("Please add shipping details");
            this.processingData = false;
            return;
        }

        if (!this.shippingCharges) {
            this.shippingCharges = 0;
        }

        if (!this.paymentMethod) {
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

            if (this.selectedVoucherCode) {
                this.orderCart[i].couponCodeApplied = this.selectedVoucherCode.voucherCode;
            }
        }

        let validPayment = await this.paymentDetailsBinder.validate();
        if (this.paymentMethod.isCash) {
            if (validPayment.length > 0) {
                // AppNotification.showError(validPayment[0].message);
                this.processingData = false;
                return;
            }
        } else if (validPayment.length > 2) {
            // AppNotification.showError(validPayment[0].message);
            this.processingData = false;
            return;
        }

        let paymentDetails = this.paymentDetailsBinder.value;
        let returnToCustomer = this.amountPaid - this.orderTotal;
        returnToCustomer = returnToCustomer < 0 ? 0 : returnToCustomer;

        paymentDetails.approvalStatus = ApprovalStatus.APPROVED;
        paymentDetails.cashReturned = returnToCustomer;
        paymentDetails.amount = this.orderTotal;
        paymentDetails.payoutStatus = CustomerPaymentStatus.PENDING_PAYOUT;

        let soShippingDetails = this.shippingDetailsBinder.value;
        let voucher: SalesInvoiceVoucher | undefined = undefined;
        if (this.selectedVoucherCode) {
            voucher = this.selectedVoucherCode;
        }

        let result = await AdminSalesInvoiceEndpoint.createDeliverySalesInvoice(this.orderCart,
            this.selectedCustomer!.id!, this.addressId, voucher, soShippingDetails, this.shippingCharges, this.loyaltyPointsRedeemed,
            paymentDetails, this.redInvoiceDetails);

        if (result.result) {
            AppNotification.show("Invoice successfully created!", "top-stretch", "success", 4000);
            PdfUtils.printInvoice(result.resultData);
            this.orderCart = [];
            this.selectedCustomer = undefined;
            this.addressId = -1;
            this.paymentMethod = undefined;
            this.shippingCharges = 0;
            this.shippingDetailsBinder.clear();
            this.paymentDetailsBinder.clear();
            if (this.customerCombo) {
                (this.customerCombo as ComboBox).clear();
            }
            this.updateLayoutC();

            this.dispatchEvent(new Event(CommonUIUtils.ON_SAVED_EVENT,
                {bubbles: true, cancelable: false}));

            // Router.go("/secured/single-order-view/" + result.resultData.id);
        } else {
            AppNotification.showError(result.message!);
        }

        this.processingData = false;
    }

    private voucherCodeRenderer: ComboBoxLitRenderer<SalesInvoiceVoucher> = (voucher) => html`
        <div style="display: flex;">
            <div>
                ${voucher.voucherCode}
                <div class="text-s text-secondary">
                    ${voucher.discountInPercent}% off
                </div>
            </div>
        </div>
    `;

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
                    ${CommonUIUtils.formatToCurrencyStandard(product.price)}
                </div>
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
                let total = (qty * (price ? price : 0)) - this.calculateDiscountForItem(this.orderCart[i]);
                totalTax += total * ((this.orderCart[i].tax ? this.orderCart[i].tax! : 0) / 100);
            }
        }
        return totalTax;
    }

    private calculateDiscount() {
        let totalDiscount = 0;
        if (this.orderCart && this.orderCart.length > 0) {
            for (let i = this.orderCart.length - 1; i >= 0; i--) {
                totalDiscount += this.calculateDiscountForItem(this.orderCart[i]);
            }
        }
        return totalDiscount;
    }

    private calculateDiscountForItem(item: SalesInvoiceItem) {
        let qty = item.quantity;
        let price = item.price;

        let total = (qty * (price ? price : 0));
        let dis = total * ((item.discount ? item.discount! : 0) / 100);
        let loyaltyDiscount = item.loyaltyPointsDiscount;

        return dis + loyaltyDiscount;
    }

    private calculateShipping() {
        return this.shippingCharges ? this.shippingCharges : 0;
    }

    async customerSelected(value: Customer | null | undefined) {
        if (value) {
            this.loyaltyPoints = await CustomerLoyaltyPointEndpoint.getLoyaltyPointsForCustomer(value.id!);
            this.maxLoyaltyPointsCanRedeem = this.maxLoyaltyPointsRedemption > this.loyaltyPoints ? this.maxLoyaltyPointsRedemption : this.loyaltyPoints;
        }
        this.selectedCustomer = value;
    }

    private updateLoyaltyPoints(loyaltyPoints: number) {
        if (!this.orderCart || this.orderCart.length < 0) {
            return;
        }

        this.loyaltyPointsRedeemed = loyaltyPoints;
        this.updateLoyaltyPointDiscount();
        this.updateLayoutC();
    }

    private updateLoyaltyPointDiscount() {
        if (!this.orderCart || this.orderCart.length < 0 || !this.loyaltyPointsRedeemed) {
            return;
        }

        let singleItemDiscount = this.loyaltyPointsRedeemed / this.orderCart.length;
        this.orderCart.forEach(cartItem => {
            cartItem.loyaltyPointsDiscount = singleItemDiscount;
        });
    }

    private async updateDistrictData() {
        this.clearDistrictAndWardCombo();
        if (!this.selectedProvince) {
            this.districtData = [];
            return;
        }

        this.districtData = await PostalEndpoint.getDistricts(this.selectedProvince.id!);
    }

    private async updateWardData() {
        this.clearWardCombo();
        if (!this.selectedDistrict) {
            this.wardsData = [];
            return;
        }

        this.wardsData = await PostalEndpoint.getWards(this.selectedDistrict.id!);
    }

    private clearAllAddressCombo() {
        let provinceCombo = document.getElementById("postal-province-combo");
        if (provinceCombo) {
            (provinceCombo as ComboBox).clear();
        }

        this.clearDistrictAndWardCombo();
    }

    private clearDistrictAndWardCombo() {
        let districtCombo = document.getElementById("postal-district-combo");
        if (districtCombo) {
            (districtCombo as ComboBox).clear();
        }

        this.clearWardCombo();
    }

    private clearWardCombo() {
        let wardCombo = document.getElementById("postal-ward-combo");
        if (wardCombo) {
            (wardCombo as ComboBox).clear();
        }
    }
}