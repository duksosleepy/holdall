import {customElement, state} from "lit/decorators.js";
import {View} from "Frontend/view";
import {html, render} from "lit";
import {AdminSalesOrderRefundEndpoint} from "Frontend/generated/endpoints";
import {DateFormatter} from "Frontend/utils/date-formatter";
import {CommonUIUtils} from "Frontend/utils/common-ui-utils";
import {GridItemModel} from "@vaadin/grid";
import '@vaadin/confirm-dialog';
import '@vaadin/button';
import '@vaadin/icon';
import '@vaadin/icons';
import SalesReturnItem from "Frontend/generated/com/xor/holdall/data/model/salesreturn/SalesReturnItem";
import SalesOrderRefund from "Frontend/generated/com/xor/holdall/data/model/salesrefund/SalesOrderRefund";
import {appStore} from "Frontend/stores/app-store";

@customElement('so-refund-view-component')
export class SalesRefundViewComponent extends View {
    @state()
    showDeleteConfirm: boolean = false;

    @state()
    salesRefund: SalesOrderRefund | undefined = undefined;

    render() {

        if (!this.salesRefund) {
            return;
        }

        return html`
            <div class="bg-base flex flex-col">
                <div class="flex flex-col p-m gap-m pt-l">
                    <span class="text-l">Refund No: ${this.salesRefund.salesRefundNo}</span>
                    <span class="text-l">Refund Date: ${DateFormatter.formatDateFromStr(this.salesRefund.orderDate!)}</span>
                    <span class="text-l">Refund Details: ${CommonUIUtils.getStringSafeNA(this.salesRefund.refundDetails!)}</span>
                    <span class="text-l">Refund Reason: ${CommonUIUtils.getStringSafeNA(this.salesRefund.refundReason?.reason!)}</span>
                    <div>
                        <vaadin-grid .items="${this.salesRefund.items}" all-rows-visible>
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
                    <span class="text-l font-bold">Refunded Amount: ${CommonUIUtils.formatToCurrencyStandard(this.salesRefund.totalRefundAmount!)}</span>
                    <span class="text-l">Notes: ${CommonUIUtils.getStringSafeNA(this.salesRefund.refundNotes!)}</span>
                    <div class="flex justify-end gap-m">
                        ${appStore.isWarehouseManager || appStore.isSystemAdmin ? html`
                            <vaadin-button theme="error" @click="${() => this.showDeleteConfirm = true}">
                                <vaadin-icon class="mb-xs" icon="vaadin:trash"></vaadin-icon>
                                Delete
                            </vaadin-button>` : ''}
                    </div>
                </div>
            </div>

            <vaadin-confirm-dialog
                    header="Confirm Delete"
                    cancel
                    confirm-text="Delete"
                    .confirmTheme="${"primary error"}"
                    .opened="${this.showDeleteConfirm}"
                    @confirm="${() => {
                        this.deleteSalesRefund().then();
                    }}"
                    @cancel="${() => {
                        this.showDeleteConfirm = false;
                    }}">
                Are you sure you want to delete this sales refund?
            </vaadin-confirm-dialog>
        `;

    }

    private productRenderer = (root: HTMLElement, _: HTMLElement, model: GridItemModel<SalesReturnItem>) => {
        const salesReturnItem = model.item;
        let featuredImage =
            salesReturnItem.product.featuredImage && salesReturnItem.product.featuredImage.mediaPath!.length > 0
                ? 'app_uploads/media/' + salesReturnItem.product.featuredImage.mediaPath!.replace(/^.*[\\\/]/, '')
                : '/images/no-image.png';

        render(
            html`
                <div class="whitespace-normal flex gap-m items-center">
                    <vaadin-avatar img="${featuredImage}" name="${salesReturnItem.product.name}"
                                   alt="Product Image"></vaadin-avatar>
                    <vaadin-vertical-layout style="line-height: var(--lumo-line-height-m);">
                        <span> ${salesReturnItem.product.name}</span>
                    </vaadin-vertical-layout>
                </div>
            `,
            root
        );
    };

    async connectedCallback() {
        super.connectedCallback();
    }

    private async deleteSalesRefund() {
        await AdminSalesOrderRefundEndpoint.delete(this.salesRefund?.id!);
        this.dispatchEvent(new Event(CommonUIUtils.ON_DELETED_EVENT, {bubbles: true, cancelable: false}));
    }
}