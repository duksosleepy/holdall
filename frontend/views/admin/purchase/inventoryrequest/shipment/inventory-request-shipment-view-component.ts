import {customElement, state} from "lit/decorators.js";
import {AppComponent} from "Frontend/view";
import {html, render} from "lit";
import {DateFormatter} from "Frontend/utils/date-formatter";
import {CommonUIUtils} from "Frontend/utils/common-ui-utils";
import {GridItemModel} from "@vaadin/grid";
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
            <div class="bg-base flex flex-col">
                <div class="flex flex-col p-m gap-m pt-l">
                    <div><span
                            theme="badge ${this.shipment.shipmentStatus == InventoryRequestShipmentStatus.IN_TRANSIT ? '' : 'success'}">${CommonUIUtils.upperCaseUnderscoreToHumanFriendly(this.shipment.shipmentStatus)}</span></div>
                    <span class="text-l">Request No: ${this.shipment.inventoryRequestShipmentNo}</span>
                    <span class="text-l">Date: ${DateFormatter.formatDateFromStr(this.shipment.creationDate!)}</span>
                    <span class="text-l">Notes: ${CommonUIUtils.getStringSafeNA(this.shipment.notes)}</span>
                    <div>
                        <vaadin-grid .items="${this.shipment.requestShipmentItems}" all-rows-visible>
                            <vaadin-grid-column
                                    header="Product"
                                    .renderer="${this.productRenderer}"
                                    auto-width
                                    flex-grow="1"
                            ></vaadin-grid-column>
                            <vaadin-grid-column
                                    header="SKU"
                                    .path="${"product.sku"}"
                                    flex-grow="1"
                                    auto-width
                            ></vaadin-grid-column>
                            <vaadin-grid-column
                                    header="Quantity"
                                    .path="${"quantity"}"
                                    flex-grow="1"
                                    auto-width
                            ></vaadin-grid-column>
                            <vaadin-grid-column
                                    header="Quantity Received"
                                    .path="${"quantityReceived"}"
                                    flex-grow="1"
                                    auto-width
                            ></vaadin-grid-column>
                            <vaadin-grid-column
                                    header="Quantity Rejected"
                                    .path="${"quantityRejected"}"
                                    flex-grow="1"
                                    auto-width
                            ></vaadin-grid-column>
                        </vaadin-grid>
                    </div>
                    ${this.shipment.receives && this.shipment.receives.length > 0 ?
                            html`
                                <div class="mt-m p-m border border-contrast-30 rounded-s">
                                    <span class="text-l">Receive Details</span>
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

                                            console.warn(receive.createdBy);

                                            return html`
                                                <div tab="${"receive-tab-" + receive.id}"
                                                     class="flex flex-col mt-m">
                                                    <span class="text-l">Receive No: ${receive.inventoryRequestReceiveNo}</span>
                                                    <span class="text-l">Receive At: ${receive.receivedAt.name}</span>
                                                    <span class="text-l">Received By: ${receive.createdBy?.firstName + " " + receive.createdBy?.lastName}</span>
                                                    <span class="text-l mb-l">Notes: ${CommonUIUtils.getStringSafeNA(receive.notes)}</span>
                                                    
                                                    <vaadin-grid .items="${receive.itemsReceived}" all-rows-visible>
                                                        <vaadin-grid-column header="Product Name"
                                                                            path="product.name"></vaadin-grid-column>
                                                        <vaadin-grid-column header="Product SKU"
                                                                            path="product.sku"></vaadin-grid-column>
                                                        <vaadin-grid-column header="Received"
                                                                            path="quantityReceived"></vaadin-grid-column>
                                                        <vaadin-grid-column header="Damaged"
                                                                            path="quantityDamaged"></vaadin-grid-column>
                                                        <vaadin-grid-column header="Missing"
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
                            Close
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

    private productRenderer = (root: HTMLElement, _: HTMLElement, model: GridItemModel<InventoryRequestItem>) => {
        const inventoryRequestItem = model.item;
        let featuredImage =
            inventoryRequestItem.product.featuredImage && inventoryRequestItem.product.featuredImage.mediaPath!.length > 0
                ? 'app_uploads/media/' + inventoryRequestItem.product.featuredImage.mediaPath!.replace(/^.*[\\\/]/, '')
                : '/images/no-image.png';

        render(html`
                    <div class="whitespace-normal flex gap-m items-center">
                        <vaadin-avatar img="${featuredImage}" name="${inventoryRequestItem.product.name}"
                                       alt="Product Image"></vaadin-avatar>
                        <vaadin-vertical-layout style="line-height: var(--lumo-line-height-m);">
                            <span> ${inventoryRequestItem.product.name}</span>
                        </vaadin-vertical-layout>
                    </div>
            `,
            root);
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