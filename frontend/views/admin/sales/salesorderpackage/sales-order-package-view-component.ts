import {customElement, state} from "lit/decorators.js";
import {View} from "Frontend/view";
import {html, render} from "lit";
import {Binder, field} from "@hilla/form";
import SOShippingDetails from "Frontend/generated/com/xor/holdall/data/model/salesorder/SOShippingDetails";
import SOShippingDetailsModel from "Frontend/generated/com/xor/holdall/data/model/salesorder/SOShippingDetailsModel";
import DispatchCarrier from "Frontend/generated/com/xor/holdall/data/model/carrier/DispatchCarrier";
import {dialogFooterRenderer, dialogRenderer} from '@vaadin/dialog/lit.js';
import {format} from "date-fns";
import {AdminSalesOrderEndpoint, AdminSalesOrderPackageEndpoint} from "Frontend/generated/endpoints";
import {AppNotification} from "Frontend/utils/messages/show-notifications";
import SalesOrderPackage from "Frontend/generated/com/xor/holdall/data/model/salespackage/SalesOrderPackage";
import {DateFormatter} from "Frontend/utils/date-formatter";
import {CommonUIUtils} from "Frontend/utils/common-ui-utils";
import {GridItemModel} from "@vaadin/grid";
import SalesOrderPackageItem from "Frontend/generated/com/xor/holdall/data/model/salespackage/SalesOrderPackageItem";
import SalesOrderPackageStatus
    from "Frontend/generated/com/xor/holdall/data/model/salespackage/SalesOrderPackageStatus";
import '@vaadin/confirm-dialog';
import '@vaadin/button';
import '@vaadin/icon';
import '@vaadin/icons';
import {appStore} from "Frontend/stores/app-store";

@customElement('so-package-view-component')
export class SalesOrderPackageViewComponent extends View {
    @state()
    showDeleteConfirm: boolean = false;

    @state()
    showMarkDelivered: boolean = false;

    @state()
    showShippingDetails: boolean = false;

    @state()
    savingShippingDetails: boolean = false;

    @state()
    dispatchCarriers: DispatchCarrier[] = [];

    @state()
    soPackage: SalesOrderPackage | undefined = undefined;

    private shippingDetailsBinder = new Binder<SOShippingDetails, SOShippingDetailsModel>(this, SOShippingDetailsModel);

    render() {

        if (!this.soPackage) {
            return;
        }

        return html`
            <div class="bg-base flex flex-col">
                <div class="flex flex-col p-m gap-m pt-l">
                    <div>
                        <span theme="${CommonUIUtils.getThemeBySalesOrderPackagingStatus('badge', this.soPackage.status)}">${this.soPackage.status}</span>
                    </div>
                    <span class="text-l">Package No: ${this.soPackage.packageNo}</span>
                    <span class="text-l">Package Date: ${DateFormatter.formatDateFromStr(this.soPackage.packageDate!)}</span>
                    <span class="text-l">Package Details: ${CommonUIUtils.getStringSafeNA(this.soPackage.packageDetails)}</span>
                    <div>
                        <vaadin-grid .items="${this.soPackage.items}" all-rows-visible>
                            <vaadin-grid-column
                                    header="Product"
                                    .renderer="${this.productRenderer}"
                                    flex-grow="1"
                            ></vaadin-grid-column>
                            <vaadin-grid-column
                                    header="SKU"
                                    .path="${"product.sku"}"
                                    flex-grow="0"
                                    auto-width
                            ></vaadin-grid-column>
                            <vaadin-grid-column
                                    header="Quantity"
                                    .path="${"quantity"}"
                                    flex-grow="0"
                                    auto-width
                            ></vaadin-grid-column>
                        </vaadin-grid>
                    </div>
                    <span class="text-l">Notes: ${CommonUIUtils.getStringSafeNA(this.soPackage.packageNotes)}</span>
                    <div class="flex justify-end gap-m">
                        ${this.soPackage.status === SalesOrderPackageStatus.PACKAGED ? html`
                            <vaadin-button theme="">
                                <vaadin-icon icon="vaadin:print"
                                             @click="${() => this.printPackagingSlip()}"></vaadin-icon>
                                Print Packaging Slip
                            </vaadin-button>
                            <vaadin-button theme="primary" @click="${() => this.initShippingDetails()}">
                                <vaadin-icon class="mb-xs" icon="vaadin:truck"></vaadin-icon>
                                Ship Package
                            </vaadin-button>
                            ${appStore.isWarehouseManager || appStore.isSystemAdmin ? html`
                                <vaadin-button theme="error" @click="${() => this.showDeleteConfirm = true}">
                                    <vaadin-icon class="mb-xs" icon="vaadin:trash"></vaadin-icon>
                                    Delete
                                </vaadin-button>` : ''}` : ''}
                        ${this.soPackage.status === SalesOrderPackageStatus.SHIPPED ? html`
                            <vaadin-button theme="primary" @click="${() => this.editShippingDetails()}">Edit Shipping Details</vaadin-button>
                            <vaadin-button theme="primary success" @click="${() => this.showMarkDelivered = true}">Mark Delivered</vaadin-button>` : ''}
                    </div>
                </div>
            </div>


            ${this.dispatchCarriers && this.dispatchCarriers.length > 0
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

                                ${dialogRenderer(() => {
                                    return html`
                                        <vaadin-vertical-layout
                                                style="align-items: stretch; width: 18rem; max-width: 100%;">
                                            <h2 style="margin-top: 0;">Dispatch Details</h2>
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
                                        </vaadin-vertical-layout>
                                    `;
                                }, [])}
                                ${dialogFooterRenderer(() => {
                                    return html`
                                        <vaadin-button
                                                @click="${() => (this.showShippingDetails = false)}">
                                            Cancel
                                        </vaadin-button>
                                        <vaadin-button theme="primary"
                                                       @click="${() => this.saveShippingDetails()}">
                                            Save
                                        </vaadin-button>
                                    `;
                                }, [])}
                        ></vaadin-dialog>`
                    : html``}

            <vaadin-confirm-dialog
                    header="Confirm Delete"
                    cancel
                    confirm-text="Delete"
                    .confirmTheme="${"primary error"}"
                    .opened="${this.showDeleteConfirm}"
                    @confirm="${() => {
                        this.deletePackage();
                    }}"
                    @cancel="${() => {
                        this.showDeleteConfirm = false;
                    }}">
                Are you sure you want to delete this package?
            </vaadin-confirm-dialog>

            <vaadin-confirm-dialog
                    header="Confirm Action"
                    cancel
                    confirm-text="Mark as delivered"
                    .opened="${this.showMarkDelivered}"
                    @confirm="${() => {
                        this.markAsDelivered().then();
                    }}"
                    @cancel="${() => {
                        this.showMarkDelivered = false;
                    }}">
                Are you sure you want to mark this package as delivered?
            </vaadin-confirm-dialog>

        `;

    }

    private productRenderer = (root: HTMLElement, _: HTMLElement, model: GridItemModel<SalesOrderPackageItem>) => {
        const packageItem = model.item;
        let featuredImage =
            packageItem.product.featuredImage && packageItem.product.featuredImage.mediaPath!.length > 0
                ? 'app_uploads/media/' + packageItem.product.featuredImage.mediaPath!.replace(/^.*[\\\/]/, '')
                : '/images/no-image.png';

        render(
            html`
                <div class="whitespace-normal flex gap-m items-center">
                    <vaadin-avatar img="${featuredImage}" name="${packageItem.product.name}"
                                   alt="Product Image"></vaadin-avatar>
                    <vaadin-vertical-layout style="line-height: var(--lumo-line-height-m);">
                        <span> ${packageItem.product.name}</span>
                    </vaadin-vertical-layout>
                </div>
            `,
            root
        );
    };

    initShippingDetails() {
        if (!this.dispatchCarriers || this.dispatchCarriers.length <= 0) {
            AppNotification.showError('Please add dispatch carriers!');
            return;
        }

        this.clearShippingDetailsForm();
        this.showShippingDetails = true;
    }

    editShippingDetails() {
        if (!this.soPackage) {
            return;
        }

        this.clearShippingDetailsForm();
        if (this.soPackage.shippingDetails) {
            this.shippingDetailsBinder.read(this.soPackage.shippingDetails!);
        }

        this.showShippingDetails = true;
    }

    async saveShippingDetails() {
        if (!this.soPackage) {
            return;
        }

        if (this.savingShippingDetails) {
            return;
        }

        let validate = await this.shippingDetailsBinder.validate();
        console.warn(validate);
        if (validate.length > 0) {
            return;
        }

        this.savingShippingDetails = true;
        const shippingDetails = this.shippingDetailsBinder.value;
        const result = await AdminSalesOrderEndpoint.addShippingDetailsToPackage(shippingDetails, this.soPackage.id!);

        if (result) {
            AppNotification.show('Shipping details successfully updated!', 'top-center', 'success', 4000);
            await this.reloadPackage();
            this.showShippingDetails = false;
        }

        this.savingShippingDetails = false;
    }

    clearShippingDetailsForm() {
        this.shippingDetailsBinder.clear();
    }

    printPackagingSlip() {
        if (!this.soPackage) {
            return;
        }
        let packagingSlipPath = this.soPackage.packagingSlipPath;

        if (packagingSlipPath && packagingSlipPath.length > 0) {
            var url = '/app_uploads/packaging_slips/' + packagingSlipPath.replace(/^.*[\\\/]/, '');
            window.open(url, '_blank')!.focus();
        } else {
            var path = AdminSalesOrderEndpoint.pullPackagingSlipForPackageId(this.soPackage.id);
            path.then((value) => {
                var url = '/app_uploads/packaging_slips/' + value.replace(/^.*[\\\/]/, '');
                window.open(url, '_blank')!.focus();
            });
        }

        // this.currentProcessingOrder = salesOrder;
        // this.showPackagingConfirmDialog = true;
    }

    private async reloadPackage() {
        if (!this.soPackage) {
            return;
        }

        this.soPackage = await AdminSalesOrderPackageEndpoint.get(this.soPackage?.id!);
        this.dispatchEvent(new Event(CommonUIUtils.ON_RELOADED_EVENT, {bubbles: true, cancelable: false}));
    }

    async connectedCallback() {
        super.connectedCallback();
        this.dispatchCarriers = await AdminSalesOrderEndpoint.getAllAvailableCarriers();
    }

    private async deletePackage() {
        await AdminSalesOrderPackageEndpoint.delete(this.soPackage?.id!);
        this.dispatchEvent(new Event(CommonUIUtils.ON_DELETED_EVENT, {bubbles: true, cancelable: false}));
    }

    private async markAsDelivered() {
        if (!this.soPackage) {
            return;
        }

        let result = await AdminSalesOrderPackageEndpoint.markPackageAsDelivered(this.soPackage.id!);
        if (result.result) {
            AppNotification.showSuccess("Package status successfully updated!");
            await this.reloadPackage();
        } else {
            AppNotification.showError(result.message!);
        }
    }
}