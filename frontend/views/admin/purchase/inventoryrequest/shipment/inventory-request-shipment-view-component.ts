import {customElement, state} from "lit/decorators.js";
import {AppComponent} from "Frontend/view";
import {html} from "lit";
import {DateFormatter} from "Frontend/utils/date-formatter";
import {CommonUIUtils} from "Frontend/utils/common-ui-utils";
import '@vaadin/confirm-dialog';
import '@vaadin/button';
import '@vaadin/icon';
import '@vaadin/icons';
import InventoryRequestItem
    from "Frontend/generated/com/xor/holdall/data/model/inventory/inventoryrequest/InventoryRequestItem";
import {InventoryRequestEndpoint} from "Frontend/generated/endpoints";
import {AppNotification} from "Frontend/utils/messages/show-notifications";
import InventoryRequestShipment
    from "Frontend/generated/com/xor/holdall/data/model/inventory/inventoryrequestshipment/InventoryRequestShipment";
import InventoryRequestShipmentStatus
    from "Frontend/generated/com/xor/holdall/data/model/inventory/inventoryrequestshipment/InventoryRequestShipmentStatus";
import InventoryRequestReceiveItem
    from "Frontend/generated/com/xor/holdall/data/model/inventory/inventoryrequestshipment/InventoryRequestReceiveItem";
import {columnBodyRenderer, GridColumnBodyLitRenderer} from "@vaadin/grid/lit.js";
import {translate} from "lit-translate";

@customElement('inventory-request-shipment-view-component')
export class InventoryRequestShipmentViewComponent extends AppComponent {
    public static ON_CREATE_RECEIVE = 'on-create-receive';

    @state()
    showDeleteConfirm: boolean = false;

    @state()
    shipment: InventoryRequestShipment | undefined = undefined;

    @state()
    private deleteConfirmOpened: boolean = false;

    @state()
    private rejectionReason: string = "";

    render() {

        if (!this.shipment) {
            return html``;
        }

        return html`
            <div class="bg-base flex flex-col h-full overflow-scroll">
                <div class="flex flex-col p-m gap-m pt-l">
                    <div><span
                            theme="badge ${this.shipment.shipmentStatus == InventoryRequestShipmentStatus.IN_TRANSIT ? '' : 'success'}">${CommonUIUtils.upperCaseUnderscoreToHumanFriendly(this.shipment.shipmentStatus)}</span>
                    </div>
                    <span class="text-l">${translate('shipment.request-no')} ${this.shipment.inventoryRequestShipmentNo}</span>
                    <span class="text-l">${translate('shipment.date')} ${DateFormatter.formatDateFromStr(this.shipment.creationDate!)}</span>
                    <span class="text-l">${translate('shipment.note')} ${CommonUIUtils.getStringSafeNA(this.shipment.notes)}</span>
                    <div>
                        <vaadin-grid .items="${this.shipment.requestShipmentItems}" all-rows-visible>
                            <vaadin-grid-column
                                    header=${translate('shipment.product')}
                                    ${columnBodyRenderer(this.requestProductRenderer)}
                                    auto-width
                                    flex-grow="1"
                            ></vaadin-grid-column>
                            <vaadin-grid-column
                                    header=${translate('shipment.quantity')}
                                    .path="${"quantity"}"
                                    flex-grow="1"
                                    auto-width
                            ></vaadin-grid-column>
                            <vaadin-grid-column
                                    header=${translate('shipment.quantity-received')}
                                    .path="${"quantityReceived"}"
                                    flex-grow="1"
                                    auto-width
                            ></vaadin-grid-column>
                            <vaadin-grid-column
                                    header=${translate('shipment.quantity-rejected')}
                                    .path="${"quantityRejected"}"
                                    flex-grow="1"
                                    auto-width
                            ></vaadin-grid-column>
                        </vaadin-grid>
                    </div>
                    ${this.shipment.receives && this.shipment.receives.length > 0 ?
                            html`
                                <div class="mt-m p-m border border-contrast-30 rounded-s">
                                    <span class="text-l">${translate('shipment.receive-details')}</span>
                                    <vaadin-tabsheet>
                                        <vaadin-tabs slot="tabs">
                                            ${this.shipment.receives.map(receive => {
                                                if (!receive) {
                                                    return;
                                                }

                                                return html`
                                                    <vaadin-tab id="${"receive-tab-" + receive.id}">
                                                        ${receive.inventoryRequestReceiveNo}
                                                    </vaadin-tab>`;
                                            })}
                                        </vaadin-tabs>

                                        ${this.shipment.receives.map(receive => {
                                            if (!receive) {
                                                return;
                                            }

                                            return html`
                                                <div tab="${"receive-tab-" + receive.id}"
                                                     class="flex flex-col mt-m">
                                                    <span class="text-l">${translate('shipment.receive-no')} ${receive.inventoryRequestReceiveNo}</span>
                                                    <span class="text-l">${translate('shipment.receive-at')} ${receive.receivedAt.name}</span>
                                                    <span class="text-l">${translate('shipment.receive-by')} ${receive.createdBy?.firstName + " " + receive.createdBy?.lastName}</span>
                                                    <span class="text-l mb-l">${translate('shipment.note')} ${CommonUIUtils.getStringSafeNA(receive.notes)}</span>

                                                    <vaadin-grid .items="${receive.itemsReceived}" all-rows-visible>
                                                        <vaadin-grid-column header=${translate('shipment.product')}
                                                                            ${columnBodyRenderer(this.receiveProductRenderer)}
                                                                            auto-width
                                                                            flex-grow="1"></vaadin-grid-column>
                                                        <vaadin-grid-column header=${translate('shipment.received')}
                                                                            path="quantityReceived"></vaadin-grid-column>
                                                        <vaadin-grid-column header=${translate('shipment.damaged')}
                                                                            path="quantityDamaged"></vaadin-grid-column>
                                                        <vaadin-grid-column header=${translate('shipment.missing')}
                                                                            path="quantityMissing"></vaadin-grid-column>
                                                    </vaadin-grid>
                                                </div>`;
                                        })}
                                    </vaadin-tabsheet>
                                </div>` :
                            html``}
                    <div class="flex gap-s justify-end">
                        ${CommonUIUtils.isCurrentUserShipmentReceiver(this.shipment) && this.shipment.shipmentStatus != InventoryRequestShipmentStatus.RECEIVED ? html`
                            <vaadin-button theme="primary" class="cursor-pointer"
                                           @click="${() => this.receiveShipment()}">
                                Receive Shipment
                                <vaadin-tooltip slot="tooltip" text="Receive Shipment"></vaadin-tooltip>
                            </vaadin-button>` : html``}

                        <vaadin-button theme="error" class="cursor-pointer"
                                       @click="${() => this.closeView()}">
                            ${translate('shipment.close')}
                            <vaadin-tooltip slot="tooltip" text="Close"></vaadin-tooltip>
                        </vaadin-button>
                    </div>
                </div>
            </div>

            <vaadin-confirm-dialog
                    header='Confirm Delete'
                    cancel
                    confirm-text="Delete"
                    confirm-theme="error primary"
                    .opened="${this.deleteConfirmOpened}"
                    @cancel="${() => {
                        this.deleteConfirmOpened = false;
                    }}"
                    @confirm="${() => {
                        this.deleteConfirmOpened = false;
                        this.approveCurrentSelectedRequest();
                    }}"
            >
                Do you really want to approve ${this.shipment?.inventoryRequestShipmentNo + "?"}
            </vaadin-confirm-dialog>
        `;
    }

    private requestProductRenderer: GridColumnBodyLitRenderer<InventoryRequestItem> =
        (item) => {
            console.warn(item);
            if (!item.product) {
                return html``;
            }
            let featuredImage =
                item.product.featuredImage && item.product.featuredImage.mediaPath!.length > 0
                    ? 'app_uploads/media/' + item.product.featuredImage.mediaPath!.replace(/^.*[\\\/]/, '')
                    : '/images/no-image.png';

            return html`
                <div class="whitespace-normal flex gap-m items-center">
                    <vaadin-avatar img="${featuredImage}" name="${item.product.name}"
                                   alt="${item.product.name}"></vaadin-avatar>
                    <div class="flex flex-col">
                        <span> ${item.product.name}</span>
                        <span class="text-secondary"> ${item.product.sku}</span>
                    </div>
                </div>
            `;

        };

    private receiveProductRenderer: GridColumnBodyLitRenderer<InventoryRequestReceiveItem> =
        (item) => {
            if (!item.product) {
                return html``;
            }

            let featuredImage =
                item.product.featuredImage && item.product.featuredImage.mediaPath!.length > 0
                    ? 'app_uploads/media/' + item.product.featuredImage.mediaPath!.replace(/^.*[\\\/]/, '')
                    : '/images/no-image.png';

            return html`
                <div class="whitespace-normal flex gap-m items-center">
                    <vaadin-avatar img="${featuredImage}" name="${item.product.name}"
                                   alt="${item.product.name}"></vaadin-avatar>
                    <div class="flex flex-col">
                        <span> ${item.product.name}</span>
                        <span class="text-secondary"> ${item.product.sku}</span>
                    </div>
                </div>
            `;

        };

    closeView() {
        this.dispatchEvent(new Event(CommonUIUtils.ON_CLOSE_EVENT, {bubbles: true, cancelable: false}));
    }

    private async approveCurrentSelectedRequest() {
        if (!this.shipment) {
            return;
        }

        let result = await InventoryRequestEndpoint.approveRequest(this.shipment.id!);
        if (result.result) {
            AppNotification.showSuccess("Request approved, you can now ship items for this request");
            this.shipment = result.resultData;
            this.dispatchEvent(new Event(CommonUIUtils.ON_SAVED_EVENT,
                {bubbles: true, cancelable: false}));
        } else {
            AppNotification.showError(result.message!);
        }
    }

    private receiveShipment() {
        if (!this.shipment) {
            return;
        }

        this.dispatchEvent(new Event(InventoryRequestShipmentViewComponent.ON_CREATE_RECEIVE,
            {bubbles: true, cancelable: false}));
    }
}