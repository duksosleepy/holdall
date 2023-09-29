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
import ApprovalStatus from "Frontend/generated/com/xor/groundwork/domain/model/entities/ApprovalStatus";
import {AppNotification} from "Frontend/utils/messages/show-notifications";
import {DialogOpenedChangedEvent} from "@vaadin/dialog";
import {dialogFooterRenderer, dialogRenderer} from "@vaadin/dialog/lit.js";
import {TextFieldValueChangedEvent} from "@vaadin/text-field";
import DamagedTransferRequest
    from "Frontend/generated/com/xor/holdall/data/model/inventory/damagedtransfer/DamagedTransferRequest";
import DamagedTransferItem
    from "Frontend/generated/com/xor/holdall/data/model/inventory/damagedtransfer/DamagedTransferItem";
import {DamagedTransferEndpoint} from "Frontend/generated/endpoints";

@customElement('damaged-transfer-request-view-component')
export class DamagedTransferRequestViewComponent extends AppComponent {
    @state()
    showDeleteConfirm: boolean = false;

    @state()
    damagedTransferRequest: DamagedTransferRequest | undefined = undefined;

    @state()
    private approveDialogOpened: boolean = false;

    @state()
    private rejectionReasonDialogOpened: boolean = false;

    @state()
    private rejectionReason: string = "";

    render() {

        if (!this.damagedTransferRequest) {
            return html``;
        }

        let rejectionReason: string | undefined = undefined;

        let approvals = this.damagedTransferRequest.approvals!;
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
                                    theme="${CommonUIUtils.getThemeByApprovalStatus("badge ", this.damagedTransferRequest.approvalStatus!)}">${this.damagedTransferRequest.approvalStatus}</span>
                            ${rejectionReason ? html`<span
                                    class="text-l">Rejection Reason: ${CommonUIUtils.getStringSafeNA(rejectionReason)}</span>` : ''}
                        </div>
                    </div>
                    <span class="text-l">Request No: ${this.damagedTransferRequest.damagedTransferNo}</span>
                    <span class="text-l">Date: ${DateFormatter.formatDateFromStr(this.damagedTransferRequest.creationDate!)}</span>
                    <span class="text-l">Notes: ${CommonUIUtils.getStringSafeNA(this.damagedTransferRequest.notes)}</span>
                    <div>
                        <vaadin-grid theme="wrap-cell-content" .items="${this.damagedTransferRequest.damagedTransferItems}" all-rows-visible>
                            <vaadin-grid-column
                                    header="Product"
                                    .renderer="${this.productRenderer}"
                                    width="200px"
                            ></vaadin-grid-column>
                            <vaadin-grid-column
                                    header="SKU"
                                    .path="${"product.sku"}"
                                    flex-grow="1"
                                    width="200px"
                            ></vaadin-grid-column>
                            <vaadin-grid-column
                                    header="Damaged Quantity"
                                    .path="${"quantity"}"
                                    flex-grow="1"
                                    auto-width
                            ></vaadin-grid-column>
                        </vaadin-grid>
                    </div>
                    <div class="flex gap-s justify-end">
                        ${CommonUIUtils.isCurrentUserApproves(this.damagedTransferRequest) ?
                                this.damagedTransferRequest.approvalStatus == ApprovalStatus.PENDING_FOR_APPROVAL ?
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
                                            </vaadin-button>` : html``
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
                Do you really want to approve ${this.damagedTransferRequest?.damagedTransferNo + "?"}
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


    private productRenderer = (root: HTMLElement, _: HTMLElement, model: GridItemModel<DamagedTransferItem>) => {
        const damagedTransferItem = model.item;
        let featuredImage =
            damagedTransferItem.product.featuredImage && damagedTransferItem.product.featuredImage.mediaPath!.length > 0
                ? 'app_uploads/media/' + damagedTransferItem.product.featuredImage.mediaPath!.replace(/^.*[\\\/]/, '')
                : '/images/no-image.png';

        render(html`
                    <div class="whitespace-normal flex gap-m items-center">
                        <vaadin-avatar img="${featuredImage}" name="${damagedTransferItem.product.name}"
                                       alt="Product Image"></vaadin-avatar>
                        <vaadin-vertical-layout style="line-height: var(--lumo-line-height-m);">
                            <span class="whitespace-normal"> ${damagedTransferItem.product.name}</span>
                        </vaadin-vertical-layout>
                    </div>
            `,
            root);
    };

    closeView() {
        this.dispatchEvent(new Event(CommonUIUtils.ON_CLOSE_EVENT, {bubbles: true, cancelable: false}));
    }

    private async approveCurrentSelectedRequest() {
        if (!this.damagedTransferRequest) {
            return;
        }

        let result = await DamagedTransferEndpoint.approveRequest(this.damagedTransferRequest.id!);
        if (result.result) {
            AppNotification.showSuccess("Transfer successfully approved, Items are transferred in your warehouse");
            this.damagedTransferRequest = result.resultData;
            this.dispatchEvent(new Event(CommonUIUtils.ON_SAVED_EVENT,
                {bubbles: true, cancelable: false}));
        } else {
            AppNotification.showError(result.message!);
        }
    }

    private async rejectCurrentSelectedRequest() {
        if (!this.damagedTransferRequest) {
            return;
        }

        if (!this.rejectionReason || this.rejectionReason.length <= 0) {
            AppNotification.showError("Please add reason for request rejection");
            return;
        }

        let result = await DamagedTransferEndpoint.rejectRequest(this.damagedTransferRequest.id!, this.rejectionReason);
        if (result.result) {
            AppNotification.showSuccess("Transfer request is rejected!");
            this.damagedTransferRequest = result.resultData;
            this.rejectionReason = "";
            this.dispatchEvent(new Event(CommonUIUtils.ON_SAVED_EVENT,
                {bubbles: true, cancelable: false}));
        } else {
            AppNotification.showError(result.message!);
        }
    }

    private showApproveConfirmation() {
        this.approveDialogOpened = true;
    }

    private showRejectConfirmation() {
        this.rejectionReasonDialogOpened = true;
    }
}