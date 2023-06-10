import {customElement, property, state} from "lit/decorators.js";
import {View} from "Frontend/view";
import {html} from "lit";
import {
    AdminSalesOrderEndpoint,
    AdminSalesReturnEndpoint, PaymentMethodEndpoint,
    SalesReturnReasonEndpoint
} from "Frontend/generated/endpoints";
import SalesOrder from "Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrder";
import {Binder, field} from "@hilla/form";
import ApprovalStatus from "Frontend/generated/com/xor/groundwork/domain/model/entities/ApprovalStatus";
import {columnBodyRenderer} from "@vaadin/grid/lit.js";
import {GridColumnBodyLitRenderer} from "@vaadin/grid/lit";
import {AppNotification} from "Frontend/utils/messages/show-notifications";
import {NumberFieldValueChangedEvent} from "@vaadin/number-field";
import {DialogOpenedChangedEvent} from "@vaadin/dialog";
import {dialogRenderer} from "@vaadin/dialog/lit.js";
import SalesReturn from "Frontend/generated/com/xor/holdall/data/model/salesreturn/SalesReturn";
import SalesReturnItem from "Frontend/generated/com/xor/holdall/data/model/salesreturn/SalesReturnItem";
import SalesReturnModel from "Frontend/generated/com/xor/holdall/data/model/salesreturn/SalesReturnModel";
import SalesReturnReason from "Frontend/generated/com/xor/holdall/data/model/salesreturn/SalesReturnReason";
import {CommonUIUtils} from "Frontend/utils/common-ui-utils";
import CustomerPaymentRefundModel
    from "Frontend/generated/com/xor/holdall/data/model/salesorder/payments/CustomerPaymentRefundModel";
import CustomerPaymentRefund
    from "Frontend/generated/com/xor/holdall/data/model/salesorder/payments/CustomerPaymentRefund";
import "@vaadin/icon";
import "@vaadin/icons";
import "@vaadin/text-field";
import "@vaadin/text-area";
import "@vaadin/number-field";
import "@vaadin/combo-box";
import "@vaadin/form-layout";
import {ComboBoxSelectedItemChangedEvent} from "@vaadin/combo-box";
import PaymentMethod from "Frontend/generated/com/xor/holdall/data/model/settings/PaymentMethod";

@customElement('sales-return-editor')
export class SalesReturnEditor extends View {
    @state()
    loadingData = false;

    @state()
    savingData = false;

    @property({
        reflect: true
    })
    orderId = -1;

    @state()
    order: SalesOrder | undefined = undefined;

    @state()
    editSalesReturn: SalesReturn | undefined = undefined;

    @state()
    availableReasons: SalesReturnReason[] = [];

    salesReturnItems: SalesReturnItem[] = [];

    @state()
    totalRefundAmount = 0;

    @state()
    private paymentMethod: PaymentMethod | null | undefined = undefined;

    @state()
    amountPaidToCustomer: number = -1;

    private binder = new Binder<SalesReturn, SalesReturnModel>(this, SalesReturnModel);
    private paymentRefundBinder = new Binder<CustomerPaymentRefund, CustomerPaymentRefundModel>(this, CustomerPaymentRefundModel);
    private paymentMethods: PaymentMethod[] = [];

    constructor() {
        super();

        this.paymentRefundBinder.addValidator({
            message: 'Please enter valid amount',
            validate: async (value) => {
                if (value && value.refundMode && value.refundMode.isCash) {
                    if (!value.cashPaidToCustomer || value.cashPaidToCustomer < this.totalRefundAmount) {
                        return [{property: this.paymentRefundBinder.model.cashPaidToCustomer}];
                    }
                }

                return [];
            }
        });
    }

    render() {
        if (this.loadingData) {
            return html`
                <div class="xorapp-page-loading-indicator"></div>`;
        }

        if (!this.order) {
            return '';
        }

        let cashSelected = this.paymentMethod && this.paymentMethod.isCash;
        let returnFromCustomer = this.amountPaidToCustomer - this.totalRefundAmount;
        returnFromCustomer = returnFromCustomer < 0 ? 0 : returnFromCustomer;

        return html`
            <div class="p-l border-b border-contrast-30">
                <h3 class="m-0">${this.editSalesReturn ? "Edit Sales Return" : "New Sales Return"}</h3>
            </div>
            <div class="p-l flex flex-col gap-s" style="max-height: 75vh;">
                <span class="font-size-l font-bold">Sales Order No: ${this.order.orderNo}</span>
                <span class="font-size-l font-bold">Customer: ${this.order.customer?.fullName}</span>
                <vaadin-scroller scroll-direction="vertical" class="border-contrast-30 border-t">
                    <div class="flex flex-col pb-l">
                        <vaadin-date-picker ${field(this.binder.model.orderDate)}
                                            label="Return Date"></vaadin-date-picker>
                        <vaadin-text-area ${field(this.binder.model.returnDetails)}
                                          label="Return Details (if any)"></vaadin-text-area>

                        <vaadin-grid .items="${this.salesReturnItems}" theme="row-stripes" all-rows-visible>
                            <vaadin-grid-column
                                    ${columnBodyRenderer(this.itemDescriptionRenderer)}
                                    header="Item & Description"
                                    resizable
                                    width="300px"
                            ></vaadin-grid-column>
                            <vaadin-grid-column
                                    path="soItem.quantityShipped"
                                    header="Quantity Shipped"
                                    auto-width
                                    resizable
                            ></vaadin-grid-column>
                            <vaadin-grid-column
                                    path="soItem.quantityReturned"
                                    header="Already Returned"
                                    auto-width
                                    resizable
                            ></vaadin-grid-column>
                            <vaadin-grid-column
                                    ${columnBodyRenderer(this.quantityToReturnRenderer)}
                                    header="Quantity To Return"
                                    auto-width
                                    resizable
                            ></vaadin-grid-column>
                        </vaadin-grid>

                        <vaadin-text-area ${field(this.binder.model.returnNotes)}
                                          label="Notes (if any)"></vaadin-text-area>
                        <vaadin-combo-box
                                class="w-full"
                                item-label-path="reason"
                                label="Select Refund Reason"
                                placeholder="Select Refund Reason"
                                clear-button-visible
                                .items="${this.availableReasons}"
                                ${field(this.binder.model.returnReason)}
                        "></vaadin-combo-box>

                        <div class="flex border-contrast-30 border p-m flex-col gap-m mt-m">
                            <div class="flex gap-m">
                                <span>Total Refund Amount: </span>
                                <span class="text-error font-size-l">${CommonUIUtils.formatToCurrencyStandard(this.totalRefundAmount)}</span>
                            </div>
                            <vaadin-combo-box
                                    class="w-full"
                                    label="Select Refund Payment Method"
                                    clear-button-visible
                                    item-label-path="paymentMethod"
                                    .items="${this.paymentMethods}"
                                    ${field(this.paymentRefundBinder.model.refundMode)}
                                    @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<PaymentMethod>) => {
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
                        </div>

                        <div class="flex justify-end gap-m mt-l">
                            <vaadin-button theme="primary" @click="${() => this.saveSalesReturn()}">Save</vaadin-button>
                            <vaadin-button theme="error" @click="${() => this.closeEditor()}">Cancel</vaadin-button>
                        </div>
                    </div>
                </vaadin-scroller>

            </div>

            <vaadin-dialog
                    aria-label="System maintenance notice"
                    .opened="${this.savingData}"
                    @opened-changed="${(event: DialogOpenedChangedEvent) => {
                        this.savingData = event.detail.value;
                    }}"
                    ${dialogRenderer(
                            () => html`
                                <div class="p-m flex flex-col">
                                    <span class="text-l">Please wait, processing your request...</span>
                                </div>
                            `,
                            []
                    )}
            ></vaadin-dialog>`;
    }

    private itemDescriptionRenderer: GridColumnBodyLitRenderer<SalesReturnItem> =
        (salesReturnItem) => {
            let featuredImage =
                salesReturnItem.product.featuredImage && salesReturnItem.product.featuredImage.mediaPath!.length > 0
                    ? 'app_uploads/media/' + salesReturnItem.product.featuredImage.mediaPath!.replace(/^.*[\\\/]/, '')
                    : '/images/no-image.png';

            return html`
                <div class="flex gap-m py-s whitespace-normal">
                    <vaadin-avatar theme="xlarge" img="${featuredImage}" name="${salesReturnItem.product.name}"
                                   alt="Product Image"></vaadin-avatar>
                    <div class="flex flex-col gap-s">
                        <span class="whitespace-normal"> ${salesReturnItem.product.name} </span>
                        <span class="text-s text-secondary"> ${salesReturnItem.product.sku} </span>
                        <span class="text-s text-secondary"> ${this.order?.orderNo} </span>
                    </div>
                </div>`;
        }

    private quantityToReturnRenderer: GridColumnBodyLitRenderer<SalesReturnItem> =
        (salesReturnItem) => {
            let maxReturnQuantity = (salesReturnItem.soItem.quantityShipped - salesReturnItem.soItem.quantityReturned);
            return html`
                <div class="flex flex-col gap-m py-s">
                    <vaadin-number-field class="w-full" placeholder="Item with no quantity will be ignored"
                                         .max="${maxReturnQuantity}"
                                         .value="${maxReturnQuantity}"
                                         @value-changed="${(evt: NumberFieldValueChangedEvent) => {
                                             salesReturnItem.quantity = +evt.detail.value;
                                             this.updateTotalRefundAmount();
                                         }}"
                    >
                        <div slot="suffix">${salesReturnItem.product.productUnit.unit}</div>
                    </vaadin-number-field>
                    <div class="flex flex-col items-end">
                        <span>Stock on hand:${salesReturnItem.product.availableStock}</span>
                        <span>${this.order?.warehouse?.name!}</span>
                    </div>
                </div>`;

        }

    async connectedCallback() {
        super.connectedCallback();
        this.classList.add("flex", "flex-1", "flex-col", "bg-base");
        this.availableReasons = await SalesReturnReasonEndpoint.list("");
        this.paymentMethods = await PaymentMethodEndpoint.getAllPaymentMethods();

        if (this.orderId > 0) {
            await this.loadOrder();
        }

        if (this.editSalesReturn) {
            this.loadEditItems();
        } else {
            await this.loadItems();
        }
    }

    closeEditor() {
        this.dispatchEvent(new Event(CommonUIUtils.ON_CLOSE_EVENT, {bubbles: true, cancelable: false}));
    }

    private async loadOrder() {
        if (this.orderId < 0) {
            return;
        }

        this.loadingData = true;
        this.order = await AdminSalesOrderEndpoint.get(this.orderId);
        console.warn(this.order);
        this.loadingData = false;
    }

    private async loadItems() {
        if (!this.order || !this.order.items) {
            return;
        }

        this.loadingData = true;

        let salesReturnItems: SalesReturnItem[] = [];
        for (let soItem of this.order.items!) {
            if (soItem) {
                let salesReturnItem: SalesReturnItem = {} as SalesReturnItem;
                salesReturnItem.soItem = soItem;
                salesReturnItem.quantity = 0;
                salesReturnItem.product = soItem.purchasedProduct;
                salesReturnItem.approvalStatus = ApprovalStatus.APPROVED;
                salesReturnItems.push(salesReturnItem);
            }
        }

        this.salesReturnItems = [...salesReturnItems];
        this.loadingData = false;
    }

    private loadEditItems() {

    }

    private async saveSalesReturn() {
        if (this.savingData) {
            return;
        }

        let valid = await this.binder.validate();
        if (valid.length > 2) {
            return;
        }

        let validPayment = await this.paymentRefundBinder.validate();
        if (validPayment.length > 0) {
            return;
        }

        let finalSalesReturnItems: SalesReturnItem[] = [];
        for (let salesReturnItem of this.salesReturnItems) {
            let maxReturnQuantity = (salesReturnItem.soItem.quantityShipped - salesReturnItem.soItem.quantityReturned);
            if (salesReturnItem.quantity > maxReturnQuantity) {
                AppNotification.showError("Please add valid quantity for " + (salesReturnItem.product.name + "(" + salesReturnItem.product.sku) + ")");
                return;
            }

            if (salesReturnItem.quantity > 0) {
                finalSalesReturnItems.push(salesReturnItem);
            }
        }

        if (!this.paymentMethod) {
            AppNotification.showError("Please select payment method");
            return;
        }


        this.savingData = true;
        let salesReturn = this.binder.value;
        salesReturn.approvalStatus = ApprovalStatus.APPROVED;
        salesReturn.forOrder = this.order;
        salesReturn.items = finalSalesReturnItems;
        salesReturn.totalReturnAmount = this.totalRefundAmount;

        let paymentDetails = this.paymentRefundBinder.value;
        let returnToCustomer = this.amountPaidToCustomer - this.totalRefundAmount;
        returnToCustomer = returnToCustomer < 0 ? 0 : returnToCustomer;

        paymentDetails.refundAmount = this.totalRefundAmount;
        paymentDetails.cashReturned = returnToCustomer;
        paymentDetails.approvalStatus = ApprovalStatus.APPROVED;

        console.warn(paymentDetails);

        let result = await AdminSalesReturnEndpoint.createNewSalesReturn(salesReturn, paymentDetails);
        if (result.result) {
            this.binder.clear();
            this.salesReturnItems = [];
            this.orderId = -1;
            this.order = undefined;
            AppNotification.showSuccess("Items successfully returned.")
            this.dispatchEvent(new Event(CommonUIUtils.ON_SAVED_EVENT, {bubbles: true, cancelable: false}));
        } else {
            AppNotification.showError(result.message!);
        }

        this.savingData = false;
    }

    private updateTotalRefundAmount() {
        let amountToRefund = 0;
        for (let salesReturnItem of this.salesReturnItems) {
            amountToRefund += (salesReturnItem.quantity * salesReturnItem.soItem.price!);
        }

        this.totalRefundAmount = amountToRefund;
    }
}
