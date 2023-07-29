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
import InventoryRequest
    from "Frontend/generated/com/xor/holdall/data/model/inventory/inventoryrequest/InventoryRequest";
import ApprovalStatus from "Frontend/generated/com/xor/groundwork/domain/model/entities/ApprovalStatus";
import InventoryRequestItem
    from "Frontend/generated/com/xor/holdall/data/model/inventory/inventoryrequest/InventoryRequestItem";
import {InventoryRequestEndpoint} from "Frontend/generated/endpoints";
import {AppNotification} from "Frontend/utils/messages/show-notifications";
import {DialogOpenedChangedEvent} from "@vaadin/dialog";
import {dialogFooterRenderer, dialogRenderer} from "@vaadin/dialog/lit.js";
import {TextFieldValueChangedEvent} from "@vaadin/text-field";

@customElement('inventory-request-view-component')
export class InventoryRequestViewComponent extends AppComponent {
    public static ON_CREATE_SHIPMENT = 'on-create-shipment';

    @state()
    showDeleteConfirm: boolean = false;

    @state()
    inventoryRequest: InventoryRequest | undefined = undefined;

    @state()
    private approveDialogOpened: boolean = false;

    @state()
    private rejectionReasonDialogOpened: boolean = false;

    @state()
    private rejectionReason: string = "";

    render() {

        if (!this.inventoryRequest) {
            return html``;
        }

        let rejectionReason: string | undefined = undefined;

        let approvals = this.inventoryRequest.approvals!;
        for (let approval of approvals) {
            if (approval?.approvalStatus === ApprovalStatus.REJECTED) {
                rejectionReason = approval.rejectionReason;
            }
        }

        return html`
            <div class="bg-base flex flex-col">
                <div class="flex flex-col p-m gap-m pt-l">
                    <div class="flex justify-between">
                        <div>
                            <span
                                    theme="${CommonUIUtils.getThemeByApprovalStatus("badge ", this.inventoryRequest.approvalStatus!)}">${this.inventoryRequest.approvalStatus}</span>
                            ${rejectionReason ? html`<span
                                    class="text-l">Rejection Reason: ${CommonUIUtils.getStringSafeNA(rejectionReason)}</span>` : ''}
                        </div>
                    </div>
                    <span class="text-l">Request No: ${this.inventoryRequest.inventoryRequestNo}</span>
                    <span class="text-l">Date: ${DateFormatter.formatDateFromStr(this.inventoryRequest.creationDate!)}</span>
                    <span class="text-l">Notes: ${CommonUIUtils.getStringSafeNA(this.inventoryRequest.notes)}</span>
                    <div>
                        <vaadin-grid .items="${this.inventoryRequest.inventoryRequestItems}" all-rows-visible>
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
                                    header="Available Stock"
                                    .path="${"currentAvailableStock"}"
                                    flex-grow="1"
                                    auto-width
                            ></vaadin-grid-column>
                            <vaadin-grid-column
                                    header="Quantity"
                                    .path="${"quantity"}"
                                    flex-grow="1"
                                    auto-width
                            ></vaadin-grid-column>
                        </vaadin-grid>
                    </div>
                    <div class="flex gap-s justify-end">
                        ${CommonUIUtils.isCurrentUserApproves(this.inventoryRequest) ?
                                this.inventoryRequest.approvalStatus == ApprovalStatus.PENDING_FOR_APPROVAL ?
                                        html`
                                            <vaadin-button theme="primary success" class="cursor-pointer"
                                                           @click="${() => this.showApproveConfirmation()}">
                                                Approve Request
                                                <vaadin-tooltip slot="tooltip" text="Approve Request"></vaadin-tooltip>
                                            </vaadin-button>
                                            <vaadin-button theme="primary error" class="cursor-pointer"
                                                           @click="${() => this.showRejectConfirmation()}">
                                                Reject
                                                <vaadin-tooltip slot="tooltip" text="Reject Request"></vaadin-tooltip>
                                            </vaadin-button>` :
                                        this.inventoryRequest.approvalStatus == ApprovalStatus.APPROVED && !CommonUIUtils.isRequestFulfilled(this.inventoryRequest) ?
                                                html`
                                                    <vaadin-button theme="primary" class="cursor-pointer"
                                                                   @click="${() => this.shipRequest()}">
                                                        Create Shipment
                                                        <vaadin-tooltip slot="tooltip"
                                                                        text="Create Shipment"></vaadin-tooltip>
                                                    </vaadin-button>` :
                                                html``
                                : html``}

                        <vaadin-button theme="error" class="cursor-pointer"
                                       @click="${() => this.closeView()}">
                            Close
                            <vaadin-tooltip slot="tooltip" text="Close"></vaadin-tooltip>
                        </vaadin-button>
                    </div>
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
                        this.approveCurrentSelectedRequest().then();
                    }}"
            >
                Do you really want to approve ${this.inventoryRequest?.inventoryRequestNo + "?"}
            </vaadin-confirm-dialog>
            <vaadin-dialog
                    header-title="Reject"
                    .opened="${this.rejectionReasonDialogOpened}"
                    @opened-changed="${(event: DialogOpenedChangedEvent) => {
                        this.rejectionReasonDialogOpened = event.detail.value;
                    }}"
                    ${dialogRenderer(this.renderRejectionDialog, [])}
                    ${dialogFooterRenderer(this.renderRejectionFooter, [])}
            ></vaadin-dialog>
        `;
    }

    private renderRejectionDialog = () => html`
        <vaadin-vertical-layout style="align-items: stretch; width: 18rem; max-width: 100%;">
            <vaadin-text-field label="Rejection Reason"
                               @value-changed="${(evt: TextFieldValueChangedEvent) => this.rejectionReason = evt.detail.value}"></vaadin-text-field>
        </vaadin-vertical-layout>
    `;

    private renderRejectionFooter = () => html`
        <div class="flex flex-1 justify-between">
            <vaadin-button @click="${() => {
                this.rejectionReasonDialogOpened = false;
            }}">Cancel
            </vaadin-button>
            <vaadin-button theme="primary error" @click="${() => this.rejectCurrentSelectedRequest()}">Reject
            </vaadin-button>
        </div>
    `;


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
        if (!this.inventoryRequest) {
            return;
        }

        let result = await InventoryRequestEndpoint.approveRequest(this.inventoryRequest.id!);
        if (result.result) {
            AppNotification.showSuccess("Request approved, you can now ship items for this request");
            this.inventoryRequest = result.resultData;
            this.dispatchEvent(new Event(CommonUIUtils.ON_SAVED_EVENT,
                {bubbles: true, cancelable: false}));
        } else {
            AppNotification.showError(result.message!);
        }
    }

    private async rejectCurrentSelectedRequest() {
        if (!this.inventoryRequest) {
            return;
        }

        if (!this.rejectionReason || this.rejectionReason.length <= 0) {
            AppNotification.showError("Please add reason for request rejection");
            return;
        }

        let result = await InventoryRequestEndpoint.rejectRequest(this.inventoryRequest.id!, this.rejectionReason);
        if (result.result) {
            AppNotification.showSuccess("Request approved, you can now ship items for this request");
            this.inventoryRequest = result.resultData;
            this.rejectionReason = "";
            this.dispatchEvent(new Event(CommonUIUtils.ON_SAVED_EVENT,
                {bubbles: true, cancelable: false}));
        } else {
            AppNotification.showError(result.message!);
        }
    }

    private shipRequest() {
        if (!this.inventoryRequest) {
            return;
        }

        this.dispatchEvent(new Event(InventoryRequestViewComponent.ON_CREATE_SHIPMENT,
            {bubbles: true, cancelable: false}));
    }

    private showApproveConfirmation() {
        this.approveDialogOpened = true;
    }

    private showRejectConfirmation() {
        this.rejectionReasonDialogOpened = true;
    }
}