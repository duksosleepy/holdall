import {customElement, query, state} from 'lit/decorators.js';
import {html, PropertyValues} from "lit";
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
import {
    AdminWarehouseEndpoint,
    InventoryInwardEndpoint, InventoryRequestEndpoint,
    ProductEndpoint,
    WarehouseUserEndpoint
} from "Frontend/generated/endpoints";
import {Binder, field} from '@hilla/form';
import ApprovalStatus from "Frontend/generated/com/xor/groundwork/domain/model/entities/ApprovalStatus";
import {AppNotification} from "Frontend/utils/messages/show-notifications";
import type {ComboBoxLitRenderer} from '@vaadin/combo-box/lit.js';
import {comboBoxRenderer} from '@vaadin/combo-box/lit.js';
import ProductMinimalData from "Frontend/generated/com/xor/holdall/data/model/product/minimaldata/ProductMinimalData";
import Product from "Frontend/generated/com/xor/holdall/data/model/product/Product";
import {View} from "Frontend/view";
import {CommonUIUtils} from "Frontend/utils/common-ui-utils";
import InventoryRequestItem
    from "Frontend/generated/com/xor/holdall/data/model/inventory/inventoryrequest/InventoryRequestItem";
import InventoryRequest
    from "Frontend/generated/com/xor/holdall/data/model/inventory/inventoryrequest/InventoryRequest";
import InventoryRequestModel
    from "Frontend/generated/com/xor/holdall/data/model/inventory/inventoryrequest/InventoryRequestModel";
import Warehouse from "Frontend/generated/com/xor/holdall/data/model/warehouse/Warehouse";
import WarehouseUser from "Frontend/generated/com/xor/holdall/data/model/user/warehouse/WarehouseUser";


@customElement('inventory-request-editor')
export class InventoryRequestEditor extends View {

    @query("#product-combo")
    productCombo: any;

    @query("#to-warehouse-combo")
    toWarehouse: any;

    @query("#to-warehouse-manager-combo")
    toWarehouseManager: any;

    @state()
    private warehouseMangersData: WarehouseUser[] = [];

    items: InventoryRequestItem[] = [];

    @state()
    updateLayout = false;

    private responsiveSteps: FormLayoutResponsiveStep[] = [
        // Use one column by default
        {minWidth: 0, columns: 1},
        // Use two columns, if layout's width exceeds 500px
        {minWidth: '300px', columns: 2},
    ];

    private inventoryRequestBinder = new Binder<InventoryRequest, InventoryRequestModel>(this, InventoryRequestModel);

    private processingData = false;

    constructor() {
        super();
    }


    render() {
        if (this.updateLayout) {
        }

        return html`
            <div class="flex flex-col flex-1 rounded-m gap-m">
                <div class="p-l flex flex-col rounded-m bg-base p-l shadow-s overflow-scroll">
                    <vaadin-combo-box
                            id="product-combo"
                            class="w-full"
                            item-label-path="sku"
                            placeholder="Search products by name, barcode"
                            clear-button-visible
                            .dataProvider="${this.productDataProvider}"
                            ${comboBoxRenderer(this.productMinDataRenderer, [])}
                            @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<ProductMinimalData>) => {
                                if (evt.detail.value) {
                                    this.productSelected(evt.detail.value);
                                }
                            }}">
                        <vaadin-icon slot="prefix" icon="vaadin:search"></vaadin-icon>
                    </vaadin-combo-box>
                </div>
                <div class="flex flex-1 order-items bg-base p-l shadow-s overflow-scroll">
                    ${this.items && this.items.length > 0 ?
                            html`
                                <ul class="list-none flex-1 m-0 p-0">
                                    ${this.items.map(item => {
                                        return html`
                                            <li class="flex flex-row gap-l p-m border-b border-contrast-10 items-center">
                                                <div class="flex-1 flex items-center">
                                                    <vaadin-avatar img="${
                                                            (item.product.featuredImage
                                                                    ? 'app_uploads/media/' + item.product.featuredImage!.mediaPath!.replace(/^.*[\\\/]/, '')
                                                                    : '/images/no-image.png')}"
                                                                   name="${item.product.name}"></vaadin-avatar>
                                                    <div class="flex-1 flex flex-col">
                                                        <h5>
                                                            ${item.product.name}
                                                        </h5>
                                                        <span class="text-secondary">
                                                            ${item.product.availableStock}
                                                        </span>
                                                    </div>
                                                </div>
                                                <div class="text-right">
                                                    <vaadin-integer-field
                                                            label="Quantity"
                                                            class="mr-m"
                                                            value="${item.quantity}"
                                                            has-controls
                                                            min="0"
                                                            @value-changed=${(evt: CustomEvent) => {
                                                                if (+evt.detail.value != item.quantity) {
                                                                    item.quantity = +evt.detail.value;
                                                                }
                                                                this.updateLayoutC();
                                                            }}
                                                    ></vaadin-integer-field>
                                                </div>
                                                <div>
                                                    <vaadin-button
                                                            theme="tertiary-inline error"
                                                            class="mt-s cursor-pointer"
                                                            @click=${() => {
                                                                const index = this.items.indexOf(item, 0);
                                                                if (index > -1) {
                                                                    this.items.splice(index, 1);
                                                                    this.updateLayoutC();
                                                                }
                                                            }}
                                                    >Delete Item
                                                    </vaadin-button
                                                    >
                                                </div>
                                            </li>
                                        `;
                                    })}
                                </ul>` :
                            html`
                                <div class="flex-1">
                                    <div class="bg-error-50 border border-error-10 p-l rounded-m">
                                        <h4 class="text-error">Please add items to create inward</h4>
                                    </div>
                                </div>
                            `}
                </div>
                <div class="order-summary flex flex-col rounded-m bg-base p-l shadow-s">
                    <vaadin-text-area label="Notes (if any)"></vaadin-text-area>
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
                            ${field(this.inventoryRequestBinder.model.toWarehouse)}
                            @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<Warehouse>) => {
                                if (evt.detail.value) {
                                    this.updateWarehouseUsers(evt.detail.value);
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
                            ${field(this.inventoryRequestBinder.model.toManager)}>
                        <vaadin-icon slot="prefix" icon="vaadin:search"></vaadin-icon>
                    </vaadin-combo-box>

                </div>

                <div class="flex flex-col rounded-m bg-base p-l shadow-s overflow-scroll">
                    <vaadin-button theme="primary" @click="${() => {
                        this.sendInventoryRequest().then();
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

    productDataProvider: ComboBoxDataProvider<ProductMinimalData> = async (
        params: ComboBoxDataProviderParams,
        callback: ComboBoxDataProviderCallback<ProductMinimalData>
    ) => {
        let page: Pageable = {
            pageNumber: params.page,
            pageSize: params.pageSize,
            sort: {
                orders: [],
            },
        };

        let gridData = await ProductEndpoint.getMinProductsPaged(params.filter, page);
        let itemCount = await ProductEndpoint.countProductsPaged(params.filter);
        callback(gridData, itemCount);
    };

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

    connectedCallback() {
        super.connectedCallback();
        this.classList.add('w-full', 'flex', 'gap-m', 'p-m');
    }

    async productSelected(value: ProductMinimalData) {
        let product = await ProductEndpoint.getProductInfo(value.id);
        if (product && !this.itemsContains(product)) {
            let inventoryInwardItem = {} as InventoryRequestItem;
            inventoryInwardItem.product = product;
            inventoryInwardItem.quantity = 0;
            this.items.push(inventoryInwardItem);
            this.updateLayoutC();

            if (this.productCombo) {
                (this.productCombo as ComboBox).clear();
            }
        }
    }

    async sendInventoryRequest() {
        let valid = await this.inventoryRequestBinder.validate();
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


        let inward = this.inventoryRequestBinder.value;
        inward.inventoryRequestItems = this.items;
        inward.approvalStatus = ApprovalStatus.APPROVED;


        let result = await InventoryRequestEndpoint.update(inward);
        if (result.result) {
            AppNotification.show("Inventory request successfully sent!", "top-stretch", "success", 4000);
            this.items = [];
            this.updateLayoutC();
            this.dispatchEvent(new Event(CommonUIUtils.ON_SAVED_EVENT, {bubbles: true, cancelable: false}));
        }

        this.processingData = false;
    }

    private productMinDataRenderer: ComboBoxLitRenderer<ProductMinimalData> = (product) => html`
        <div style="display: flex;">
            ${product.featuredImage && product.featuredImage.mediaPath!.length > 0
                    ? html`<img class="h-m mr-s rounded-l"
                                src="${'app_uploads/media/' + product.featuredImage.mediaPath!.replace(/^.*[\\\/]/, '')}"
                                alt="${product.name}"
                    />`
                    : html`<img class="h-m mr-s rounded-l"
                                src="/images/no-image.png" alt="${product.name}"/>`}
            <div>
                ${product.name} ( ${product.sku} )
                <div class="text-s text-secondary">
                    ${product.availableInventory} quantity available
                </div>
            </div>
        </div>
    `;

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
        console.warn(warehouseUser);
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

    private updateLayoutC() {
        this.updateLayout = !this.updateLayout;
    }

    private async updateWarehouseUsers(value: Warehouse) {
        this.warehouseMangersData = await WarehouseUserEndpoint.getManagersForWarehouse(value.id!);
    }
}