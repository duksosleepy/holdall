import {customElement, property, state} from "lit/decorators.js";
import {View} from "Frontend/view";
import {html} from "lit";
import '@vaadin/icon';
import '@vaadin/icons';
import '@vaadin/form-layout';
import {ComboBoxSelectedItemChangedEvent} from "@vaadin/combo-box";
import {
    AdminSalesInvoiceEndpoint,
    PaymentMethodEndpoint,
    SalesReturnReasonEndpoint
} from "Frontend/generated/endpoints";
import {CommonUIUtils} from "Frontend/utils/common-ui-utils";
import {Binder, field} from "@hilla/form";
import {AppNotification} from "Frontend/utils/messages/show-notifications";
import '../../customer/components/postal-address-form-admin';
import SalesInvoiceItem from "Frontend/generated/com/xor/holdall/data/model/salesinvoice/SalesInvoiceItem";
import CustomerPaymentRefund
    from "Frontend/generated/com/xor/holdall/data/model/salesorder/payments/CustomerPaymentRefund";
import CustomerPaymentRefundModel
    from "Frontend/generated/com/xor/holdall/data/model/salesorder/payments/CustomerPaymentRefundModel";
import {DateFormatter} from "Frontend/utils/date-formatter";
import SalesInvoice from "Frontend/generated/com/xor/holdall/data/model/salesinvoice/SalesInvoice";
import {IntegerFieldValueChangedEvent} from "@vaadin/integer-field";
import {Router} from "@vaadin/router";
import SalesReturnReason from "Frontend/generated/com/xor/holdall/data/model/salesreturn/SalesReturnReason";
import PaymentMethod from "Frontend/generated/com/xor/holdall/data/model/settings/PaymentMethod";
import {DataProviders} from "Frontend/utils/data-providers";
import {ComboBoxLitRenderer, comboBoxRenderer} from "@vaadin/combo-box/lit";
import SalesInvoiceMinimalData
    from "Frontend/generated/com/xor/holdall/data/model/salesinvoice/SalesInvoiceMinimalData";
import {appStore} from "Frontend/stores/app-store";
import SalesInvoiceExchangeItem
    from "Frontend/generated/com/xor/holdall/data/model/salesinvoice/exchange/SalesInvoiceExchangeItem";
import {PdfUtils} from "Frontend/utils/pdf/PdfUtils";

@customElement('sales-invoice-refund-editor')
export class SalesInvoiceEditor extends View {

    @property({
        reflect: true,
    })
    invoiceId: number = -1;

    @state()
    invoice: SalesInvoice | undefined = undefined;

    originalItemsQuantities: Map<number, number> = new Map<number, number>();
    originalItemsRefundedQuantities: Map<number, number> = new Map<number, number>();
    originalItemsExchangedQuantities: Map<number, number> = new Map<number, number>();
    refundItems: SalesInvoiceItem[] = [];

    @state()
    updateLayout = false;

    @state()
    loadingData = false;

    @state()
    private paymentMethod: PaymentMethod | null | undefined = undefined;


    @state()
    amountPaidToCustomer: number = -1;

    @state()
    availableReasons: SalesReturnReason[] = [];

    private selectedReason: SalesReturnReason | null | undefined = undefined;

    private processingData = false;

    private paymentRefundBinder = new Binder<CustomerPaymentRefund, CustomerPaymentRefundModel>(this, CustomerPaymentRefundModel);

    private totalRefundAmount = 0;

    private paymentMethods: PaymentMethod[] = [];

    constructor() {
        super();

        this.paymentRefundBinder.addValidator({
            message: 'Please enter valid amount',
            validate: async (value) => {
                if (value && value.refundMode && value.refundMode.isCash) {
                    if (!value.cashPaidToCustomer || value.cashPaidToCustomer < this.totalRefundAmount) {
                        return [{
                            property: this.paymentRefundBinder.model.cashPaidToCustomer,
                            message: "Please enter valid amount"
                        }];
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

        if (this.loadingData) {
            return html`
                <div class="xorapp-page-loading-indicator"></div>`;
        }

        if (!this.invoice) {
            return html`
                <div class="flex flex-col bg-base shadow-s p-m px-l">
                    <vaadin-combo-box
                            id="invoice-no"
                            class="w-full"
                            item-label-path="invoiceNo"
                            placeholder="Search invoice no, customer name, customer mobile no, barcode"
                            clear-button-visible
                            .dataProvider="${DataProviders.INVOICE_MINIMAL_DATA_PROVIDER}"
                            ${comboBoxRenderer(this.invoiceMinDataRenderer, [])}
                            @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<SalesInvoiceMinimalData>) => {
                                if (evt.detail.value) {
                                    this.invoiceId = evt.detail.value.id;
                                    this.loadInvoice();

                                    history.pushState(
                                            {invoiceId: evt.detail.value.id},
                                            appStore.currentViewTitle,
                                            '/secured/sales-invoice-refund/' + evt.detail.value.id
                                    );

                                }
                            }}">
                        <vaadin-icon slot="prefix" icon="vaadin:search"></vaadin-icon>
                    </vaadin-combo-box>
                </div>
                <div class="bg-primary-10 border border-primary-50 rounded-m m-l p-l">
                    <h3 class="text-primary m-0">Please select invoice in above list to process refund</h3>
                </div>
            `;
        }

        let subTotal: number = this.calculateSubtotal();
        let totalTax: number = this.calculateTax();
        this.totalRefundAmount = subTotal + totalTax;
        let returnFromCustomer = this.amountPaidToCustomer - this.totalRefundAmount;
        returnFromCustomer = returnFromCustomer < 0 ? 0 : returnFromCustomer;

        let cashSelected = this.paymentMethod && this.paymentMethod.isCash;

        return html`
            <div class="flex flex-col flex-1 rounded-m bg-base shadow-s m-l">
                <div class="p-l flex flex-col border-contrast-30 border-b">
                    <div class="flex flex-col">
                        <div>
                            <div class="flex flex-col">
                                <div class="flex gap-m">
                                    <span class="text-primary font-bold">Invoice No:</span>
                                    <span>${this.invoice.invoiceNo!}</span>
                                </div>
                                <div class="flex gap-m">
                                    <span class="text-primary font-bold">Invoice Date:</span>
                                    <span>${DateFormatter.formatDateFromStr(this.invoice.creationDate!) + ' @ ' + DateFormatter.formatTimeFromStr(this.invoice.creationDate!)}</span>
                                </div>
                                <div class="flex gap-m">
                                    <span class="text-primary font-bold">Customer:</span>
                                    <span>${this.invoice.customer?.fullName}</span>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="flex order-items overflow-scroll" style="height: calc(100vh - 530px);">
                    ${this.refundItems && this.refundItems.length > 0 ?
                            html`
                                <ul class="list-none flex-1 m-0 p-0">
                                    ${this.refundItems.map(item => {
                                        let maxRefundQuantity = this.calculateMaxRefundQuantity(item);
                                        let alreadyRefundedQuantity = this.calculateAlreadyRefundedQuantity(item);
                                        let alreadyExchangedQuantity = this.calculateAlreadyExchangedQuantity(item);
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
                                                            <span class="text-primary"> ${item.quantity! - alreadyRefundedQuantity - alreadyExchangedQuantity} quantity can be refunded</span>
                                                            <span class="text-error"> ${alreadyRefundedQuantity} refunded </span>
                                                            <span class="text-error"> ${alreadyExchangedQuantity} exchanged </span>
                                                        </div>
                                                    </div>
                                                    <div>
                                                        <vaadin-button
                                                                theme="tertiary-inline error"
                                                                class="mt-s cursor-pointer"
                                                                @click=${() => {
                                                                    const index = this.refundItems.indexOf(item, 0);
                                                                    if (index > -1) {
                                                                        this.refundItems.splice(index, 1);
                                                                        this.updateLayoutC();
                                                                    }
                                                                }}>Delete Item
                                                        </vaadin-button>
                                                    </div>
                                                </div>
                                                <div class="text-right">
                                                    ${maxRefundQuantity > 0 ? html`
                                                        <vaadin-integer-field
                                                                label="Quantity to refund"
                                                                class="mr-m"
                                                                has-controls
                                                                min="0"
                                                                max="${maxRefundQuantity}"
                                                                @value-changed=${(evt: IntegerFieldValueChangedEvent) => {
                                                                    item.refundedQuantity = +evt.detail.value;
                                                                    if (item.refundedQuantity > maxRefundQuantity) {
                                                                        AppNotification.showError("Please select valid quantity");
                                                                    }
                                                                    this.updateLayoutC();
                                                                }}
                                                        ></vaadin-integer-field>` : html`<span class="text-error">Already Refunded</span>`}

                                                </div>
                                                <div class="text-right">
                                                    <vaadin-number-field
                                                            readonly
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

                <div class="flex gap-m border-t border-contrast-30">
                    <div class="order-summary flex-1 flex flex-col justify-start items-end p-l pb-m border-r border-contrast-30">
                        <span class="text-l">Sub Total: ${CommonUIUtils.formatToCurrency(subTotal, 2, "standard")}</span>
                        <span class="text-l">Total Tax: ${CommonUIUtils.formatToCurrency(totalTax, 2, "standard")}</span>
                        <span class="text-l">Total Refund Amount: ${CommonUIUtils.formatToCurrency(this.totalRefundAmount, 2, "standard")}</span>
                    </div>

                    <div class="payment-information flex-1 flex flex-col rounded-m bg-base p-l py-m gap-xs">
                        <vaadin-combo-box
                                class="w-full"
                                label="Select Refund Reason"
                                item-label-path="reason"
                                clear-button-visible
                                .items="${this.availableReasons}"
                                @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<SalesReturnReason>) => {
                                    this.selectedReason = evt.detail.value;
                                }}"
                        "></vaadin-combo-box>
                        <div class="flex gap-m">
                            <div class="flex-1 flex flex-col">
                                <vaadin-combo-box
                                        class="w-full"
                                        label="Select Payment Method"
                                        clear-button-visible
                                        item-label-path="paymentMethod"
                                        .items="${this.paymentMethods}"
                                        @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<PaymentMethod>) => {
                                            this.paymentMethod = evt.detail.value;
                                        }}"
                                        ${field(this.paymentRefundBinder.model.refundMode)}
                                "></vaadin-combo-box>
                                <vaadin-number-field class="${cashSelected ? '' : 'hidden'}  w-full"
                                                     .autoselect="${'ON'}"
                                                     .min="${this.totalRefundAmount}"
                                                     @value-changed="${(evt: CustomEvent) => {
                                                         this.amountPaidToCustomer = evt.detail.value;
                                                     }}"
                                                     ${field(this.paymentRefundBinder.model.cashPaidToCustomer)}
                                                     placeholder="Amount Paid">
                                    <div slot="prefix">Paid To Customer:</div>
                                    <div slot="suffix">${CommonUIUtils.getCurrencySymbol()}</div>
                                </vaadin-number-field>

                                <span class="${cashSelected ? '' : 'hidden'} border border-dashed border-contrast-30 p-s">
                                Take from customer: ${CommonUIUtils.formatToCurrency(returnFromCustomer, 2, "standard")}
                            </span>
                            </div>
                        </div>
                        <vaadin-button theme="primary" @click="${() => this.createRefund()}">
                            <vaadin-icon icon="vaadin:plus"></vaadin-icon>
                            Create Refund
                        </vaadin-button>
                        <vaadin-button theme="error" @click="${() => this.cancelRefund()}">
                            <vaadin-icon icon="lumo:cross"></vaadin-icon>
                            Cancel
                        </vaadin-button>
                    </div>
                </div>
            </div>`;
    }

    private invoiceMinDataRenderer: ComboBoxLitRenderer<SalesInvoiceMinimalData> = (invoiceMinData) => html`
        <div class="flex flex-col">
            <h4 class="m-0">${invoiceMinData.invoiceNo}</h4>
            <div>
                <div class="text-s text-secondary flex flex-col">
                    <span>Customer name: ${invoiceMinData.customerName ? invoiceMinData.customerName : 'NA'} </span>
                    <span>Customer name: ${DateFormatter.formatDateFromStr(invoiceMinData.invoiceDate)} </span>
                </div>
            </div>
        </div>
    `;

    async createRefund() {
        if (this.processingData) {
            return;
        }
        this.processingData = true;

        let validPayment = await this.paymentRefundBinder.validate();
        console.warn(validPayment);
        if (validPayment.length > 0) {
            AppNotification.showError("Please add payment details");
            this.processingData = false;
            return;
        }

        if (!this.refundItems || this.refundItems.length <= 0) {
            AppNotification.showError("Please add items");
            this.processingData = false;
            return;
        }

        let finalRefundItems: SalesInvoiceItem[] = [];
        for (let refundItem of this.refundItems) {
            let maxRefundQuantity = this.calculateMaxRefundQuantity(refundItem);
            if (refundItem.refundedQuantity > maxRefundQuantity) {
                AppNotification.showError("Please add valid refund quantity for " + (refundItem.product.name + "(" + refundItem.product.sku) + ")");
                this.processingData = false;
                return;
            }

            if (refundItem.refundedQuantity > 0) {
                finalRefundItems.push(refundItem);
            }
        }

        if (!this.paymentMethod) {
            AppNotification.showError("Please select payment method");
            this.processingData = false;
            return;
        }

        if (!this.selectedReason) {
            AppNotification.showError("Please select refund reason");
            this.processingData = false;
            return;
        }

        let returnToCustomer = this.amountPaidToCustomer - this.totalRefundAmount;
        returnToCustomer = returnToCustomer < 0 ? 0 : returnToCustomer;

        let result = await AdminSalesInvoiceEndpoint.refundInvoice(this.invoiceId, finalRefundItems, this.totalRefundAmount,
            this.paymentMethod, this.amountPaidToCustomer, returnToCustomer, this.selectedReason);

        if (result) {
            AppNotification.show("Refund successfully created!", "top-stretch", "success", 4000);
            this.refundItems = [];
            this.paymentMethod = undefined;
            this.paymentRefundBinder.clear();
            this.updateLayoutC();
            PdfUtils.printInvoiceById(this.invoiceId);
            Router.go("/secured/invoices-view");

        } else {
            AppNotification.showError("Something went wrong, please try again");
        }

        this.processingData = false;
    }

    private calculateSubtotal() {
        let subTotal = 0;
        if (this.refundItems && this.refundItems.length > 0) {
            for (let i = this.refundItems.length - 1; i >= 0; i--) {
                let qty = this.refundItems[i].refundedQuantity;
                let price = this.refundItems[i].price;

                subTotal += (qty * (price ? price : 0));
            }
        }
        return subTotal;
    }

    private calculateTax() {
        let totalTax = 0;
        if (this.refundItems && this.refundItems.length > 0) {
            for (let i = this.refundItems.length - 1; i >= 0; i--) {
                let qty = this.refundItems[i].refundedQuantity;
                let price = this.refundItems[i].price;

                let total = (qty * (price ? price : 0));
                totalTax += total * ((this.refundItems[i].tax ? this.refundItems[i].tax! : 0) / 100);
            }
        }
        return totalTax;
    }

    private updateLayoutC() {
        this.updateLayout = !this.updateLayout;
    }

    async loadInvoice() {
        if (!this.invoiceId || this.invoiceId < 0) {
            return;
        }

        this.loadingData = true;
        this.invoice = await AdminSalesInvoiceEndpoint.get(this.invoiceId);
        if (!this.invoice.items) {
            return;
        }

        let items = this.invoice.items!;
        let refundItems: SalesInvoiceItem[] = [];
        for (let item of items) {
            if (item) {
                this.originalItemsQuantities.set(item.id!, item.quantity);
                this.originalItemsRefundedQuantities.set(item.id!, item.refundedQuantity);
                this.originalItemsExchangedQuantities.set(item.id!, item.exchangedQuantity);

                item.refundedQuantity = 0;
                refundItems.push(item);
            }
        }

        this.refundItems = [...refundItems];
        this.loadingData = false;
    }

    async connectedCallback() {
        super.connectedCallback();
        this.classList.add('w-full', 'flex', 'flex-col', 'gap-m');
        this.availableReasons = await SalesReturnReasonEndpoint.list("");
        this.paymentMethods = await PaymentMethodEndpoint.getAllPaymentMethods();
        this.paymentMethods = this.paymentMethods.filter(method => {
            return !method.isCashOnDelivery;
        })
        await this.loadInvoice();
    }

    private calculateMaxRefundQuantity(item: SalesInvoiceItem) {
        let originalQuantity = this.originalItemsQuantities.get(item.id!);
        let originalRefundedQuantity = this.originalItemsRefundedQuantities.get(item.id!);
        let originalExchangeQuantity = this.originalItemsExchangedQuantities.get(item.id!);

        if (!originalQuantity) {
            return 0;
        }

        return (originalQuantity - (originalRefundedQuantity ? originalRefundedQuantity : 0) - (originalExchangeQuantity ? originalExchangeQuantity : 0));
    }

    private calculateAlreadyRefundedQuantity(invoiceItem: SalesInvoiceItem) {
        let maxRefundQuantity = 0;
        let originalRefundedQuantity = this.originalItemsRefundedQuantities.get(invoiceItem.id!);
        return originalRefundedQuantity ? originalRefundedQuantity : 0;
    }

    private calculateAlreadyExchangedQuantity(invoiceItem: SalesInvoiceItem) {
        let originalExchangedQuantity = this.originalItemsExchangedQuantities.get(invoiceItem.id!);
        return originalExchangedQuantity ? originalExchangedQuantity : 0;
    }

    private cancelRefund() {
        this.invoice = undefined;
        history.pushState(
            "Refund Invoice",
            '/secured/sales-invoice-refund/'
        );
    }

}