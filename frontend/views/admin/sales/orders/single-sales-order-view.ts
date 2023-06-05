import '@vaadin/tabs';
import '@vaadin/vaadin-tabs/vaadin-tab';
import '@vaadin/menu-bar';
import '@vaadin/details';
import SalesOrder from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrder';
import SalesOrderBackorderStatus
    from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrderBackorderStatus';
import SalesOrderRefundStatus from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrderRefundStatus';
import {
    AdminSalesOrderEndpoint,
    AdminSalesOrderRefundEndpoint,
    AdminSalesReturnEndpoint
} from 'Frontend/generated/endpoints';
import {CommonUIUtils} from 'Frontend/utils/common-ui-utils';
import {DateFormatter} from 'Frontend/utils/date-formatter';
import {View} from 'Frontend/view';
import {html} from 'lit';
import {customElement, property, state} from 'lit/decorators.js';
import type {MenuBarItem, MenuBarItemSelectedEvent} from '@vaadin/menu-bar';
import SalesOrderStatus from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrderStatus';
import {Router} from '@vaadin/router';
import {Binder, field} from '@hilla/form';
import SOShippingDetails from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SOShippingDetails';
import SOShippingDetailsModel from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SOShippingDetailsModel';
import DispatchCarrier from 'Frontend/generated/com/xor/holdall/data/model/carrier/DispatchCarrier';
import {AppNotification} from 'Frontend/utils/messages/show-notifications';
import {dialogFooterRenderer, dialogRenderer} from '@vaadin/dialog/lit.js';
import {DialogOpenedChangedEvent} from '@vaadin/dialog';
import {OrderUtils} from "Frontend/utils/order-utils";
import {appStore} from "Frontend/stores/app-store";
import SalesExchangeReturn from "Frontend/generated/com/xor/holdall/data/model/saleexchange/SalesExchangeReturn";
import SalesOrderPaymentStatus
    from "Frontend/generated/com/xor/holdall/data/model/salesorder/minimaldata/SalesOrderPaymentStatus";
import CustomerPayment from "Frontend/generated/com/xor/holdall/data/model/salesorder/payments/CustomerPayment";
import CustomerPaymentModel
    from "Frontend/generated/com/xor/holdall/data/model/salesorder/payments/CustomerPaymentModel";
import SalesOrderPackagingStatus
    from "Frontend/generated/com/xor/holdall/data/model/salesorder/minimaldata/SalesOrderPackagingStatus";
import './sales-order-view-component';
import '../salesorderpackage/sales-order-package-editor';
import '../salesorderpackage/sales-order-package-view-component';
import '../salesreturn/sales-return-editor';
import '../salesreturn/sales-return-view-component';
import '../salesrefund/sales-refund-editor';
import '../salesrefund/sales-refund-view-component';
import PaymentMethod from "Frontend/generated/com/xor/holdall/data/model/salesorder/payments/PaymentMethod";
import SalesOrderShippingStatus
    from "Frontend/generated/com/xor/holdall/data/model/salesorder/minimaldata/SalesOrderShippingStatus";
import SalesReturn from "Frontend/generated/com/xor/holdall/data/model/salesreturn/SalesReturn";
import SalesOrderRefund from "Frontend/generated/com/xor/holdall/data/model/salesrefund/SalesOrderRefund";
import jsPDF from "jspdf";
import {PdfUtils} from "Frontend/utils/pdf/PdfUtils";
import {ComboBoxSelectedItemChangedEvent} from "@vaadin/combo-box";

@customElement('single-sales-order-view')
export class SingleSalesOrderView extends View {
    public static ON_CLOSE_EVENT = 'on-close';
    public static ON_ORDER_LOAD = 'on-order-load';

    private static CREATE_PACKAGE: string = 'Create Package';
    private static CREATE_RETURN: string = 'Return Items';
    private static CREATE_REFUND: string = 'Refund Items';
    private static ADD_ORDER_PAYMENT: string = 'Add payment ';
    private static INVOICE_PRINT_ITEM: string = 'Print';
    private static INVOICE_PULL_ITEM: string = 'Pull';
    private static CREATE_EXCHANGE: string = 'Create Exchange';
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
    orderReturns: SalesReturn[] = [];

    @state()
    orderRefunds: SalesOrderRefund[] = [];

    @state()
    loadingData = false;

    @state()
    salesExchangeReturn: SalesExchangeReturn | undefined = undefined;

    // Shipping Related
    @state()
    dispatchCarriers: DispatchCarrier[] = [];

    @state()
    showShippingDetails: boolean = false;

    @state()
    savingShippingDetails: boolean = false;

    // Shipping Related End
    @state()
    isEditorOrAdmin: boolean = false;
    @state()
    customerPaymentDialogShow: boolean = false;
    @state()
    private showApproveDialog = false;

    private shippingDetailsBinder = new Binder<SOShippingDetails, SOShippingDetailsModel>(this, SOShippingDetailsModel);
    private customerPaymentBinder = new Binder<CustomerPayment, CustomerPaymentModel>(this, CustomerPaymentModel);

    @state()
    showPackageEditor: boolean = false;

    @state()
    showReturnEditor: boolean = false;

    @state()
    showRefundEditor: boolean = false;
    private cashSelected: boolean = false;

    render() {
        if (this.loadingData) {
            return html`
                <div class="xorapp-page-loading-indicator"></div>`;
        }

        let items: MenuBarItem[] = [];
        let isOrderPackaged = CommonUIUtils.getPackagingStatusFromOrder(this.order) == SalesOrderPackagingStatus.PACKAGED;
        let shippingStatus = CommonUIUtils.getShippingStatusFromOrder(this.order);
        let canRefund = (this.order.paymentStatus === SalesOrderPaymentStatus.PAID && !isOrderPackaged && shippingStatus !== SalesOrderShippingStatus.SHIPPED)

        if (this.order.paymentStatus === SalesOrderPaymentStatus.UNPAID ||
            this.order.paymentStatus === SalesOrderPaymentStatus.PARTIALLY_PAID) {
            items.push({text: SingleSalesOrderView.ADD_ORDER_PAYMENT});

            if (this.order.paymentInfo.paymentMethod === PaymentMethod.ONLINE) {
                items.push({
                    text: 'Payment Link',
                    children: [
                        {text: SingleSalesOrderView.PAYMENT_LINK_EMAIL},
                        {text: SingleSalesOrderView.PAYMENT_LINK_OPEN},
                        {text: SingleSalesOrderView.PAYMENT_LINK_COPY},
                    ],
                });
            }
        }

        if (canRefund) {
            items.push({text: SingleSalesOrderView.CREATE_REFUND});
            // items.push({text: SingleSalesOrderView.CREATE_EXCHANGE});
        }

        if (this.order.orderStatus == SalesOrderStatus.PROCESSING || this.order.orderStatus == SalesOrderStatus.ON_HOLD) {
            if (!isOrderPackaged) {
                items.push({text: SingleSalesOrderView.CREATE_PACKAGE});
            }

            if (this.order.orderStatus)
                items.push({
                    text: 'Invoice',
                    children: [
                        {text: SingleSalesOrderView.INVOICE_PRINT_ITEM},
                        {text: SingleSalesOrderView.INVOICE_PULL_ITEM},
                    ],
                });
        }

        if (shippingStatus !== SalesOrderShippingStatus.NOT_SHIPPED) {
            items.push({text: SingleSalesOrderView.CREATE_RETURN});
            // items.push({text: SingleSalesOrderView.CREATE_EXCHANGE});
        }

        if (this.showPackageEditor && this.order) {
            return html`
                <sales-order-package-editor .order="${this.order}"
                                            @on-close="${() => this.closePackageEditor()}"
                                            @on-saved="${() => {
                                                this.closePackageEditor();
                                                this.loadOrder().then();
                                            }}"></sales-order-package-editor>`;
        }

        if (this.showReturnEditor && this.order) {
            return html`
                <sales-return-editor .order="${this.order}"
                                     @on-close="${() => this.closeReturnEditor()}"
                                     @on-saved="${() => {
                                         this.closeReturnEditor();
                                         this.loadOrder().then();
                                     }}"
                ></sales-return-editor>`;
        }

        if (this.showRefundEditor && this.order) {
            return html`
                <sales-refund-editor .order="${this.order}"
                                     @on-close="${() => this.showRefundEditor = false}"
                                     @on-saved="${() => {
                                         this.showRefundEditor = false;
                                         this.loadOrder().then();
                                     }}"
                ></sales-refund-editor>`;
        }


        return html`
            <div class="p-m pl-l pr-l bg-base flex mb-xs shadow-xs items-center justify-between">
                <div class="flex flex-col">
                    <div>
                        <span class="mt-xs mb-xs"
                              theme="${CommonUIUtils.getThemeByPaymentStatus('badge small', this.order.paymentStatus)}"> ${this.order.paymentStatus} </span>
                    </div>
                    <div>
                        <span class="mt-xs mb-xs"
                              theme="${CommonUIUtils.getThemeByStatus('badge small', this.order.orderStatus)}"> ${this.order.orderStatus} </span>
                        ${this.order.isExchangeOrder
                                ? html`<span class="mt-xs mb-xs ml-xs"
                                             theme="badge contrast primary small"> EXCHANGE ORDER </span>`
                                : html``}
                        ${this.order.refundStatus !== SalesOrderRefundStatus.NO_REFUND
                                ? html`<span
                                        class="mt-xs mb-xs ml-xs"
                                        theme="${CommonUIUtils.getThemeByRefundStatus('badge small', this.order.refundStatus)}"> ${this.order.refundStatus} </span>`
                                : ''}
                        ${this.order.backorderStatus !== SalesOrderBackorderStatus.IN_STOCK_ORDER
                                ? html`<span class="mt-xs mb-xs"
                                             theme="badge small"> ${this.order.backorderStatus} </span>`
                                : ''}
                    </div>

                    <h4 class="m-0 font-normal">Order #${this.order.orderNo}</h4>
                    <span class="text-s text-secondary"> 
                        ${DateFormatter.formatDateFromStr(this.order.creationDate!) + ' @ ' + DateFormatter.formatTimeFromStr(this.order.creationDate!)} 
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

            <vaadin-tabsheet>
                <vaadin-tabs slot="tabs">
                    <vaadin-tab id="sales-order-tab">
                        ${this.salesExchangeReturn ? 'Exchange Order Details' : 'Order Details'}
                    </vaadin-tab>
                    ${this.salesExchangeReturn ? html`
                        <vaadin-tab id="original-order-tab">Original order</vaadin-tab>` : html``}
                    ${this.orderRefunds && this.orderRefunds.length > 0 ? html`
                        <vaadin-tab id="refunds-tab">
                            <div class="flex gap-m items-center justify-center">
                                <span>Refunds</span>
                                <span theme="ml-m badge small">${this.orderRefunds.length}</span>
                            </div>
                        </vaadin-tab>` : html``}
                    ${this.order.packages && this.order.packages.length > 0 ? html`
                        <vaadin-tab id="packages-tab">
                            <div class="flex gap-m items-center justify-center">
                                <span>Packages</span>
                                <span theme="ml-m badge small">${this.order.packages.length}</span>
                            </div>
                        </vaadin-tab>` : html``}
                    ${this.orderReturns && this.orderReturns.length > 0 ? html`
                        <vaadin-tab id="returns-tab">
                            <div class="flex gap-m items-center justify-center">
                                <span>Returns</span>
                                <span theme="ml-m badge small">${this.orderReturns.length}</span>
                            </div>
                        </vaadin-tab>` : html``}

                </vaadin-tabs>
                <div tab="sales-order-tab">
                    <sales-order-view-component
                            .showOrderNo=${false}
                            .showActionButtons=${false}
                            .order=${this.order}
                            .salesReturn=${this.salesExchangeReturn}
                            .componentTopGap="${'234px'}">
                    </sales-order-view-component>
                </div>
                ${this.salesExchangeReturn ? html`
                    <div tab="original-order-tab">
                        <sales-order-view-component
                                .order=${this.salesExchangeReturn?.forOrder!}
                                .salesReturn=${this.salesExchangeReturn}
                                .componentTopGap=${this.salesExchangeReturn ? '257px' : '213px'}
                        ></sales-order-view-component>
                    </div>
                ` : ''}

                ${this.orderRefunds && this.orderRefunds.length > 0 ? html`
                    <div tab="refunds-tab">
                        <vaadin-accordion>
                            ${this.orderRefunds.map((salesRefund, index) => {
                                if (!salesRefund) {
                                    return '';
                                }

                                return html`
                                    <vaadin-accordion-panel theme="filled">
                                        <div slot="summary" class="text-l font-bold flex gap-m">
                                            <span> Refund No: ${salesRefund.salesRefundNo}</span>
                                        </div>
                                        <so-refund-view-component
                                                @on-deleted="${() => this.loadOrder()}"
                                                .salesRefund="${salesRefund}"></so-refund-view-component>
                                    </vaadin-accordion-panel>`;
                            })}

                        </vaadin-accordion>


                    </div>` : html``}

                ${this.order.packages && this.order.packages.length > 0 ? html`
                    <div tab="packages-tab">
                        <vaadin-accordion>
                            ${this.order.packages.map((salesPackage, index) => {
                                if (!salesPackage) {
                                    return '';
                                }

                                return html`
                                    <vaadin-accordion-panel theme="filled">
                                        <div slot="summary" class="text-l font-bold flex gap-m">
                                            <span> Package No: ${salesPackage.packageNo}</span>
                                        </div>
                                        <so-package-view-component
                                                @on-deleted="${() => this.loadOrder()}"
                                                @on-reloaded="${() => this.loadOrder()}"
                                                .soPackage="${salesPackage}"></so-package-view-component>
                                    </vaadin-accordion-panel>`;
                            })}

                        </vaadin-accordion>


                    </div>` : html``}

                ${this.orderReturns && this.orderReturns.length > 0 ? html`
                    <div tab="returns-tab">
                        <vaadin-accordion>
                            ${this.orderReturns.map((salesReturn, index) => {
                    if (!salesReturn) {
                        return '';
                    }

                    return html`
                                    <vaadin-accordion-panel theme="filled">
                                        <div slot="summary" class="text-l font-bold flex gap-m">
                                            <span> Return No: ${salesReturn.salesReturnNo}</span>
                                        </div>
                                        <so-return-view-component
                                                @on-deleted="${() => this.loadOrder()}"
                                                .salesReturn="${salesReturn}"></so-return-view-component>
                                    </vaadin-accordion-panel>`;
                })}

                        </vaadin-accordion>


                    </div>` : html``}

            </vaadin-tabsheet>

            <vaadin-dialog
                    header-title="${`Please confirm`}"
                    .opened="${this.showApproveDialog}"
                    @opened-changed="${(e: DialogOpenedChangedEvent) => (this.showApproveDialog = e.detail.value)}"
                    ${dialogRenderer(() => html`Are you sure you want to process this order without payment of ${OrderUtils.calculateAmountToPay(this.order, this.salesExchangeReturn!)}?`, [])}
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
                    header-title="Add Payment for ${this.order.orderNo}"
                    .opened="${this.customerPaymentDialogShow}"
                    @opened-changed="${(event: DialogOpenedChangedEvent) => {
                        this.customerPaymentDialogShow = event.detail.value;
                    }}"
                    ${dialogRenderer(this.renderDialog, [this.savingShippingDetails, this.cashSelected])}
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
            case SingleSalesOrderView.CREATE_PACKAGE:
                this.createNewPackage();
                break;
            case SingleSalesOrderView.CREATE_RETURN:
                this.createNewSalesReturn();
                break;
            case SingleSalesOrderView.CREATE_REFUND:
                this.createNewRefund();
                break;
            case SingleSalesOrderView.CREATE_EXCHANGE:
                this.exchangeOrder();
                break;
            case SingleSalesOrderView.INVOICE_PRINT_ITEM:
                this.printInvoice();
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
        if (!this.order) {
            return;
        }

        const doc = new jsPDF("p", "px", [5000, PdfUtils.PAGE_WIDTH_IN_PX]);
        let height = PdfUtils.calculateOrderHeight(this.order, doc);
        const finalDoc = new jsPDF("p", "px", [height, PdfUtils.PAGE_WIDTH_IN_PX]);
        console.warn(finalDoc.internal.pageSize.width);
        console.warn(finalDoc.internal.pageSize.height);
        PdfUtils.setupFonts(finalDoc);
        PdfUtils.printOrderData(this.order, finalDoc);

        window.open(finalDoc.output("bloburl"), "_blank");
    }

    pullInvoice() {
        var path = AdminSalesOrderEndpoint.pullInvoiceForOrder(this.order.id);
        path.then((value) => {
            var url = '/app_uploads/invoices/' + value.replace(/^.*[\\\/]/, '');
            window.open(url, '_blank')!.focus();
        });
    }

    exchangeOrder() {
        Router.go('/secured/new-exchage-order-view/' + this.order.id);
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
        this.orderReturns = await AdminSalesReturnEndpoint.findAllByForOrderId(this.orderId);
        this.orderRefunds = await AdminSalesOrderRefundEndpoint.findAllByForOrderId(this.orderId);
        let result = await AdminSalesOrderEndpoint.getSalesReturn(this.orderId);
        if (result?.result) {
            this.salesExchangeReturn = result.resultData!;
        }
        this.dispatchEvent(new Event(SingleSalesOrderView.ON_ORDER_LOAD, {bubbles: true, cancelable: false}));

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
            AppNotification.showSuccess('Details successfully updated!');
            await this.loadOrder();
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
        await this.loadOrder();
    }

    private renderDialog = () => {
        let amountPaid = CommonUIUtils.calculateSalesOrderTotalPaidAmount(this.order);
        let amountPayable = this.order.totalAmount! - amountPaid;
        let currentPayment = this.customerPaymentBinder.value;
        let returnToCustomer = currentPayment.cashPaidByCustomer - amountPayable;
        return html`
            <div class="p-m bg-primary-10 border border-primary-50 rounded-s text-success flex flex-col text-l font-bold">
                <span>Order Total: ${CommonUIUtils.formatToCurrencyStandard(this.order.totalAmount!)}</span>
                ${amountPaid > 0 ? html`<span
                        class="text-primary">Amount Paid: ${CommonUIUtils.formatToCurrencyStandard(amountPaid)}</span>` : ''}
                <span class="text-error">Amount Payable: ${CommonUIUtils.formatToCurrencyStandard(amountPayable)}</span>
            </div>
            <vaadin-form-layout style="align-items: stretch; width: 18rem; max-width: 100%;">
                <vaadin-number-field label="Enter Amount"
                                     .max="${amountPayable}"
                                     ${field(this.customerPaymentBinder.model.amount)}
                                     ${field(this.customerPaymentBinder.model.cashPaidByCustomer)}
                ></vaadin-number-field>
                <vaadin-combo-box label="Payment Method"
                                  .items="${["Cash", "Online"]}"
                                  ${field(this.customerPaymentBinder.model.paymentMethod)}
                                  @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<string>) => {
                                      this.cashSelected = evt.detail.value ? evt.detail.value.toLowerCase() === "cash" : false;
                                  }}"
                ></vaadin-combo-box>
                <vaadin-text-field class="${this.cashSelected ? 'hidden' : ''}" label="Reference Id (in case)"
                                   ${field(this.customerPaymentBinder.model.paymentId)}></vaadin-text-field>
            </vaadin-form-layout>
        `
    };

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

    private createNewPackage() {
        if (CommonUIUtils.getPackagingStatusFromOrder(this.order) === SalesOrderPackagingStatus.PACKAGED) {
            return;
        }

        this.showPackageEditor = true;
    }

    private createNewSalesReturn() {
        if (CommonUIUtils.getShippingStatusFromOrder(this.order) === SalesOrderShippingStatus.NOT_SHIPPED) {
            return;
        }

        this.showReturnEditor = true;
    }

    private createNewRefund() {
        if (this.order.paymentStatus !== SalesOrderPaymentStatus.PAID) {
            AppNotification.showError("Unpaid orders can not be refunded, please cancel the order instead.");
            return;
        }

        if (CommonUIUtils.getShippingStatusFromOrder(this.order) === SalesOrderShippingStatus.SHIPPED) {
            AppNotification.showError("Shipped orders can not be refunded, please create a sales return to process refund.");
            return;
        }

        if (CommonUIUtils.getPackagingStatusFromOrder(this.order) === SalesOrderPackagingStatus.PACKAGED) {
            AppNotification.showError("Packed orders can not be refunded, please delete the packages to process refund.");
            return;
        }

        this.showRefundEditor = true;
    }

    private closePackageEditor() {
        this.showPackageEditor = false;
    }

    private closeReturnEditor() {
        this.showReturnEditor = false;
    }

}