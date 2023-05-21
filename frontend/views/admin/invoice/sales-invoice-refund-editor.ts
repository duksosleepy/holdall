import {customElement, state, property} from "lit/decorators.js";
import {View} from "Frontend/view";
import {html, render} from "lit";
import '@vaadin/icon';
import '@vaadin/icons';
import '@vaadin/form-layout';
import {ComboBoxRenderer, ComboBoxSelectedItemChangedEvent} from "@vaadin/combo-box";
import {AdminSalesInvoiceEndpoint, SalesReturnEndpoint, SalesReturnReasonEndpoint} from "Frontend/generated/endpoints";
import {CommonUIUtils} from "Frontend/utils/common-ui-utils";
import {Binder, field} from "@hilla/form";
import PostalWard from "Frontend/generated/com/xor/holdall/data/model/postal/PostalWard";
import ApprovalStatus from "Frontend/generated/com/xor/groundwork/domain/model/entities/ApprovalStatus";
import {AppNotification} from "Frontend/utils/messages/show-notifications";
import '../customer/components/postal-address-form-admin';
import SalesInvoiceItem from "Frontend/generated/com/xor/holdall/data/model/salesinvoice/SalesInvoiceItem";
import CustomerPaymentRefund
    from "Frontend/generated/com/xor/holdall/data/model/salesorder/payments/CustomerPaymentRefund";
import CustomerPaymentRefundModel
    from "Frontend/generated/com/xor/holdall/data/model/salesorder/payments/CustomerPaymentRefundModel";
import {DateFormatter} from "Frontend/utils/date-formatter";
import SalesInvoice from "Frontend/generated/com/xor/holdall/data/model/salesinvoice/SalesInvoice";
import {IntegerFieldValueChangedEvent} from "@vaadin/integer-field";
import {NumberField} from "@vaadin/number-field";
import {Router} from "@vaadin/router";
import SalesReturnReason from "Frontend/generated/com/xor/holdall/data/model/salesreturn/SalesReturnReason";
import SalesReturnReasonModel from "Frontend/generated/com/xor/holdall/data/model/salesreturn/SalesReturnReasonModel";
import PaymentMethod from "Frontend/generated/com/xor/holdall/data/model/salesorder/payments/PaymentMethod";

@customElement('sales-invoice-refund-editor')
export class SalesInvoiceEditor extends View {

    @property({
        reflect: true,
    })
    invoiceId: number = -1;

    @state()
    invoice: SalesInvoice = {} as SalesInvoice;

    originalItemsQuantities: Map<number, number> = new Map<number, number>();
    originalItemsRefundedQuantities: Map<number, number> = new Map<number, number>();
    refundItems: SalesInvoiceItem[] = [];

    @state()
    updateLayout = false;

    @state()
    private paymentMethod: string | null | undefined = '';


    @state()
    amountPaidToCustomer: number = -1;

    @state()
    availableReasons: SalesReturnReason[] = [];

    private selectedReason: SalesReturnReason | null | undefined = undefined;

    private processingData = false;

    private paymentRefundBinder = new Binder<CustomerPaymentRefund, CustomerPaymentRefundModel>(this, CustomerPaymentRefundModel);

    private totalRefundAmount = 0;

    constructor() {
        super();

        this.paymentRefundBinder.addValidator({
            message: 'Please enter valid amount',
            validate: async (value) => {
                if (value && value.refundMode && value.refundMode.toLowerCase() === 'cash') {
                    if (!value.cashPaidToCustomer || value.cashPaidToCustomer < this.totalRefundAmount) {
                        return [{property: this.paymentRefundBinder.model.cashPaidToCustomer}];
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
        this.totalRefundAmount = subTotal + totalTax;
        let returnFromCustomer = this.amountPaidToCustomer - this.totalRefundAmount;
        returnFromCustomer = returnFromCustomer < 0 ? 0 : returnFromCustomer;

        let cashSelected = this.paymentMethod && this.paymentMethod.toLowerCase() === "cash";
        let onlineSelected = this.paymentMethod && this.paymentMethod.toLowerCase() === "online";

        return html`
            <div class="flex flex-col flex-1 rounded-m gap-m p-m">
                <div class="p-l flex flex-col rounded-m bg-base p-l shadow-s overflow-scroll">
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
                <div class="flex order-items bg-base shadow-s overflow-scroll">
                    ${this.refundItems && this.refundItems.length > 0 ?
                            html`
                                <ul class="list-none flex-1 m-0 p-0">
                                    ${this.refundItems.map(item => {
                                        let maxRefundQuantity = this.calculateMaxRefundQuantity(item);
                                        let alreadyRefundedQuantity = this.calculateAlreadyRefundedQuantity(item);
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
                                                            <span class="text-primary"> ${item.quantity - alreadyRefundedQuantity} quantity can be refunded</span>
                                                            <span class="text-error"> ${alreadyRefundedQuantity} refunded </span>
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

                <div class="flex gap-m">
                    <div class="order-summary flex-1 flex flex-col justify-center items-end rounded-m bg-base p-l py-m shadow-s">
                        <span class="text-l">Sub Total: ${CommonUIUtils.formatToCurrency(subTotal, 2, "standard")}</span>
                        <span class="text-l">Total Tax: ${CommonUIUtils.formatToCurrency(totalTax, 2, "standard")}</span>
                        <span class="text-l">Total Refund Amount: ${CommonUIUtils.formatToCurrency(this.totalRefundAmount, 2, "standard")}</span>
                    </div>


                    <div class="payment-information flex-1 flex flex-col rounded-m bg-base p-l py-m shadow-s gap-m">
                        <div class="flex gap-m">
                            <div class="flex-1 flex flex-col">
                                <vaadin-combo-box
                                        class="w-full"
                                        placeholder="Select Payment Method"
                                        clear-button-visible
                                        .items="${[PaymentMethod.CASH, PaymentMethod.ONLINE]}"
                                        @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<string>) => {
                                            this.paymentMethod = evt.detail.value;
                                        }}"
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
                                    <div slot="suffix">₫</div>
                                </vaadin-number-field>
                                
                                <span class="${cashSelected ? '' : 'hidden'} border border-dashed border-contrast-30 p-s">
                                Take from customer: ${CommonUIUtils.formatToCurrency(returnFromCustomer, 2, "standard")}
                            </span>
                            </div>
                        </div>

                        <vaadin-combo-box
                                class="w-full"
                                item-label-path="reason"
                                placeholder="Select Refund Reason"
                                clear-button-visible
                                .items="${this.availableReasons}"
                                @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<SalesReturnReason>) => {
                                    this.selectedReason = evt.detail.value;
                                }}"
                                ${field(this.paymentRefundBinder.model.refundMode)}
                        "></vaadin-combo-box>
                        <vaadin-button theme="primary" @click="${() => this.createRefund()}">
                            <vaadin-icon icon="vaadin:plus"></vaadin-icon>
                            Create Refund
                        </vaadin-button>
                    </div>
                </div>
            </div>`;
    }

    async createRefund() {
        if (this.processingData) {
            return;
        }
        this.processingData = true;

        let validPayment = await this.paymentRefundBinder.validate();
        console.warn(validPayment);
        if (validPayment.length > 8) {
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

        if (!this.paymentMethod || this.paymentMethod.length < 0) {
            AppNotification.showError("Please select payment method");
            this.processingData = false;
            return;
        }

        if (!this.selectedReason) {
            AppNotification.showError("Please select refund reason");
            this.processingData = false;
            return;
        }



        let paymentDetails = this.paymentRefundBinder.value;
        let returnToCustomer = this.amountPaidToCustomer - this.totalRefundAmount;
        returnToCustomer = returnToCustomer < 0 ? 0 : returnToCustomer;

        console.warn(paymentDetails);

        let result = await AdminSalesInvoiceEndpoint.refundInvoice(this.invoiceId, finalRefundItems, this.totalRefundAmount,
            this.paymentMethod, this.amountPaidToCustomer, returnToCustomer, this.selectedReason);

        if (result) {
            AppNotification.show("Refund successfully created!", "top-stretch", "success", 4000);
            this.refundItems = [];
            this.paymentMethod = undefined;
            this.paymentRefundBinder.clear();
            this.updateLayoutC();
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

    private rendererWard: ComboBoxRenderer<PostalWard> = (root, _, {item: ward}) => {
        render(html`
            <div style="display: flex;">
                ${(ward.wardName ? ward.wardName + " - " : '') + (ward.wardCode ? ward.wardCode : '')}
            </div>`, root);
    };

    private updateLayoutC() {
        this.updateLayout = !this.updateLayout;
    }

    async loadInvoice() {
        console.warn(this.invoiceId);
        if (this.invoiceId < 0) {
            return;
        }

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

                item.refundedQuantity = 0;
                refundItems.push(item);
            }
        }

        this.refundItems = [...refundItems];
    }

    async connectedCallback() {
        super.connectedCallback();
        this.classList.add('w-full', 'flex', 'gap-s', 'p-s');
        this.availableReasons = await SalesReturnReasonEndpoint.list("");
        await this.loadInvoice();
    }

    private calculateMaxRefundQuantity(item: SalesInvoiceItem) {
        let maxRefundQuantity = 0;
        let originalQuantity = this.originalItemsQuantities.get(item.id!);
        let originalRefundedQuantity = this.originalItemsRefundedQuantities.get(item.id!);

        if (!originalQuantity) {
            return 0;
        }

        maxRefundQuantity = originalQuantity - (originalRefundedQuantity ? originalRefundedQuantity : 0);
        return maxRefundQuantity;
    }

    private calculateAlreadyRefundedQuantity(item: SalesInvoiceItem) {
        let maxRefundQuantity = 0;
        let originalRefundedQuantity = this.originalItemsRefundedQuantities.get(item.id!);
        return originalRefundedQuantity ? originalRefundedQuantity : 0;
    }
}