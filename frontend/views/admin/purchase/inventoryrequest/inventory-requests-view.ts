import {customElement, query, state} from 'lit/decorators.js';
import {html} from "lit";
import '@vaadin/icon';
import '@vaadin/icons';
import type {FormLayoutResponsiveStep} from '@vaadin/form-layout';
import '@vaadin/form-layout';
import '@vaadin/combo-box';
import '@vaadin/confirm-dialog';
import '@vaadin/dialog';
import {ComboBoxDataProvider, ComboBoxSelectedItemChangedEvent} from "@vaadin/combo-box";
import {
    ComboBoxDataProviderCallback,
    ComboBoxDataProviderParams
} from "@vaadin/combo-box/src/vaadin-combo-box-data-provider-mixin";
import Pageable from "Frontend/generated/dev/hilla/mappedtypes/Pageable";
import {AdminWarehouseEndpoint, InventoryRequestEndpoint, WarehouseUserEndpoint} from "Frontend/generated/endpoints";
import ApprovalStatus from "Frontend/generated/com/xor/groundwork/domain/model/entities/ApprovalStatus";
import type {ComboBoxLitRenderer} from '@vaadin/combo-box/lit.js';
import {comboBoxRenderer} from '@vaadin/combo-box/lit.js';
import {View} from "Frontend/view";
import {CommonUIUtils} from "Frontend/utils/common-ui-utils";
import InventoryRequest
    from "Frontend/generated/com/xor/holdall/data/model/inventory/inventoryrequest/InventoryRequest";
import Warehouse from "Frontend/generated/com/xor/holdall/data/model/warehouse/Warehouse";
import WarehouseUser from "Frontend/generated/com/xor/holdall/data/model/user/warehouse/WarehouseUser";
import {TextFieldValueChangedEvent} from "@vaadin/text-field";
import {Grid, GridDataProvider, GridDataProviderCallback, GridDataProviderParams} from "@vaadin/grid";
import InventoryRequestFilters from "Frontend/generated/com/xor/holdall/data/service/inventory/InventoryRequestFilters";
import {columnBodyRenderer} from "@vaadin/grid/lit.js";
import {GridColumnBodyLitRenderer} from "@vaadin/grid/lit";
import {DateFormatter} from "Frontend/utils/date-formatter";
import "./inventory-request-editor";
import "./inventory-request-view-component";
import "Frontend/views/admin/purchase/inventoryrequest/shipment/inventory-request-shipment-editor";
import {AppNotification} from "Frontend/utils/messages/show-notifications";
import {translate} from "lit-translate";

@customElement('inventory-requests-view')
export class InventoryRequestsView extends View {

    noFilter = '';
    fromWarehouseFilter: Warehouse | undefined = undefined;
    toManagerFilter: WarehouseUser | undefined = undefined;
    private statusFilters: ApprovalStatus[] = [];

    @state()
    private statusFiltersData = [
        ApprovalStatus.PENDING_FOR_APPROVAL,
        ApprovalStatus.APPROVED,
        ApprovalStatus.REJECTED
    ];

    @query('#inventory-requests')
    requestsGrid: any;

    @state()
    private warehouseMangersData: WarehouseUser[] = [];

    orderCount: number[] = [];

    @state()
    showRequestEditor = false;

    @state()
    showRequestView = false;

    @state()
    showShipmentEditor = false;

    @state()
    updateLayout = false;

    @state()
    private approveDialogOpened: boolean = false;

    @state()
    private deleteConfirmDialogOpened: boolean = false;

    private responsiveSteps: FormLayoutResponsiveStep[] = [
        // Use one column by default
        {minWidth: 0, columns: 1},
        // Use two columns, if layout's width exceeds 500px
        {minWidth: '300px', columns: 2},
    ];

    private currentSelectedRequest: InventoryRequest | undefined = undefined;

    constructor() {
        super();
    }


    render() {
        if (this.updateLayout) {
        }

        if (this.showShipmentEditor) {
            return html`
                <inventory-request-shipment-editor
                        .inventoryRequest=${this.currentSelectedRequest}
                        @on-close="${() => this.showShipmentEditor = false}"
                        @on-saved="${() => {
                            this.showShipmentEditor = false;
                            this.refreshGridData().then();
                            this.filterGrid();
                        }}"
                ></inventory-request-shipment-editor>`
        }

        if (this.showRequestEditor) {
            return html`
                <inventory-request-editor @on-close="${() => this.closeRequestEditor()}"
                                          @on-saved="${() => {
                                              this.closeRequestEditor();
                                              this.refreshGridData().then();
                                              this.filterGrid();
                                          }}"></inventory-request-editor>`
        }

        if (this.showRequestView) {
            return html`
                <inventory-request-view-component
                        .inventoryRequest="${this.currentSelectedRequest}"
                        @on-close="${() => {
                            this.currentSelectedRequest = undefined;
                            this.showRequestView = false;
                        }}"
                        @on-saved="${() => {
                            this.showRequestView = false;
                            this.refreshGridData().then();
                            this.filterGrid();
                            this.currentSelectedRequest = undefined;
                        }}"
                        @on-create-shipment="${() => {
                            if (this.currentSelectedRequest) {
                                this.shipRequest(this.currentSelectedRequest!);
                            }
                        }}" class="flex-1"></inventory-request-view-component>`
        }

        return html`
            <div class="flex flex-col flex-1 gap-xs">
                <div class="flex flex-col bg-base p-l shadow-xs">
                    <div class="flex justify-between items-center">
                        <h4>Filters</h4>
                        <vaadin-button theme="primary" @click="${() => {
                            this.showRequestEditor = true;
                        }}">
                            <vaadin-icon icon="vaadin:plus"></vaadin-icon>
                            ${translate('inventory.new-inventory')}
                        </vaadin-button>

                    </div>
                    <div class="flex gap-m ">
                        <vaadin-text-field class="flex-1" label=${translate('inventory.search-by-request')}
                                           @value-changed="${(evt: TextFieldValueChangedEvent) => {
                                               this.noFilter = evt.detail.value;
                                               this.filterGrid();
                                           }}">
                            <vaadin-icon slot="prefix" icon="vaadin:search"></vaadin-icon>
                        </vaadin-text-field>
                        <vaadin-combo-box
                                class="flex-1"
                                label=${translate('inventory.from-store')}
                                id="from-warehouse-combo"
                                item-label-path="name"
                                placeholder="Search by store name or code"
                                clear-button-visible
                                .dataProvider="${this.warehouseDataProvider}"
                                ${comboBoxRenderer(this.warehouseRenderer, [])}
                                @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<Warehouse>) => {
                                    if (evt.detail.value) {
                                        this.fromWarehouseFilter = evt.detail.value;
                                        this.filterGrid();
                                    }
                                }}">
                            <vaadin-icon slot="prefix" icon="vaadin:search"></vaadin-icon>
                        </vaadin-combo-box>
                        <vaadin-combo-box
                                class="flex-1"
                                label=${translate('inventory.to-manager')}
                                id="to-warehouse-manager-combo"
                                item-label-path="name"
                                placeholder="Select to manager"
                                clear-button-visible
                                .items="${this.warehouseMangersData}"
                                ${comboBoxRenderer(this.warehouseUserRenderer, [])}
                                @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<WarehouseUser>) => {
                                    if (evt.detail.value) {
                                        this.toManagerFilter = evt.detail.value;
                                        this.filterGrid();
                                    }
                                }}"
                        </vaadin-combo-box>
                    </div>
                </div>

                <div class="flex flex-col flex-1 bg-base">
                    <vaadin-tabs @selected-changed="${this.selectedChanged}">
                        <vaadin-tab>${translate('inventory.waiting-approval')} &nbsp;
                            <span theme="${CommonUIUtils.getThemeByApprovalStatus('badge', ApprovalStatus.PENDING_FOR_APPROVAL)}">${this.orderCount[0]}</span>
                        </vaadin-tab>
                        <vaadin-tab>${translate('inventory.approved')} &nbsp;
                            <span theme="${CommonUIUtils.getThemeByApprovalStatus('badge', ApprovalStatus.APPROVED)}">${this.orderCount[1]}</span>
                        </vaadin-tab>
                        <vaadin-tab>${translate('inventory.rejected')} &nbsp;
                            <span theme="${CommonUIUtils.getThemeByApprovalStatus('badge', ApprovalStatus.APPROVED)}">${this.orderCount[2]}</span>
                        </vaadin-tab>
                        <vaadin-tab>${translate('inventory.all')} &nbsp;
                            <span theme="${CommonUIUtils.getThemeByApprovalStatus('badge', ApprovalStatus.PENDING_FOR_APPROVAL)}">${this.orderCount[3]}</span>
                        </vaadin-tab>
                    </vaadin-tabs>

                    <vaadin-grid .dataProvider="${this.dataProvider}"
                                 id="inventory-requests" theme="row-stripes">
                        <vaadin-grid-column
                                header=${translate('inventory.from-store')}
                                flex-grow="1"
                                auto-width
                                ${columnBodyRenderer(this.requestNoRenderer, [])}
                        ></vaadin-grid-column>
                        <vaadin-grid-column
                                header=${translate('inventory.status')}
                                auto-width
                                ${columnBodyRenderer(this.statusRenderer, [])}
                        ></vaadin-grid-column>
                        <vaadin-grid-column
                                header="Fulfillment"
                                auto-width
                                ${columnBodyRenderer(this.fulfillmentRenderer, [])}
                        ></vaadin-grid-column>
                        <vaadin-grid-column
                                header=""
                                flex-grow="1"
                                ${columnBodyRenderer(this.actionButtonsRenderer, [])}
                        ></vaadin-grid-column>
                    </vaadin-grid>
                </div>
            </div>

            <vaadin-confirm-dialog
                    header='Confirm Approval'
                    cancel
                    confirm-text="Approve"
                    confirm-theme="success primary"
                    .opened="${this.approveDialogOpened}"
                    @cancel="${() => {
                        this.approveDialogOpened = false;
                    }}"
                    @confirm="${() => {
                        this.approveDialogOpened = false;
                        this.approveCurrentSelectedRequest();
                    }}"
            >
                Do you really want to approve ${this.currentSelectedRequest?.inventoryRequestNo + "?"}
            </vaadin-confirm-dialog>

            <vaadin-confirm-dialog
                    header='Confirm Delete'
                    cancel
                    confirm-text="Delete"
                    confirm-theme="error primary"
                    .opened="${this.deleteConfirmDialogOpened}"
                    @cancel="${() => {
                        this.deleteConfirmDialogOpened = false;
                    }}"
                    @confirm="${() => {
                        this.deleteConfirmDialogOpened = false;
                        this.deleteCurrentRequest();
                    }}"
            >
                Do you really want to delete ${this.currentSelectedRequest?.inventoryRequestNo + "?"}
            </vaadin-confirm-dialog>
        `;
    }

    private requestNoRenderer: GridColumnBodyLitRenderer<InventoryRequest> = (request) => html`
        <div class="flex flex-col gap-s py-s pl-l">
            <span class="text-secondary text-s">${request.inventoryRequestNo}</span>
            <span class="font-bold text-l">${request.fromWarehouse?.name}</span>
            <span class="text-secondary text-s">Created By: ${request.createdBy?.firstName + " " + request.createdBy?.lastName} @ ${DateFormatter.formatDateFromStr(request.creationDate!)}</span>
        </div>
    `;

    private statusRenderer: GridColumnBodyLitRenderer<InventoryRequest> = (request) => {
        return html`<span
                theme="${CommonUIUtils.getThemeByApprovalStatus("badge ", request.approvalStatus!)}">${request.approvalStatus}</span>`
    };

    private fulfillmentRenderer: GridColumnBodyLitRenderer<InventoryRequest> = (request) => {
        if (request.approvalStatus === ApprovalStatus.REJECTED) {
            return html`
                <sapn>Request was rejected</sapn>`;
        }

        if (CommonUIUtils.isRequestFulfilled(request)) {
            return html`<span theme="badge success"> Fulfilled </span>`;
        } else {
            return html`<span
                    theme="${CommonUIUtils.getThemeByInventoryRequestFulfillmentStatus("badge ", request.fulfillmentStatus!)}"> ${CommonUIUtils.upperCaseUnderscoreToHumanFriendly(request.fulfillmentStatus!)} </span>`
        }
    };


    private actionButtonsRenderer: GridColumnBodyLitRenderer<InventoryRequest> = (request) => {

        let isApproves = CommonUIUtils.isCurrentUserApproves(request);

        if (isApproves) {
            return html`
                <div class="flex gap-s justify-end">
                    ${request.approvalStatus == ApprovalStatus.APPROVED && !CommonUIUtils.isRequestFulfilled(request) ?
                            html`
                                <vaadin-button theme="primary" class="cursor-pointer"
                                               @click="${() => this.shipRequest(request)}">
                                    <vaadin-icon class="text-l" icon="vaadin:truck"></vaadin-icon>
                                    Create Shipment
                                    <vaadin-tooltip slot="tooltip" text="Create Shipment"></vaadin-tooltip>
                                </vaadin-button>` :
                            html``}

                    <vaadin-button theme="tertiary" class="cursor-pointer" @click="${() => this.viewRequest(request)}">
                        <vaadin-icon class="text-l" icon="lumo:eye"></vaadin-icon>
                        <vaadin-tooltip slot="tooltip" text="View Details"></vaadin-tooltip>
                    </vaadin-button>
                </div>`;
        }

        if (CommonUIUtils.isCurrentUserCreator(request)) {
            return html`
                <div class="flex gap-s justify-end">
                    ${request.approvalStatus === ApprovalStatus.PENDING_FOR_APPROVAL ? html`
                        <vaadin-button theme="tertiary" class="cursor-pointer"
                                       @click="${() => this.showDeleteConfirmation(request)}">
                            <vaadin-icon class="text-l" icon="vaadin:trash"></vaadin-icon>
                            <vaadin-tooltip slot="tooltip" text="Delete Request"></vaadin-tooltip>
                        </vaadin-button>` : html``}
                    <vaadin-button theme="tertiary" class="cursor-pointer" @click="${() => this.viewRequest(request)}">
                        <vaadin-icon class="text-l" icon="lumo:eye"></vaadin-icon>
                        <vaadin-tooltip slot="tooltip" text="View Details"></vaadin-tooltip>
                    </vaadin-button>
                </div>`;
        }

        return html`
            <div class="flex gap-s justify-end">
                <vaadin-button theme="tertiary" class="cursor-pointer" @click="${() => this.viewRequest(request)}">
                    <vaadin-icon class="text-l" icon="lumo:eye"></vaadin-icon>
                    <vaadin-tooltip slot="tooltip" text="View Details"></vaadin-tooltip>
                </vaadin-button>
            </div>`;
    };


    dataProvider: GridDataProvider<InventoryRequest> = async (
        params: GridDataProviderParams<InventoryRequest>,
        callback: GridDataProviderCallback<InventoryRequest>
    ) => {
        let filters: InventoryRequestFilters = {
            noFilter: this.noFilter,
            status: this.statusFilters,
            fromWarehouse: this.fromWarehouseFilter,
            toWarehouseManger: this.toManagerFilter
        };

        let page: Pageable = {
            pageNumber: params.page,
            pageSize: params.pageSize,
            sort: {
                orders: [],
            },
        };

        let gridData = await InventoryRequestEndpoint.listPageable(filters, page);
        let itemCount = await InventoryRequestEndpoint.count(filters);
        callback(gridData, itemCount);
    };

    selectedChanged(e: CustomEvent) {
        this.statusFilters = [];
        if (e.detail.value < 3) {
            this.statusFilters.push(this.statusFiltersData[(+e.detail.value)]);
        } else {
            this.statusFilters.push(ApprovalStatus.PENDING_FOR_APPROVAL, ApprovalStatus.ACTIVE, ApprovalStatus.REJECTED, ApprovalStatus.APPROVED, ApprovalStatus.INACTIVE, ApprovalStatus.NEWLY_CREATED);
        }

        this.filterGrid();
    }

    filterGrid() {
        if (this.requestsGrid) {
            (this.requestsGrid as Grid).clearCache();
        }
    }

    async firstUpdated() {
        await this.refreshGridData();
    }

    async refreshGridData() {
        await this.refreshCounts();
    }

    async refreshCounts() {
        let orderCount = [];
        let filters: InventoryRequestFilters = {
            noFilter: this.noFilter,
            status: this.statusFiltersData,
            fromWarehouse: this.fromWarehouseFilter,
            toWarehouseManger: this.toManagerFilter
        };

        filters.status = [
            ApprovalStatus.PENDING_FOR_APPROVAL
        ];
        orderCount.push(await InventoryRequestEndpoint.count(filters));

        filters.status = [
            ApprovalStatus.APPROVED
        ];
        orderCount.push(await InventoryRequestEndpoint.count(filters));

        filters.status = [
            ApprovalStatus.REJECTED
        ];
        orderCount.push(await InventoryRequestEndpoint.count(filters));

        filters.status = [
            ApprovalStatus.PENDING_FOR_APPROVAL,
            ApprovalStatus.ACTIVE,
            ApprovalStatus.REJECTED,
            ApprovalStatus.APPROVED,
            ApprovalStatus.INACTIVE,
            ApprovalStatus.NEWLY_CREATED,
        ];
        orderCount.push(await InventoryRequestEndpoint.count(filters));

        this.orderCount = orderCount;
        this.updateLayoutC();
    }


    warehouseDataProvider: ComboBoxDataProvider<Warehouse> = async (
        params: ComboBoxDataProviderParams,
        callback: ComboBoxDataProviderCallback<Warehouse>
    ) => {
        let page: Pageable = {
            pageNumber: params.page,
            pageSize: params.pageSize,
            sort: {
                orders: [],
            },
        };

        let gridData = await AdminWarehouseEndpoint.listPageable(params.filter, page);
        let itemCount = await AdminWarehouseEndpoint.count(params.filter);
        callback(gridData, itemCount);
    };

    async connectedCallback() {
        super.connectedCallback();
        this.classList.add('w-full', 'flex', 'gap-m');
        this.warehouseMangersData = await WarehouseUserEndpoint.getAllManagers();
    }

    private warehouseRenderer: ComboBoxLitRenderer<Warehouse> = (warehouse) => html`
        <div style="display: flex;">
            <div>
                <span class="text-l font-bold">${warehouse.name}</span>
                <div class="text-s text-secondary">
                    ${CommonUIUtils.parsePostalAddressInString(warehouse.address)}
                </div>
            </div>
        </div>
    `;

    private warehouseUserRenderer: ComboBoxLitRenderer<WarehouseUser> = (warehouseUser) => {
        return html`
            <div style="display: flex;">
                <div>
                    ${warehouseUser.firstName + " " + warehouseUser.lastName}
                    <div class="text-s text-secondary">
                        ${warehouseUser.username + ", " + warehouseUser.mobileNo}
                    </div>
                </div>
            </div>
        `;
    }

    private updateLayoutC() {
        this.updateLayout = !this.updateLayout;
    }

    private closeRequestEditor() {
        this.showRequestEditor = false;
    }

    private viewRequest(request: InventoryRequest) {
        this.currentSelectedRequest = request;
        this.showRequestView = true;
    }

    private showApproveConfirmation(request: InventoryRequest) {
        this.currentSelectedRequest = request;
        this.approveDialogOpened = true;
    }

    private async approveCurrentSelectedRequest() {
        if (!this.currentSelectedRequest) {
            return;
        }

        let result = await InventoryRequestEndpoint.approveRequest(this.currentSelectedRequest.id!);
        if (result.result) {
            AppNotification.showSuccess("Request approved, you can now ship items for this request");
            await this.refreshCounts();
            this.filterGrid();
        } else {
            AppNotification.showError(result.message!);
        }

    }

    private shipRequest(request: InventoryRequest) {
        this.currentSelectedRequest = request;
        this.showShipmentEditor = true;
    }

    private showDeleteConfirmation(request: InventoryRequest) {
        this.currentSelectedRequest = request;
        this.deleteConfirmDialogOpened = true;
    }

    private async deleteCurrentRequest() {
        if (!this.currentSelectedRequest) {
            return;
        }

        if (this.currentSelectedRequest.approvalStatus !== ApprovalStatus.PENDING_FOR_APPROVAL) {
            AppNotification.showError("Request is already processed, you can not delete it now");
            return;
        }

        let result = await InventoryRequestEndpoint.deleteRequest(this.currentSelectedRequest.id!);
        if (result?.result) {
            AppNotification.showSuccess("Request successfully deleted")
            await this.refreshCounts();
            this.filterGrid();
        } else {
            AppNotification.showSuccess(result?.message!);
        }
    }
}