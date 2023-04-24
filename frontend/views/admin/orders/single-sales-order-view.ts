import '@vaadin/tabs';
import '@vaadin/vaadin-tabs/vaadin-tab';
import SalesOrder from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrder';
import SalesOrderBackorderStatus
    from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrderBackorderStatus';
import SalesOrderRefundStatus from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrderRefundStatus';
import {AdminSalesOrderEndpoint} from 'Frontend/generated/endpoints';
import {CommonUIUtils} from 'Frontend/utils/common-ui-utils';
import {DateFormatter} from 'Frontend/utils/date-formatter';
import {View} from 'Frontend/view';
import {html} from 'lit';
import {customElement, property, state} from 'lit/decorators.js';
import './sales-order-view-component';
import '@vaadin/menu-bar';
import type {MenuBarItem, MenuBarItemSelectedEvent} from '@vaadin/menu-bar';
import SalesOrderStatus from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrderStatus';
import {Router} from '@vaadin/router';
import {Binder, field} from '@hilla/form';
import SOShippingDetails from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SOShippingDetails';
import SOShippingDetailsModel from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SOShippingDetailsModel';
import DispatchCarrier from 'Frontend/generated/com/xor/holdall/data/model/carrier/DispatchCarrier';
import {AppNotification} from 'Frontend/utils/messages/show-notifications';
import {dialogFooterRenderer, dialogRenderer} from '@vaadin/dialog/lit.js';
import {format} from 'date-fns';
import {DialogOpenedChangedEvent} from '@vaadin/dialog';
import {OrderUtils} from "Frontend/utils/order-utils";
import {appStore} from "Frontend/stores/app-store";
import SalesExchangeReturn from "Frontend/generated/com/xor/holdall/data/model/saleexchange/SalesExchangeReturn";
import SalesOrderPaymentStatus
    from "Frontend/generated/com/xor/holdall/data/model/salesorder/minimaldata/SalesOrderPaymentStatus";
import CustomerPayment from "Frontend/generated/com/xor/holdall/data/model/salesorder/payments/CustomerPayment";
import CustomerPaymentModel
    from "Frontend/generated/com/xor/holdall/data/model/salesorder/payments/CustomerPaymentModel";

@customElement('single-sales-order-view')
export class SingleSalesOrderView extends View {
    public static ON_CLOSE_EVENT = 'on-close';

    private static READY_FOR_DISPATCH: string = 'Ready for Dispatch ';
    private static ADD_ORDER_PAYMENT: string = 'Add payment ';
    private static ADD_SHIPPING_DETAILS: string = 'Add Shipping Details';
    private static EDIT_SHIPPING_DETAILS: string = 'Edit Shipping Details';
    private static PRINT_PACKAGING_SLIP: string = 'Packaging Slip';
    private static INVOICE_PRINT_ITEM: string = 'Print';
    private static INVOICE_PULL_ITEM: string = 'Pull';
    private static INVOICE_EMAIL_ITEM: string = 'Email to customer';
    private static CREATE_EXCHAGE: string = 'Create Exchage';
    private static PAYMENT_LINK_EMAIL: string = 'Email';
    private static PAYMENT_LINK_OPEN: string = 'Open';
    private static PAYMENT_LINK_COPY: string = 'Copy';

    @property({
        reflect: true,
    })
    orderId: any = '';

    @state()
    redirectOnClose = true;

    @state()
    order: SalesOrder = {} as SalesOrder;

    @state()
    loadingData = false;

    @state()
    salesReturn: SalesExchangeReturn | undefined = undefined;

    @state()
    showSalesOrder = true;

    @state()
    showExchangeOrder = true;

    // Shipping Related
    @state()
    dispatchCarriers: DispatchCarrier[] = [];

    @state()
    showShippingDetails: boolean = false;

    @state()
    savingShippingDetails: boolean = false;
    @state()
    showReadyForDispatchConfirmation: boolean = false;
    // Shipping Related End
    @state()
    isEditorOrAdmin: boolean = false;
    @state()
    customerPaymentDialogShow: boolean = false;
    @state()
    private showApproveDialog = false;

    private shippingDetailsBinder = new Binder<SOShippingDetails, SOShippingDetailsModel>(this, SOShippingDetailsModel);
    private customerPaymentBinder = new Binder<CustomerPayment, CustomerPaymentModel>(this, CustomerPaymentModel);

    render() {
        if (this.loadingData) {
            return html`
                <div class="xorapp-page-loading-indicator"></div>`;
        }

        var items: MenuBarItem[] = [];

        if (this.order.paymentStatus === SalesOrderPaymentStatus.UNPAID ||
            this.order.paymentStatus === SalesOrderPaymentStatus.PARTIALLY_PAID) {
            items.push({text: SingleSalesOrderView.ADD_ORDER_PAYMENT});
        }

        if (this.order.orderStatus == SalesOrderStatus.PENDING_PAYMENT) {
            items.push({
                text: 'Payment Link',
                children: [
                    {text: SingleSalesOrderView.PAYMENT_LINK_EMAIL},
                    {text: SingleSalesOrderView.PAYMENT_LINK_OPEN},
                    {text: SingleSalesOrderView.PAYMENT_LINK_COPY},
                ],
            });
        }
        if (this.order.orderStatus == SalesOrderStatus.PROCESSING) {
            items.push({text: SingleSalesOrderView.READY_FOR_DISPATCH});
        } else if (
            this.order.orderStatus == SalesOrderStatus.READY_FOR_DISPATCH ||
            this.order.orderStatus == SalesOrderStatus.SHIPPED ||
            this.order.orderStatus == SalesOrderStatus.DELIVERED
        ) {
            items.push({text: SingleSalesOrderView.PRINT_PACKAGING_SLIP});
            if (this.order.orderStatus)
                items.push({
                    text: 'Invoice',
                    children: [
                        {text: SingleSalesOrderView.INVOICE_PRINT_ITEM},
                        {text: SingleSalesOrderView.INVOICE_EMAIL_ITEM},
                        {text: SingleSalesOrderView.INVOICE_PULL_ITEM},
                    ],
                });

            if (this.order.orderStatus == SalesOrderStatus.READY_FOR_DISPATCH) {
                items.push({text: SingleSalesOrderView.ADD_SHIPPING_DETAILS});
            } else if (
                this.order.orderStatus == SalesOrderStatus.SHIPPED ||
                this.order.orderStatus == SalesOrderStatus.DELIVERED
            ) {
                if (this.order.orderStatus == SalesOrderStatus.SHIPPED) {
                    items.push({text: SingleSalesOrderView.EDIT_SHIPPING_DETAILS});
                }

                items.push({text: SingleSalesOrderView.CREATE_EXCHAGE});
            }
        }

        // items.push({ component: this.createItem('close-small', 'Close') });

        return html`
            <div class="p-m pl-l pr-l bg-base flex mb-xs shadow-xs items-center justify-between">
                <div class="flex flex-col">
                    <div>
            <span class="mt-xs mb-xs" theme="${CommonUIUtils.getThemeByStatus('badge small', this.order.orderStatus)}">
              ${this.order.orderStatus}
            </span>
                        ${this.order.isExchangeOrder
                                ? html`<span class="mt-xs mb-xs ml-xs"
                                             theme="badge contrast primary small"> EXCHANGE ORDER </span>`
                                : html``}
                        ${this.order.refundStatus !== SalesOrderRefundStatus.NO_REFUND
                                ? html`<span
                                        class="mt-xs mb-xs ml-xs"
                                        theme="${CommonUIUtils.getThemeByRefundStatus('badge small', this.order.refundStatus)}"
                                >
                  ${this.order.refundStatus}
                </span>`
                                : ''}
                        ${this.order.backorderStatus !== SalesOrderBackorderStatus.IN_STOCK_ORDER
                                ? html`<span class="mt-xs mb-xs"
                                             theme="badge small"> ${this.order.backorderStatus} </span>`
                                : ''}
                    </div>
                    <h4 class="m-0 font-normal">Order #${this.order.orderNo}</h4>
                    <span class="text-s text-secondary">
            ${DateFormatter.formatDateFromStr(this.order.creationDate!) +
            ' @ ' +
            DateFormatter.formatTimeFromStr(this.order.creationDate!)}
          </span>
                </div>
                <div class="flex gap-s mr-xl">
                    ${this.isEditorOrAdmin && this.order.isExchangeOrder && (this.order.orderStatus == SalesOrderStatus.PENDING_PAYMENT || this.order.orderStatus == SalesOrderStatus.ON_HOLD) ? html`
                        <vaadin-button theme="primary error normal" class="mt-1px"
                                       @click="${() => this.showApproveDialog = true}">
                            Process without payment
                        </vaadin-button>` : ''}

                    <vaadin-menu-bar .items="${items}" @item-selected="${this.itemSelected}"
                                     theme="primary"></vaadin-menu-bar>
                    <vaadin-button theme="primary error normal" class="mt-1px" @click="${() => this.closeOrder()}">
                        <vaadin-icon icon="vaadin:close-small" slot="prefix"></vaadin-icon>
                        Close
                    </vaadin-button>
                </div>
            </div>
            ${this.salesReturn
                    ? html`
                        <vaadin-tabs @selected-changed="${this.selectedChanged}">
                            <vaadin-tab>${this.salesReturn ? 'Exchange Order' : 'Sales Order'}</vaadin-tab>
                            ${this.salesReturn ? html`
                                <vaadin-tab>Original order</vaadin-tab>` : html``}
                        </vaadin-tabs>`
                    : html``}
            ${this.showSalesOrder
                    ? html`
                        <sales-order-view-component
                                .showOrderNo=${false}
                                .showActionButtons=${false}
                                .order=${this.order}
                                .salesReturn=${this.salesReturn}
                                .componentTopGap=${this.salesReturn ? '257px' : '213px'}
                        ></sales-order-view-component>`
                    : this.showExchangeOrder
                            ? html`
                                <sales-order-view-component
                                        .order=${this.salesReturn?.forOrder!}
                                        .salesReturn=${this.salesReturn}
                                        .componentTopGap=${this.salesReturn ? '257px' : '213px'}
                                ></sales-order-view-component>`
                            : html``}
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
                                ${dialogRenderer(
                                        () => html`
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
                                                <vaadin-text-field label="Notes"
                                                                   ${field(this.shippingDetailsBinder.model.notes)}></vaadin-text-field>
                                            </vaadin-vertical-layout>
                                        `,
                                        []
                                )}
                                ${dialogFooterRenderer(
                                        () => html`
                                            <div class="flex justify-between w-full">
                                                <vaadin-button theme="tertiary"
                                                               @click="${() => (this.showShippingDetails = false)}"
                                                >Cancel
                                                </vaadin-button
                                                >
                                                <vaadin-button theme="primary"
                                                               @click="${() => this.saveShippingDetails()}">
                                                    Save
                                                </vaadin-button>
                                            </div>
                                        `,
                                        []
                                )}
                        ></vaadin-dialog>`
                    : html``}

            <vaadin-dialog
                    header-title="${`Mark as ready for dispatch?`}"
                    .opened="${this.showReadyForDispatchConfirmation}"
                    @opened-changed="${(e: DialogOpenedChangedEvent) => (this.showReadyForDispatchConfirmation = e.detail.value)}"
                    ${dialogRenderer(
                            () => html`Are you sure you want to update this order ${this.order.orderNo} to ready for dispatch?`,
                            []
                    )}
                    ${dialogFooterRenderer(
                            () => html`
                                <div class="flex justify-between w-full">
                                    <vaadin-button theme="primary"
                                                   @click="${() => this.markCurrentSelectedToReadyForDispatch()}">
                                        Yes
                                    </vaadin-button>
                                    <vaadin-button theme="tertiary"
                                                   @click="${() => (this.showReadyForDispatchConfirmation = false)}"
                                    >No
                                    </vaadin-button
                                    >
                                </div>
                            `,
                            []
                    )}
            ></vaadin-dialog>

            <vaadin-dialog
                    header-title="${`Please confirm`}"
                    .opened="${this.showApproveDialog}"
                    @opened-changed="${(e: DialogOpenedChangedEvent) => (this.showApproveDialog = e.detail.value)}"
                    ${dialogRenderer(() => html`Are you sure you want to process this order without payment of ${OrderUtils.calculateAmountToPay(this.order, this.salesReturn!)}?`, [])}
                    ${dialogFooterRenderer(
                            () => html`
                                <vaadin-button theme="primary success" @click="${() => this.approveOrder()}"
                                               style="margin-right: auto;">
                                    Process
                                </vaadin-button>
                                <vaadin-button theme="tertiary" @click="${() => this.showApproveDialog = false}">Cancel
                                </vaadin-button>
                            `,
                            []
                    )}
            ></vaadin-dialog>

            <vaadin-dialog
                    header-title="New employee"
                    .opened="${this.customerPaymentDialogShow}"
                    @opened-changed="${(event: DialogOpenedChangedEvent) => {
                        this.customerPaymentDialogShow = event.detail.value;
                    }}"
                    ${dialogRenderer(this.renderDialog, [this.savingShippingDetails])}
                    ${dialogFooterRenderer(this.renderFooter, [])}
            ></vaadin-dialog>
        `;
    }

    async approveOrder() {
        if (!this.order) {
            return;
        }

        this.showApproveDialog = false;
        this.savingShippingDetails = true;
        var result = await AdminSalesOrderEndpoint.approvePendingExchangeOrder(this.order.id!);
        if (result?.result) {
            AppNotification.showSuccess('Order ' + this.order.orderNo + ' is successfully approved.');
            this.loadOrder();
        } else {
            AppNotification.showError(result?.message!);
        }
        this.savingShippingDetails = false;
    }

    closeOrder() {
        if (this.redirectOnClose) {
            Router.go('/secured/order-management');
            return;
        }

        this.dispatchEvent(new Event(SingleSalesOrderView.ON_CLOSE_EVENT, {bubbles: true, cancelable: false}));
    }

    createItem(iconName: string, text: string, isChild = false) {
        const item = document.createElement('vaadin-context-menu-item');
        const icon = document.createElement('vaadin-icon');

        if (isChild) {
            icon.style.width = 'var(--lumo-icon-size-s)';
            icon.style.height = 'var(--lumo-icon-size-s)';
            icon.style.marginRight = 'var(--lumo-space-s)';
        }

        if (text && text == 'Close') {
            icon.style.color = 'var(--lumo-error-text-color)';
        }

        icon.setAttribute('icon', `vaadin:${iconName}`);
        item.appendChild(icon);
        if (text) {
            item.appendChild(document.createTextNode(text));
        }
        return item;
    }

    itemSelected(evt: MenuBarItemSelectedEvent) {
        const item = evt.detail.value;
        switch (item.text) {
            case SingleSalesOrderView.ADD_ORDER_PAYMENT:
                this.recordPayment();
                break;
            case SingleSalesOrderView.READY_FOR_DISPATCH:
                this.initMarkAsreadyForDispatch();
                break;
            case SingleSalesOrderView.CREATE_EXCHAGE:
                this.exchageOrder();
                break;
            case SingleSalesOrderView.EDIT_SHIPPING_DETAILS:
            case SingleSalesOrderView.ADD_SHIPPING_DETAILS:
                this.editShippingDetails();
                break;
            case SingleSalesOrderView.INVOICE_PRINT_ITEM:
                this.printInvoice();
                break;
            case SingleSalesOrderView.INVOICE_EMAIL_ITEM:
                this.sendInvoiceMail();
                break;
            case SingleSalesOrderView.INVOICE_PULL_ITEM:
                this.pullInvoice();
                break;
            case SingleSalesOrderView.PAYMENT_LINK_COPY:
                this.copyPaymentLinkToClipboard();
                break;
            case SingleSalesOrderView.PAYMENT_LINK_EMAIL:
                this.sendPaymentLinkToCustomer();
                break;
            case SingleSalesOrderView.PAYMENT_LINK_OPEN:
                this.openPaymentLink();
                break;
            case SingleSalesOrderView.PRINT_PACKAGING_SLIP:
                OrderUtils.printPackagingSlip(this.order);
                break;
        }
    }

    recordPayment() {
        this.customerPaymentBinder.clear();
        this.customerPaymentDialogShow = true;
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

    async sendInvoiceMail() {
        const result = await AdminSalesOrderEndpoint.emailInvoiceForOrder(this.order.id!);
        if (result) {
            AppNotification.showSuccess('Invoice sent to customer');
        }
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

    pullInvoice() {
        var path = AdminSalesOrderEndpoint.pullInvoiceForOrder(this.order.id);
        path.then((value) => {
            var url = '/app_uploads/invoices/' + value.replace(/^.*[\\\/]/, '');
            window.open(url, '_blank')!.focus();
        });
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
            AppNotification.showSuccess('Details sucessfully updated!');
            this.loadOrder();
            this.showShippingDetails = false;
        }

        this.savingShippingDetails = false;
    }

    exchageOrder() {
        Router.go('/secured/new-exchage-order-view/' + this.order.id);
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

    selectedChanged(evt: CustomEvent) {
        console.log(evt.detail.value);
        this.showSalesOrder = evt.detail.value == 0;
        this.showExchangeOrder = evt.detail.value == 1;
    }

    async loadOrder() {
        if (this.loadingData) {
            return;
        }

        this.loadingData = true;

        if (!this.orderId || isNaN(this.orderId) || +this.orderId < 0) {
            this.loadingData = false;
            return;
        }

        this.order = await AdminSalesOrderEndpoint.get(this.orderId);
        let result = await AdminSalesOrderEndpoint.getSalesReturn(this.orderId);
        if (result?.result) {
            this.salesReturn = result.resultData!;
        }
        this.loadingData = false;
    }

    async saveCustomerPayment() {
        if (this.savingShippingDetails) {
            return;
        }

        if (!this.order) {
            return;
        }

        this.savingShippingDetails = true;
        let validate = await this.customerPaymentBinder.validate();
        if (validate.length > 6) {
            AppNotification.showError("Please correct errors");
            this.savingShippingDetails = false;
            return;
        }

        const customerPayment = this.customerPaymentBinder.value;

        if (!customerPayment.amount || customerPayment.amount! > this.order.totalAmount!) {
            AppNotification.showError("Please enter valid amount");
            this.savingShippingDetails = false;
            return;
        }

        if (!customerPayment.paymentId) {
            customerPayment.paymentId = "NA";
        }

        const result = await AdminSalesOrderEndpoint.recordPaymentForOrder(this.order.id!,
            customerPayment.amount, customerPayment.paymentMethod, customerPayment.paymentId!);

        if (result.result) {
            AppNotification.showSuccess('Details sucessfully updated!');
            this.loadOrder();
            this.customerPaymentDialogShow = false;
            this.customerPaymentBinder.clear();
        } else {
            AppNotification.showError(result.message!);
        }

        this.savingShippingDetails = false;

    }

    async connectedCallback() {
        super.connectedCallback();
        this.classList.add('w-full');
        this.dispatchCarriers = await AdminSalesOrderEndpoint.getAllAvailableCarriers();
        this.isEditorOrAdmin = appStore.isSystemAdmin || appStore.isContributor || appStore.isEditor;
        this.loadOrder();
    }

    private renderDialog = () => html`
        <vaadin-form-layout style="align-items: stretch; width: 18rem; max-width: 100%;">
            <vaadin-number-field label="Enter Amount"
                                 max="${this.order.totalAmount}"
                                 ${field(this.customerPaymentBinder.model.amount)}></vaadin-number-field>
            <vaadin-combo-box label="Payment Method"
                              .items="${["Cash", "Online"]}"
                              ${field(this.customerPaymentBinder.model.paymentMethod)}></vaadin-combo-box>
            <vaadin-text-field label="Reference Id (in case)"
                               ${field(this.customerPaymentBinder.model.paymentId)}></vaadin-text-field>
        </vaadin-form-layout>
    `;

    private renderFooter = () => html`
        <vaadin-button @click="${() => {
            this.customerPaymentDialogShow = false;
            this.customerPaymentBinder.clear();
        }}">Cancel
        </vaadin-button>
        <vaadin-button theme="primary" @click="${() => {
            this.saveCustomerPayment();
        }}">Add
        </vaadin-button>
    `;
}
