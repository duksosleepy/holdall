import {Binder, field} from '@hilla/form';
import '@vaadin/avatar';
import '@vaadin/tabs';
import '@vaadin/vaadin-tabs/vaadin-tab';
import '@vaadin/grid';
import type {GridItemModel} from '@vaadin/grid';
import {format} from 'date-fns';
import {showNotification} from 'Frontend/../target/flow-frontend/a-notification';
import DispatchCarrier from 'Frontend/generated/com/xor/holdall/data/model/carrier/DispatchCarrier';
import LogEntry from 'Frontend/generated/com/xor/holdall/data/model/LogEntry';
import SalesOrder from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrder';
import SalesOrderBackorderStatus from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrderBackorderStatus';
import SalesOrderItem from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrderItem';
import SalesOrderRefundStatus from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrderRefundStatus';
import SalesOrderStatus from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrderStatus';
import SOShippingDetails from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SOShippingDetails';
import SOShippingDetailsModel from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SOShippingDetailsModel';
import {AdminSalesOrderEndpoint} from 'Frontend/generated/endpoints';
import {appStore} from 'Frontend/stores/app-store';
import {CommonUIUtils} from 'Frontend/utils/common-ui-utils';
import {DateFormatter} from 'Frontend/utils/date-formatter';
import {AppNotification} from 'Frontend/utils/messages/show-notifications';
import {View} from 'Frontend/view';
import {html, render} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import {guard} from 'lit/directives/guard.js';
import SalesReturn from 'Frontend/generated/com/xor/holdall/data/model/salesorder/exchange/SalesReturn';
import {DialogOpenedChangedEvent} from '@vaadin/dialog';
import {dialogFooterRenderer, dialogRenderer} from '@vaadin/dialog/lit.js';
import {Router} from '@vaadin/router';
import {OrderUtils} from "Frontend/utils/order-utils";

@customElement('sales-order-view-component')
export class SingleSalesOrderViewComponent extends View {
    @state()
    showOrderNo: boolean = true;

    @state()
    showActionButtons: boolean = true;

    @state()
    componentTopGap: string = '253px';

    @state()
    order: SalesOrder = {} as SalesOrder;

    @state()
    salesReturn: SalesReturn | undefined = undefined;

    @state()
    isAdmin: boolean = false;

    @state()
    showShippingDetails: boolean = false;

    @state()
    showReadyForDispatchConfirmation: boolean = false;

    private shippingDetailsBinder = new Binder<SOShippingDetails, SOShippingDetailsModel>(this, SOShippingDetailsModel);

    @state()
    savingShippingDetails: boolean = false;

    @state()
    showRefund: boolean = false;

    @state()
    showCompleteRefund: boolean = false;

    @state()
    refundItems: SalesOrderItem[] = [];

    @state()
    refundAmount = 0;

    @state()
    dispatchCarriers: DispatchCarrier[] = [];

    refundReason = '';
    refundResonItems: string[] = ['Stock Damaged', 'Physical stock not available'];

    @state()
    processingRefund = false;

    @state()
    isRefundAccess: boolean = false;

    @state()
    showCancelProcessingConfirmDialog: boolean = false;

    render() {
        if (!this.order || !this.order.customer) {
            return;
        }

        console.log(this.order);
        console.log(this.salesReturn);

        return html`
            <div class="flex gap-xs flex-1">
                <div class="shadow-xs bg-base overflow-auto flex-1"
                     style="height: calc(100vh - ${this.componentTopGap});">
                    ${this.showOrderNo
                            ? html`
                                <div class="flex flex-1 p-l border-b border-contrast-30">
                                    <div class="flex-1 flex flex-col">
                                        <div>
                    <span
                            class="mt-xs mb-xs"
                            theme="${CommonUIUtils.getThemeByStatus('badge', this.order.orderStatus)}"
                    >
                      ${this.order.orderStatus}
                    </span>
                                            ${this.order.isExchangeOrder
                                                    ? html`<span class="mt-xs mb-xs ml-xs"
                                                                 theme="badge contrast primary"> EXCHANGE ORDER </span>`
                                                    : html``}
                                            ${this.order.refundStatus !== SalesOrderRefundStatus.NO_REFUND
                                                    ? html`<span
                                                            class="mt-xs mb-xs ml-xs"
                                                            theme="${CommonUIUtils.getThemeByRefundStatus('badge', this.order.refundStatus)}"
                                                    >
                          ${this.order.refundStatus}
                        </span>`
                                                    : ''}
                                            ${this.order.backorderStatus !== SalesOrderBackorderStatus.IN_STOCK_ORDER
                                                    ? html`<span class="mt-xs mb-xs"
                                                                 theme="badge"> ${this.order.backorderStatus} </span>`
                                                    : ''}
                                        </div>
                                        <h3 class="m-0 font-normal mb-xs">Order #${this.order.orderNo}</h3>
                                        <h4 class="font-normal">
                                            <span class="text-secondary">Payment Id: </span>${this.order.paymentInfo.razorPayPaymentId}
                                        </h4>
                                    </div>
                                    <div class="flex flex-col">
                                        <div>
                                            <div class="flex flex-col">
                                                <span class="text-primary font-bold">Order Date:</span>
                                                <span>
                        ${DateFormatter.formatDateFromStr(this.order.creationDate!) +
                        ' @ ' +
                        DateFormatter.formatTimeFromStr(this.order.creationDate!)}
                      </span>
                                            </div>
                                        </div>
                                        ${this.order.orderStatus === SalesOrderStatus.SHIPPED
                                                ? html`
                                                    <div>
                                                        <div class="flex flex-col">
                                                            <span class="text-primary font-bold">Shipping Details:</span>
                                                            <div>
                                                                <span>${this.order.shippingDetails.carrier?.name} - </span>
                                                                <span>${this.order.shippingDetails.trackingNo}</span>
                                                            </div>
                                                            <span
                                                            >${DateFormatter.formatDateFromStr(this.order.shippingDetails.shipmentDate!) +
                                                            ' @ ' +
                                                            DateFormatter.formatTimeFromStr(this.order.shippingDetails.shipmentDate!)}</span
                                                            >

                                                            ${this.isRefundAccess
                                                                    ? html`<span
                                                                            class="text-s text-primary cursor-pointer"
                                                                            @click=${() => this.editShippingDetails()}
                                                                    >Edit Details</span
                                                                    >`
                                                                    : html``}
                                                        </div>
                                                    </div> `
                                                : this.order.refundStatus !== SalesOrderRefundStatus.COMPLETE_REFUND &&
                                                (this.order.orderStatus == SalesOrderStatus.PROCESSING ||
                                                        this.order.orderStatus == SalesOrderStatus.READY_FOR_DISPATCH) &&
                                                appStore.isBackendUser
                                                        ? this.isRefundAccess
                                                                ? this.order.orderStatus == SalesOrderStatus.READY_FOR_DISPATCH
                                                                        ? html`
                                                                            <vaadin-button theme="primary"
                                                                                           @click=${() => this.initShippingDetails()}
                                                                            >Add Shipping Details
                                                                            </vaadin-button
                                                                            >`
                                                                        : html`
                                                                            <vaadin-button
                                                                                    @click=${() => this.initMarkAsreadyForDispatch()}
                                                                                    theme="success"
                                                                            >Ready for Dispatch
                                                                            </vaadin-button
                                                                            >`
                                                                : html``
                                                        : ''}
                                    </div>
                                </div>`
                            : this.order.orderStatus === SalesOrderStatus.SHIPPED ||
                            this.order.orderStatus === SalesOrderStatus.DELIVERED
                                    ? html`
                                        <div class="flex flex-1 p-l border-b border-contrast-30">
                                            <div class="flex flex-col">
                                                <div>
                                                    <div class="flex flex-col">
                                                        <span class="text-primary font-bold">Shipping Details:</span>
                                                        <div>
                                                            <span>${this.order.shippingDetails.carrier?.name} - </span>
                                                            <span>${this.order.shippingDetails.trackingNo}</span>
                                                        </div>
                                                        <span
                                                        >${DateFormatter.formatDateFromStr(this.order.shippingDetails.shipmentDate!) +
                                                        ' @ ' +
                                                        DateFormatter.formatTimeFromStr(this.order.shippingDetails.shipmentDate!)}</span
                                                        >

                                                        ${this.isRefundAccess
                                                                ? html`<span
                                                                        class="text-s text-primary cursor-pointer"
                                                                        @click=${() => this.editShippingDetails()}
                                                                >Edit Details</span
                                                                >`
                                                                : html``}
                                                    </div>
                                                </div>
                                            </div>
                                        </div>`
                                    : this.showActionButtons && this.isRefundAccess
                                            ? this.order.orderStatus == SalesOrderStatus.READY_FOR_DISPATCH
                                                    ? html`
                                                        <vaadin-button theme="primary"
                                                                       @click=${() => this.initShippingDetails()}
                                                        >Add Shipping Details
                                                        </vaadin-button
                                                        >`
                                                    : this.order.orderStatus == SalesOrderStatus.PROCESSING
                                                            ? html`
                                                                <vaadin-button
                                                                        @click=${() => this.initMarkAsreadyForDispatch()}
                                                                        theme="success"
                                                                >Ready for Dispatch
                                                                </vaadin-button
                                                                >`
                                                            : html``
                                            : html``}

                    <div class="flex flex-row p-l items-start">
                        <div class="flex flex-col flex-1">
                            <span class="text-primary font-bold">Customer:</span>
                            <a href="secured/customer-details-view/${this.order.customer?.id}"
                            ><span>${this.order.customer?.firstName + ' ' + this.order.customer?.lastName}</span></a
                            >
                            <span>${this.order.customer?.username}</span>
                            <span>${this.order.customer?.mobileNo}</span>
                        </div>
                        <div class="px-m flex-1 ">
                            <div class="flex flex-col">
                                <span class="text-primary font-bold">Bill To:</span>
                                <span>${CommonUIUtils.parsePostalAddressInString(this.order.billingAddress!)}</span>
                            </div>
                        </div>
                        <div class="px-m flex-1 ">
                            <div class="flex flex-col">
                                <span class="text-primary font-bold">Ship To:</span>
                                <span>${CommonUIUtils.parsePostalAddressInString(this.order.shippingAddress!)}</span>
                            </div>
                        </div>
                    </div>
                    <div>
                        ${this.showRefund
                                ? html`
                                    <vaadin-grid .items="${this.order.items}" all-rows-visible>
                                        <vaadin-grid-column
                                                header="Product"
                                                .renderer="${this.productRenderer}"
                                                flex-grow="1"
                                                auto-width
                                        ></vaadin-grid-column>
                                        <vaadin-grid-column
                                                header="Quantity"
                                                .renderer="${this.refundQuantityRenderer}"
                                                flex-grow="0"
                                                auto-width
                                        ></vaadin-grid-column>
                                        <vaadin-grid-column
                                                header="Price"
                                                .renderer="${this.priceRenderer}"
                                                flex-grow="0"
                                                auto-width
                                        ></vaadin-grid-column>
                                        <vaadin-grid-column
                                                header="Tax"
                                                .renderer="${this.taxRenderer}"
                                                flex-grow="0"
                                                auto-width
                                        ></vaadin-grid-column>
                                        <vaadin-grid-column
                                                header="Total"
                                                .renderer="${this.totalRenderer}"
                                                flex-grow="0"
                                                auto-width
                                        ></vaadin-grid-column>
                                    </vaadin-grid>`
                                : html`
                                    <vaadin-grid .items="${this.order.items}" all-rows-visible>
                                        <vaadin-grid-column
                                                header="Product"
                                                .renderer="${this.productRenderer}"
                                                flex-grow="1"
                                                auto-width
                                        ></vaadin-grid-column>
                                        <vaadin-grid-column
                                                header="Quantity"
                                                .renderer="${this.quantityRenderer}"
                                                flex-grow="0"
                                                auto-width
                                        ></vaadin-grid-column>
                                        <vaadin-grid-column
                                                header="Price"
                                                .renderer="${this.priceRenderer}"
                                                flex-grow="0"
                                                auto-width
                                        ></vaadin-grid-column>
                                        <vaadin-grid-column
                                                header="Tax"
                                                .renderer="${this.taxRenderer}"
                                                flex-grow="0"
                                                auto-width
                                        ></vaadin-grid-column>
                                        <vaadin-grid-column
                                                header="Total"
                                                .renderer="${this.totalRenderer}"
                                                flex-grow="0"
                                                auto-width
                                        ></vaadin-grid-column>
                                    </vaadin-grid>`}
                    </div>

                    ${this.showCompleteRefund
                            ? html`
                                <div class="flex flex justify-end p-l border-b border-contrast-30">
                                    <div class="flex flex-col text-right gap-s">
                                        <span>Amount already refunded:</span>
                                        <span>Total available to refund:</span>
                                        <span>Refund amount:</span>
                                        <span>Reason for refund:</span>
                                    </div>
                                    <div class="flex flex-col text-right ml-xl pl-xl font-bold gap-s">
                                        <span>₹${this.order.refundedAmount}</span>
                                        <span
                                        >${CommonUIUtils.formatToCurrency(
                                                (this.order.totalAmount ? this.order.totalAmount : 0) -
                                                (this.order.refundedAmount ? this.order.refundedAmount : 0),
                                                2
                                        )}</span
                                        >
                                        <span>₹${this.order.totalAmount}</span>
                                        <vaadin-combo-box
                                                placeholder="Select reason"
                                                .items="${this.refundResonItems}"
                                                @value-changed=${(evt: CustomEvent) => (this.refundReason = evt.detail.value)}
                                        ></vaadin-combo-box>
                                    </div>
                                </div>
                                <div class="flex flex justify-end p-l border-b border-contrast-30">
                                    <div class="flex-1">
                                        <vaadin-button theme="primary error" @click=${() => this.cancelCompleteRefund()}
                                        >Cancel
                                        </vaadin-button
                                        >
                                    </div>
                                    <div class="flex flex-col text-right ml-xl pl-xl font-bold">
                                        <vaadin-button theme="primary success"
                                                       @click=${() => this.initiateCompleteRefund()}
                                        >Initiate refund
                                        </vaadin-button
                                        >
                                    </div>
                                </div> `
                            : this.showRefund
                                    ? html`
                                        <div class="flex flex justify-end p-l border-b border-contrast-30">
                                            <div class="flex flex-col text-right gap-s">
                                                <span>Amount already refunded:</span>
                                                <span>Total available to refund:</span>
                                                <span>Refund amount:</span>
                                                <span>Reason for refund:</span>
                                            </div>
                                            <div class="flex flex-col text-right ml-xl pl-xl font-bold gap-s">
                                                <span>₹${this.order.refundedAmount}</span>
                                                <span>${CommonUIUtils.formatToCurrency(this.caculateTotalAvailableToRefund())}</span>
                                                <span>₹${this.refundAmount}</span>
                                                <vaadin-combo-box
                                                        placeholder="Select reason"
                                                        .items="${this.refundResonItems}"
                                                        @value-changed=${(evt: CustomEvent) => (this.refundReason = evt.detail.value)}
                                                ></vaadin-combo-box>
                                            </div>
                                        </div>
                                        <div class="flex flex justify-end p-l border-b border-contrast-30">
                                            <div class="flex-1">
                                                <vaadin-button theme="primary error"
                                                               @click=${() => this.cancelRefund()}>Cancel
                                                </vaadin-button>
                                            </div>
                                            <div class="flex flex-col text-right ml-xl pl-xl font-bold">
                                                <vaadin-button theme="primary success"
                                                               @click=${() => this.initiateRefund()}
                                                >Initiate refund
                                                </vaadin-button
                                                >
                                            </div>
                                        </div>`
                                    : html`
                                        <div class="flex flex justify-end p-l border-b border-contrast-30">
                                            <div class="flex flex-col text-right">
                                                <span>Order Subtotal:</span>
                                                <span>Shipping:</span>
                                                <span>Tax:</span>
                                                <span>Order Total:</span>
                                            </div>
                                            <div class="flex flex-col text-right ml-xl pl-xl font-bold">
                                                <span>₹${CommonUIUtils.roundUpTwoDecimals(this.order.orderSubTotal! - this.order.totalDiscount!)}</span>
                                                <span>₹${this.order.totalShpping}</span>
                                                <span>₹${CommonUIUtils.roundUpTwoDecimals(this.order.totalTax!)} </span>
                                                <span>₹${CommonUIUtils.roundUpTwoDecimals(this.order.totalAmount!)}</span>
                                            </div>
                                        </div>
                                        <div class="flex flex justify-end p-l border-b border-contrast-30">
                                            <div class="flex flex-col text-right">
                                                ${this.order.isExchangeOrder ? html`<span>Credits Applied:</span>` : ""}
                                                <span>${this.order.orderStatus === SalesOrderStatus.PENDING_PAYMNET ? "Amount to pay:" : "Paid:"}</span>
                                                <!--<span>Payment Id:</span>-->
                                            </div>
                                            <div class="flex flex-col text-right ml-xl pl-xl font-bold">
                                                ${this.order.isExchangeOrder ? html`<span
                                                        class="text-error">₹${OrderUtils.calculateCreditsApplied(this.order, this.salesReturn!)}</span>` : ""}
                                                <span>₹${this.order.isExchangeOrder ? OrderUtils.calculateAmountToPay(this.order, this.salesReturn!) : CommonUIUtils.roundUpTwoDecimals(this.order.totalAmount!)}</span>
                                                    <!--<span>${this.order.paymentInfo ? this.order.paymentInfo.razorPayPaymentId : '-'}
                                                    </span>-->
                                            </div>
                                        </div>

                                        ${this.order.refundedAmount! > 0
                                                ? html`
                                                    <div class="flex flex justify-end p-l border-b border-contrast-30">
                                                        <div class="flex flex-col text-right">
                                                            <span class="text-error">Refunded Amount:</span>
                                                            <span>Net Payment:</span>
                                                        </div>
                                                        <div class="flex flex-col text-right ml-xl pl-xl font-bold">
                                                            <span class="text-error">₹${CommonUIUtils.roundUpTwoDecimals(this.order.refundedAmount!)}</span>
                                                            <span
                                                            >₹${CommonUIUtils.roundUpTwoDecimals(
                                                                    this.order.totalAmount! - this.order.refundedAmount!
                                                            )}</span
                                                            >
                                                        </div>
                                                    </div>`
                                                : html``}
                                        ${this.isRefundAccess
                                                ? html`
                                                    <div class="p-l">
                                                        <div class="flex-1 flex gap-l">
                                                            ${(this.order.orderStatus === SalesOrderStatus.PROCESSING ||
                                                                    this.order.orderStatus === SalesOrderStatus.ON_HOLD) &&
                                                            this.order.refundStatus !== SalesOrderRefundStatus.COMPLETE_REFUND
                                                                    ? html`
                                                                        <vaadin-button theme=""
                                                                                       @click=${() => (this.showRefund = true)}
                                                                        >Partial Refund
                                                                        </vaadin-button
                                                                        >
                                                                        <vaadin-button theme="error"
                                                                                       @click=${() => (this.showCompleteRefund = true)}
                                                                        >Complete Refund
                                                                        </vaadin-button
                                                                        >`
                                                                    : this.order.orderStatus === SalesOrderStatus.SHIPPED ||
                                                                    this.order.orderStatus === SalesOrderStatus.DELIVERED
                                                                            ? html`<span theme="badge">Order is not editable anymore</span>`
                                                                            : html``}
                                                        </div>
                                                    </div>`
                                                : html``} `}
                </div>

                <div
                        class="sidebar shadow-xs flex flex-col bg-base overflow-auto"
                        style="height: calc(100vh - ${this.componentTopGap}); width: 30%"
                >
                    ${this.order.orderStatus === SalesOrderStatus.PENDING_PAYMNET
                            ? html`
                                <div class="flex flex-col p-m pb-0">
                                    <vaadin-button theme="" @click=${() => this.sendPaymentLinkToCustomer()}
                                    >Email payment link to customer
                                    </vaadin-button
                                    >
                                    <vaadin-button theme="" @click=${() => this.openPaymentLink()}>Open payment link
                                    </vaadin-button>
                                    <vaadin-button theme="" @click=${() => this.copyPaymentLinkToClipboard()}
                                    >Copy payment link
                                    </vaadin-button
                                    >
                                    ${this.isRefundAccess
                                            ? html`
                                                <vaadin-button theme="error"
                                                               @click=${() => (this.showCancelProcessingConfirmDialog = true)}
                                                >Cancel Order
                                                </vaadin-button
                                                >`
                                            : html``}
                                </div>`
                            : html``}
                    ${this.showActionButtons &&
                    (this.order.orderStatus == SalesOrderStatus.PROCESSING ||
                            this.order.orderStatus == SalesOrderStatus.READY_FOR_DISPATCH ||
                            this.order.orderStatus == SalesOrderStatus.SHIPPED ||
                            this.order.orderStatus == SalesOrderStatus.DELIVERED)
                            ? html`
                                <div class="flex flex-col p-m pb-0">
                                    <vaadin-button theme="secondary contrast" @click=${() => OrderUtils.printPackagingSlip(this.order)}
                                    >Print Packaging Slip
                                    </vaadin-button
                                    >

                                    ${this.order.orderStatus == SalesOrderStatus.SHIPPED ||
                                    this.order.orderStatus == SalesOrderStatus.DELIVERED
                                            ? html`
                                                <vaadin-button theme="secondary contrast"
                                                               @click=${() => this.printInvoice()}
                                                >Print Invoice
                                                </vaadin-button
                                                >
                                                <vaadin-button
                                                        @click=${() => Router.go('/secured/new-exchage-order-view/' + this.order.id)}
                                                >Create Exchange
                                                </vaadin-button
                                                >`
                                            : html``}
                                </div>`
                            : html``}

                    <div class="p-m">
                        <h3>Order Notes</h3>
                    </div>
                    ${this.order.logEntries && this.order.logEntries.length > 0
                            ? html`
                                <vaadin-grid .items="${this.order.logEntries}" theme="no-row-borders no-border">
                                    <vaadin-grid-column .renderer="${this.orderNoteRenderer}"
                                                        width="100%"></vaadin-grid-column>
                                </vaadin-grid>`
                            : html`
                                <div class="flex flex-col bg-contrast-10 rounded-m p-m">
                                    <div class="whitespace-normal mb-s"></div>
                                    <span class="text-secondary"> No entries </span>
                                </div>`}
                </div>
            </div>

            ${this.dispatchCarriers && this.dispatchCarriers.length > 0
                    ? html`
                        <vaadin-dialog
                                aria-label="Shipping Details"
                                .opened="${this.showShippingDetails}"
                                @opened-changed="${(e: CustomEvent) => {
                                    this.showShippingDetails = e.detail.value;
                                    if (!this.showShippingDetails) {
                                        this.shippingDetailsBinder.clear();
                                    }
                                }}"
                                .renderer="${guard([], () => (root: HTMLElement) => {
                                    render(
                                            html`
                                                <vaadin-vertical-layout
                                                        style="align-items: stretch; width: 18rem; max-width: 100%;">
                                                    <h2 style="margin-top: 0;">Dispatch Details</h2>
                                                    <vaadin-combo-box
                                                            label="Carrier Name"
                                                            .items="${this.dispatchCarriers}"
                                                            .itemIdPath=${'id'}
                                                            .itemLabelPath=${'name'}
                                                            ${field(this.shippingDetailsBinder.model.carrier)}
                                                    ></vaadin-combo-box>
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
                                                    <vaadin-text-field
                                                            label="Notes"
                                                            ${field(this.shippingDetailsBinder.model.notes)}
                                                    ></vaadin-text-field>
                                                    <vaadin-horizontal-layout
                                                            theme="spacing"
                                                            style="justify-content: flex-end; margin-top: var(--lumo-space-m);"
                                                    >
                                                        <vaadin-button
                                                                @click="${() => (this.showShippingDetails = false)}">
                                                            Cancel
                                                        </vaadin-button>
                                                        <vaadin-button theme="primary"
                                                                       @click="${() => this.saveShippingDetails()}">
                                                            Save
                                                        </vaadin-button>
                                                    </vaadin-horizontal-layout>
                                                </vaadin-vertical-layout>
                                            `,
                                            root
                                    );
                                })}"
                        ></vaadin-dialog>`
                    : html``}

            <vaadin-dialog
                    aria-label="Mark as ready for dispatch"
                    .opened="${this.showReadyForDispatchConfirmation}"
                    @opened-changed="${(e: CustomEvent) => {
                        this.showReadyForDispatchConfirmation = e.detail.value;
                    }}"
                    .renderer="${guard([], () => (root: HTMLElement) => {
                        render(
                                html`
                                    <vaadin-vertical-layout
                                            style="align-items: stretch; width: 30rem; max-width: 100%;">
                                        <h3 style="mt-0">
                                            Are you sure you want to update this order ${this.order.orderNo} to ready
                                            for dispatch?
                                        </h3>
                                        <vaadin-horizontal-layout
                                                theme="spacing"
                                                style="justify-content: flex-end; margin-top: var(--lumo-space-m);"
                                        >
                                            <vaadin-button
                                                    @click="${() => (this.showReadyForDispatchConfirmation = false)}">
                                                No
                                            </vaadin-button>
                                            <vaadin-button theme="primary"
                                                           @click="${() => this.markCurrentSelectedToReadyForDispatch()}">
                                                Yes
                                            </vaadin-button>
                                        </vaadin-horizontal-layout>
                                    </vaadin-vertical-layout>
                                `,
                                root
                        );
                    })}"
            ></vaadin-dialog>

            <vaadin-dialog
                    aria-label="Processing notice"
                    no-close-on-esc
                    no-close-on-outside-click
                    .opened="${this.savingShippingDetails}"
                    @opened-changed="${(e: CustomEvent) => (this.savingShippingDetails = e.detail.value)}"
                    .renderer="${guard([], () => (root: HTMLElement) => {
                        render(
                                html`
                                    <vaadin-vertical-layout theme="spacing"
                                                            style="width: 300px; max-width: 100%; align-items: stretch;">
                                        <span>Please Wait while the dispatch details are being updated</span>
                                    </vaadin-vertical-layout>
                                `,
                                root
                        );
                    })}"
            ></vaadin-dialog
            >
            <vaadin-dialog
                    aria-label="Processing Notice"
                    no-close-on-esc
                    no-close-on-outside-click
                    .opened="${this.processingRefund}"
                    @opened-changed="${(e: CustomEvent) => (this.processingRefund = e.detail.value)}"
                    .renderer="${guard([], () => (root: HTMLElement) => {
                        render(
                                html`
                                    <vaadin-vertical-layout theme="spacing"
                                                            style="width: 300px; max-width: 100%; align-items: stretch;">
                                        <span>Please Wait while your refund is being processed</span>
                                    </vaadin-vertical-layout>
                                `,
                                root
                        );
                    })}"
            ></vaadin-dialog>

            <vaadin-dialog
                    header-title="${`Cancelling order "${this.order?.orderNo}"?`}"
                    .opened="${this.showCancelProcessingConfirmDialog}"
                    @opened-changed="${(e: DialogOpenedChangedEvent) => (this.showCancelProcessingConfirmDialog = e.detail.value)}"
                    ${dialogRenderer(() => html`Are your sure you want to cancel this order?`, [])}
                    ${dialogFooterRenderer(
                            () => html`
                                <vaadin-button theme="primary error" @click="${() => this.cancelProcessing()}"
                                               style="margin-right: auto;">
                                    Cancel Order
                                </vaadin-button>
                                <vaadin-button theme="tertiary"
                                               @click="${() => (this.showCancelProcessingConfirmDialog = false)}"
                                >Close
                                </vaadin-button
                                >
                            `,
                            []
                    )}
            ></vaadin-dialog>`;
    }

    printInvoice() {
        if (this.order.invoicePath && this.order.invoicePath.length > 0) {
            var url = '/app_uploads/invoices/' + this.order.invoicePath.replace(/^.*[\\\/]/, '');
            window.open(url, '_blank')!.focus();
        } else {
            var path = AdminSalesOrderEndpoint.pullInvoiceForOrder(this.order.id);
            path.then((value) => {
                var url = '/app_uploads/invoices/' + value.replace(/^.*[\\\/]/, '');
                window.open(url, '_blank')!.focus();
            });
        }
    }

    cancelCompleteRefund() {
        this.showCompleteRefund = false;
        this.clearRefundForm();
    }

    cancelRefund() {
        this.showRefund = false;
        this.clearRefundForm();
    }

    async initiateCompleteRefund() {
        if (this.processingRefund) {
            return;
        }

        this.processingRefund = true;
        if (!this.refundReason || this.refundReason.length <= 0) {
            showNotification('Please select refund reason', {
                duration: 4000,
                position: 'top-center',
                theme: 'error',
            });

            this.processingRefund = false;
            return;
        }

        const result = await AdminSalesOrderEndpoint.initateCompleteRefund(this.order.id!, this.refundReason);
        if (result) {
            this.showRefund = false;
            this.clearRefundForm();
            showNotification('Refund request initated', {
                duration: 4000,
                position: 'top-center',
                theme: 'success',
            });

            this.processingRefund = false;
            this.loadOrder();
        }
    }

    async initiateRefund() {
        if (this.processingRefund) {
            return;
        }

        this.processingRefund = true;
        var haveRefundQuantity = false;
        this.refundItems.map((item) => {
            if (item.refundedQuantity > 0) {
                haveRefundQuantity = true;
            }
        });

        if (!haveRefundQuantity) {
            showNotification('Please add refund quantity', {
                duration: 4000,
                position: 'top-center',
                theme: 'error',
            });

            this.processingRefund = false;
            return;
        }

        if (!this.refundReason || this.refundReason.length <= 0) {
            showNotification('Please select refund reason', {
                duration: 4000,
                position: 'top-center',
                theme: 'error',
            });

            this.processingRefund = false;
            return;
        }

        const result = await AdminSalesOrderEndpoint.initateRefund(
            this.order.id!,
            this.refundItems,
            this.refundAmount,
            this.refundReason
        );

        if (result) {
            this.showRefund = false;
            this.clearRefundForm();
            showNotification('Refund request initated', {
                duration: 4000,
                position: 'top-center',
                theme: 'success',
            });

            this.loadOrder();
        }

        this.processingRefund = false;
    }

    clearRefundForm() {
        this.refundAmount = 0;
        this.refundReason = '';
        this.refundItems = [];
        this.showCompleteRefund = false;
        this.showRefund = false;
    }

    caculateTotalAvailableToRefund(): number {
        var totalAvailableRefundAmt = 0;
        this.order.items!.map((item) => {
            var aleradyRefunded = item!.refundedQuantity * (item!.price! - item!.price! * (item!.discount! / 100));
            var refundTax = aleradyRefunded * (item!.tax! / 100);
            var totalItemRefunded = aleradyRefunded + refundTax;

            var lineTotal = item!.quantity * (item!.price! - item!.price! * (item!.discount! / 100));
            var lineTax = lineTotal * (item!.tax! / 100);
            var totalLineTotal = lineTotal + lineTax;

            totalAvailableRefundAmt += totalLineTotal - totalItemRefunded;
        });

        return totalAvailableRefundAmt;
    }

    private orderNoteRenderer = (root: HTMLElement, _: HTMLElement, model: GridItemModel<LogEntry>) => {
        const logEntry = model.item;
        render(
            html`
                <div class="flex flex-col bg-contrast-10 rounded-m p-m">
                    <div class="whitespace-normal mb-s">${logEntry.logData}</div>
                    <span class="text-secondary whitespace-normal">
            ${DateFormatter.formatDateFromStr(logEntry.creationDate!) +
            ' @ ' +
            DateFormatter.formatTimeFromStr(logEntry.creationDate!) +
            ' By ' +
            logEntry.byUserFullName}
          </span>
                </div>
            `,
            root
        );
    };

    private totalRenderer = (root: HTMLElement, _: HTMLElement, model: GridItemModel<SalesOrderItem>) => {
        const soItem = model.item;
        const itemPrice = soItem.price! - soItem.price! * (soItem.discount! / 100);
        const taxAmt = itemPrice * (soItem.tax! / 100) * soItem.quantity;
        const total = CommonUIUtils.roundUpTwoDecimals(itemPrice * soItem.quantity + taxAmt);

        const refundedTaxAmt = itemPrice * (soItem.tax! / 100) * soItem.refundedQuantity;
        const refundTotal = CommonUIUtils.roundUpTwoDecimals(itemPrice * soItem.refundedQuantity + refundedTaxAmt);

        render(
            html`
                <div class="flex flex-col">
                    <div class="text-right pr-s"><span>₹${total}</span></div>
                    ${refundTotal > 0
                            ? html`
                                <div class="text-right pr-s">
                                    <vaadin-icon
                                            aria-label="Refunded"
                                            icon="lumo:redo"
                                            style="padding: var(--lumo-space-xs)"
                                            title="Confirmed"
                                            class="text-error text-xs"
                                    ></vaadin-icon>
                                    <span class="text-error text-xs"> ₹${refundTotal}</span>
                                </div>
                            `
                            : html``}
                </div>`,
            root
        );
    };

    private taxRenderer = (root: HTMLElement, _: HTMLElement, model: GridItemModel<SalesOrderItem>) => {
        const soItem = model.item;
        const itemPrice = soItem.price! - soItem.price! * (soItem.discount! / 100);
        var taxAmt = itemPrice * (soItem.tax! / 100) * soItem.quantity;
        taxAmt = CommonUIUtils.roundUpTwoDecimals(taxAmt);

        var refundedTaxAmt = itemPrice * (soItem.tax! / 100) * soItem.refundedQuantity;
        refundedTaxAmt = CommonUIUtils.roundUpTwoDecimals(refundedTaxAmt);

        render(
            html`
                <div class="flex flex-col">
                    <div class="text-right pr-s">
                        <span>₹${taxAmt}</span>
                        <span> (${soItem.tax}%)</span>
                    </div>
                    ${refundedTaxAmt > 0
                            ? html`
                                <div class="text-right pr-s">
                                    <vaadin-icon
                                            aria-label="Refunded"
                                            icon="lumo:redo"
                                            style="padding: var(--lumo-space-xs)"
                                            title="Confirmed"
                                            class="text-error text-xs"
                                    ></vaadin-icon>
                                    <span class="text-error text-xs"> ₹${refundedTaxAmt}</span>
                                    <span class="text-error text-xs"> (${soItem.tax}%)</span>
                                </div>
                            `
                            : html``}
                </div>
            `,
            root
        );
    };

    private priceRenderer = (root: HTMLElement, _: HTMLElement, model: GridItemModel<SalesOrderItem>) => {
        const soItem = model.item;
        const itemPrice = soItem.price! - soItem.price! * (soItem.discount! / 100);
        render(
            html`
                <div class="flex flex-col">
                    <div class="text-right pr-s">₹${CommonUIUtils.roundUpTwoDecimals(itemPrice)}</div>
                    ${soItem.refundedQuantity > 0
                            ? html`
                                <div class="text-right pr-s" style="visibility: hidden">refunded</div> `
                            : html``}
                </div>
                <span></span> `,
            root
        );
    };

    private quantityRenderer = (root: HTMLElement, _: HTMLElement, model: GridItemModel<SalesOrderItem>) => {
        const soItem = model.item;
        var exchangedQuantity = 0;
        if (this.salesReturn) {
            this.salesReturn.items?.forEach((returnItem) => {
                if (returnItem?.soItem.id === soItem.id) {
                    exchangedQuantity = returnItem?.quantity!;
                }
            });
        }

        render(
            html`
                <div class="flex flex-col">
                    <div class="text-right pr-s">${soItem.quantity}</div>
                    ${soItem.refundedQuantity > 0
                            ? html`
                                <div class="text-right pr-s">
                                    <vaadin-icon
                                            aria-label="Refunded"
                                            icon="lumo:redo"
                                            style="padding: var(--lumo-space-xs)"
                                            title="Refunded"
                                            class="text-error text-xs"
                                    ></vaadin-icon>
                                    <span class="text-error text-xs"> ${soItem.refundedQuantity}</span>
                                </div>
                            `
                            : html``}
                    ${exchangedQuantity > 0
                            ? html`
                                <div class="text-right pr-s">
                                    <vaadin-icon
                                            aria-label="Returned"
                                            icon="lumo:redo"
                                            style="padding: var(--lumo-space-xs)"
                                            title="Returned"
                                            class="text-error text-xs"
                                    ></vaadin-icon>
                                    <span class="text-error text-xs"> ${exchangedQuantity} returned</span>
                                </div>`
                            : ``}
                </div> `,
            root
        );
    };

    private refundQuantityRenderer = (root: HTMLElement, _: HTMLElement, model: GridItemModel<SalesOrderItem>) => {
        const soItem = model.item;
        const maxRefundQty = soItem.quantity - soItem.refundedQuantity;
        render(
            html`
                <div>₹${soItem.quantity}</div>
                ${this.showRefund
                        ? html`
                            <vaadin-number-field
                                    max=${maxRefundQty}
                                    min="0"
                                    has-controls
                                    value="0"
                                    @value-changed=${(evt: CustomEvent) => this.refundItemChanged(soItem, evt.detail.value)}
                            ></vaadin-number-field>`
                        : html``}
            `,
            root
        );
    };

    refundItemChanged(soItem: SalesOrderItem, value: number) {
        var found = false;
        this.refundItems.map((item) => {
            if (item.id === soItem.id) {
                found = true;
                item.refundedQuantity = value;
            }
        });

        if (!found) {
            var refundedItem = {} as SalesOrderItem;
            refundedItem.approvalStatus = soItem.approvalStatus;
            refundedItem.discount = soItem.discount;
            refundedItem.id = soItem.id;
            refundedItem.price = soItem.price;
            refundedItem.product = soItem.product;
            refundedItem.quantity = soItem.quantity;
            refundedItem.refundReason = soItem.refundReason;
            refundedItem.refundedQuantity = value;
            refundedItem.restConnectionData = soItem.restConnectionData;
            refundedItem.tax = soItem.tax;
            refundedItem.variation = soItem.variation;

            this.refundItems.push(refundedItem);
        }

        var totalRefundAmt = 0;
        this.refundItems.map((item) => {
            var refundQtyAmt = item.refundedQuantity * (item.price! - item.price! * (item.discount! / 100));
            var refundTax = refundQtyAmt * (item.tax! / 100);
            totalRefundAmt += refundQtyAmt + refundTax;
        });

        this.refundAmount = totalRefundAmt;
    }

    private productRenderer = (root: HTMLElement, _: HTMLElement, model: GridItemModel<SalesOrderItem>) => {
        const soItem = model.item;
        var featuredImage =
            soItem.product.featuredImage && soItem.product.featuredImage.mediaPath!.length > 0
                ? 'app_uploads/media/' + soItem.product.featuredImage.mediaPath!.replace(/^.*[\\\/]/, '')
                : '/images/no-image.png';

        var productName = soItem.variation ? soItem.variation.name : soItem.product.name;
        var productSku = soItem.variation ? soItem.variation.sku : soItem.product.sku;

        render(
            html`
                <vaadin-horizontal-layout style="align-items: center;" theme="spacing">
                    <vaadin-avatar img="${featuredImage}" name="${soItem.product.name}"
                                   alt="Product Image"></vaadin-avatar>
                    <vaadin-vertical-layout style="line-height: var(--lumo-line-height-m);">
                        <span> ${productName}</span>
                        <span> ${productSku} </span>
                    </vaadin-vertical-layout>
                </vaadin-horizontal-layout>
            `,
            root
        );
    };

    async loadOrder() {
        this.order = await AdminSalesOrderEndpoint.get(this.order.id!);
    }

    initMarkAsreadyForDispatch() {
        this.showReadyForDispatchConfirmation = true;
    }

    async markCurrentSelectedToReadyForDispatch() {
        if (this.savingShippingDetails) {
            return;
        }

        this.savingShippingDetails = true;
        const result = await AdminSalesOrderEndpoint.markAsReadyForDispatch(this.order.id!);
        if (result.result) {
            AppNotification.showSuccess('Order successfully updated');
            this.loadOrder();
            this.showReadyForDispatchConfirmation = false;
        } else {
            AppNotification.showError(result.message!);
        }

        this.savingShippingDetails = false;
    }

    sendPaymentLinkToCustomer() {
    }

    openPaymentLink() {
        if (!this.order) {
            AppNotification.showError('Something went wrong, please try again!');
        }

        window.open(this.order.paymentInfo.paymentURL, '_blank')!.focus();
    }

    copyPaymentLinkToClipboard() {
        if (!this.order) {
            AppNotification.showError('Something went wrong, please try again!');
        }

        navigator.clipboard.writeText(this.order.paymentInfo.paymentURL).then(() => {
            AppNotification.showSuccess('Payment link coped to clipboard!');
        });
    }

    async cancelProcessing() {
        if (!this.order) {
            return;
        }

        if (this.order.orderStatus === SalesOrderStatus.PENDING_PAYMNET) {
            await this.cancelOrder();
            this.showCancelProcessingConfirmDialog = false;
            return;
        }

        var result = await AdminSalesOrderEndpoint.cancelOrderFromProcessing(this.order.id!);
        AppNotification.showSuccess('Order ' + this.order.orderNo + ' is cancelled');
        if (result) {
            await this.loadOrder();
        }
        this.showCancelProcessingConfirmDialog = false;
    }

    async cancelOrder() {
        if (!this.order) {
            return;
        }

        var result = await AdminSalesOrderEndpoint.cancelOrder(this.order.id!);
        AppNotification.showSuccess('Order ' + this.order.orderNo + ' is cancelled');
        if (result) {
            await this.loadOrder();
        }
        this.showCancelProcessingConfirmDialog = false;
    }

    initShippingDetails() {
        if (!this.dispatchCarriers || this.dispatchCarriers.length <= 0) {
            AppNotification.showError('Please add dispatch carrieres!');
            return;
        }
        this.showShippingDetails = true;
    }

    editShippingDetails() {
        this.shippingDetailsBinder.read(this.order.shippingDetails);
        this.showShippingDetails = true;
    }

    async saveShippingDetails() {
        if (this.savingShippingDetails) {
            return;
        }

        var validate = await this.shippingDetailsBinder.validate();
        if (validate.length > 0) {
            return;
        }

        this.savingShippingDetails = true;
        const shippingDetails = this.shippingDetailsBinder.value;
        const result = await AdminSalesOrderEndpoint.addShippingDetails(shippingDetails, this.order.id!);

        if (result) {
            showNotification('Details sucessfully updated!', {
                duration: 4000,
                position: 'top-stretch',
                theme: 'success',
            });

            this.loadOrder();
            this.showShippingDetails = false;
        }

        this.savingShippingDetails = false;
    }

    clearShippingDetailsForm() {
        this.shippingDetailsBinder.clear();
    }

    async connectedCallback() {
        super.connectedCallback();
        this.classList.add('w-full');
        this.dispatchCarriers = await AdminSalesOrderEndpoint.getAllAvailableCarriers();
        this.isAdmin = appStore.isSystemAdmin;
        this.isRefundAccess = appStore.isSystemAdmin || appStore.isContrinutor || appStore.isEditor;
    }
}
