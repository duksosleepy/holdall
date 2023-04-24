import {customElement, query, state} from 'lit/decorators.js';
import {html} from "lit";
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
import InventoryInwardItem from "Frontend/generated/com/xor/holdall/data/model/purchase/InventoryInwardItem";
import Pageable from "Frontend/generated/dev/hilla/mappedtypes/Pageable";
import {InventoryInwardEndpoint, ProductEndpoint, VendorEndpoint} from "Frontend/generated/endpoints";
import {Binder, field} from '@hilla/form';
import Vendor from "Frontend/generated/com/xor/holdall/data/model/purchase/Vendor";
import VendorModel from "Frontend/generated/com/xor/holdall/data/model/purchase/VendorModel";
import ApprovalStatus from "Frontend/generated/com/xor/groundwork/domain/model/entities/ApprovalStatus";
import {AppNotification} from "Frontend/utils/messages/show-notifications";
import type {ComboBoxLitRenderer} from '@vaadin/combo-box/lit.js';
import {comboBoxRenderer} from '@vaadin/combo-box/lit.js';
import ProductMinimalData from "Frontend/generated/com/xor/holdall/data/model/product/minimaldata/ProductMinimalData";
import Product from "Frontend/generated/com/xor/holdall/data/model/product/Product";
import {View} from "Frontend/view";
import {CommonUIUtils} from "Frontend/utils/common-ui-utils";
import InventoryInward from "Frontend/generated/com/xor/holdall/data/model/purchase/InventoryInward";
import {format} from "date-fns";
import {DatePickerValueChangedEvent} from "@vaadin/date-picker";


@customElement('admin-new-inventory-inward-view')
export class InventoryInwardView extends View {

    @query("#product-combo")
    productCombo: any;

    @query("#vendor-combo")
    vendorCombo: any;

    items: InventoryInwardItem[] = [];

    @state()
    updateLayout = false;

    private responsiveSteps: FormLayoutResponsiveStep[] = [
        // Use one column by default
        {minWidth: 0, columns: 1},
        // Use two columns, if layout's width exceeds 500px
        {minWidth: '300px', columns: 2},
    ];

    private vendorBinder = new Binder<Vendor, VendorModel>(this, VendorModel);

    private processingData = false;

    private selectedVendor: Vendor | null | undefined = undefined;

    private selectedDate: string | undefined = undefined;

    constructor() {
        super();

        this.vendorBinder.for(this.vendorBinder.model.contactPersonName).addValidator({
            message: 'Please enter valid name',
            validate: async (value: string) => {
                return value ? value.length > 2 : false;
            },
            impliesRequired: true,
        });

        this.vendorBinder.for(this.vendorBinder.model.contactPersonName).addValidator({
            message: 'Please enter address (=,<,> not allowed)',
            validate: async (value: string) => {
                var regex = /[=<>;`'~!@#$%^&*()-+=]/;
                const reg = new RegExp(regex);
                return value ? (value.length <= 0 ? true : !reg.test(value)) : true;
            },
            impliesRequired: true,
        });

        this.vendorBinder.for(this.vendorBinder.model.contactPersonMobile).addValidator({
            message: 'Please enter valid contact no (max 14 digits)',
            validate: async (value: string) => {
                var regex = /^\d+$/;
                const reg = new RegExp(regex);
                return value ? reg.test(value) && value.length <= 14 : false;
            },
            impliesRequired: true,
        });
    }


    render() {
        if (this.updateLayout) {
        }
        let subTotal: number = this.calculateSubtotal();
        let totalTax: number = this.calculateTax();
        let total: number = subTotal + totalTax;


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
                                                <div class="text-right">
                                                    <vaadin-number-field
                                                            label="Price"
                                                            class="mr-m"
                                                            value="${item.price}"
                                                            min="0"
                                                            @value-changed=${(evt: CustomEvent) => {
                                                                if (+evt.detail.value != item.quantity) {
                                                                    item.price = +evt.detail.value;
                                                                }
                                                                this.updateLayoutC();
                                                            }}
                                                    ></vaadin-number-field>
                                                </div>
                                                    <!--<div class="text-right">
                                                    <vaadin-number-field
                                                            label="Tax"
                                                            class="mr-m"
                                                            value="${item.tax}"
                                                            min="0"
                                                            @value-changed=${(evt: CustomEvent) => {
                                                    if (+evt.detail.value != item.quantity) {
                                                        item.tax = +evt.detail.value;
                                                    }
                                                }}
                                                    ></vaadin-number-field>
                                                </div>-->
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
                    <h3>Order Summary</h3>
                    <h4>Sub Total: ${CommonUIUtils.formatToCurrency(subTotal)}</h4>
                    <h4>Total Tax: ${CommonUIUtils.formatToCurrency(totalTax)}</h4>
                    <h4>Total: ${CommonUIUtils.formatToCurrency(total)}</h4>
                </div>
            </div>
            <div class="flex flex-col w-30 gap-m">
                <div class="customer-information flex flex-col rounded-m bg-base p-l shadow-s overflow-scroll">
                    <vaadin-combo-box
                            id="vendor-combo"
                            item-label-path="companyName"
                            class="w-full"
                            placeholder="Search Vendor"
                            clear-button-visible
                            .dataProvider="${this.vendorDataProvider}"
                            ${comboBoxRenderer(this.vendorRenderer, [])}
                            @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<Vendor>) => {
                                this.selectedVendor = evt.detail.value;
                            }}">
                        >
                        <vaadin-icon slot="prefix" icon="vaadin:search"></vaadin-icon>
                    </vaadin-combo-box>
                    <h5 class="text-center mt-l">Or Enter Customer Details</h5>

                    <vaadin-form-layout .responsiveSteps="${this.responsiveSteps}" class="">
                        <vaadin-text-field
                                ${field(this.vendorBinder.model.companyName)}
                                label="Company Name"
                                colSpan="2"></vaadin-text-field>
                        <vaadin-text-field
                                ${field(this.vendorBinder.model.contactPersonName)}
                                label="Contact Name"
                                colSpan="2"></vaadin-text-field>
                        <vaadin-email-field
                                ${field(this.vendorBinder.model.contactPersonEmail)}
                                label="Contact Email"
                                error-message="Enter a valid email address"
                                colSpan="2"></vaadin-email-field>
                        <vaadin-text-field
                                ${field(this.vendorBinder.model.contactPersonMobile)}
                                label="Phone No"
                                allowed-char-pattern="[0-9()+-]"
                                colSpan="2"></vaadin-text-field>
                    </vaadin-form-layout>
                    <vaadin-button class="mt-m" @click="${() => {
                        this.createVendor();
                    }}">
                        Create Vendor
                    </vaadin-button>

                </div>

                <div class="flex flex-col rounded-m bg-base p-l shadow-s overflow-scroll">
                    <vaadin-date-picker
                            label="Shipment date"
                            .max=${format(Date.now(), "yyyy-MM-dd")}
                            @value-changed="${(evt: DatePickerValueChangedEvent) => {
                                if (evt.detail.value) {
                                    let date = Date.parse(evt.detail.value);
                                    this.selectedDate = format(date, "yyyy-MM-dd");
                                }
                            }}"
                    >
                    </vaadin-date-picker>

                    <vaadin-button theme="primary" @click="${() => {
                        this.saveInward();
                    }}">
                        <vaadin-icon icon="vaadin:plus"></vaadin-icon>
                        Create Inward
                    </vaadin-button>
                </div>
            </div>
        `;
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

    vendorDataProvider: ComboBoxDataProvider<Vendor> = async (
        params: ComboBoxDataProviderParams,
        callback: ComboBoxDataProviderCallback<Vendor>
    ) => {
        let page: Pageable = {
            pageNumber: params.page,
            pageSize: params.pageSize,
            sort: {
                orders: [],
            },
        };

        let gridData = await VendorEndpoint.listPageable(params.filter, page);
        let itemCount = await VendorEndpoint.count(params.filter);
        callback(gridData, itemCount);
    };

    connectedCallback() {
        super.connectedCallback();
        this.classList.add('w-full', 'flex', 'gap-m', 'p-m');
    }

    async createVendor() {
        if (this.processingData) {
            return;
        }

        this.processingData = true;
        let validate = await this.vendorBinder.validate();
        if (validate.length > 0) {
            this.processingData = false;
            return;
        }

        let vendor = this.vendorBinder.value;
        vendor.approvalStatus = ApprovalStatus.APPROVED;

        let result = await VendorEndpoint.update(vendor);
        if (result.result) {
            AppNotification.showSuccess("Vendor successfully created!")
            if (this.vendorCombo) {
                (this.vendorCombo as ComboBox).value = result.resultData;
            }
            this.vendorBinder.clear();
        } else {
            AppNotification.showError("Please correct errors")
        }

        this.processingData = false;
    }

    async productSelected(value: ProductMinimalData) {
        let product = await ProductEndpoint.getProductInfo(value.id);
        if (product && !this.itemsContains(product)) {
            let inventoryInwardItem = {} as InventoryInwardItem;
            inventoryInwardItem.product = product;
            inventoryInwardItem.quantity = 0;
            inventoryInwardItem.price = 0;
            inventoryInwardItem.tax = 0;

            this.items.push(inventoryInwardItem);
            this.updateLayoutC();

            if (this.productCombo) {
                (this.productCombo as ComboBox).clear();
            }
        }
    }

    async saveInward() {
        if (this.processingData) {
            return;
        }

        this.processingData = true;

        if (!this.items || this.items.length <= 0) {
            AppNotification.showError("Please add items");
            this.processingData = false;
            return;
        }

        if (!this.selectedVendor) {
            AppNotification.showError("Please select vendor");
            this.processingData = false;
            return;
        }

        if (!this.selectedDate || this.selectedDate.length <= 0) {
            AppNotification.showError("Please select inward date");
            this.processingData = false;
            return;
        }

        let inward = {} as InventoryInward;
        inward.inventoryInwardItems = this.items;
        inward.vendor = this.selectedVendor;
        inward.approvalStatus = ApprovalStatus.APPROVED;
        inward.inwardDate = this.selectedDate;


        let result = await InventoryInwardEndpoint.update(inward);
        if (result.result) {
            AppNotification.show("Inward successfully created!", "top-stretch", "success", 4000);

            this.items = [];
            this.selectedVendor = undefined;
            this.selectedDate = undefined;
            this.updateLayoutC();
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

    private vendorRenderer: ComboBoxLitRenderer<Vendor> = (vendor) => html`
        <div style="display: flex;">
            <div>
                ${vendor.companyName}
                <div class="text-s text-secondary">
                    ${vendor.contactPersonName + ", " + vendor.contactPersonEmail}
                </div>
            </div>
        </div>
    `;

    private itemsContains(product: Product) {
        for (let item of this.items.values()) {
            if (item.product && item.product.id === product.id) {
                return true;
            }
        }
        return false;
    }

    private calculateSubtotal() {
        let subTotal = 0;
        if (this.items && this.items.length > 0) {
            for (let i = this.items.length - 1; i >= 0; i--) {
                let qty = this.items[i].quantity;
                let price = this.items[i].price;

                subTotal += (qty * (price ? price : 0));
            }
        }
        return subTotal;
    }

    private updateLayoutC() {
        this.updateLayout = !this.updateLayout;
    }

    private calculateTax() {
        let totalTax = 0;
        if (this.items && this.items.length > 0) {
            for (let i = this.items.length - 1; i >= 0; i--) {
                let qty = this.items[i].quantity;
                let price = this.items[i].price;

                let total = (qty + (price ? price : 0));
                totalTax += total * ((this.items[i].tax ? this.items[i].tax! : 0) / 100);
            }
        }
        return totalTax;
    }
}