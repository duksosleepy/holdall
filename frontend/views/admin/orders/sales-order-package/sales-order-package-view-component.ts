import {customElement} from "lit/decorators";
import {View} from "Frontend/view";
import {html} from "lit";
import {Binder, field} from "@hilla/form";
import SOShippingDetails from "Frontend/generated/com/xor/holdall/data/model/salesorder/SOShippingDetails";
import SOShippingDetailsModel from "Frontend/generated/com/xor/holdall/data/model/salesorder/SOShippingDetailsModel";
import {state} from "lit/development/decorators";
import DispatchCarrier from "Frontend/generated/com/xor/holdall/data/model/carrier/DispatchCarrier";
import {dialogFooterRenderer, dialogRenderer} from '@vaadin/dialog/lit.js';
import {format} from "date-fns";
import {AdminSalesOrderEndpoint} from "Frontend/generated/endpoints";
import {AppNotification} from "Frontend/utils/messages/show-notifications";
import SalesOrderPackage from "Frontend/generated/com/xor/holdall/data/model/salespackage/SalesOrderPackage";

@customElement('so-package-view-component')
export class SalesOrderPackageViewComponent extends View {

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

        return html`${this.dispatchCarriers && this.dispatchCarriers.length > 0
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
            : html``}`;
    }

    initShippingDetails() {
        if (!this.dispatchCarriers || this.dispatchCarriers.length <= 0) {
            AppNotification.showError('Please add dispatch carrieres!');
            return;
        }
        this.showShippingDetails = true;
    }

    editShippingDetails() {
        if (!this.soPackage) {
            return;
        }

        this.shippingDetailsBinder.read(this.soPackage.shippingDetails);
        this.showShippingDetails = true;
    }

    async saveShippingDetails() {
        if (!this.soPackage) {
            return;
        }

        if (this.savingShippingDetails) {
            return;
        }

        var validate = await this.shippingDetailsBinder.validate();
        if (validate.length > 0) {
            return;
        }

        this.savingShippingDetails = true;
        const shippingDetails = this.shippingDetailsBinder.value;
        const result = await AdminSalesOrderEndpoint.addShippingDetailsToPackage(shippingDetails, this.soPackage.id!);

        if (result) {
            AppNotification.show('Details successfully updated!', 'top-center', 'success', 4000);
            // this.loadOrder();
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

    async connectedCallback() {
        super.connectedCallback();
        this.dispatchCarriers = await AdminSalesOrderEndpoint.getAllAvailableCarriers();
    }
}