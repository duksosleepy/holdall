import {customElement, property, state} from "lit/decorators.js";
import {View} from "Frontend/view";
import {html} from "lit";
import {InventoryRequestReceiveEndpoint, InventoryRequestShipmentEndpoint,} from "Frontend/generated/endpoints";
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
import "@vaadin/radio-group";
import "@vaadin/vaadin-radio-button";
import "@vaadin/form-layout";
import InventoryRequestShipment
    from "Frontend/generated/com/xor/holdall/data/model/inventory/inventoryrequestshipment/InventoryRequestShipment";
import InventoryRequestReceive
    from "Frontend/generated/com/xor/holdall/data/model/inventory/inventoryrequestshipment/InventoryRequestReceive";
import InventoryRequestReceiveItem
    from "Frontend/generated/com/xor/holdall/data/model/inventory/inventoryrequestshipment/InventoryRequestReceiveItem";
import InventoryRequestReceiveModel
    from "Frontend/generated/com/xor/holdall/data/model/inventory/inventoryrequestshipment/InventoryRequestReceiveModel";


@customElement('inventory-request-receive-editor')
export class InventoryRequestReceiveEditor extends View {
    @state()
    loadingData = false;

    @state()
    savingData = false;

    @property({
        reflect: true
    })
    shipmentId = -1;

    @state()
    shipment: InventoryRequestShipment | undefined = undefined;

    @state()
    editInventoryRequestReceive: InventoryRequestReceive | undefined = undefined;

    receiveItems: InventoryRequestReceiveItem[] = [];

    private binder = new Binder<InventoryRequestReceive, InventoryRequestReceiveModel>(this, InventoryRequestReceiveModel);

    @state()
    updateLayout = false;

    render() {
        if (this.updateLayout) {
        }

        if (this.loadingData) {
            return html`
                <div class="xorapp-page-loading-indicator"></div>`;
        }

        if (!this.shipment) {
            return '';
        }

        return html`
            <div class="p-l border-b border-contrast-30">
                <h3 class="m-0">${this.editInventoryRequestReceive ? "Edit Shipment" : "New Shipment"}</h3>
            </div>
            <div class="p-l flex flex-col gap-s" style="max-height: 75vh;">
                <span class="font-size-l font-bold">Request No: ${this.shipment.inventoryRequestShipmentNo}</span>
                <span class="font-size-l font-bold">From Store: ${this.shipment.fromWarehouse?.name}</span>
                <vaadin-scroller scroll-direction="vertical" class="border-contrast-30 border-t">
                    <div class="flex flex-col pb-l">
                        <vaadin-text-area ${field(this.binder.model.notes)}
                                          label="Details (if any)"
                                          placeholder="e.g Some items are received as damaged"></vaadin-text-area>
                        <span class="mt-l text-secondary">Items and Description</span>
                        <vaadin-grid .items="${this.receiveItems}" theme="row-stripes" all-rows-visible>
                            <vaadin-grid-column
                                    ${columnBodyRenderer(this.itemDescriptionRenderer)}
                                    header="Item & Description"
                                    resizable
                                    width="300px"
                            ></vaadin-grid-column>
                            <vaadin-grid-column
                                    ${columnBodyRenderer(this.shipmentQuantityRenderer)}
                                    header="Shipment Quantity"
                                    auto-width
                                    resizable
                            ></vaadin-grid-column>
                            <vaadin-grid-column
                                    ${columnBodyRenderer(this.quantityToReceiveRenderer)}
                                    header="Quantity To Receive"
                                    auto-width
                                    resizable
                            ></vaadin-grid-column>
                            <vaadin-grid-column
                                    ${columnBodyRenderer(this.quantityToRejectRenderer, [this.updateLayout])}
                                    header="Quantity To Reject"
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

    private itemDescriptionRenderer: GridColumnBodyLitRenderer<InventoryRequestReceiveItem> =
        (receiveItem) => {
            let featuredImage =
                receiveItem.product.featuredImage && receiveItem.product.featuredImage.mediaPath!.length > 0
                    ? 'app_uploads/media/' + receiveItem.product.featuredImage.mediaPath!.replace(/^.*[\\\/]/, '')
                    : '/images/no-image.png';

            return html`
                <div class="flex gap-m py-s whitespace-normal">
                    <vaadin-avatar theme="xlarge" img="${featuredImage}" name="${receiveItem.product.name}"
                                   alt="Product Image"></vaadin-avatar>
                    <div class="flex flex-col gap-s">
                        <span class="whitespace-normal"> ${receiveItem.product.name} </span>
                        <span class="text-s text-secondary"> ${receiveItem.product.sku} </span>
                        <span class="text-s text-secondary"> ${this.shipment?.inventoryRequestShipmentNo} </span>
                    </div>
                </div>`;
        }

    private shipmentQuantityRenderer: GridColumnBodyLitRenderer<InventoryRequestReceiveItem> =
        (receiveItem) => {
            return html`
                <span class="whitespace-normal"> ${(receiveItem.shipmentItem && receiveItem.shipmentItem.quantity) ? receiveItem.shipmentItem.quantity : '0'} </span>`;
        }

    private quantityToReceiveRenderer: GridColumnBodyLitRenderer<InventoryRequestReceiveItem> = (receiveItem) => {
        let shipmentQuantity = receiveItem.shipmentItem!.quantity;
        return html`
            <div class="flex flex-col gap-m py-s">
                <vaadin-number-field class="w-full" placeholder="Enter quantity to receive"
                                     .max="${shipmentQuantity}"
                                     @value-changed="${(evt: NumberFieldValueChangedEvent) => {
                                         receiveItem.quantityReceived = +evt.detail.value;
                                         this.updateLayoutC()
                                     }}"
                >
                    <div slot="suffix">${receiveItem.product.productUnit.unit}</div>
                </vaadin-number-field>
                <div class="flex flex-col items-end">
                    <span>Receiving at: ${this.shipment?.toWarehouse?.name!}</span>
                </div>
            </div>`;

    }

    private updateLayoutC() {
        this.updateLayout = !this.updateLayout;
    }


    private quantityToRejectRenderer: GridColumnBodyLitRenderer<InventoryRequestReceiveItem> =
        (receiveItem) => {
            if (receiveItem.quantityReceived >= receiveItem.shipmentItem?.quantity!) {
                receiveItem.quantityDamaged = 0;
                receiveItem.quantityMissing = 0;
                return html`<span class="text-l">All items are received</span>`;
            }
            return html`
                <div class="flex flex-col gap-m py-s">
                    ${receiveItem.quantityReceived < receiveItem.shipmentItem?.quantity! ? html`
                        <vaadin-number-field class="w-full" placeholder="Enter quantity damaged"
                                             .value="${receiveItem.quantityDamaged}"
                                             @value-changed="${(evt: NumberFieldValueChangedEvent) => {
                                                 receiveItem.quantityDamaged = +evt.detail.value;
                                             }}">
                            <div slot="suffix">${receiveItem.product.productUnit.unit}</div>
                        </vaadin-number-field>
                        <vaadin-number-field class="w-full" placeholder="Enter quantity missing"
                                             .value="${receiveItem.quantityMissing}"
                                             @value-changed="${(evt: NumberFieldValueChangedEvent) => {
                                                 receiveItem.quantityMissing = +evt.detail.value;
                                             }}">
                            <div slot="suffix">${receiveItem.product.productUnit.unit}</div>
                        </vaadin-number-field>` : html`<span class="text-l">All items are received</span>`}
                </div>`;

        }

    async connectedCallback() {
        super.connectedCallback();
        this.classList.add("flex", "flex-1", "flex-col", "bg-base");

        if (this.shipmentId > 0) {
            await this.loadOrder();
        }

        if (this.editInventoryRequestReceive) {
            this.loadEditItems();
        } else {
            await this.loadItems();
        }
    }

    closeEditor() {
        this.dispatchEvent(new Event(CommonUIUtils.ON_CLOSE_EVENT, {bubbles: true, cancelable: false}));
    }

    private async loadOrder() {
        if (this.shipmentId < 0) {
            return;
        }

        this.loadingData = true;
        this.shipment = await InventoryRequestShipmentEndpoint.get(this.shipmentId);
        console.warn(this.shipment);
        this.loadingData = false;
    }

    private async loadItems() {
        if (!this.shipment || !this.shipment.requestShipmentItems) {
            return;
        }

        this.loadingData = true;

        let inventoryRequestShipmentItems: InventoryRequestReceiveItem[] = [];
        for (let shipmentItem of this.shipment.requestShipmentItems!) {
            if (shipmentItem) {
                let inventoryRequestReceiveItem: InventoryRequestReceiveItem = {} as InventoryRequestReceiveItem;
                inventoryRequestReceiveItem.shipmentItem = shipmentItem;
                inventoryRequestReceiveItem.quantityReceived = 0;
                inventoryRequestReceiveItem.product = shipmentItem.product;
                inventoryRequestReceiveItem.approvalStatus = ApprovalStatus.APPROVED;
                inventoryRequestShipmentItems.push(inventoryRequestReceiveItem);
            }
        }

        this.receiveItems = [...inventoryRequestShipmentItems];
        this.loadingData = false;
    }

    private loadEditItems() {

    }

    private async saveShipment() {
        if (!this.shipment) {
            return;
        }

        if (this.savingData) {
            return;
        }

        let valid = await this.binder.validate();
        console.warn(valid);
        if (valid.length > 8) {
            return;
        }

        let inventoryRequestReceive = this.binder.value;
        let inventoryRequestShipmentItems: InventoryRequestReceiveItem[] = [];
        for (let receiveItem of this.receiveItems) {
            let shipmentQuantity = receiveItem.shipmentItem!.quantity;

            if (receiveItem.quantityReceived > shipmentQuantity) {
                AppNotification.showError("Please add valid quantity for " + (receiveItem.product.name + "(" + receiveItem.product.sku) + ")");
                return;
            }

            let totalReceived = (receiveItem.quantityReceived ? receiveItem.quantityReceived : 0) + (receiveItem.quantityDamaged ? receiveItem.quantityDamaged : 0) + (receiveItem.quantityMissing ? receiveItem.quantityMissing : 0);
            if (totalReceived > shipmentQuantity) {
                AppNotification.showError("you can not receive more quantity than shipped, please make sure (received + damaged + missing) = " + shipmentQuantity + " for product" + (receiveItem.product.name + "(" + receiveItem.product.sku) + ")");
                return;
            }
            if (totalReceived < shipmentQuantity) {
                AppNotification.showError("you can not receive less quantity than shipped, please make sure (received + damaged + missing) = " + shipmentQuantity + " for product" + (receiveItem.product.name + "(" + receiveItem.product.sku) + ")");
                return;
            }

            inventoryRequestShipmentItems.push(receiveItem);
        }

        this.savingData = true;
        inventoryRequestReceive.approvalStatus = ApprovalStatus.APPROVED;
        inventoryRequestReceive.fromWarehouse = this.shipment?.fromWarehouse;
        inventoryRequestReceive.receivedAt = this.shipment?.toWarehouse!;
        inventoryRequestReceive.itemsReceived = inventoryRequestShipmentItems;
        console.warn(inventoryRequestReceive);

        let result = await InventoryRequestReceiveEndpoint.createShipmentReceive(inventoryRequestReceive, this.shipment?.id!);
        if (result.result) {
            this.binder.clear();
            this.receiveItems = [];
            this.shipmentId = -1;
            this.shipment = undefined;
            AppNotification.showSuccess("Items successfully refunded.")
            this.dispatchEvent(new Event(CommonUIUtils.ON_SAVED_EVENT, {bubbles: true, cancelable: false}));
        } else {
            AppNotification.showError(result.message!);
        }

        this.savingData = false;
    }
}
