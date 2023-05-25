import {customElement, query, state} from 'lit/decorators.js';
import {html} from "lit";
import '@vaadin/icon';
import '@vaadin/icons';
import type {FormLayoutResponsiveStep} from '@vaadin/form-layout';
import '@vaadin/form-layout';
import '@vaadin/combo-box';
import '@vaadin/confirm-dialog';
import '@vaadin/dialog';
import Pageable from "Frontend/generated/dev/hilla/mappedtypes/Pageable";
import {InventoryRequestShipmentEndpoint} from "Frontend/generated/endpoints";
import ApprovalStatus from "Frontend/generated/com/xor/groundwork/domain/model/entities/ApprovalStatus";
import {View} from "Frontend/view";
import {CommonUIUtils} from "Frontend/utils/common-ui-utils";
import {TextFieldValueChangedEvent} from "@vaadin/text-field";
import {Grid, GridDataProvider, GridDataProviderCallback, GridDataProviderParams} from "@vaadin/grid";
import {columnBodyRenderer} from "@vaadin/grid/lit.js";
import {GridColumnBodyLitRenderer} from "@vaadin/grid/lit";
import {DateFormatter} from "Frontend/utils/date-formatter";
import "./inventory-request-shipment-view-component";
import "./inventory-request-receive-editor";
import {AppNotification} from "Frontend/utils/messages/show-notifications";
import InventoryRequestShipment
    from "Frontend/generated/com/xor/holdall/data/model/inventory/inventoryrequestshipment/InventoryRequestShipment";
import InventoryRequestShipmentStatus
    from "Frontend/generated/com/xor/holdall/data/model/inventory/inventoryrequestshipment/InventoryRequestShipmentStatus";

@customElement('inventory-requests-shipments-view')
export class InventoryRequestsShipmentsView extends View {

    noFilter = '';

    @query('#shipments-grid')
    shipmentsGrid: any;

    @state()
    showReceiveEditor = false;

    @state()
    deleteConfirmDialogOpened = false;

    @state()
    showShipmentView = false;

    @state()
    updateLayout = false;

    private responsiveSteps: FormLayoutResponsiveStep[] = [
        // Use one column by default
        {minWidth: 0, columns: 1},
        // Use two columns, if layout's width exceeds 500px
        {minWidth: '300px', columns: 2},
    ];

    private currentSelectedShipment: InventoryRequestShipment | undefined = undefined;

    constructor() {
        super();
    }


    render() {
        if (this.updateLayout) {
        }


        if (this.showReceiveEditor) {
            return html`
                <inventory-request-receive-editor
                        .shipment="${this.currentSelectedShipment}"
                        @on-close="${() => this.closeRequestReceiveEditor()}"
                        @on-saved="${() => {
                            this.closeRequestReceiveEditor();
                            this.filterGrid();
                        }}"></inventory-request-receive-editor>`
        }

        if (this.showShipmentView) {
            return html`
                <inventory-request-shipment-view-component
                        .shipment="${this.currentSelectedShipment}"
                        @on-create-receive="${() => {
                            this.openReceiveEditor(this.currentSelectedShipment!);
                        }}"
                        @on-close="${() => {
                            this.currentSelectedShipment = undefined;
                            this.showShipmentView = false;
                        }}"
                        @on-saved="${() => {
                            this.showShipmentView = false;
                            this.filterGrid();
                            this.currentSelectedShipment = undefined;
                        }}"
                        class="flex-1"></inventory-request-shipment-view-component>`
        }

        return html`
            <div class="flex flex-col flex-1 gap-xs">
                <div class="flex flex-col bg-base p-l shadow-xs">
                    <div class="flex justify-between items-center">
                        <h4>Filters</h4>
                    </div>
                    <div class="flex gap-m ">
                        <vaadin-text-field class="flex-1" label="Search by request no"
                                           @value-changed="${(evt: TextFieldValueChangedEvent) => {
                                               this.noFilter = evt.detail.value;
                                               this.filterGrid();
                                           }}">
                            <vaadin-icon slot="prefix" icon="vaadin:search"></vaadin-icon>
                        </vaadin-text-field>
                    </div>
                </div>

                <div class="flex flex-col flex-1 bg-base">
                    <vaadin-grid .dataProvider="${this.dataProvider}"
                                 id="shipments-grid" theme="row-stripes">
                        <vaadin-grid-column
                                header="From Store"
                                flex-grow="1"
                                auto-width
                                ${columnBodyRenderer(this.requestNoRenderer, [])}
                        ></vaadin-grid-column>
                        <vaadin-grid-column
                                header="Status"
                                auto-width
                                ${columnBodyRenderer(this.statusRenderer, [])}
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
                        this.deleteCurrentRequestShipment().then();
                    }}"
            >
                Do you really want to delete ${this.currentSelectedShipment?.inventoryRequestShipmentNo + "?"}
            </vaadin-confirm-dialog>
        `;
    }

    private requestNoRenderer: GridColumnBodyLitRenderer<InventoryRequestShipment> = (request) => html`
        <div class="flex flex-col gap-s py-s pl-l">
            <span class="text-secondary text-s">${request.inventoryRequestShipmentNo}</span>
            <span class="font-bold text-l">${request.fromWarehouse?.name}</span>
            <span class="text-secondary text-s">Created By: ${request.createdBy?.firstName + " " + request.createdBy?.lastName} @ ${DateFormatter.formatDateFromStr(request.creationDate!)}</span>
        </div>
    `;

    private statusRenderer: GridColumnBodyLitRenderer<InventoryRequestShipment> = (shipment) => {
        return html`<span
                theme="badge ${shipment.shipmentStatus == InventoryRequestShipmentStatus.IN_TRANSIT ? '' : 'success'}">${CommonUIUtils.upperCaseUnderscoreToHumanFriendly(shipment.shipmentStatus)}</span>`
    };

    private actionButtonsRenderer: GridColumnBodyLitRenderer<InventoryRequestShipment> = (shipment) => {
        return html`
            <div class="flex gap-s justify-end">
                ${CommonUIUtils.isCurrentUserShipmentReceiver(shipment)
                && shipment.shipmentStatus != InventoryRequestShipmentStatus.RECEIVED ? html`
                    <vaadin-button theme="primary" class="cursor-pointer"
                                   @click="${() => this.openReceiveEditor(shipment)}">
                        <vaadin-icon class="text-l" icon="vaadin:truck"></vaadin-icon>
                        Receive
                        <vaadin-tooltip slot="tooltip" text="Receive Shipment"></vaadin-tooltip>
                    </vaadin-button>` : html``}

                <vaadin-button theme="tertiary" class="cursor-pointer"
                               @click="${() => this.viewRequestShipment(shipment)}">
                    <vaadin-icon class="text-l" icon="lumo:eye"></vaadin-icon>
                    View Details
                    <vaadin-tooltip slot="tooltip" text="View Details"></vaadin-tooltip>
                </vaadin-button>

                ${CommonUIUtils.isCurrentUserCreator(shipment)
                && shipment.shipmentStatus != InventoryRequestShipmentStatus.RECEIVED
                        ? html`
                            <vaadin-button theme="tertiary" class="cursor-pointer"
                                           @click="${() => this.showDeleteConfirmation(shipment)}">
                                <vaadin-icon class="text-l" icon="vaadin:trash"></vaadin-icon>
                                Delete Shipment
                                <vaadin-tooltip slot="tooltip" text="Delete Shipment"></vaadin-tooltip>
                            </vaadin-button>` : html``}

            </div>
        `;
    };


    dataProvider: GridDataProvider<InventoryRequestShipment> = async (
        params: GridDataProviderParams<InventoryRequestShipment>,
        callback: GridDataProviderCallback<InventoryRequestShipment>
    ) => {
        let page: Pageable = {
            pageNumber: params.page,
            pageSize: params.pageSize,
            sort: {
                orders: [],
            },
        };

        let gridData = await InventoryRequestShipmentEndpoint.listPageable(this.noFilter, page);
        let itemCount = await InventoryRequestShipmentEndpoint.count(this.noFilter);
        callback(gridData, itemCount);
    };

    filterGrid() {
        if (this.shipmentsGrid) {
            (this.shipmentsGrid as Grid).clearCache();
        }
    }

    async connectedCallback() {
        super.connectedCallback();
        this.classList.add('w-full', 'flex', 'gap-m');
    }

    private updateLayoutC() {
        this.updateLayout = !this.updateLayout;
    }

    private closeRequestReceiveEditor() {
        this.showReceiveEditor = false;
    }

    private viewRequestShipment(request: InventoryRequestShipment) {
        this.currentSelectedShipment = request;
        this.showShipmentView = true;
    }

    private showDeleteConfirmation(request: InventoryRequestShipment) {
        this.currentSelectedShipment = request;
        this.deleteConfirmDialogOpened = true;
    }

    private openReceiveEditor(request: InventoryRequestShipment) {
        this.currentSelectedShipment = request;
        this.showReceiveEditor = true;
    }

    private async deleteCurrentRequestShipment() {
        if (!this.currentSelectedShipment) {
            return;
        }

        let result = await InventoryRequestShipmentEndpoint.delete(this.currentSelectedShipment.id!);
        AppNotification.showSuccess("Request successfully deleted")
        this.filterGrid();
    }
}