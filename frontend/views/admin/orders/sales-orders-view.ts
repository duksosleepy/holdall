import {Binder, field} from '@hilla/form';
import '@vaadin/button';
import '@vaadin/context-menu';
import {DatePickerValueChangedEvent} from '@vaadin/date-picker';
import '@vaadin/date-time-picker';
import '@vaadin/dialog';
import '@vaadin/grid';
import {Grid, GridDataProvider, GridDataProviderCallback, GridDataProviderParams} from '@vaadin/grid';
import type {GridColumnBodyLitRenderer} from '@vaadin/grid/lit.js';
import {columnBodyRenderer} from '@vaadin/grid/lit.js';
import '@vaadin/grid/vaadin-grid-selection-column.js';
import '@vaadin/horizontal-layout';
import '@vaadin/icon';
import '@vaadin/icons';
import '@vaadin/menu-bar';
import {MenuBarItem, MenuBarItemSelectedEvent} from '@vaadin/menu-bar';
import {Router} from '@vaadin/router';
import '@vaadin/text-field';
import {TextField} from '@vaadin/text-field';
import '@vaadin/vertical-layout';
import {differenceInHours, differenceInMinutes, format, isAfter, isBefore, parseISO} from 'date-fns';
import DispatchCarrier from 'Frontend/generated/com/xor/holdall/data/model/carrier/DispatchCarrier';
import SalesOrderMinimalData
    from 'Frontend/generated/com/xor/holdall/data/model/salesorder/minimaldata/SalesOrderMinimalData';
import SalesOrderRefundStatus from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrderRefundStatus';
import SalesOrderStatus from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrderStatus';
import SOShippingDetails from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SOShippingDetails';
import SOShippingDetailsModel from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SOShippingDetailsModel';
import SalesOrderFilters from 'Frontend/generated/com/xor/holdall/data/service/salesorder/SalesOrderFilters';
import Pageable from 'Frontend/generated/dev/hilla/mappedtypes/Pageable';
import {AdminSalesOrderEndpoint, WarehouseEndpoint} from 'Frontend/generated/endpoints';
import {appStore} from 'Frontend/stores/app-store';
import {CommonUIUtils} from 'Frontend/utils/common-ui-utils';
import {DateFormatter} from 'Frontend/utils/date-formatter';
import {AppNotification} from 'Frontend/utils/messages/show-notifications';
import {View} from 'Frontend/view';
import {html, render} from 'lit';
import {customElement, property, query, state} from 'lit/decorators.js';
import {guard} from 'lit/directives/guard.js';
import '../../../components/confirm-dailog';
import './packaging-slip/packaging-slip-view-component';
import './single-sales-order-view';
import Warehouse from "Frontend/generated/com/xor/holdall/data/model/warehouse/Warehouse";
import SalesOrderPaymentStatus
    from "Frontend/generated/com/xor/holdall/data/model/salesorder/minimaldata/SalesOrderPaymentStatus";
import CustomerPayment from "Frontend/generated/com/xor/holdall/data/model/salesorder/payments/CustomerPayment";
import CustomerPaymentModel
    from "Frontend/generated/com/xor/holdall/data/model/salesorder/payments/CustomerPaymentModel";
import {DialogOpenedChangedEvent} from "@vaadin/dialog";
import {dialogFooterRenderer, dialogRenderer} from '@vaadin/dialog/lit.js';

@customElement('sales-orders-view')
export class SalesOrdersView extends View {
    private static RECORD_PAYMENT: string = 'Add Payment';
    private static VIEW_ITEM: string = 'View';
    private static PRINT_PACKAGING_SLIP_ITEM: string = 'Print Packaging Slip';
    private static PRINT_INVOICE_ITEM: string = 'Print Invoice';
    private static EMAIL_INVOICE_ITEM: string = 'Email Invoice';
    private static PULL_INVOICE_ITEM: string = 'Pull Invoice';
    private static EDIT_DISPATCH_DETAILS_ITEM: string = 'Edit Dispatch Details';
    private static INIT_EXCHANGE_ITEM: string = 'Create Exchange';

    filter = '';
    startDate = '';
    endDate = '';
    orderStatusFiler: SalesOrderStatus[] = [];
    showExchangeOrders: boolean | undefined = undefined;

    @state()
    currentTab: string = '';

    @property({
        reflect: true,
    })
    selectedTab: any = '0';

    @state()
    gridData: SalesOrderMinimalData[] = [];

    @state()
    dispatchCarriers: DispatchCarrier[] = [];
    @state()
    showShippingDetails: boolean = false;
    @state()
    customerPaymentDialogShow: boolean = false;
    @state()
    showReadyForDispatchConfirmation: boolean = false;
    @state()
    savingShippingDetails: boolean = false;
    @state()
    isRefundAccess: boolean = false;
    @state()
    orderCount: number[] = [];
    @query('#orders-grid')
    ordersGrid: any;
    @query('#payment-id-field')
    paymentIdField: any;
    @query('#search-field')
    searchField: any;
    @state()
    showCancelConfirmDialog: boolean = false;
    @state()
    showPackagingConfirmDialog: boolean = false;
    @state()
    showCancelProcessingConfirmDialog: boolean = false;
    @state()
    showPaymentIdDialog: boolean = false;
    @state()
    showStatusChangeDialog: boolean = false;
    @state()
    showForceBackOrderConfirm: boolean = false;
    @state()
    viewSalesOrder: boolean = false;
    filterData: boolean = true;
    @state()
    private statusFilters = [
        SalesOrderStatus.PROCESSING,
        SalesOrderStatus.PROCESSING,
        SalesOrderStatus.READY_FOR_DISPATCH,
        SalesOrderStatus.SHIPPED,
        SalesOrderStatus.DELIVERED,
        SalesOrderStatus.ON_HOLD,
        SalesOrderStatus.PENDING_PAYMENT,
        SalesOrderStatus.CANCELLED,
        SalesOrderStatus.PAYMENT_FAILED,
    ];
    @state()
    private items: MenuBarItem[] = [
        {text: SalesOrdersView.VIEW_ITEM},
        {text: SalesOrdersView.PRINT_PACKAGING_SLIP_ITEM},
        {text: SalesOrdersView.PRINT_INVOICE_ITEM},
        {text: SalesOrdersView.EMAIL_INVOICE_ITEM},
        {text: SalesOrdersView.PULL_INVOICE_ITEM},
        {text: SalesOrdersView.EDIT_DISPATCH_DETAILS_ITEM},
        {text: SalesOrdersView.INIT_EXCHANGE_ITEM},
        {text: SalesOrdersView.RECORD_PAYMENT}
    ];
    private shippingDetailsBinder = new Binder<SOShippingDetails, SOShippingDetailsModel>(this, SOShippingDetailsModel);
    private currentProcessingOrder: SalesOrderMinimalData | undefined = undefined;
    private currentPaymentId: string | undefined = undefined;
    private warehouses: Warehouse[] = [];

    private customerPaymentBinder = new Binder<CustomerPayment, CustomerPaymentModel>(this, CustomerPaymentModel);

    constructor() {
        super();
        this.setupBinder();
    }

    setupBinder() {
        this.shippingDetailsBinder.for(this.shippingDetailsBinder.model.carrier).addValidator({
            message: 'Please select carrier name',
            validate: async (value: DispatchCarrier) => {
                return value ? true : false;
            },
            impliesRequired: true,
        });

        this.shippingDetailsBinder.for(this.shippingDetailsBinder.model.trackingNo).addValidator({
            message: 'Please enter tracking no',
            validate: async (value: string) => {
                return value ? value.length > 1 : false;
            },
            impliesRequired: true,
        });

        this.shippingDetailsBinder.for(this.shippingDetailsBinder.model.trackingNo).addValidator({
            message: 'Please enter address (=,<,> not allowed)',
            validate: async (value: string) => {
                var regex = /[=<>;`'~!@#$%^&*()-+=]/;
                const reg = new RegExp(regex);
                return value ? (value.length <= 0 ? true : !reg.test(value)) : true;
            },
            impliesRequired: true,
        });
    }

    render() {
        return html`
            <div class="${this.viewSalesOrder ? 'hidden' : ''}">
                <vaadin-tabs @selected-changed="${this.selectedChanged}" selected="${this.selectedTab}">
                    <vaadin-tab
                    >Processing &nbsp;
                        <span theme="${CommonUIUtils.getThemeByStatus('badge', SalesOrderStatus.PROCESSING)}"
                        >${this.orderCount[0]}</span
                        >
                    </vaadin-tab>
                    <vaadin-tab
                    >Exchange Orders &nbsp;
                        <span theme="${CommonUIUtils.getThemeByStatus('badge', SalesOrderStatus.PROCESSING)}"
                        >${this.orderCount[1]}</span
                        >
                    </vaadin-tab>
                    <vaadin-tab
                    >Ready For Dispatch &nbsp;
                        <span theme="${CommonUIUtils.getThemeByStatus('badge', SalesOrderStatus.READY_FOR_DISPATCH)}"
                        >${this.orderCount[2]}</span
                        >
                    </vaadin-tab>
                    <vaadin-tab
                    >Shipped&nbsp;<span theme="${CommonUIUtils.getThemeByStatus('badge', SalesOrderStatus.SHIPPED)}"
                    >${this.orderCount[3]}</span
                    ></vaadin-tab
                    >
                    <vaadin-tab
                    >Delivered&nbsp;<span theme="${CommonUIUtils.getThemeByStatus('badge', SalesOrderStatus.DELIVERED)}"
                    >${this.orderCount[4]}</span
                    ></vaadin-tab
                    >
                    <vaadin-tab
                    >On Hold&nbsp;<span theme="${CommonUIUtils.getThemeByStatus('badge', SalesOrderStatus.ON_HOLD)}"
                    >${this.orderCount[5]}</span
                    ></vaadin-tab
                    >
                    <vaadin-tab
                    >Pending Payment&nbsp;<span
                            theme="${CommonUIUtils.getThemeByStatus('badge', SalesOrderStatus.PENDING_PAYMENT)}"
                    >${this.orderCount[6]}</span
                    ></vaadin-tab
                    >
                    <vaadin-tab
                    >Cancelled Orders&nbsp;<span
                            theme="${CommonUIUtils.getThemeByStatus('badge', SalesOrderStatus.CANCELLED)}"
                    >${this.orderCount[7]}</span
                    ></vaadin-tab
                    >
                    <vaadin-tab
                    >Payment Failed&nbsp;<span
                            theme="${CommonUIUtils.getThemeByStatus('badge', SalesOrderStatus.PAYMENT_FAILED)}"
                    >${this.orderCount[8]}</span
                    ></vaadin-tab
                    >
                    <vaadin-tab
                    >All&nbsp;<span theme="${CommonUIUtils.getThemeByStatus('badge', SalesOrderStatus.PROCESSING)}"
                    >${this.orderCount[9]}</span
                    ></vaadin-tab
                    >
                </vaadin-tabs>
                <div class="flex flex-col">
                    <div class="top-bar p-l bg-base flex gap-l">
                        <vaadin-text-field
                                id="search-field"
                                placeholder="Search"
                                class="flex-1"
                                @value-changed=${(evt: CustomEvent) => {
                                    this.filter = evt.detail.value;
                                    this.filterGrid();
                                }}
                                clear-button-visible
                        >
                            <vaadin-icon slot="prefix" icon="vaadin:search"></vaadin-icon>
                        </vaadin-text-field>
                        <vaadin-date-picker
                                placeholder="Start Date"
                                @value-changed="${(evt: DatePickerValueChangedEvent) => {
                                    this.startDate = evt.detail.value;
                                    this.filterGrid();
                                }}"
                                .max="${this.endDate}"
                                clear-button-visible
                        ></vaadin-date-picker>
                        <vaadin-date-picker
                                placeholder="End Date"
                                @value-changed="${(evt: DatePickerValueChangedEvent) => {
                                    this.endDate = evt.detail.value;
                                    this.filterGrid();
                                }}"
                                .min="${this.startDate}"
                                clear-button-visible
                        ></vaadin-date-picker>
                    </div>
                    <div style="height: calc(100vh - 225px);">
                        <vaadin-grid .dataProvider=${this.dataProvider} class="h-full" id="orders-grid" .pageSize=${5}>
                            <vaadin-grid-selection-column></vaadin-grid-selection-column>
                            <vaadin-grid-column
                                    ${columnBodyRenderer(this.orderNoRenderer)}
                                    header="Order No"
                                    auto-width
                                    flex-grow="0"
                                    resizable
                            ></vaadin-grid-column>
                            <vaadin-grid-column
                                    header="Customer Details"
                                    ${columnBodyRenderer(this.nameRenderer)}
                                    flex-grow="1"
                                    auto-width
                            ></vaadin-grid-column>
                            <vaadin-grid-column header="Date"
                                                ${columnBodyRenderer(this.dateRenderer)}></vaadin-grid-column>
                            <vaadin-grid-column header="Total"
                                                ${columnBodyRenderer(this.totalAmountRenderer)}></vaadin-grid-column>
                            <vaadin-grid-column
                                    header="Status"
                                    ${columnBodyRenderer(this.statusRenderer)}
                                    auto-width
                            ></vaadin-grid-column>
                            <vaadin-grid-column
                                    header="Dispatch Details"
                                    ${columnBodyRenderer(this.dispatchRenderer)}
                                    auto-width
                            ></vaadin-grid-column>
                            <vaadin-grid-column
                                    header="Actions"
                                    width="100px"
                                    flex-grow="0"
                                    ${columnBodyRenderer(this.menuBarRenderer)}
                            ></vaadin-grid-column>
                        </vaadin-grid>
                    </div>
                </div>
            </div>

            ${this.viewSalesOrder
                    ? html`
                        <single-sales-order-view
                                orderId="${this.currentProcessingOrder!.id}"
                                .redirectOnClose="${false}"
                                @on-close="${() => this.closeCurrentOrder()}"
                        ></single-sales-order-view>`
                    : html``}
            ${this.dispatchCarriers && this.dispatchCarriers.length > 0 && this.currentProcessingOrder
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
                                .renderer="${guard([this.currentProcessingOrder], () => (root: HTMLElement) => {
                                    render(
                                            html`
                                                <vaadin-vertical-layout
                                                        style="align-items: stretch; width: 30rem; max-width: 100%;">
                                                    <h2 style="margin-top: 0;">Dispatch Details for
                                                        ${this.currentProcessingOrder!.orderNo}</h2>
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
                                            Are you sure you want to update this order
                                            ${this.currentProcessingOrder!.orderNo} to ready for
                                            dispatch?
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
            ></vaadin-dialog>

            <vaadin-dialog
                    aria-label="Order status change"
                    .opened="${this.showStatusChangeDialog}"
                    @opened-changed="${(e: CustomEvent) => (this.showStatusChangeDialog = e.detail.value)}"
                    .renderer="${guard([], () => (root: HTMLElement) => {
                        render(
                                html`
                                    <h2 style="margin: var(--lumo-space-m) 0; font-size: 1.5em; font-weight: bold;">
                                        Update order</h2>
                                    <vaadin-horizontal-layout
                                            theme="spacing"
                                            style="justify-content: flex-end; margin-top: var(--lumo-space-m);"
                                    >
                                        ${this.currentProcessingOrder?.orderStatus === SalesOrderStatus.PROCESSING
                                                ? html`
                                                    <vaadin-button
                                                            theme="error"
                                                            @click="${() => {
                                                                this.showStatusChangeDialog = false;
                                                                this.onHoldOrder();
                                                            }}"
                                                            style="align-self: flex-end;"
                                                    >
                                                        Hold order
                                                    </vaadin-button>
                                                    <vaadin-button
                                                            theme="primary error"
                                                            @click="${() => {
                                                                this.showStatusChangeDialog = false;
                                                                this.showCancelProcessingConfirmDialog = true;
                                                            }}"
                                                            style="align-self: flex-end;"
                                                    >
                                                        Cancel Order
                                                    </vaadin-button>`
                                                : html``}
                                        ${this.currentProcessingOrder?.orderStatus === SalesOrderStatus.SHIPPED
                                                ? html`
                                                    <vaadin-button
                                                            theme="primary success"
                                                            @click="${() => {
                                                                this.showStatusChangeDialog = false;
                                                                this.markOrderDelivered();
                                                            }}"
                                                            style="align-self: flex-end;"
                                                    >
                                                        Mark as Delivered
                                                    </vaadin-button>`
                                                : this.currentProcessingOrder?.orderStatus === SalesOrderStatus.PENDING_PAYMENT ||
                                                this.currentProcessingOrder?.orderStatus === SalesOrderStatus.ON_HOLD
                                                        ? html`
                                                            <vaadin-button
                                                                    theme="primary error"
                                                                    @click="${() => {
                                                                        this.showStatusChangeDialog = false;
                                                                        this.showCancelProcessingConfirmDialog = true;
                                                                    }}"
                                                                    style="align-self: flex-end;"
                                                            >
                                                                Cancel Order
                                                            </vaadin-button>
                                                            ${this.currentProcessingOrder?.orderStatus === SalesOrderStatus.PENDING_PAYMENT
                                                                    ? html`
                                                                        <vaadin-button
                                                                                theme="error"
                                                                                @click="${() => {
                                                                                    this.showStatusChangeDialog = false;
                                                                                    this.onHoldOrder();
                                                                                }}"
                                                                                style="align-self: flex-end;"
                                                                        >
                                                                            Hold order
                                                                        </vaadin-button>`
                                                                    : html``}`
                                                        : ''}
                                        ${this.currentProcessingOrder?.orderStatus === SalesOrderStatus.PAYMENT_FAILED ||
                                        this.currentProcessingOrder?.orderStatus === SalesOrderStatus.PENDING_PAYMENT ||
                                        this.currentProcessingOrder?.orderStatus === SalesOrderStatus.CANCELLED
                                                ? html`
                                                    <vaadin-button
                                                            theme="success"
                                                            @click="${() => {
                                                                this.showStatusChangeDialog = false;
                                                                this.showCollectPaymentId();
                                                            }}"
                                                            style="align-self: flex-end;"
                                                    >
                                                        Record payment manually
                                                    </vaadin-button>`
                                                : html``}
                                        <vaadin-button @click="${() => (this.showStatusChangeDialog = false)}"
                                                       style="align-self: flex-end;">
                                            Close
                                        </vaadin-button>
                                    </vaadin-horizontal-layout>
                                `,
                                root
                        );
                    })}"
            ></vaadin-dialog>
            <vaadin-dialog
                    aria-label="Mark payment failed confirm"
                    .opened="${this.showCancelConfirmDialog}"
                    @opened-changed="${(e: CustomEvent) => (this.showCancelConfirmDialog = e.detail.value)}"
                    .renderer="${guard([], () => (root: HTMLElement) => {
                        render(
                                html`
                                    <vaadin-vertical-layout theme="spacing"
                                                            style="width: 300px; max-width: 100%; align-items: stretch;">
                                        <h2 style="margin: var(--lumo-space-m) 0; font-size: 1.5em; font-weight: bold;">
                                            Are your sure you want to mark this order as cancelled?
                                        </h2>
                                        <p></p>
                                        <div>
                                            <vaadin-button
                                                    theme="primary error"
                                                    @click="${() => this.cancelOrder()}"
                                                    style="align-self: flex-end;"
                                            >
                                                Continue
                                            </vaadin-button>
                                            <vaadin-button @click="${() => (this.showCancelConfirmDialog = false)}"
                                                           style="align-self: flex-end;">
                                                Close
                                            </vaadin-button>
                                        </div>
                                    </vaadin-vertical-layout>
                                `,
                                root
                        );
                    })}"
            ></vaadin-dialog>

            <vaadin-dialog
                    aria-label="Mark payment failed confirm"
                    .opened="${this.showCancelProcessingConfirmDialog}"
                    @opened-changed="${(e: CustomEvent) => (this.showCancelProcessingConfirmDialog = e.detail.value)}"
                    .renderer="${guard([], () => (root: HTMLElement) => {
                        render(
                                html`
                                    <vaadin-vertical-layout theme="spacing"
                                                            style="width: 300px; max-width: 100%; align-items: stretch;">
                                        <h2 style="margin: var(--lumo-space-m) 0; font-size: 1.5em; font-weight: bold;">
                                            Are your sure you want to mark this order as cancelled?
                                        </h2>
                                        <p></p>
                                        <div>
                                            <vaadin-button
                                                    theme="primary error"
                                                    @click="${() => this.cancelProcessing()}"
                                                    style="align-self: flex-end;"
                                            >
                                                Continue
                                            </vaadin-button>
                                            <vaadin-button
                                                    @click="${() => (this.showCancelProcessingConfirmDialog = false)}"
                                                    style="align-self: flex-end;"
                                            >
                                                Close
                                            </vaadin-button>
                                        </div>
                                    </vaadin-vertical-layout>
                                `,
                                root
                        );
                    })}"
            ></vaadin-dialog>

            <vaadin-dialog
                    aria-label="Mark payment failed confirm"
                    .opened="${this.showPaymentIdDialog}"
                    @opened-changed="${(e: CustomEvent) => {
                        this.showPaymentIdDialog = e.detail.value;
                        if (this.showPaymentIdDialog) {
                            if (this.paymentIdField) {
                                (this.paymentIdField as HTMLInputElement).value = '';
                            }
                        }
                    }}"
                    .renderer="${guard([], () => (root: HTMLElement) => {
                        render(
                                html`
                                    <vaadin-vertical-layout theme="spacing"
                                                            style="width: 300px; max-width: 100%; align-items: stretch;">
                                        <vaadin-text-field
                                                id="payment-id-field"
                                                label="Please enter payment id"
                                                @value-changed=${(evt: CustomEvent) => (this.currentPaymentId = evt.detail.value)}
                                        ></vaadin-text-field>
                                        <p></p>
                                        <div class="gap-l" style="display: flex; justify-content: flex-end;">
                                            <vaadin-button
                                                    theme="primary"
                                                    @click="${() => {
                                                        this.showPaymentIdDialog = false;
                                                        this.reProcessRepayment();
                                                    }}"
                                                    style="align-self: flex-end;"
                                            >
                                                Continue
                                            </vaadin-button>
                                            <vaadin-button @click="${() => (this.showPaymentIdDialog = false)}"> Close
                                            </vaadin-button>
                                        </div>
                                    </vaadin-vertical-layout>
                                `,
                                root
                        );
                    })}"
            ></vaadin-dialog>
            <confirm-dialog
                    .dialogOpened=${this.showForceBackOrderConfirm}
                    @on-confirm=${() => {
                        this.reProcessPaymentForceBackOrder();
                    }}
                    @on-cancel=${() => {
                    }}
                    .message= ${'Stock not available, Do you want to place a back order?'}
                    .confirmText=${'Confirm'}
            ></confirm-dialog>

            <vaadin-dialog
                    aria-label="Packaging slip dialog"
                    .opened="${this.showPackagingConfirmDialog}"
                    @opened-changed="${(e: CustomEvent) => (this.showPackagingConfirmDialog = e.detail.value)}"
                    .renderer="${guard([this.currentProcessingOrder], () => (root: HTMLElement) => {
                        render(
                                html`
                                    <packing-slip-view-component
                                            .salesOrder="${this.currentProcessingOrder}"
                                    ></packing-slip-view-component>`,
                                root
                        );
                    })}"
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

    async saveCustomerPayment() {
        if (this.savingShippingDetails) {
            return;
        }

        if (!this.currentProcessingOrder) {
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

        if (!customerPayment.amount || customerPayment.amount! > this.currentProcessingOrder.totalAmount) {
            AppNotification.showError("Please enter valid amount");
            this.savingShippingDetails = false;
            return;
        }

        if (!customerPayment.paymentId) {
            customerPayment.paymentId = "NA";
        }

        const result = await AdminSalesOrderEndpoint.recordPaymentForOrder(this.currentProcessingOrder.id!,
            customerPayment.amount, customerPayment.paymentMethod, customerPayment.paymentId!);

        if (result.result) {
            AppNotification.showSuccess('Details sucessfully updated!');
            this.filterGrid();
            this.refreshCounts();
            this.customerPaymentDialogShow = false;
            this.customerPaymentBinder.clear();
        } else {
            AppNotification.showError(result.message!);
        }

        this.savingShippingDetails = false;

    }

    makeIcon() {
        const item = document.createElement('vaadin-context-menu-item');
        const icon = document.createElement('vaadin-icon');
        item.setAttribute('aria-label', 'More Options');
        icon.setAttribute('icon', `vaadin:ellipsis-dots-h`);
        item.appendChild(icon);
        return item;
    }

    onContextMenu(e: MouseEvent) {
        const target = e.currentTarget as Grid<SalesOrderMinimalData>;
        if (target.getEventContext(e).section !== 'body') {
            e.stopPropagation();
        }
    }

    selectedChanged(e: CustomEvent) {
        this.orderStatusFiler = [];
        if (e.detail.value < 9) {
            if (e.detail.value == 0) {
                this.showExchangeOrders = false;
            } else if (e.detail.value == 1) {
                this.showExchangeOrders = true;
            } else {
                this.showExchangeOrders = undefined;
            }
            this.orderStatusFiler.push(this.statusFilters[+e.detail.value]);
        }

        if (this.searchField) {
            this.filterData = false;
            (this.searchField as TextField).clear();
            this.filterData = true;
        }

        this.filterGrid();
        this.currentTab = e.detail.value;
        history.pushState(
            {selectedTab: e.detail.value},
            appStore.currentViewTitle,
            '/secured/order-management?selectedTab=' + e.detail.value
        );
    }

    itemSelected(evt: MenuBarItemSelectedEvent, salesOrder: SalesOrderMinimalData) {
        const item = evt.detail.value;
        switch (item.text) {
            case SalesOrdersView.RECORD_PAYMENT:
                this.recordPayment(salesOrder);
                break;
            case SalesOrdersView.VIEW_ITEM:
                this.viewOrder(salesOrder);
                break;
            case SalesOrdersView.PRINT_PACKAGING_SLIP_ITEM:
                this.printPackagingSlip(salesOrder);
                break;
            case SalesOrdersView.PRINT_INVOICE_ITEM:
                this.printInvoice(salesOrder);
                break;
            case SalesOrdersView.EMAIL_INVOICE_ITEM:
                this.sendInvoiceMail(salesOrder);
                break;
            case SalesOrdersView.PULL_INVOICE_ITEM:
                this.pullInvoice(salesOrder);
                break;
            case SalesOrdersView.EDIT_DISPATCH_DETAILS_ITEM:
                this.editShippingDetails(salesOrder);
                break;
            case SalesOrdersView.INIT_EXCHANGE_ITEM:
                this.exchageOrder(salesOrder);
                break;
        }
    }

    statusChangeDialog(salesOrder: SalesOrderMinimalData) {
        if (
            (salesOrder.orderStatus === SalesOrderStatus.PROCESSING ||
                salesOrder.orderStatus === SalesOrderStatus.SHIPPED ||
                salesOrder.orderStatus === SalesOrderStatus.PENDING_PAYMENT ||
                salesOrder.orderStatus === SalesOrderStatus.ON_HOLD ||
                salesOrder.orderStatus === SalesOrderStatus.CANCELLED ||
                salesOrder.orderStatus === SalesOrderStatus.PAYMENT_FAILED) &&
            this.isRefundAccess
        ) {
            this.currentProcessingOrder = salesOrder;
            this.showStatusChangeDialog = true;
        }
    }

    async markOrderDelivered() {
        if (!this.currentProcessingOrder) {
            return;
        }

        var result = await AdminSalesOrderEndpoint.markOrderDelivered(this.currentProcessingOrder.id);
        AppNotification.showSuccess('Order status of ' + this.currentProcessingOrder.orderNo + ' is updated to delivered.');
        if (result) {
            await this.refreshOrder(result);
        }
        this.currentProcessingOrder = undefined;
        this.showCancelConfirmDialog = false;
    }

    async cancelProcessing() {
        if (!this.currentProcessingOrder) {
            return;
        }

        if (this.currentProcessingOrder.orderStatus === SalesOrderStatus.PENDING_PAYMENT) {
            await this.cancelOrder();
            this.showCancelProcessingConfirmDialog = false;
            return;
        }

        var result = await AdminSalesOrderEndpoint.cancelOrderFromProcessing(this.currentProcessingOrder.id);
        AppNotification.showSuccess('Order ' + this.currentProcessingOrder.orderNo + ' is cancelled');
        if (result) {
            await this.refreshOrder(result);
        }
        this.currentProcessingOrder = undefined;
        this.showCancelProcessingConfirmDialog = false;
    }

    async cancelOrder() {
        if (!this.currentProcessingOrder) {
            return;
        }

        var result = await AdminSalesOrderEndpoint.cancelOrder(this.currentProcessingOrder.id);
        AppNotification.showSuccess('Order ' + this.currentProcessingOrder.orderNo + ' is cancelled');
        if (result) {
            await this.refreshOrder(result);
        }
        this.currentProcessingOrder = undefined;
        this.showCancelConfirmDialog = false;
    }

    showCollectPaymentId() {
        this.showPaymentIdDialog = true;
    }

    async reProcessRepayment() {
        if (!this.currentProcessingOrder && (!this.currentPaymentId || this.currentPaymentId.length <= 0)) {
            return;
        }

        var result = await AdminSalesOrderEndpoint.processPayment(
            this.currentProcessingOrder!.id,
            this.currentPaymentId!,
            false,
            true
        );

        if (!result?.result) {
            this.showForceBackOrderConfirm = true;
            return;
        }

        if (result) {
            await this.refreshOrder(result.resultData!);
        }

        this.currentProcessingOrder = undefined;
        this.currentPaymentId = '';
    }

    async reProcessPaymentForceBackOrder() {
        var result = await AdminSalesOrderEndpoint.processPayment(
            this.currentProcessingOrder!.id,
            this.currentPaymentId!,
            true,
            true
        );

        if (result?.result) {
            AppNotification.showSuccess('Order converted successfully');
            this.refreshOrder(result.resultData!);
            if (this.paymentIdField) {
                (this.paymentIdField as HTMLInputElement).value = '';
            }
        } else {
            AppNotification.showError(result?.message!);
        }
    }

    async onHoldOrder() {
        if (!this.currentProcessingOrder) {
            return;
        }

        var result = await AdminSalesOrderEndpoint.onHoldOrder(this.currentProcessingOrder.id);
        if (result) {
            await this.refreshOrder(result);
        }
        AppNotification.showSuccess('Order ' + this.currentProcessingOrder.orderNo + ' is converted to on hold');
        this.currentProcessingOrder = undefined;
        this.showCancelConfirmDialog = false;
    }

    async refreshOrder(result: SalesOrderMinimalData) {
        this.gridData.forEach((order, index) => {
            if (order.id == result.id!) {
                this.gridData[index] = result;
            }
        });

        this.filterGrid();
        this.refreshCounts();
    }

    printInvoice(salesOrder: SalesOrderMinimalData) {
        if (salesOrder.invoicePath && salesOrder.invoicePath.length > 0) {
            var url = '/app_uploads/invoices/' + salesOrder.invoicePath.replace(/^.*[\\\/]/, '');
            window.open(url, '_blank')!.focus();
        } else {
            var path = AdminSalesOrderEndpoint.pullInvoiceForOrder(salesOrder.id);
            path.then((value) => {
                var url = '/app_uploads/invoices/' + value.replace(/^.*[\\\/]/, '');
                window.open(url, '_blank')!.focus();
            });
        }
    }

    pullInvoice(salesOrder: SalesOrderMinimalData) {
        var path = AdminSalesOrderEndpoint.pullInvoiceForOrder(salesOrder.id);
        path.then((value) => {
            var url = '/app_uploads/invoices/' + value.replace(/^.*[\\\/]/, '');
            window.open(url, '_blank')!.focus();
        });
    }

    printPackagingSlip(salesOrder: SalesOrderMinimalData) {
        if (salesOrder.packagingSlipPath && salesOrder.packagingSlipPath.length > 0) {
            var url = '/app_uploads/packaging_slips/' + salesOrder.packagingSlipPath.replace(/^.*[\\\/]/, '');
            window.open(url, '_blank')!.focus();
        } else {
            var path = AdminSalesOrderEndpoint.pullPackagingSlipForOrder(salesOrder.id);
            path.then((value) => {
                var url = '/app_uploads/packaging_slips/' + value.replace(/^.*[\\\/]/, '');
                window.open(url, '_blank')!.focus();
            });
        }

        // this.currentProcessingOrder = salesOrder;
        // this.showPackagingConfirmDialog = true;
    }

    closeCurrentOrder() {
        this.currentProcessingOrder = undefined;
        this.viewSalesOrder = false;
        history.pushState(
            {selectedTab: this.currentTab},
            appStore.currentViewTitle,
            '/secured/order-management?selectedTab=' + this.currentTab
        );
    }

    viewOrder(salesOrder: SalesOrderMinimalData) {
        this.currentProcessingOrder = salesOrder;
        this.viewSalesOrder = true;
        history.pushState('', appStore.currentViewTitle, '/secured/single-order-view/' + this.currentProcessingOrder.id);

        // Router.go('/secured/single-order-view/' + salesOrder.id);
    }

    exchageOrder(salesOrder: SalesOrderMinimalData) {
        Router.go('/secured/new-exchage-order-view/' + salesOrder.id);
    }

    initMarkAsreadyForDispatch(salesOrder: SalesOrderMinimalData) {
        this.currentProcessingOrder = salesOrder;
        this.showReadyForDispatchConfirmation = true;
    }

    initShippingDetails(salesOrder: SalesOrderMinimalData) {
        if (!this.dispatchCarriers || this.dispatchCarriers.length <= 0) {
            AppNotification.showError('Please add dispatch carrieres!');
            return;
        }
        this.currentProcessingOrder = salesOrder;
        this.showShippingDetails = true;
    }

    recordPayment(salesOrder: SalesOrderMinimalData) {
        this.currentProcessingOrder = salesOrder;
        this.customerPaymentBinder.clear();
        this.customerPaymentDialogShow = true;
    }

    editShippingDetails(salesOrder: SalesOrderMinimalData) {
        this.currentProcessingOrder = salesOrder;
        this.shippingDetailsBinder.read(salesOrder.shippingDetails);
        this.showShippingDetails = true;
    }

    async sendInvoiceMail(salesOrder: SalesOrderMinimalData) {
        const result = await AdminSalesOrderEndpoint.emailInvoiceForOrder(salesOrder.id!);
        if (result) {
            AppNotification.showSuccess('Invoice sent to customer');
        }
    }

    async markCurrentSelectedToReadyForDispatch() {
        if (this.savingShippingDetails) {
            return;
        }

        if (!this.currentProcessingOrder) {
            return;
        }

        this.savingShippingDetails = true;
        const result = await AdminSalesOrderEndpoint.markAsReadyForDispatch(this.currentProcessingOrder.id);
        if (result.result) {
            AppNotification.showSuccess('Order successfully updated');
            this.filterGrid();
            this.refreshCounts();
            this.showReadyForDispatchConfirmation = false;
        } else {
            AppNotification.showError(result.message!);
        }

        this.savingShippingDetails = false;
    }

    async saveShippingDetails() {
        if (this.savingShippingDetails) {
            return;
        }

        if (!this.currentProcessingOrder) {
            return;
        }

        var validate = await this.shippingDetailsBinder.validate();
        if (validate.length > 0) {
            return;
        }

        this.savingShippingDetails = true;
        const shippingDetails = this.shippingDetailsBinder.value;
        const result = await AdminSalesOrderEndpoint.addShippingDetails(shippingDetails, this.currentProcessingOrder.id!);

        if (result.result) {
            AppNotification.showSuccess('Details sucessfully updated!');
            this.filterGrid();
            this.refreshCounts();
            this.showShippingDetails = false;
        } else {
            AppNotification.showError(result.message!);
        }

        this.savingShippingDetails = false;
    }

    clearShippingDetailsForm() {
        this.shippingDetailsBinder.clear();
    }

    dataProvider: GridDataProvider<SalesOrderMinimalData> = async (
        params: GridDataProviderParams<SalesOrderMinimalData>,
        callback: GridDataProviderCallback<SalesOrderMinimalData>
    ) => {
        var soFilters: SalesOrderFilters = {
            filter: this.filter ? this.filter : '',
            startDateFilter: this.startDate ? this.startDate : '',
            endDateFilter: this.endDate ? this.endDate : '',
            orderStatus: this.orderStatusFiler,
            showExchangeOrders: this.showExchangeOrders,
            warehouses: this.warehouses
        };

        var page: Pageable = {
            pageNumber: params.page,
            pageSize: params.pageSize,
            sort: {
                orders: [],
            },
        };

        var gridData = await AdminSalesOrderEndpoint.listPageableMinData(soFilters, page);
        var itemCount = await AdminSalesOrderEndpoint.count(soFilters);
        callback(gridData, itemCount);
    };

    filterGrid() {
        if (!this.filterData) {
            return;
        }

        (this.ordersGrid as Grid).clearCache();
    }

    betweenDate(so: SalesOrderMinimalData, startDateStr: string, endDateStr: string): boolean {
        var orderDate = parseISO(so.creationDate!);
        var startDate =
            startDateStr && startDateStr.length > 0 ? parseISO(startDateStr!) : new Date(1990, 1, 1, 0, 0, 0, 0);
        var endDate = endDateStr && endDateStr.length > 0 ? parseISO(endDateStr!) : Date.now();

        return isAfter(orderDate, startDate) && isBefore(orderDate, endDate);
    }

    hasStatus(so: SalesOrderMinimalData, searchTerm: SalesOrderStatus[]): boolean {
        if (searchTerm && searchTerm.length > 0) {
            return searchTerm.includes(so.orderStatus);
        } else {
            return true;
        }
    }

    hasSearchTerm(so: SalesOrderMinimalData, searchTerm: string): boolean {
        return (
            so.id?.toString() === searchTerm ||
            so.orderNo! === searchTerm ||
            so.customerName.toLowerCase().includes(searchTerm)
        );
    }

    async firstUpdated() {
        await this.refreshGridData();
    }

    async refreshGridData() {
        // if (this.showProcessingGridData) {
        //   return;
        // }

        // this.showProcessingGridData = true;
        // var soFilters: SalesOrderFilters = {
        //   filter: '',
        //   startDateFilter: '',
        //   endDateFilter: '',
        //   orderStatus: [],
        // };

        await this.refreshCounts();
        // this.gridData = await AdminSalesOrderEndpoint.listPaged(soFilters, 0, 200, []);

        // this.filterGrid();
        // this.showProcessingGridData = false;
    }

    async refreshCounts() {
        var orderCount = [];
        var soFilters: SalesOrderFilters = {
            filter: this.filter ? this.filter : '',
            startDateFilter: this.startDate ? this.startDate : '',
            endDateFilter: this.endDate ? this.endDate : '',
            orderStatus: [SalesOrderStatus.PROCESSING],
            showExchangeOrders: false,
            warehouses: this.warehouses
        };

        orderCount.push(await AdminSalesOrderEndpoint.count(soFilters));

        soFilters.showExchangeOrders = true;
        orderCount.push(await AdminSalesOrderEndpoint.count(soFilters));

        soFilters.showExchangeOrders = undefined;
        soFilters.orderStatus = [SalesOrderStatus.READY_FOR_DISPATCH];
        orderCount.push(await AdminSalesOrderEndpoint.count(soFilters));

        soFilters.orderStatus = [SalesOrderStatus.SHIPPED];
        orderCount.push(await AdminSalesOrderEndpoint.count(soFilters));

        soFilters.orderStatus = [SalesOrderStatus.DELIVERED];
        orderCount.push(await AdminSalesOrderEndpoint.count(soFilters));

        soFilters.orderStatus = [SalesOrderStatus.ON_HOLD];
        orderCount.push(await AdminSalesOrderEndpoint.count(soFilters));

        soFilters.orderStatus = [SalesOrderStatus.PENDING_PAYMENT];
        orderCount.push(await AdminSalesOrderEndpoint.count(soFilters));

        soFilters.orderStatus = [SalesOrderStatus.CANCELLED];
        orderCount.push(await AdminSalesOrderEndpoint.count(soFilters));

        soFilters.orderStatus = [SalesOrderStatus.PAYMENT_FAILED];
        orderCount.push(await AdminSalesOrderEndpoint.count(soFilters));

        soFilters.orderStatus = [
            SalesOrderStatus.PROCESSING,
            SalesOrderStatus.SHIPPED,
            SalesOrderStatus.DELIVERED,
            SalesOrderStatus.ON_HOLD,
            SalesOrderStatus.PENDING_PAYMENT,
            SalesOrderStatus.PAYMENT_FAILED,
            SalesOrderStatus.PAYMENT_CANCELLED,
        ];
        orderCount.push(await AdminSalesOrderEndpoint.count(soFilters));

        this.orderCount = orderCount;
    }

    async connectedCallback() {
        super.connectedCallback();
        this.classList.add('h-full', 'w-full', 'flex', 'flex-col');
        this.warehouses = await WarehouseEndpoint.getAllWarehouses();
        this.viewSalesOrder = false;
        this.dispatchCarriers = await AdminSalesOrderEndpoint.getAllAvailableCarriers();
        this.isRefundAccess = appStore.isSystemAdmin || appStore.isContributor || appStore.isEditor || appStore.isWarehouseManager || appStore.isWarehouseEmployee;
    }

    private renderDialog = () => html`
        <vaadin-form-layout style="align-items: stretch; width: 18rem; max-width: 100%;">
            <vaadin-number-field label="Enter Amount"
                                 max="${this.currentProcessingOrder?.totalAmount}"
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

    private orderNoRenderer: GridColumnBodyLitRenderer<SalesOrderMinimalData> = (soData) =>
        html`<span
                @click="${() => {
                    this.viewOrder(soData);
                }}"
                class="text-primary cursor-pointer"
        >${soData.orderNo}
    </span> `;

    private menuBarRenderer: GridColumnBodyLitRenderer<SalesOrderMinimalData> = (salesOrder) => {
        var menuItems: MenuBarItem[] = [];
        if (salesOrder.paymentStatus === SalesOrderPaymentStatus.UNPAID ||
            salesOrder.paymentStatus === SalesOrderPaymentStatus.PARTIALLY_PAID) {
            menuItems.push(this.items[7]);
        }
        if (
            salesOrder.orderStatus === SalesOrderStatus.SHIPPED ||
            salesOrder.orderStatus === SalesOrderStatus.READY_FOR_DISPATCH
        ) {
            if (this.isRefundAccess) {
                if (salesOrder.orderStatus === SalesOrderStatus.SHIPPED) {
                    menuItems = this.items;
                } else {
                    menuItems.push(this.items[0], this.items[1], this.items[2], this.items[3], this.items[4], this.items[5]);
                }
            } else {
                menuItems.push(this.items[0], this.items[1], this.items[4], this.items[5]);
            }
        } else if (salesOrder.orderStatus === SalesOrderStatus.DELIVERED) {
            if (this.isRefundAccess) {
                menuItems.push(this.items[0], this.items[1], this.items[2], this.items[3], this.items[4], this.items[6]);
            } else {
                menuItems.push(this.items[0], this.items[1], this.items[2], this.items[3]);
            }
        } else if (salesOrder.orderStatus === SalesOrderStatus.PROCESSING) {
            menuItems.push(this.items[0], this.items[1]);
        } else {
            menuItems.push(this.items[0]);
        }

        return html`
            <vaadin-menu-bar
                    theme="tertiary"
                    .items="${menuItems}"
                    @item-selected="${(evt: MenuBarItemSelectedEvent) => this.itemSelected(evt, salesOrder)}"
            ></vaadin-menu-bar>
        `;
    };

    private nameRenderer: GridColumnBodyLitRenderer<SalesOrderMinimalData> = (salesOrder) => html`
        <vaadin-vertical-layout
                style="line-height: var(--lumo-line-height-m);"
        >
            <span> ${salesOrder.customerName} </span>
            <span class="text-s text-secondary"> ${salesOrder.customerUsername} </span>
            <span class="text-s text-secondary"> ${salesOrder.customerMobileNo} </span>
        </vaadin-vertical-layout>`;

    private dateRenderer: GridColumnBodyLitRenderer<SalesOrderMinimalData> = (salesOrder) => {
        var difference = differenceInHours(Date.now(), DateFormatter.getDateFromStr(salesOrder.creationDate!));
        if (difference < 1) {
            var differenceInMins = differenceInMinutes(Date.now(), DateFormatter.getDateFromStr(salesOrder.creationDate!));
            if (differenceInMins < 0) {
                return html`<span>Few Seconds ago</span>`;
            } else {
                return html`<span>${differenceInMins} mins ago</span>`;
            }
        } else {
            if (difference < 24) {
                return html`<span>${difference} hours ago</span>`;
            } else {
                return html`<span class="whitespace-normal"
                >${DateFormatter.formatDateFromStr(salesOrder.creationDate!)}</span
                >`;
            }
        }
    };

    private totalAmountRenderer: GridColumnBodyLitRenderer<SalesOrderMinimalData> = (salesOrder) => html`
        <div
                class="flex flex-col"
        >
            <span>₫${CommonUIUtils.createTrimmedDisplayAmount(salesOrder.totalAmount!)}</span>
            ${salesOrder.refundedAmount && salesOrder.refundedAmount > 0
                    ? html`
                        <div class="">
                            <vaadin-icon
                                    aria-label="Refund Amount"
                                    icon="lumo:redo"
                                    style="padding: var(--lumo-space-xs)"
                                    title="Confirmed"
                                    class="text-error text-xs"
                            ></vaadin-icon>
                            <span class="text-error"> ₫${CommonUIUtils.createTrimmedDisplayAmount(salesOrder.refundedAmount)}</span>
                        </div>`
                    : ''}
        </div>`;

    private statusRenderer: GridColumnBodyLitRenderer<SalesOrderMinimalData> = (salesOrder) => html`
        <div class="flex flex-col">
            <div>
                <span
                        class="${this.isRefundAccess ? 'cursor-pointer' : ''}"
                        theme=${CommonUIUtils.getThemeByStatus('badge', salesOrder.orderStatus)}
                        @click=${() => this.statusChangeDialog(salesOrder)}
                >${salesOrder.orderStatus}</span
                >
            </div>
            <div>
                <span class="mt-s" theme=${CommonUIUtils.getThemeByPaymentStatus('badge', salesOrder.paymentStatus)}>
                    ${CommonUIUtils.upperCaseUnderscoreToHumanFriendly(salesOrder.paymentStatus)}
                </span>
            </div>
            <div>
                ${salesOrder.refundStatus !== SalesOrderRefundStatus.NO_REFUND
                        ? html`<span
                                theme=${CommonUIUtils.getThemeByRefundStatus('badge small', salesOrder.refundStatus)}
                        >${salesOrder.refundStatus}</span
                        >`
                        : html``}
                ${salesOrder.isExchangeOrder ? html`<span
                        theme="badge contrast primary mt-xs">EXCHANGE ORDER</span>` : html``}
            </div>
        </div>
    `;

    private dispatchRenderer: GridColumnBodyLitRenderer<SalesOrderMinimalData> = (salesOrder) =>
        html`${salesOrder.orderStatus === SalesOrderStatus.SHIPPED || salesOrder.orderStatus === SalesOrderStatus.DELIVERED
            ? html`
                    <vaadin-vertical-layout style="line-height: var(--lumo-line-height-m);">
                        <span> ${salesOrder.shippingDetails.carrier?.name}</span>
                        <span class="text-s text-secondary"> ${salesOrder.shippingDetails.trackingNo} </span>
                        <span class="text-s text-secondary">
            ${DateFormatter.formatDateFromStr(salesOrder.shippingDetails.shipmentDate!)}
          </span>
                    </vaadin-vertical-layout>`
            : salesOrder.refundStatus !== SalesOrderRefundStatus.COMPLETE_REFUND &&
            (salesOrder.orderStatus == SalesOrderStatus.PROCESSING ||
                salesOrder.orderStatus == SalesOrderStatus.ON_HOLD ||
                salesOrder.orderStatus == SalesOrderStatus.READY_FOR_DISPATCH)
                ? this.isRefundAccess
                    ? salesOrder.orderStatus == SalesOrderStatus.PROCESSING || salesOrder.orderStatus == SalesOrderStatus.ON_HOLD
                        ? html`
                                            <vaadin-button @click=${() => this.initMarkAsreadyForDispatch(salesOrder)}
                                                           theme="success"
                                            >Ready for Dispatch
                                            </vaadin-button
                                            >`
                        : html`
                                            <vaadin-button @click=${() => this.initShippingDetails(salesOrder)}
                                            >Add Shipping Details
                                            </vaadin-button
                                            >`
                    : html`-`
                : salesOrder.refundStatus === SalesOrderRefundStatus.COMPLETE_REFUND ||
                salesOrder.refundStatus === SalesOrderRefundStatus.PARTIAL_REFUND
                    ? 'Refunded'
                    : '-'}`;
}
