import {Binder} from '@hilla/form';
import '@vaadin/avatar';
import '@vaadin/grid';
import type {GridItemModel} from '@vaadin/grid';
import LogEntry from 'Frontend/generated/com/xor/holdall/data/model/LogEntry';
import SalesOrder from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrder';
import SalesOrderBackorderStatus
    from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrderBackorderStatus';
import SalesOrderItem from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrderItem';
import SalesOrderRefundStatus from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrderRefundStatus';
import SalesOrderStatus from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrderStatus';
import SOShippingDetails from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SOShippingDetails';
import SOShippingDetailsModel from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SOShippingDetailsModel';
import {AdminSalesOrderEndpoint, SalesOrderUtilsEndpoint} from 'Frontend/generated/endpoints';
import {appStore} from 'Frontend/stores/app-store';
import {CommonUIUtils} from 'Frontend/utils/common-ui-utils';
import {DateFormatter} from 'Frontend/utils/date-formatter';
import {AppNotification} from 'Frontend/utils/messages/show-notifications';
import {View} from 'Frontend/view';
import {html, render} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import {guard} from 'lit/directives/guard.js';
import {DialogOpenedChangedEvent} from '@vaadin/dialog';
import {dialogFooterRenderer, dialogRenderer} from '@vaadin/dialog/lit.js';
import {Router} from '@vaadin/router';
import SalesExchangeReturn from "Frontend/generated/com/xor/holdall/data/model/saleexchange/SalesExchangeReturn";
import {PdfUtils} from "Frontend/utils/pdf/PdfUtils";
import CustomerPaymentApply
    from "Frontend/generated/com/xor/holdall/data/model/salesorder/payments/CustomerPaymentApply";
import CreditNoteCreditApply
    from "Frontend/generated/com/xor/holdall/data/model/salesorder/creditnote/CreditNoteCreditApply";
import {translate} from "lit-translate";
import SalesOrderShippingMethod
    from "Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrderShippingMethod";
import SalesOrderDeliveryType from "Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrderDeliveryType";

@customElement('sales-order-view-component')
export class SingleSalesOrderViewComponent extends View {
    @state()
    showOrderNo: boolean = true;

    @state()
    showActionButtons: boolean = true;

    @state()
    componentTopGap: string = '234px';


    orderPayments: CustomerPaymentApply[] = [];
    order: SalesOrder = {} as SalesOrder;
    @state()
    orderCredits: CreditNoteCreditApply[] = [];

    @state()
    salesExchangeReturn: SalesExchangeReturn | undefined = undefined;

    @state()
    isAdmin: boolean = false;

    @state()
    showShippingDetails: boolean = false;

    @state()
    showReadyForDispatchConfirmation: boolean = false;

    @state()
    processingRefund = false;
    @state()
    isRefundAccess: boolean = false;

    @state()
    showCancelProcessingConfirmDialog: boolean = false;

    @state()
    private savingShippingDetails: boolean = false;

    private shippingDetailsBinder = new Binder<SOShippingDetails, SOShippingDetailsModel>(this, SOShippingDetailsModel);

    render() {
        if (!this.order || !this.order.customer) {
            return;
        }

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
                                                            theme="${CommonUIUtils.getThemeByRefundStatus('badge', this.order.refundStatus)}">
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
                                                <span>${DateFormatter.formatDateFromStr(this.order.creationDate!) + ' @ ' + DateFormatter.formatTimeFromStr(this.order.creationDate!)}</span>
                                            </div>
                                        </div>
                                    </div>
                                </div>`
                            : this.order.orderStatus === SalesOrderStatus.SHIPPED ||
                            this.order.orderStatus === SalesOrderStatus.DELIVERED
                                    ? html``
                                    : this.showActionButtons && this.isRefundAccess
                                            ? this.order.orderStatus == SalesOrderStatus.READY_FOR_DISPATCH
                                                    ? html``
                                                    : this.order.orderStatus == SalesOrderStatus.PROCESSING
                                                            ? html`
                                                                <vaadin-button
                                                                        @click=${() => this.initMarkAlreadyForDispatch()}
                                                                        theme="success"
                                                                >Ready for Dispatch
                                                                </vaadin-button
                                                                >`
                                                            : html``
                                            : html``}

                    <div class="flex flex-row p-l items-start">
                        <div class="flex flex-col flex-1">
                            <span class="text-primary font-bold">${translate('salesOrderView.customer')}</span>
                            <a href="secured/customer-details-view/${this.order.customer?.id}"
                            ><span>${this.order.customer?.firstName + ' ' + this.order.customer?.lastName}</span></a
                            >
                            <span>${this.order.customer?.email}</span>
                            <span>${this.order.customer?.mobileNo}</span>
                        </div>
                        <div class="px-m flex-1 ">
                            <div class="flex flex-col">
                                <span class="text-primary font-bold">${translate('salesOrderView.billTo')}</span>
                                <span>${CommonUIUtils.parsePostalAddressInString(this.order.billingAddress!)}</span>
                            </div>
                        </div>
                        <div class="px-m flex-1 ">
                            <div class="flex flex-col">
                                <span class="text-primary font-bold">${translate('salesOrderView.shippedTo')}</span>
                                <span>${CommonUIUtils.parsePostalAddressInString(this.order.shippingAddress!)}</span>
                            </div>
                        </div>
                    </div>

                    <div>
                        <vaadin-grid .items="${this.order.items}" all-rows-visible>
                            <vaadin-grid-column
                                    header=${translate('salesOrderView.product')}
                                    .renderer="${this.productRenderer}"
                                    flex-grow="1"
                            ></vaadin-grid-column>
                            <vaadin-grid-column
                                    header=${translate('salesOrderView.quantity')}
                                    .renderer="${this.quantityRenderer}"
                                    flex-grow="0"
                                    auto-width
                            ></vaadin-grid-column>
                            <vaadin-grid-column
                                    header=${translate('salesOrderView.price')}
                                    .renderer="${this.priceRenderer}"
                                    flex-grow="0"
                                    auto-width
                            ></vaadin-grid-column>
                            <vaadin-grid-column
                                    header=${translate('salesOrderView.tax')}
                                    .renderer="${this.taxRenderer}"
                                    flex-grow="0"
                                    auto-width
                            ></vaadin-grid-column>
                            <vaadin-grid-column
                                    header=${translate('salesOrderView.total')}
                                    .renderer="${this.totalRenderer}"
                                    flex-grow="0"
                                    auto-width
                            ></vaadin-grid-column>
                        </vaadin-grid>
                    </div>
                    <div class="flex gap-m p-m border-b border-contrast-30 ${this.orderPayments && this.orderPayments.length > 0 ? 'justify-between' : 'justify-end'}">
                        ${this.orderPayments && this.orderPayments.length > 0 ?
                                html`
                                    <div class="bg-contrast-10 rounded-s border border-contrast-30">
                                        ${this.orderPayments.map((paymentApply, index) => {
                                            if (!paymentApply) {
                                                return '';
                                            }

                                            let lastItem = (index + 1) >= this.orderPayments?.length!;
                                            return html`
                                                <div class="${lastItem ? '' : 'border-b'} border-primary-50 p-m flex flex-col">
                                                    <sapn>
                                                        ${translate("salesOrderView.received")}
                                                        ${CommonUIUtils.formatToCurrencyStandard(paymentApply.amountApplied!)}
                                                        on
                                                        ${DateFormatter.formatDateFromStr(paymentApply.creationDate!)}
                                                    </sapn>
                                                    <span>
                                                        ${translate("salesOrderView.payment-mode")} ${paymentApply.payment!.paymentMethod.paymentMethod}
                                                    </span>
                                                    ${paymentApply.payment!.paymentMethod.isCash ?
                                                            html`
                                                                <sapn>${translate("salesOrderView.reference-id")}
                                                                    ${CommonUIUtils.getStringSafeNA(paymentApply.payment!.paymentId)}
                                                                </sapn>` :
                                                            html``}
                                                    ${paymentApply.payment!.paymentMethod.paymentGateway ?
                                                            html`
                                                                <sapn>${translate("salesOrderView.reference-id")}
                                                                    ${CommonUIUtils.getStringSafeNA(paymentApply.payment!.paymentId)}
                                                                </sapn>` :
                                                            html``}
                                                </div>`;
                                        })}
                                    </div>` :
                                ''}
                        <div class="flex flex-col">
                            <div class="flex justify-end p-l">
                                <div class="flex flex-col text-right">
                                    <span>${translate('salesOrderView.order-subtotal')}</span>
                                    <span>${translate('salesOrderView.shipping')}</span>
                                    <span>${translate('salesOrderView.discount')} ${this.order.couponApplied && this.order.couponApplied.length > 0 ? ("(" + this.order.couponApplied + ")") : ""}
                                    :</span>
                                    <span>${translate('salesOrderView.loyalty-points')}</span>
                                    <span>${translate('salesOrderView.order-total')}</span>
                                    ${this.order.totalRefundedAmount > 0 ? html`
                                        <span class="text-error">${translate('salesOrderView.total-refunded')}</span>
                                        <span class="text-success text-l">${translate('salesOrderView.grand-total')}</span>
                                    ` : ''}
                                </div>
                                <div class="flex flex-col text-right ml-xl pl-xl font-bold">
                                    <span>${CommonUIUtils.formatToCurrencyStandard((this.order.orderSubTotal! - this.order.totalDiscount!))}</span>
                                    <span>${CommonUIUtils.formatToCurrencyStandard(this.order.totalShipping!)}</span>
                                    <span>${CommonUIUtils.formatToCurrencyStandard(this.order.totalDiscount!)} </span>
                                    <span>${CommonUIUtils.formatToCurrencyStandard(this.order.loyaltyPointsApplied!)} </span>
                                    <span>${CommonUIUtils.formatToCurrencyStandard(this.order.totalAmount!)}</span>
                                    ${this.order.totalRefundedAmount > 0 ? html`
                                        <span class="text-error">${CommonUIUtils.formatToCurrencyStandard(this.order.totalRefundedAmount!)}</span>
                                        <span class="text-success text-l">${CommonUIUtils.formatToCurrencyStandard(this.order.totalAmount! - this.order.totalRefundedAmount!)}</span>
                                    ` : ''}
                                </div>
                            </div>
                            ${this.order.shippingMethod ? html`
                                <div class="bg-contrast-10 rounded-s border border-contrast-30 p-m flex flex-col">
                                    <sapn>${translate('salesOrderView.shipping-method')}
                                        ${this.order.shippingMethod == SalesOrderShippingMethod.DELIVER_TO_ADDRESS ?
                                                translate("salesOrderView.delivered-to-address") : translate("salesOrderView.self-pick-up")}
                                    </sapn>

                                    ${this.order.deliveryType ? html`
                                        <sapn>${translate("salesOrderView.delivery-method")}
                                            ${(this.order.deliveryType) == SalesOrderDeliveryType.EXPRESS_DELIVERY ? 
                                    translate("salesOrderView.express-delivery"):translate("salesOrderView.standard-delivery")}
                                        </sapn>` : ''}
                                </div>` : ''}
                            
                        </div>
                    </div>

                </div>
                <div class="sidebar shadow-xs flex flex-col bg-base overflow-auto"
                     style="height: calc(100vh - ${this.componentTopGap}); width: 30%">
                    ${this.order.orderStatus === SalesOrderStatus.PENDING_PAYMENT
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
                        <h3>${translate('salesOrderView.order-notes')}</h3>
                    </div>
                    ${this.order.logEntries && this.order.logEntries.length > 0
                            ? html`
                                <vaadin-grid .items="${this.order.logEntries}" theme="no-row-borders no-border">
                                    <vaadin-grid-column .renderer="${this.orderNoteRenderer}"
                                                        width="100%"></vaadin-grid-column>
                                </vaadin-grid>`
                            : html`
                                <div class="flex flex-col bg-contrast-10 rounded-m p-m mx-m">
                                    <div class="whitespace-normal mb-s"></div>
                                    <span class="text-secondary"> No entries </span>
                                </div>`}
                </div>
            </div>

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
        if (!this.order) {
            return;
        }

        PdfUtils.printOrder(this.order);
    }

    async loadOrder() {
        if (!this.order || !this.order.id) {
            return;
        }

        this.order = await AdminSalesOrderEndpoint.get(this.order.id);
        this.orderPayments = await SalesOrderUtilsEndpoint.getOrderPayments(this.order.id!);
        this.orderCredits = await SalesOrderUtilsEndpoint.getOrderCreditsApplied(this.order.id!);
    }

    initMarkAlreadyForDispatch() {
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

        if (this.order.orderStatus === SalesOrderStatus.PENDING_PAYMENT) {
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

    async connectedCallback() {
        super.connectedCallback();
        await this.loadOrder();
        this.classList.add('w-full');
        this.isAdmin = appStore.isSystemAdmin;
        this.isRefundAccess = appStore.isSystemAdmin || appStore.isContributor || appStore.isEditor;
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

        const refundTotal = soItem.quantityRefunded * soItem.price!;
        const returnTotal = soItem.quantityReturned * soItem.price!;
        let totalRefundAmount = refundTotal + returnTotal;

        render(
            html`
                <div class="flex flex-col">
                    <div class="text-right pr-s"><span>${CommonUIUtils.formatToCurrencyStandard(total)}</span>
                    </div>
                    ${totalRefundAmount > 0
                            ? html`
                                <div class="text-right pr-s">
                                    <vaadin-icon
                                            aria-label="Refunded"
                                            icon="lumo:redo"
                                            style="padding: var(--lumo-space-xs)"
                                            title="Confirmed"
                                            class="text-error text-xs"
                                    ></vaadin-icon>
                                    <span class="text-error text-xs"> ${CommonUIUtils.formatToCurrencyStandard(totalRefundAmount)}</span>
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
        let taxAmt = itemPrice * (soItem.tax! / 100) * soItem.quantity;
        taxAmt = CommonUIUtils.roundUpTwoDecimals(taxAmt);

        const refundedTaxAmt = itemPrice * (soItem.tax! / 100) * soItem.quantityRefunded;
        const returnedTaxAmt = itemPrice * (soItem.tax! / 100) * soItem.quantityReturned;
        let totalRefundedTaxAmt = CommonUIUtils.roundUpTwoDecimals(refundedTaxAmt + returnedTaxAmt);

        render(
            html`
                <div class="flex flex-col">
                    <div class="text-right pr-s">
                        <span>${CommonUIUtils.formatToCurrencyStandard(taxAmt)}</span>
                        <span> (${CommonUIUtils.formatToCurrencyStandard(soItem.tax!)}%)</span>
                    </div>
                    ${soItem.quantityRefunded > 0 || soItem.quantityReturned > 0
                            ? html`
                                <div class="text-right pr-s"
                                     style="visibility: ${totalRefundedTaxAmt > 0 ? 'visible' : 'hidden'}">
                                    <vaadin-icon
                                            aria-label="Refunded"
                                            icon="lumo:redo"
                                            style="padding: var(--lumo-space-xs)"
                                            title="Confirmed"
                                            class="text-error text-xs"
                                    ></vaadin-icon>
                                    <span class="text-error text-xs"> ${CommonUIUtils.formatToCurrencyStandard(totalRefundedTaxAmt)}</span>
                                    <span class="text-error text-xs"> (${CommonUIUtils.formatToCurrencyStandard(soItem.tax!)}
                                        %)</span>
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
                    <div class="text-right pr-s">${CommonUIUtils.formatToCurrencyStandard(itemPrice)}</div>
                    ${soItem.quantityRefunded > 0
                            ? html`
                                <div class="text-right pr-s" style="visibility: hidden">refunded</div> `
                            : html``}
                    ${soItem.quantityReturned > 0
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
        let exchangedQuantity = 0;
        if (this.salesExchangeReturn) {
            this.salesExchangeReturn.items?.forEach((returnItem) => {
                if (returnItem?.soItem.id === soItem.id) {
                    exchangedQuantity = returnItem?.quantity!;
                }
            });
        }

        render(
            html`
                <div class="flex flex-col">
                    <div class="text-right pr-s">${soItem.quantity}</div>
                    ${soItem.quantityRefunded > 0
                            ? html`
                                <div class="text-right pr-s">
                                    <vaadin-icon
                                            aria-label="Refunded"
                                            icon="lumo:redo"
                                            style="padding: var(--lumo-space-xs)"
                                            title="Refunded"
                                            class="text-error text-xs"
                                    ></vaadin-icon>
                                    <span class="text-error text-xs"> ${soItem.quantityRefunded} refunded</span>
                                </div>
                            `
                            : html``}
                    ${soItem.quantityReturned > 0
                            ? html`
                                <div class="text-right pr-s">
                                    <vaadin-icon
                                            aria-label="Returned"
                                            icon="lumo:redo"
                                            style="padding: var(--lumo-space-xs)"
                                            title="Returned"
                                            class="text-error text-xs"
                                    ></vaadin-icon>
                                    <span class="text-error text-xs"> ${soItem.quantityReturned} returned</span>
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
        const maxRefundQty = soItem.quantity - soItem.quantityRefunded;
        render(
            html`
                <div>₫${soItem.quantity}</div>`,
            root
        );
    };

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
                <div class="whitespace-normal flex gap-m items-center">
                    <vaadin-avatar img="${featuredImage}" name="${soItem.product.name}"
                                   alt="Product Image"></vaadin-avatar>
                    <vaadin-vertical-layout style="line-height: var(--lumo-line-height-m);">
                        <span> ${productName}</span>
                        <span> ${productSku} </span>
                    </vaadin-vertical-layout>
                </div>
            `,
            root
        );
    };
}