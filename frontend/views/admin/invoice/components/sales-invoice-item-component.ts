import {AppComponent} from "Frontend/view";
import {customElement, state} from "lit/decorators.js";
import SalesInvoiceItem from "Frontend/generated/com/xor/holdall/data/model/salesinvoice/SalesInvoiceItem";
import {html} from "lit";
import {CommonUIUtils} from "Frontend/utils/common-ui-utils";
import {ProductEndpoint} from "Frontend/generated/endpoints";

@customElement("sales-invoice-item-component")
export class SalesInvoiceItemComponent extends AppComponent {

    invoiceItem: SalesInvoiceItem | undefined = undefined;

    @state()
    inventoryAvailableForSaleForProduct = 0;

    @state()
    updateLayout = false;

    render() {
        if (this.updateLayout) {
        }

        if (!this.invoiceItem) {
            return html``;
        }

        return html`
            <li class="flex flex-row gap-s p-m border-b border-contrast-10 items-center">
                <div class="flex-1 flex-col flex items-top gap-s">
                    <div class="flex gap-s">
                        <vaadin-avatar img="${
                                (this.invoiceItem.product.featuredImage
                                        ? 'app_uploads/media/' + this.invoiceItem.product.featuredImage!.mediaPath!.replace(/^.*[\\\/]/, '')
                                        : '/images/no-image.png')}"
                                       name="${this.invoiceItem.product.name}"></vaadin-avatar>

                        <div class="flex-1 flex flex-col">
                            <h5>
                                ${this.invoiceItem.product.name}
                            </h5>
                            <span class="text-secondary">
                                ${this.inventoryAvailableForSaleForProduct} available
                            </span>
                        </div>
                    </div>
                    <div>
                        <vaadin-button
                                theme="tertiary-inline error"
                                class="mt-s cursor-pointer"
                                @click=${() => {
                                    this.deleteItem();
                                }}>Delete Item
                        </vaadin-button>
                    </div>
                </div>
                <div class="text-right">
                    <vaadin-integer-field
                            label="Quantity"
                            class="mr-m"
                            value="${this.invoiceItem.quantity}"
                            has-controls
                            min="0"
                            @value-changed=${(evt: CustomEvent) => {
                                if (+evt.detail.value != this.invoiceItem!.quantity) {
                                    this.invoiceItem!.quantity = +evt.detail.value;
                                }
                                this.updateLayoutC();
                            }}
                    ></vaadin-integer-field>
                </div>
                <div class="text-right">
                    <vaadin-number-field
                            label="Price"
                            class="mr-m"
                            value="${this.invoiceItem.price}"
                            min="0"
                            @value-changed=${(evt: CustomEvent) => {
                                if (+evt.detail.value != this.invoiceItem!.quantity) {
                                    this.invoiceItem!.price = +evt.detail.value;
                                }
                                this.updateLayoutC();
                            }}

                            .value="${this.invoiceItem.product.price.price}"
                    ></vaadin-number-field>
                </div>
                <div>
                    <vaadin-number-field
                            label="Discount (in %)"
                            class="mr-m"
                            value="${this.invoiceItem.discount}"
                            min="0"
                            @value-changed=${(evt: CustomEvent) => {
                                if (+evt.detail.value != this.invoiceItem!.quantity) {
                                    this.invoiceItem!.discount = +evt.detail.value;
                                }
                                this.updateLayoutC();
                            }}

                            .value="${this.invoiceItem.discount}"
                    ></vaadin-number-field>
                </div>
            </li>`;
    }

    private updateLayoutC() {
        this.updateLayout = !this.updateLayout;
    }

    private deleteItem() {
        this.dispatchEvent(new Event(CommonUIUtils.ON_DELETED_EVENT, {bubbles: true, cancelable: false}));
    }

    async connectedCallback() {
        super.connectedCallback();
        if (this.invoiceItem) {
            this.inventoryAvailableForSaleForProduct =
                await ProductEndpoint.getAvailableQuantityCurrentWarehouse(this.invoiceItem.product.id);
        }
    }
}