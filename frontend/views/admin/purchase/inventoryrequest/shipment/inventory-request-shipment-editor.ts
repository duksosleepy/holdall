import {customElement, property, state} from "lit/decorators.js";
import {View} from "Frontend/view";
import {html} from "lit";
import {InventoryRequestEndpoint, InventoryRequestShipmentEndpoint,} from "Frontend/generated/endpoints";
import {Binder, field} from "@hilla/form";
import ApprovalStatus from "Frontend/generated/com/xor/groundwork/domain/model/entities/ApprovalStatus";
import {columnBodyRenderer} from "@vaadin/grid/lit.js";
import {GridColumnBodyLitRenderer} from "@vaadin/grid/lit";
import {AppNotification} from "Frontend/utils/messages/show-notifications";
import {NumberFieldValueChangedEvent} from "@vaadin/number-field";
import {DialogOpenedChangedEvent} from "@vaadin/dialog";
import {dialogRenderer} from "@vaadin/dialog/lit.js";
import {CommonUIUtils} from "Frontend/utils/common-ui-utils";
import "@vaadin/icon";
import "@vaadin/icons";
import "@vaadin/text-field";
import "@vaadin/text-area";
import "@vaadin/number-field";
import "@vaadin/combo-box";
import "@vaadin/form-layout";
import InventoryRequestShipment
    from "Frontend/generated/com/xor/holdall/data/model/inventory/inventoryrequestshipment/InventoryRequestShipment";
import InventoryRequestShipmentModel
    from "Frontend/generated/com/xor/holdall/data/model/inventory/inventoryrequestshipment/InventoryRequestShipmentModel";
import InventoryRequest
    from "Frontend/generated/com/xor/holdall/data/model/inventory/inventoryrequest/InventoryRequest";
import InventoryRequestShipmentItem
    from "Frontend/generated/com/xor/holdall/data/model/inventory/inventoryrequestshipment/InventoryRequestShipmentItem";
import InventoryRequestShipmentStatus
    from "Frontend/generated/com/xor/holdall/data/model/inventory/inventoryrequestshipment/InventoryRequestShipmentStatus";

@customElement('inventory-request-shipment-editor')
export class InventoryRequestShipmentEditor extends View {
    @state()
    loadingData = false;

    @state()
    savingData = false;

    @property({
        reflect: true
    })
    orderId = -1;

    @state()
    inventoryRequest: InventoryRequest | undefined = undefined;

    @state()
    editInventoryRequestShipment: InventoryRequestShipment | undefined = undefined;

    shipmentItems: InventoryRequestShipmentItem[] = [];

    private binder = new Binder<InventoryRequestShipment, InventoryRequestShipmentModel>(this, InventoryRequestShipmentModel);

    render() {
        if (this.loadingData) {
            return html`
                <div class="xorapp-page-loading-indicator"></div>`;
        }

        if (!this.inventoryRequest) {
            return '';
        }

        return html`
            <div class="p-l border-b border-contrast-30">
                <h3 class="m-0">${this.editInventoryRequestShipment ? "Edit Shipment" : "New Shipment"}</h3>
            </div>
            <div class="p-l flex flex-col gap-s" style="max-height: 75vh;">
                <span class="font-size-l font-bold">Request No: ${this.inventoryRequest.inventoryRequestNo}</span>
                <span class="font-size-l font-bold">From Store: ${this.inventoryRequest.fromWarehouse?.name}</span>
                <vaadin-scroller scroll-direction="vertical" class="border-contrast-30 border-t">
                    <div class="flex flex-col pb-l">
                        <vaadin-text-area ${field(this.binder.model.notes)}
                                          label="Details (if any)" placeholder="e.g Truck No: 4404"></vaadin-text-area>
                        <span class="mt-l text-secondary">Items and Description</span>
                        <vaadin-grid .items="${this.shipmentItems}" theme="row-stripes" all-rows-visible>
                            <vaadin-grid-column
                                    ${columnBodyRenderer(this.itemDescriptionRenderer)}
                                    header="Item & Description"
                                    resizable
                                    width="300px"
                            ></vaadin-grid-column>
                            <vaadin-grid-column
                                    ${columnBodyRenderer(this.requiredQuantityRenderer)}
                                    header="Required Quantity"
                                    auto-width
                                    resizable
                            ></vaadin-grid-column>
                            <vaadin-grid-column
                                    ${columnBodyRenderer(this.shippedPackagedQuantityRenderer)}
                                    header="Already Shipped"
                                    auto-width
                                    resizable
                            ></vaadin-grid-column>
                            <vaadin-grid-column
                                    ${columnBodyRenderer(this.quantityCanShipRenderer)}
                                    header="Quantity can ship"
                                    auto-width
                                    resizable
                            ></vaadin-grid-column>
                            <vaadin-grid-column
                                    ${columnBodyRenderer(this.quantityToShipRenderer)}
                                    header="Quantity To Ship"
                                    auto-width
                                    resizable
                            ></vaadin-grid-column>
                        </vaadin-grid>

                        <div class="flex justify-end gap-m mt-l">
                            <vaadin-button theme="primary" @click="${() => this.saveShipment()}">Save
                            </vaadin-button>
                            <vaadin-button theme="error" @click="${() => this.closeEditor()}">Cancel</vaadin-button>
                        </div>
                    </div>
                </vaadin-scroller>

            </div>

            <vaadin-dialog
                    aria-label="System maintenance notice"
                    .opened="${this.savingData}"
                    @opened-changed="${(event: DialogOpenedChangedEvent) => {
                        this.savingData = event.detail.value;
                    }}"
                    ${dialogRenderer(
                            () => html`
                                <div class="p-m flex flex-col">
                                    <span class="text-l">Please wait, processing your request...</span>
                                </div>
                            `,
                            []
                    )}
            ></vaadin-dialog>`;
    }

    private itemDescriptionRenderer: GridColumnBodyLitRenderer<InventoryRequestShipmentItem> =
        (shipmentItem) => {
            let featuredImage =
                shipmentItem.product.featuredImage && shipmentItem.product.featuredImage.mediaPath!.length > 0
                    ? 'app_uploads/media/' + shipmentItem.product.featuredImage.mediaPath!.replace(/^.*[\\\/]/, '')
                    : '/images/no-image.png';

            return html`
                <div class="flex gap-m py-s whitespace-normal">
                    <vaadin-avatar theme="xlarge" img="${featuredImage}" name="${shipmentItem.product.name}"
                                   alt="Product Image"></vaadin-avatar>
                    <div class="flex flex-col gap-s">
                        <span class="whitespace-normal"> ${shipmentItem.product.name} </span>
                        <span class="text-s text-secondary"> ${shipmentItem.product.sku} </span>
                        <span class="text-s text-secondary"> ${this.inventoryRequest?.inventoryRequestNo} </span>
                    </div>
                </div>`;
        }

    private shippedPackagedQuantityRenderer: GridColumnBodyLitRenderer<InventoryRequestShipmentItem> =
        (shipmentItem) => {
            return html`
                <span class="whitespace-normal"> ${shipmentItem.requestItem?.quantityShipped ? shipmentItem.requestItem?.quantityShipped : '0'} </span>`;
        }

    private requiredQuantityRenderer: GridColumnBodyLitRenderer<InventoryRequestShipmentItem> =
        (shipmentItem) => {
            return html`
                <span class="whitespace-normal"> ${(shipmentItem.requestItem && shipmentItem.requestItem.quantity) ? shipmentItem.requestItem.quantity : '0'} </span>`;
        }


    private quantityCanShipRenderer: GridColumnBodyLitRenderer<InventoryRequestShipmentItem> =
        (shipmentItem) => {
            let maxShipmentQuantity = shipmentItem.requestItem!.quantity - (shipmentItem.requestItem!.quantityShipped);
            if (maxShipmentQuantity > shipmentItem.requestItem!.currentAvailableStock) {
                maxShipmentQuantity = shipmentItem.requestItem!.currentAvailableStock;
            }
            return html`
                <span class="whitespace-normal">${maxShipmentQuantity} </span>`;
        }

    private quantityToShipRenderer: GridColumnBodyLitRenderer<InventoryRequestShipmentItem> =
        (shipmentItem) => {
            let maxShipmentQuantity = shipmentItem.requestItem!.quantity - (shipmentItem.requestItem!.quantityShipped);
            if (maxShipmentQuantity > shipmentItem.requestItem!.currentAvailableStock) {
                maxShipmentQuantity = shipmentItem.requestItem!.currentAvailableStock;
            }
            return html`
                <div class="flex flex-col gap-m py-s">
                    ${maxShipmentQuantity <= 0 ? html`
                        <vaadin-number-field class="w-full" placeholder="Item with no quantity will be ignored"
                                             readonly
                                             .value="${maxShipmentQuantity}">
                            <div slot="suffix">${shipmentItem.product.productUnit.unit}</div>
                        </vaadin-number-field>
                    ` : html`
                        <vaadin-number-field class="w-full" placeholder="Item with no quantity will be ignored"
                                             .max="${maxShipmentQuantity}"
                                             .value="${maxShipmentQuantity}"
                                             @value-changed="${(evt: NumberFieldValueChangedEvent) => {
                                                 shipmentItem.quantity = +evt.detail.value;
                                             }}"
                        >
                            <div slot="suffix">${shipmentItem.product.productUnit.unit}</div>
                        </vaadin-number-field>`}
                    <div class="flex flex-col items-end">
                        <span>Stock on hand:${shipmentItem.requestItem?.currentAvailableStock}</span>
                        <span>${this.inventoryRequest?.toWarehouse?.name!}</span>
                    </div>
                </div>`;

        }

    async connectedCallback() {
        super.connectedCallback();
        this.classList.add("flex", "flex-1", "flex-col", "bg-base");

        if (this.orderId > 0) {
            await this.loadOrder();
        }

        if (this.editInventoryRequestShipment) {
            this.loadEditItems();
        } else {
            await this.loadItems();
        }
    }

    closeEditor() {
        this.dispatchEvent(new Event(CommonUIUtils.ON_CLOSE_EVENT, {bubbles: true, cancelable: false}));
    }

    private async loadOrder() {
        if (this.orderId < 0) {
            return;
        }

        this.loadingData = true;
        this.inventoryRequest = await InventoryRequestEndpoint.get(this.orderId);
        console.warn(this.inventoryRequest);
        this.loadingData = false;
    }

    private async loadItems() {
        if (!this.inventoryRequest || !this.inventoryRequest.inventoryRequestItems) {
            return;
        }

        this.loadingData = true;

        let inventoryRequestShipmentItems: InventoryRequestShipmentItem[] = [];
        for (let requestItem of this.inventoryRequest.inventoryRequestItems!) {
            if (requestItem) {
                let salesOrderRefundItem: InventoryRequestShipmentItem = {} as InventoryRequestShipmentItem;
                salesOrderRefundItem.requestItem = requestItem;
                salesOrderRefundItem.quantity = 0;
                salesOrderRefundItem.product = requestItem.product;
                salesOrderRefundItem.approvalStatus = ApprovalStatus.APPROVED;
                inventoryRequestShipmentItems.push(salesOrderRefundItem);
            }
        }

        this.shipmentItems = [...inventoryRequestShipmentItems];
        this.loadingData = false;
    }

    private loadEditItems() {

    }

    private async saveShipment() {
        if (!this.inventoryRequest) {
            return;
        }

        if (this.savingData) {
            return;
        }

        let valid = await this.binder.validate();
        if (valid.length > 15) {
            return;
        }

        let inventoryRequestShipment = this.binder.value;
        let inventoryRequestShipmentItems: InventoryRequestShipmentItem[] = [];
        for (let shipmentItem of this.shipmentItems) {
            let maxShipmentQuantity = shipmentItem.requestItem!.quantity - (shipmentItem.requestItem!.quantityShipped);
            if (maxShipmentQuantity > shipmentItem.requestItem!.currentAvailableStock) {
                maxShipmentQuantity = shipmentItem.requestItem!.currentAvailableStock;
            }

            console.warn(maxShipmentQuantity);

            if (shipmentItem.quantity > maxShipmentQuantity) {
                AppNotification.showError("Please add valid quantity for " + (shipmentItem.product.name + "(" + shipmentItem.product.sku) + ")");
                return;
            }

            if (shipmentItem.quantity > 0) {
                inventoryRequestShipmentItems.push(shipmentItem);
            }
        }

        this.savingData = true;
        inventoryRequestShipment.approvalStatus = ApprovalStatus.APPROVED;
        inventoryRequestShipment.fromWarehouse = this.inventoryRequest?.toWarehouse;
        inventoryRequestShipment.toWarehouse = this.inventoryRequest?.fromWarehouse!;
        inventoryRequestShipment.receiver = undefined;
        inventoryRequestShipment.requestShipmentItems = inventoryRequestShipmentItems;
        inventoryRequestShipment.shipmentStatus = InventoryRequestShipmentStatus.IN_TRANSIT;

        console.warn(inventoryRequestShipment);
        let result = await InventoryRequestShipmentEndpoint.createShipment(inventoryRequestShipment, this.inventoryRequest?.id!);
        if (result.result) {
            this.binder.clear();
            this.shipmentItems = [];
            this.orderId = -1;
            this.inventoryRequest = undefined;
            AppNotification.showSuccess("Items successfully shipped.")
            this.dispatchEvent(new Event(CommonUIUtils.ON_SAVED_EVENT, {bubbles: true, cancelable: false}));
        } else {
            AppNotification.showError(result.message!);
        }

        this.savingData = false;
    }
}
