import {customElement, property, state} from "lit/decorators.js";
import {View} from "Frontend/view";
import {html} from "lit";
import {
    AdminSalesOrderEndpoint,
    AdminSalesOrderRefundEndpoint,
    PaymentMethodEndpoint,
    SalesRefundReasonEndpoint,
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
import SalesOrderRefund from "Frontend/generated/com/xor/holdall/data/model/salesrefund/SalesOrderRefund";
import SalesRefundReason from "Frontend/generated/com/xor/holdall/data/model/salesrefund/SalesRefundReason";
import SalesOrderRefundItem from "Frontend/generated/com/xor/holdall/data/model/salesrefund/SalesOrderRefundItem";
import SalesOrderRefundModel from "Frontend/generated/com/xor/holdall/data/model/salesrefund/SalesOrderRefundModel";
import PaymentMethod from "Frontend/generated/com/xor/holdall/data/model/settings/PaymentMethod";
import {translate} from "lit-translate";

@customElement('sales-refund-editor')
export class SalesRefundEditor extends View {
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
    editSalesOrderRefund: SalesOrderRefund | undefined = undefined;

    @state()
    availableReasons: SalesRefundReason[] = [];

    salesOrderRefundItem: SalesOrderRefundItem[] = [];

    @state()
    totalRefundAmount = 0;

    @state()
    private paymentMethod: PaymentMethod | null | undefined = undefined;

    @state()
    amountPaidToCustomer: number = -1;

    private binder = new Binder<SalesOrderRefund, SalesOrderRefundModel>(this, SalesOrderRefundModel);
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
                <h3 class="m-0">${this.editSalesOrderRefund ? translate("salesRefundEditor.edit-sales-refund") : translate("salesRefundEditor.new-sales-refund")}</h3>
            </div>
            <div class="p-l flex flex-col gap-s" style="max-height: 75vh;">
                <span class="font-size-l font-bold">${translate("salesRefundEditor.sales-order-no")} ${this.order.orderNo}</span>
                <span class="font-size-l font-bold">${translate("salesRefundEditor.customer")} ${this.order.customer?.fullName}</span>
                <vaadin-scroller scroll-direction="vertical" class="border-contrast-30 border-t">
                    <div class="flex flex-col pb-l">
                        <vaadin-date-picker ${field(this.binder.model.orderDate)}
                                            label=${translate("salesRefundEditor.refund-date")}></vaadin-date-picker>
                        <vaadin-text-area ${field(this.binder.model.refundDetails)}
                                          label="Refund Details (if any)"></vaadin-text-area>

                        <vaadin-grid .items="${this.salesOrderRefundItem}" theme="row-stripes" all-rows-visible>
                            <vaadin-grid-column
                                    ${columnBodyRenderer(this.itemDescriptionRenderer)}
                                    header=${translate("salesRefundEditor.item-description")}
                                    resizable
                                    width="300px"
                            ></vaadin-grid-column>
                            <vaadin-grid-column
                                    ${columnBodyRenderer(this.shippedPackagedQuantityRenderer)}
                                    header=${translate("salesRefundEditor.quantity-shipped")}
                                    auto-width
                                    resizable
                            ></vaadin-grid-column>
                            <vaadin-grid-column
                                    path="soItem.quantityRefunded"
                                    header=${translate("salesRefundEditor.already-refunded")}
                                    auto-width
                                    resizable
                            ></vaadin-grid-column>
                            <vaadin-grid-column
                                    ${columnBodyRenderer(this.quantityCanRefundRenderer)}
                                    header=${translate("salesRefundEditor.can-refund")}
                                    auto-width
                                    resizable
                            ></vaadin-grid-column>
                            <vaadin-grid-column
                                    ${columnBodyRenderer(this.quantityToReturnRenderer)}
                                    header=${translate("salesRefundEditor.quantity-to-refund")}
                                    auto-width
                                    resizable
                            ></vaadin-grid-column>
                        </vaadin-grid>

                        <vaadin-text-area ${field(this.binder.model.refundNotes)}
                                          label=${translate("salesRefundEditor.note-if-any")}></vaadin-text-area>
                        <vaadin-combo-box
                                class="w-full"
                                item-label-path="reason"
                                label=${translate("salesRefundEditor.select-refund-reason")}
                                placeholder=${translate("salesRefundEditor.select-refund-reason")}
                                clear-button-visible
                                .items="${this.availableReasons}"
                                ${field(this.binder.model.refundReason)}
                        "></vaadin-combo-box>

                        <div class="flex border-contrast-30 border p-m flex-col gap-m mt-m">
                            <div class="flex gap-m">
                                <span>${translate("salesRefundEditor.total-refund-amount")} </span>
                                <span class="text-error font-size-l">${CommonUIUtils.formatToCurrencyStandard(this.totalRefundAmount)}</span>
                            </div>
                            <vaadin-combo-box
                                    class="w-full"
                                    label=${translate("salesRefundEditor.select-refund-payment")}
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
                                                 placeholder=${translate("salesRefundEditor.amount-paid")}>
                                <div slot="prefix">${translate("salesRefundEditor.paid-to-customer")}</div>
                                <div slot="suffix">${CommonUIUtils.getCurrencySymbol()}</div>
                            </vaadin-number-field>

                            <span class="${cashSelected ? '' : 'hidden'} border border-dashed border-contrast-30 p-s">
                                ${translate("salesRefundEditor.take-from-customer")} ${CommonUIUtils.formatToCurrency(returnFromCustomer, 2, "standard")}
                        </div>

                        <div class="flex justify-end gap-m mt-l">
                            <vaadin-button theme="primary" @click="${() => this.saveSalesOrderRefund()}">${translate("global.save")}
                            </vaadin-button>
                            <vaadin-button theme="error" @click="${() => this.closeEditor()}">${translate("global.cancel")}</vaadin-button>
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
                                    <span class="text-l">${translate("salesRefundEditor.please-wait")}</span>
                                </div>
                            `,
                            []
                    )}
            ></vaadin-dialog>`;
    }

    private itemDescriptionRenderer: GridColumnBodyLitRenderer<SalesOrderRefundItem> =
        (salesOrderRefundItem) => {
            let featuredImage =
                salesOrderRefundItem.product.featuredImage && salesOrderRefundItem.product.featuredImage.mediaPath!.length > 0
                    ? 'app_uploads/media/' + salesOrderRefundItem.product.featuredImage.mediaPath!.replace(/^.*[\\\/]/, '')
                    : '/images/no-image.png';

            return html`
                <div class="flex gap-m py-s whitespace-normal">
                    <vaadin-avatar theme="xlarge" img="${featuredImage}" name="${salesOrderRefundItem.product.name}"
                                   alt="Product Image"></vaadin-avatar>
                    <div class="flex flex-col gap-s">
                        <span class="whitespace-normal"> ${salesOrderRefundItem.product.name} </span>
                        <span class="text-s text-secondary"> ${salesOrderRefundItem.product.sku} </span>
                        <span class="text-s text-secondary"> ${this.order?.orderNo} </span>
                    </div>
                </div>`;
        }

    private shippedPackagedQuantityRenderer: GridColumnBodyLitRenderer<SalesOrderRefundItem> =
        (salesOrderRefundItem) => {
            return html`
                <span class="whitespace-normal"> ${salesOrderRefundItem.soItem.quantityShipped + salesOrderRefundItem.soItem.quantityPackaged} </span>`;
        }

    private quantityCanRefundRenderer: GridColumnBodyLitRenderer<SalesOrderRefundItem> =
        (salesOrderRefundItem) => {
            let maxRefundQuantity = salesOrderRefundItem.soItem.quantity - (salesOrderRefundItem.soItem.quantityShipped +
                salesOrderRefundItem.soItem.quantityPackaged + salesOrderRefundItem.soItem.quantityReturned + salesOrderRefundItem.soItem.quantityRefunded);
            return html`
                <span class="whitespace-normal"> ${maxRefundQuantity} </span>`;
        }


    private quantityToReturnRenderer: GridColumnBodyLitRenderer<SalesOrderRefundItem> =
        (salesRefundItem) => {
            let maxRefundQuantity = salesRefundItem.soItem.quantity - (salesRefundItem.soItem.quantityShipped +
                salesRefundItem.soItem.quantityPackaged + salesRefundItem.soItem.quantityReturned + salesRefundItem.soItem.quantityRefunded);
            return html`
                <div class="flex flex-col gap-m py-s">
                    ${maxRefundQuantity <= 0 ? html`<span>Item can not be refunded now, please create return if it is shipped</span>` : html`
                        <vaadin-number-field class="w-full" placeholder="Item with no quantity will be ignored"
                                             .max="${maxRefundQuantity}"
                                             .value="${0}"
                                             @value-changed="${(evt: NumberFieldValueChangedEvent) => {
                                                 salesRefundItem.quantity = +evt.detail.value;
                                                 this.updateTotalRefundAmount();
                                             }}"
                        >
                            <div slot="suffix">${salesRefundItem.product.productUnit.unit}</div>
                        </vaadin-number-field>`}
                    <div class="flex flex-col items-end">
                        <span>${this.order?.warehouse?.name!}</span>
                    </div>
                </div>`;

        }

    async connectedCallback() {
        super.connectedCallback();
        this.classList.add("flex", "flex-1", "flex-col", "bg-base");
        this.availableReasons = await SalesRefundReasonEndpoint.list("");
        this.paymentMethods = await PaymentMethodEndpoint.getAllPaymentMethods();

        if (this.orderId > 0) {
            await this.loadOrder();
        }

        if (this.editSalesOrderRefund) {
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
        this.loadingData = false;
    }

    private async loadItems() {
        if (!this.order || !this.order.items) {
            return;
        }

        this.loadingData = true;

        let salesOrderRefundItems: SalesOrderRefundItem[] = [];
        for (let soItem of this.order.items!) {
            if (soItem) {
                let salesOrderRefundItem: SalesOrderRefundItem = {} as SalesOrderRefundItem;
                salesOrderRefundItem.soItem = soItem;
                salesOrderRefundItem.quantity = 0;
                salesOrderRefundItem.product = soItem.purchasedProduct;
                salesOrderRefundItem.approvalStatus = ApprovalStatus.APPROVED;
                salesOrderRefundItems.push(salesOrderRefundItem);
            }
        }

        this.salesOrderRefundItem = [...salesOrderRefundItems];
        this.loadingData = false;
    }

    private loadEditItems() {

    }

    private async saveSalesOrderRefund() {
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

        let salesOrderRefund = this.binder.value;
        let finalSalesOrderRefundItem: SalesOrderRefundItem[] = [];
        for (let salesRefundItem of this.salesOrderRefundItem) {
            let maxReturnQuantity = salesRefundItem.soItem.quantity - (salesRefundItem.soItem.quantityShipped +
                salesRefundItem.soItem.quantityPackaged + salesRefundItem.soItem.quantityReturned + salesRefundItem.soItem.quantityRefunded);
            if (salesRefundItem.quantity > maxReturnQuantity) {
                AppNotification.showError("Please add valid quantity for " + (salesRefundItem.product.name + "(" + salesRefundItem.product.sku) + ")");
                return;
            }

            if (salesRefundItem.quantity > 0) {
                salesRefundItem.refundReason = salesOrderRefund.refundReason;
                finalSalesOrderRefundItem.push(salesRefundItem);
            }
        }

        if (!this.paymentMethod) {
            AppNotification.showError("Please select payment method");
            return;
        }


        this.savingData = true;
        salesOrderRefund.approvalStatus = ApprovalStatus.APPROVED;
        salesOrderRefund.forOrder = this.order;
        salesOrderRefund.items = finalSalesOrderRefundItem;
        salesOrderRefund.totalRefundAmount = this.totalRefundAmount;

        let paymentDetails = this.paymentRefundBinder.value;
        let returnToCustomer = this.amountPaidToCustomer - this.totalRefundAmount;
        returnToCustomer = returnToCustomer < 0 ? 0 : returnToCustomer;

        paymentDetails.refundAmount = this.totalRefundAmount;
        paymentDetails.cashReturned = returnToCustomer;
        paymentDetails.approvalStatus = ApprovalStatus.APPROVED;

        let result = await AdminSalesOrderRefundEndpoint.createNewSalesRefund(salesOrderRefund, paymentDetails);
        this.savingData = false;
        if (result.result) {
            AppNotification.showSuccess("Items successfully refunded.")
            this.dispatchEvent(new Event(CommonUIUtils.ON_SAVED_EVENT, {bubbles: true, cancelable: false}));
            // this.binder.clear();
            this.salesOrderRefundItem = [];
            this.orderId = -1;
            this.order = undefined;
        } else {
            AppNotification.showError(result.message!);
        }
    }

    private updateTotalRefundAmount() {
        let amountToRefund = 0;
        for (let salesOrderRefundItem of this.salesOrderRefundItem) {
            amountToRefund += (salesOrderRefundItem.quantity * salesOrderRefundItem.soItem.price!);
        }

        this.totalRefundAmount = amountToRefund;
    }
}
