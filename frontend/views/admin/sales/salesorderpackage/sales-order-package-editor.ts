import {customElement, property, state} from "lit/decorators.js";
import {View} from "Frontend/view";
import {html} from "lit";
import {AdminSalesOrderEndpoint, AdminSalesOrderPackageEndpoint, ProductEndpoint} from "Frontend/generated/endpoints";
import SalesOrder from "Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrder";
import SalesOrderPackage from "Frontend/generated/com/xor/holdall/data/model/salespackage/SalesOrderPackage";
import {Binder, field} from "@hilla/form";
import SalesOrderPackageModel from "Frontend/generated/com/xor/holdall/data/model/salespackage/SalesOrderPackageModel";
import SalesOrderPackageItem from "Frontend/generated/com/xor/holdall/data/model/salespackage/SalesOrderPackageItem";
import ApprovalStatus from "Frontend/generated/com/xor/groundwork/domain/model/entities/ApprovalStatus";
import {columnBodyRenderer} from "@vaadin/grid/lit.js";
import {GridColumnBodyLitRenderer} from "@vaadin/grid/lit";
import {AppNotification} from "Frontend/utils/messages/show-notifications";
import SalesOrderPackageStatus
    from "Frontend/generated/com/xor/holdall/data/model/salespackage/SalesOrderPackageStatus";
import {NumberFieldValueChangedEvent} from "@vaadin/number-field";
import {DialogOpenedChangedEvent} from "@vaadin/dialog";
import {dialogRenderer} from "@vaadin/dialog/lit.js";
import {CommonUIUtils} from "Frontend/utils/common-ui-utils";

@customElement('sales-order-package-editor')
export class SalesOrderPackageEditor extends View {
    @state()
    loadingData = false;

    @state()
    savingData = false;

    @property({
        reflect: true
    })
    orderId = -1;

    @state()
    order: SalesOrder | undefined = undefined;

    @state()
    editPackage: SalesOrderPackage | undefined = undefined;

    packageItems: SalesOrderPackageItem[] = [];

    binder = new Binder<SalesOrderPackage, SalesOrderPackageModel>(this, SalesOrderPackageModel);

    render() {
        if (this.loadingData) {
            return html`
                <div class="xorapp-page-loading-indicator"></div>`;
        }

        if (!this.order) {
            return '';
        }

        return html`
            <div class="p-l border-b border-contrast-30">
                <h3 class="m-0">${this.editPackage ? "Edit Package" : "New Package"}</h3>
            </div>
            <div class="p-l flex flex-col gap-s" style="max-height: 75vh;">
                <span class="font-size-l font-bold">Sales Order No: ${this.order.orderNo}</span>
                <span class="font-size-l font-bold">Customer: ${this.order.customer?.fullName}</span>
                <vaadin-scroller scroll-direction="vertical" class="border-contrast-30 border-t">
                    <div class="flex flex-col pb-l">
                        <vaadin-date-picker ${field(this.binder.model.packageDate)}
                                            label="Packaging Date"></vaadin-date-picker>
                        <vaadin-text-area ${field(this.binder.model.packageDetails)}
                                          label="Package Details (if any)"></vaadin-text-area>

                        <vaadin-grid .items="${this.packageItems}" theme="row-stripes" all-rows-visible>
                            <vaadin-grid-column
                                    ${columnBodyRenderer(this.itemDescriptionRenderer)}
                                    header="Item & Description"
                                    resizable
                                    width="300px"
                            ></vaadin-grid-column>
                            <vaadin-grid-column
                                    path="soItem.quantity"
                                    header="Order Quantity"
                                    auto-width
                                    resizable
                            ></vaadin-grid-column>
                            <vaadin-grid-column
                                    path="soItem.quantityRefunded"
                                    header="Quantity Refunded"
                                    auto-width
                                    resizable
                            ></vaadin-grid-column>
                            <vaadin-grid-column
                                    path="soItem.quantityPackaged"
                                    header="Already Packed"
                                    auto-width
                                    resizable
                            ></vaadin-grid-column>
                            <vaadin-grid-column
                                    ${columnBodyRenderer(this.quantityToPackRenderer)}
                                    header="Quantity To Pack"
                                    auto-width
                                    resizable
                            ></vaadin-grid-column>
                        </vaadin-grid>

                        <vaadin-text-area ${field(this.binder.model.packageNotes)}
                                          label="Notes (if any)"></vaadin-text-area>
                        <div class="flex justify-end gap-m mt-l">
                            <vaadin-button theme="primary" @click="${() => this.savePackage()}">Save</vaadin-button>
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

    private itemDescriptionRenderer: GridColumnBodyLitRenderer<SalesOrderPackageItem> =
        (packageItem) => {
            let featuredImage =
                packageItem.product.featuredImage && packageItem.product.featuredImage.mediaPath!.length > 0
                    ? 'app_uploads/media/' + packageItem.product.featuredImage.mediaPath!.replace(/^.*[\\\/]/, '')
                    : '/images/no-image.png';

            return html`
                <div class="flex gap-m py-s whitespace-normal">
                    <vaadin-avatar theme="xlarge" img="${featuredImage}" name="${packageItem.product.name}"
                                   alt="Product Image"></vaadin-avatar>
                    <div class="flex flex-col gap-s">
                        <span class="whitespace-normal"> ${packageItem.product.name} </span>
                        <span class="text-s text-secondary"> ${packageItem.product.sku} </span>
                        <span class="text-s text-secondary"> ${this.order?.orderNo} </span>
                    </div>
                </div>`;

        }

    private quantityToPackRenderer: GridColumnBodyLitRenderer<SalesOrderPackageItem> =
        (packageItem) => {
            let maxPackageQty = (packageItem.soItem.quantity - (packageItem.soItem.quantityPackaged + packageItem.soItem.quantityRefunded));
            return html`
                <div class="flex flex-col gap-m py-s">
                    ${maxPackageQty <= 0 ? html`
                        <vaadin-number-field class="w-full" placeholder="Add quantity to pack" disabled>
                            <div slot="suffix">${packageItem.product.productUnit.unit}</div>
                        </vaadin-number-field>` : html`
                        <vaadin-number-field class="w-full" placeholder="Add quantity to pack"
                                             .max="${maxPackageQty}"
                                             .value="${maxPackageQty}"
                                             @value-changed="${(evt: NumberFieldValueChangedEvent) => {
                                                 packageItem.quantity = +evt.detail.value;
                                             }}"
                        >
                            <div slot="suffix">${packageItem.product.productUnit.unit}</div>
                        </vaadin-number-field>`}
                    <div class="flex flex-col items-end">
                        <span>Stock on hand:${packageItem.product.availableStock}</span>
                        <span>${this.order?.warehouse?.name!}</span>
                    </div>
                </div>`;

        }

    async connectedCallback() {
        super.connectedCallback();
        this.classList.add("flex", "flex-1", "flex-col", "bg-base");

        if (this.orderId > 0) {
            await this.loadOrder();
        }

        if (this.editPackage) {
            this.loadEditItems();
        } else {
            this.loadItems();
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
        this.order = await AdminSalesOrderEndpoint.get(this.orderId);
        this.loadingData = false;
    }

    private async loadItems() {
        if (!this.order || !this.order.items) {
            return;
        }

        this.loadingData = true;

        let packageItems: SalesOrderPackageItem[] = [];
        for (let soItem of this.order.items!) {
            if (soItem) {
                let packageItem: SalesOrderPackageItem = {} as SalesOrderPackageItem;
                packageItem.soItem = soItem;
                packageItem.quantity = 0;
                packageItem.product = soItem.purchasedProduct;
                packageItem.product.availableStock = await ProductEndpoint.getStockOnHandForProductAndWarehouseId(packageItem.product.id, this.order.warehouse?.id!);
                packageItem.approvalStatus = ApprovalStatus.APPROVED;
                packageItems.push(packageItem);
            }
        }

        this.packageItems = [...packageItems];
        this.loadingData = false;
    }

    private loadEditItems() {

    }

    private async savePackage() {
        if (this.savingData) {
            return;
        }

        let salesPackage = this.binder.value;
        salesPackage.approvalStatus = ApprovalStatus.APPROVED;
        salesPackage.forOrder = this.order;
        salesPackage.status = SalesOrderPackageStatus.PACKAGED;
        salesPackage.warehouse = this.order?.warehouse!;
        let valid = await this.binder.validate();
        if (valid.length > 0) {
            if (!(valid.length == 1 && valid[0].property === "items")) {
                return;
            }
        }


        let finalPackageItems: SalesOrderPackageItem[] = [];
        for (let packageItem of this.packageItems) {
            let maxPackageQty = (packageItem.soItem.quantity - (packageItem.soItem.quantityPackaged ? packageItem.soItem.quantityPackaged : 0));
            if (packageItem.quantity > maxPackageQty) {
                AppNotification.showError("Please add valid quantity for " + (packageItem.product.name + "(" + packageItem.product.sku) + ")");
                return;
            }

            if (packageItem.quantity > 0) {
                finalPackageItems.push(packageItem);
            }
        }

        this.savingData = true;
        salesPackage.items = finalPackageItems;

        let result = await AdminSalesOrderPackageEndpoint.update(salesPackage);
        if (result.result) {
            // this.binder.clear();
            this.packageItems = [];
            this.orderId = -1;
            this.order = undefined;
            AppNotification.showSuccess("Package successfully created.")
            this.dispatchEvent(new Event(CommonUIUtils.ON_SAVED_EVENT, {bubbles: true, cancelable: false}));
        } else {
            AppNotification.showError(result.message!);
        }

        this.savingData = false;
    }
}
