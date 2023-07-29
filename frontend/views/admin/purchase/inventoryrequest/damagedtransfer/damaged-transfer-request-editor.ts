import {customElement, query, state} from 'lit/decorators.js';
import {html, PropertyValues, render} from "lit";
import '@vaadin/icon';
import '@vaadin/icons';
import type {FormLayoutResponsiveStep} from '@vaadin/form-layout';
import '@vaadin/form-layout';
import '@vaadin/combo-box';
import {ComboBox, ComboBoxDataProvider, ComboBoxSelectedItemChangedEvent} from "@vaadin/combo-box";
import {
    ComboBoxDataProviderCallback,
    ComboBoxDataProviderParams
} from "@vaadin/combo-box/src/vaadin-combo-box-data-provider-mixin";
import Pageable from "Frontend/generated/dev/hilla/mappedtypes/Pageable";
import {AdminWarehouseEndpoint, DamagedTransferEndpoint, WarehouseUserEndpoint} from "Frontend/generated/endpoints";
import {Binder, field} from '@hilla/form';
import ApprovalStatus from "Frontend/generated/com/xor/groundwork/domain/model/entities/ApprovalStatus";
import {AppNotification} from "Frontend/utils/messages/show-notifications";
import type {ComboBoxLitRenderer} from '@vaadin/combo-box/lit.js';
import {comboBoxRenderer} from '@vaadin/combo-box/lit.js';
import Product from "Frontend/generated/com/xor/holdall/data/model/product/Product";
import {View} from "Frontend/view";
import {CommonUIUtils} from "Frontend/utils/common-ui-utils";
import Warehouse from "Frontend/generated/com/xor/holdall/data/model/warehouse/Warehouse";
import WarehouseUser from "Frontend/generated/com/xor/holdall/data/model/user/warehouse/WarehouseUser";
import DamagedTransferRequest
    from "Frontend/generated/com/xor/holdall/data/model/inventory/damagedtransfer/DamagedTransferRequest";
import DamagedTransferRequestModel
    from "Frontend/generated/com/xor/holdall/data/model/inventory/damagedtransfer/DamagedTransferRequestModel";
import DamagedTransferItem
    from "Frontend/generated/com/xor/holdall/data/model/inventory/damagedtransfer/DamagedTransferItem";
import {GridItemModel} from "@vaadin/grid";
import {NumberFieldValueChangedEvent} from "@vaadin/number-field";


@customElement('damaged-transfer-request-editor')
export class DamagedTransferRequestEditor extends View {

    @query("#to-warehouse-combo")
    toWarehouse: any;

    @query("#to-warehouse-manager-combo")
    toWarehouseManager: any;

    @state()
    private warehouseMangersData: WarehouseUser[] = [];

    items: DamagedTransferItem[] = [];

    @state()
    damagedItems: Product[] = [];

    @state()
    updateLayout = false;

    private responsiveSteps: FormLayoutResponsiveStep[] = [
        // Use one column by default
        {minWidth: 0, columns: 1},
        // Use two columns, if layout's width exceeds 500px
        {minWidth: '300px', columns: 2},
    ];

    private damagedTransferRequestBinder = new Binder<DamagedTransferRequest, DamagedTransferRequestModel>(this, DamagedTransferRequestModel);

    private processingData = false;

    constructor() {
        super();
    }

    render() {
        if (this.updateLayout) {
        }

        return html`
            <div class="flex flex-col flex-1 rounded-m gap-m">
                <div class="flex flex-1 order-items bg-base p-l shadow-s overflow-scroll">
                    <vaadin-grid .items="${this.damagedItems}" class="m-0" all-rows-visible>
                        <vaadin-grid-column
                                header="Product"
                                .renderer="${this.productRenderer}"
                                width="100px"
                        ></vaadin-grid-column>
                        <vaadin-grid-column
                                header="Damaged Quantity"
                                .path="${"stockDamaged"}"
                                flex-grow="1"
                                auto-width
                        ></vaadin-grid-column>
                        <vaadin-grid-column
                                header="Quantity To Transfer"
                                .renderer="${this.damagedQuantitySelectionRenderer}"
                                width="100px"
                        ></vaadin-grid-column>
                    </vaadin-grid>
                </div>
                <div class="order-summary flex flex-col rounded-m bg-base p-l shadow-s">
                    <vaadin-text-area
                            ${field(this.damagedTransferRequestBinder.model.notes)}
                            label="Notes (if any)"></vaadin-text-area>
                </div>
            </div>
            <div class="flex flex-col w-30 gap-m">
                <div class="customer-information flex flex-col rounded-m bg-base p-l shadow-s overflow-scroll">
                    <vaadin-combo-box
                            label="To Store"
                            id="to-warehouse-combo"
                            item-label-path="name"
                            class="w-full"
                            placeholder="Search by store name or code"
                            clear-button-visible
                            .dataProvider="${this.warehouseDataProvider}"
                            ${comboBoxRenderer(this.warehouseRenderer, [])}
                            ${field(this.damagedTransferRequestBinder.model.toWarehouse)}
                            @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<Warehouse>) => {
                                if (evt.detail.value) {
                                    this.updateWarehouseUsers(evt.detail.value).then();
                                } else {
                                    this.warehouseMangersData = [];
                                }
                            }}">
                        <vaadin-icon slot="prefix" icon="vaadin:search"></vaadin-icon>
                    </vaadin-combo-box>
                    <vaadin-combo-box
                            label="To Manager"
                            id="to-warehouse-manager-combo"
                            item-label-path="name"
                            class="w-full"
                            placeholder="Search by name"
                            clear-button-visible
                            .items="${this.warehouseMangersData}"
                            ${comboBoxRenderer(this.warehouseUserRenderer, [])}
                            ${field(this.damagedTransferRequestBinder.model.toManager)}>
                        <vaadin-icon slot="prefix" icon="vaadin:search"></vaadin-icon>
                    </vaadin-combo-box>

                </div>

                <div class="flex flex-col rounded-m bg-base p-l shadow-s overflow-scroll">
                    <vaadin-button theme="primary" @click="${() => {
                        this.sendDamageTransferRequest().then();
                    }}">
                        <vaadin-icon icon="vaadin:plus"></vaadin-icon>
                        Send Request
                    </vaadin-button>
                    <vaadin-button theme="error" @click="${() => {
                        this.closeEditor();
                    }}">
                        Cancel
                    </vaadin-button>
                </div>
            </div>
        `;
    }

    private productRenderer = (root: HTMLElement, _: HTMLElement, model: GridItemModel<Product>) => {
        const product = model.item;
        let featuredImage =
            product.featuredImage && product.featuredImage.mediaPath!.length > 0
                ? 'app_uploads/media/' + product.featuredImage.mediaPath!.replace(/^.*[\\\/]/, '')
                : '/images/no-image.png';

        render(html`
                    <div class="whitespace-normal flex gap-m items-center">
                        <vaadin-avatar img="${featuredImage}" name="${product.name}"
                                       alt="Product Image"></vaadin-avatar>
                        <div class="flex flex-col">
                            <span class="whitespace-normal"> ${product.name}</span>
                            <span class="whitespace-normal text-secondary"> ${product.sku}</span>
                        </div>
                    </div>
            `,
            root);
    };

    private damagedQuantitySelectionRenderer = (root: HTMLElement, _: HTMLElement, model: GridItemModel<Product>) => {
        const product = model.item;
        render(html`
                    <div class="whitespace-normal flex gap-m items-center">
                        <vaadin-number-field .value="${product.stockDamaged}"
                                             .max="${product.stockDamaged}"
                                             clear-button-visible
                                             @value-changed="${(evt: NumberFieldValueChangedEvent) => {
                                                 let updatedQty = evt.detail.value ? +evt.detail.value : 0;
                                                 this.updateQuantityForItem(product, updatedQty);
                                             }}"></vaadin-number-field>
                    </div>
            `,
            root);
    };


    protected firstUpdated(_changedProperties: PropertyValues) {
        super.firstUpdated(_changedProperties);

        if (this.toWarehouse) {
            (this.toWarehouse as ComboBox).clear();
        }

        if (this.toWarehouseManager) {
            (this.toWarehouseManager as ComboBox).clear();
        }
    }

    closeEditor() {
        this.dispatchEvent(new Event(CommonUIUtils.ON_CLOSE_EVENT, {bubbles: true, cancelable: false}));
    }

    warehouseDataProvider: ComboBoxDataProvider<Warehouse> = async (
        params: ComboBoxDataProviderParams,
        callback: ComboBoxDataProviderCallback<Warehouse>
    ) => {
        let page: Pageable = {
            pageNumber: params.page,
            pageSize: params.pageSize,
            sort: {
                orders: [],
            },
        };

        let gridData = await AdminWarehouseEndpoint.listPageable(params.filter, page);
        let itemCount = await AdminWarehouseEndpoint.count(params.filter);
        callback(gridData, itemCount);
    };

    async connectedCallback() {
        super.connectedCallback();
        this.damagedItems = await DamagedTransferEndpoint.getAllDamagedProducts();
        if (this.damagedItems && this.damagedItems.length > 0) {
            this.items = [];
            for (let damagedItem of this.damagedItems) {
                let damagedTransferItem = {} as DamagedTransferItem;
                damagedTransferItem.product = damagedItem;
                damagedTransferItem.quantity = damagedItem.stockDamaged!;
                damagedTransferItem.approvalStatus = ApprovalStatus.APPROVED;

                this.items.push(damagedTransferItem);
            }

        }
        this.classList.add('w-full', 'flex', 'gap-m', 'p-m');
    }

    private updateQuantityForItem(product: Product, updatedQuantity: number) {
        for (let item of this.items) {
            if (item.product.id === product.id) {
                item.quantity = updatedQuantity;
            }
        }
    }

    async sendDamageTransferRequest() {
        let valid = await this.damagedTransferRequestBinder.validate();
        console.warn(valid);
        if (valid.length > 1) {
            return;
        }

        if (this.processingData) {
            return;
        }

        this.processingData = true;

        if (!this.items || this.items.length <= 0) {
            AppNotification.showError("Please add items");
            this.processingData = false;
            return;
        }


        let damagedTransferRequest = this.damagedTransferRequestBinder.value;
        damagedTransferRequest.damagedTransferItems = [];
        for (let item of this.items) {
            let foundDamaged = this.getDamagedItem(item);
            if (foundDamaged) {
                if (foundDamaged.stockDamaged && foundDamaged.stockDamaged < item.quantity) {
                    AppNotification.showError("Please add valid quantity for transfer items");
                    return;
                } else if (item.quantity > 0) {
                    damagedTransferRequest.damagedTransferItems.push(item);
                }
            } else {
                AppNotification.showError("Please add valid quantity for transfer items");
                return;
            }

        }

        damagedTransferRequest.approvalStatus = ApprovalStatus.APPROVED;
        let result = await DamagedTransferEndpoint.update(damagedTransferRequest);
        if (result.result) {
            AppNotification.show("Transfer request successfully sent!", "top-stretch", "success", 4000);
            this.items = [];
            this.updateLayoutC();
            this.dispatchEvent(new Event(CommonUIUtils.ON_SAVED_EVENT, {bubbles: true, cancelable: false}));
        }

        this.processingData = false;
    }

    private warehouseRenderer: ComboBoxLitRenderer<Warehouse> = (warehouse) => html`
        <div style="display: flex;">
            <div>
                ${warehouse.name}
                <div class="text-s text-secondary">
                    ${CommonUIUtils.parsePostalAddressInString(warehouse.address)}
                </div>
            </div>
        </div>
    `;

    private warehouseUserRenderer: ComboBoxLitRenderer<WarehouseUser> = (warehouseUser) => {
        return html`
            <div style="display: flex;">
                <div>
                    ${warehouseUser.firstName + " " + warehouseUser.lastName}
                    <div class="text-s text-secondary">
                        ${warehouseUser.username + ", " + warehouseUser.mobileNo}
                    </div>
                </div>
            </div>
        `;
    }

    private itemsContains(product: Product) {
        for (let item of this.items.values()) {
            if (item.product && item.product.id === product.id) {
                return true;
            }
        }
        return false;
    }

    private getDamagedItem(damagedTransferItem: DamagedTransferItem) {
        for (let product of this.damagedItems.values()) {
            if (product.id && damagedTransferItem.product.id === product.id) {
                return product;
            }
        }

        return undefined;
    }

    private updateLayoutC() {
        this.updateLayout = !this.updateLayout;
    }

    private async updateWarehouseUsers(value: Warehouse) {
        this.warehouseMangersData = await WarehouseUserEndpoint.getManagersForWarehouse(value.id!);
    }
}