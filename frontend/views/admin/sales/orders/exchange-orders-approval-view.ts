import {Grid, GridDataProvider, GridDataProviderCallback, GridDataProviderParams} from '@vaadin/grid';
import type {GridColumnBodyLitRenderer} from '@vaadin/grid/lit.js';
import {columnBodyRenderer} from '@vaadin/grid/lit.js';
import SalesOrderMinimalData
    from 'Frontend/generated/com/xor/holdall/data/model/salesorder/minimaldata/SalesOrderMinimalData';
import SalesOrderStatus from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrderStatus';
import SalesOrderFilters from 'Frontend/generated/com/xor/holdall/data/service/salesorder/SalesOrderFilters';
import Pageable from 'Frontend/generated/dev/hilla/mappedtypes/Pageable';
import {AdminSalesOrderEndpoint, WarehouseEndpoint} from 'Frontend/generated/endpoints';
import {CommonUIUtils} from 'Frontend/utils/common-ui-utils';
import {View} from 'Frontend/view';
import {html} from 'lit';
import {customElement, query, state} from 'lit/decorators.js';
import {differenceInHours, differenceInMinutes} from 'date-fns';
import {DateFormatter} from 'Frontend/utils/date-formatter';
import {MenuBarItem, MenuBarItemSelectedEvent} from '@vaadin/menu-bar';
import {appStore} from 'Frontend/stores/app-store';
import {Router} from '@vaadin/router';
import '@vaadin/tabs';
import '@vaadin/grid';

import '@vaadin/button';
import '@vaadin/dialog';
import {dialogFooterRenderer, dialogRenderer} from '@vaadin/dialog/lit.js';
import type {DialogOpenedChangedEvent} from '@vaadin/dialog';
import {AppNotification} from 'Frontend/utils/messages/show-notifications';
import Warehouse from "Frontend/generated/com/xor/holdall/data/model/warehouse/Warehouse";

@customElement('exchange-orders-approval-view')
export class ExchangeOrdersApprovalView extends View {
    private static VIEW_ITEM: string = 'View';
    private static APPROVE: string = 'Approve';
    private static REJECT: string = 'Reject';

    waitingForApprovalData: SalesOrderMinimalData[] = [];

    filter = '';
    orderStatusFiler: SalesOrderStatus[] = [SalesOrderStatus.PENDING_FOR_APPROVAL];

    @state()
    orderCount: number[] = [];

    @query('#orders-grid')
    ordersGrid: any;

    @state()
    haveApprovalAccess: boolean = false;

    @state()
    processingData: boolean = false;

    @state()
    private items: MenuBarItem[] = [
        {text: ExchangeOrdersApprovalView.VIEW_ITEM},
        {text: ExchangeOrdersApprovalView.APPROVE},
        {text: ExchangeOrdersApprovalView.REJECT},
    ];

    @state()
    private showApproveDialog = false;

    @state()
    private showRejectDialog = false;

    @state()
    private currentActionOrder: SalesOrderMinimalData | undefined = undefined;

    private warehouses: Warehouse[] = [];

    render() {
        return html`
            <vaadin-tabs @selected-changed="${this.selectedChanged}">
                <vaadin-tab
                >Waiting For Approval &nbsp;
                    <span theme="${CommonUIUtils.getThemeByStatus('badge', SalesOrderStatus.PENDING_FOR_APPROVAL)}"
                    >${this.orderCount[0]}</span
                    >
                </vaadin-tab>
            </vaadin-tabs>
            <div style="height: calc(100vh - 225px);">
                <!-- TODO Show no data info if order count = 0 -->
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
                    <vaadin-grid-column header="Date" ${columnBodyRenderer(this.dateRenderer)}></vaadin-grid-column>
                    <vaadin-grid-column header="Total"
                                        ${columnBodyRenderer(this.totalAmountRenderer)}></vaadin-grid-column>
                    <vaadin-grid-column
                            header="Status"
                            ${columnBodyRenderer(this.statusRenderer)}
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
            <vaadin-dialog
                    header-title="${`Please confirm`}"
                    .opened="${this.showApproveDialog}"
                    @opened-changed="${(e: DialogOpenedChangedEvent) => (this.showApproveDialog = e.detail.value)}"
                    ${dialogRenderer(() => html`Are you sure you want to approve this order?`, [])}
                    ${dialogFooterRenderer(
                            () => html`
                                <vaadin-button theme="primary success" @click="${() => this.approveOrder()}"
                                               style="margin-right: auto;">
                                    Approve
                                </vaadin-button>
                                <vaadin-button theme="tertiary" @click="${() => this.close()}">Cancel</vaadin-button>
                            `,
                            []
                    )}
            ></vaadin-dialog>

            <vaadin-dialog
                    header-title="${`Please confirm`}"
                    .opened="${this.showRejectDialog}"
                    @opened-changed="${(e: DialogOpenedChangedEvent) => (this.showRejectDialog = e.detail.value)}"
                    ${dialogRenderer(() => html`Are you sure you want to reject this order?`, [])}
                    ${dialogFooterRenderer(
                            () => html`
                                <vaadin-button theme="primary error" @click="${() => this.rejectOrder()}"
                                               style="margin-right: auto;">
                                    Reject
                                </vaadin-button>
                                <vaadin-button theme="tertiary" @click="${this.close}">Cancel</vaadin-button>
                            `,
                            []
                    )}
            ></vaadin-dialog>

            <vaadin-dialog
                    aria-label="Processing notice"
                    header-title=""
                    no-close-on-esc
                    no-close-on-outside-click
                    .opened="${this.processingData}"
                    @opened-changed="${(e: CustomEvent) => (this.processingData = e.detail.value)}"
                    ${dialogRenderer(() => html`Please wait your request is being processed`, [])}
            ></vaadin-dialog>`;
    }

    itemSelected(evt: MenuBarItemSelectedEvent, salesOrder: SalesOrderMinimalData) {
        const item = evt.detail.value;
        this.currentActionOrder = salesOrder;
        switch (item.text) {
            case ExchangeOrdersApprovalView.VIEW_ITEM:
                this.viewOrder(salesOrder);
                break;
            case ExchangeOrdersApprovalView.APPROVE:
                this.showApproveDialog = true;
                break;
            case ExchangeOrdersApprovalView.REJECT:
                this.showRejectDialog = true;
                break;
        }
    }

    viewOrder(salesOrder: SalesOrderMinimalData) {
        Router.go('/secured/single-order-view/' + salesOrder.id);
    }

    async approveOrder() {
        if (!this.currentActionOrder) {
            return;
        }

        this.showApproveDialog = false;
        this.processingData = true;
        var result = await AdminSalesOrderEndpoint.approvePendingExchangeOrder(this.currentActionOrder.id);
        if (result?.result) {
            AppNotification.showSuccess('Order ' + this.currentActionOrder.orderNo + ' is successfully approved.');
            this.currentActionOrder = undefined;
            this.refreshData();
        } else {
            AppNotification.showError(result?.message!);
        }
        this.processingData = false;
    }

    async rejectOrder() {
        if (!this.currentActionOrder) {
            return;
        }

        this.showRejectDialog = false;
        this.processingData = true;
        var result = await AdminSalesOrderEndpoint.rejectPendingExchangeOrder(this.currentActionOrder.id);
        if (result?.result) {
            AppNotification.showSuccess('Order ' + this.currentActionOrder.orderNo + ' is successfully cacelled.');
            this.currentActionOrder = undefined;
            this.refreshData();
        } else {
            AppNotification.showError(result?.message!);
        }
        this.processingData = false;
    }

    selectedChanged(e: CustomEvent) {
        this.filterGrid();
    }

    filterGrid() {
        (this.ordersGrid as Grid).clearCache();
    }

    dataProvider: GridDataProvider<SalesOrderMinimalData> = async (
        params: GridDataProviderParams<SalesOrderMinimalData>,
        callback: GridDataProviderCallback<SalesOrderMinimalData>
    ) => {
        var soFilters: SalesOrderFilters = {
            filter: this.filter ? this.filter : '',
            startDateFilter: '',
            endDateFilter: '',
            orderStatus: this.orderStatusFiler,
            showExchangeOrders: undefined,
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

    async refreshData() {
        this.filterGrid();
        this.refreshCounts();
    }

    async firstUpdated() {
        await this.refreshGridData();
    }

    async refreshGridData() {
        await this.refreshCounts();
    }

    async refreshCounts() {
        var orderCount = [];
        var soFilters: SalesOrderFilters = {
            filter: this.filter ? this.filter : '',
            startDateFilter: '',
            endDateFilter: '',
            orderStatus: [SalesOrderStatus.PENDING_FOR_APPROVAL],
            showExchangeOrders: undefined,
            warehouses: this.warehouses
        };

        orderCount.push(await AdminSalesOrderEndpoint.count(soFilters));
        this.orderCount = orderCount;
    }

    async connectedCallback() {
        super.connectedCallback();
        this.classList.add('h-full', 'w-full', 'flex', 'flex-col');
        this.warehouses = await WarehouseEndpoint.getAllWarehouses();
        this.haveApprovalAccess = appStore.isSystemAdmin || appStore.isEditor;
    }

    private close() {
        this.showApproveDialog = false;
    }

    private orderNoRenderer: GridColumnBodyLitRenderer<SalesOrderMinimalData> = (soData) =>
        html`<a href="${'/secured/single-order-view/' + soData.id}"><span> ${soData.orderNo} </span></a> `;

    private menuBarRenderer: GridColumnBodyLitRenderer<SalesOrderMinimalData> = (salesOrder) => {
        var menuItems: MenuBarItem[] = [];
        if (salesOrder.orderStatus === SalesOrderStatus.PENDING_FOR_APPROVAL) {
            if (this.haveApprovalAccess) {
                menuItems = this.items;
            }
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
        var difference = differenceInHours(Date.now(), DateFormatter.getDateFromStr(salesOrder.creationDate!)!);
        if (difference < 1) {
            var differenceInMins = differenceInMinutes(Date.now(), DateFormatter.getDateFromStr(salesOrder.creationDate!)!);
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
                class="${this.haveApprovalAccess ? 'cursor-pointer' : ''}"
                theme=${CommonUIUtils.getThemeByStatus('badge', salesOrder.orderStatus)}
        >${salesOrder.orderStatus}</span
        >
            </div>
        </div>
    `;
}