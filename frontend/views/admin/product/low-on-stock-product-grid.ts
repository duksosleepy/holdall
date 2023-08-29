import {customElement, state, query} from 'lit/decorators.js';
import {View} from "Frontend/view";
import {html} from "lit";
import "@vaadin/form-layout";
import "@vaadin/text-field";
import "@vaadin/number-field";
import '@vaadin/tabs';
import '@vaadin/tabsheet';
import '@vaadin/combo-box';
import '@vaadin/multi-select-combo-box';
import '@vaadin/dialog';
import "@tinymce/tinymce-webcomponent";
import "../mediagallery/media-gallery-selector-component";
import Warehouse from "Frontend/generated/com/xor/holdall/data/model/warehouse/Warehouse";
import '@vaadin/grid';
import '../../../components/chip-field';
import {Grid, GridDataProvider, GridDataProviderCallback, GridDataProviderParams} from "@vaadin/grid";
import ProductMinimalData from "Frontend/generated/com/xor/holdall/data/model/product/minimaldata/ProductMinimalData";
import {ProductEndpoint} from "Frontend/generated/endpoints";
import Pageable from "Frontend/generated/dev/hilla/mappedtypes/Pageable";
import {columnBodyRenderer, GridColumnBodyLitRenderer} from "@vaadin/grid/lit.js";
import {TabSheetSelectedChangedEvent} from "@vaadin/tabsheet";
import {translate} from "lit-translate";

@customElement('low-on-stock-product-grid')
export class LowOnStockProductGrid extends View {
    @state()
    loadingData = false;

    @query('#products-grid')
    productsGrid: any;

    warehouses: Warehouse[] = [];

    selectedWarehouseId: number = 0;

    protected render() {
        if (this.loadingData) {
            return html`
                <div class="xorapp-page-loading-indicator"></div>`;
        }


        return html`
            <vaadin-tabsheet theme="equal-width-tabs" @selected-changed="${(evt: TabSheetSelectedChangedEvent) => {
                this.selectedWarehouseId = evt.detail.value;
                this.filterGrid();
            }}">
                <div class="p-s pb-m" slot="prefix">
                    <h3 class="p-m pb-0 mb-0">${translate('dashboard.low-in-stock-products')}</h3>
                </div>

                <vaadin-tabs slot="tabs">
                    ${this.warehouses.map(warehouse => {
                        return html`
                            <vaadin-tab id="low-on-stock-items-tab">${warehouse.name}</vaadin-tab>`;
                    })}
                </vaadin-tabs>

                <div tab="low-on-stock-items-tab"
                     style="margin-left: calc(-1 * var(--lumo-space-m));
                      margin-right: calc(-1 * var(--lumo-space-m));
                      margin-top: calc(-1 * var(--lumo-space-s));">
                    ${this.selectedWarehouseId >= 0 && this.warehouses && this.warehouses.length > 0 ? html`
                        <vaadin-grid id="products-grid" .dataProvider="${this.lowOnStockDataProvider}"
                                     theme="no-border row-stripes no-header">
                            <vaadin-grid-column
                                    header=""
                                    flex-grow="0"
                                    auto-width
                                    ${columnBodyRenderer(this.productImageAndNameRenderer)}
                            ></vaadin-grid-column>
                            <vaadin-grid-column ${columnBodyRenderer(this.productAvailableQtyRenderer)}
                                                header=""></vaadin-grid-column>
                            <vaadin-grid-column ${columnBodyRenderer(this.totalSoldRenderer)}
                                                header=""></vaadin-grid-column>
                            <vaadin-grid-column ${columnBodyRenderer(this.totalMissingRenderer)}
                                                header=""></vaadin-grid-column>
                            <vaadin-grid-column ${columnBodyRenderer(this.totalDamagedRenderer)}
                                                header=""></vaadin-grid-column>
                        </vaadin-grid>` : ''}
                </div>
            </vaadin-tabsheet>
        `;
    }

    private productImageAndNameRenderer: GridColumnBodyLitRenderer<ProductMinimalData> = (product) => {

        let imagePath = "";
        if (product.featuredImage && product.featuredImage.mediaPath!.length > 0) {
            imagePath = 'app_uploads/media/' + product.featuredImage.mediaPath!.replace(/^.*[\\\/]/, '');
        } else {
            imagePath = "/images/no-image.png";
        }
        return html`
            <div class="flex gap-m py-m">
                <vaadin-avatar
                        img="${imagePath}"
                        alt="Product image"
                        theme="xlarge"
                ></vaadin-avatar>
                <div class="flex flex-col gap-s pr-m">
                    <h5 class="whitespace-normal">${product.name}</h5>
                    <span class="text-secondary whitespace-normal">${product.sku}</span>
                </div>
            </div>
        `
    };

    private productAvailableQtyRenderer: GridColumnBodyLitRenderer<ProductMinimalData> = (product) => {
        if (product.availableInventory <= 0) {
            return html`<span theme="badge error"><b>Out Of Stock</b></span>`;
        }

        let textColor = "text-primary";
        if (product.availableInventory < 10) {
            textColor = "text-error";
        }

        if (product.availableInventory < 20) {
            textColor = "text-warn";
        }

        return html`<span class="${textColor} font-bold font-size-l whitespace-normal">${product.availableInventory}</span>`
    };

    private totalSoldRenderer: GridColumnBodyLitRenderer<ProductMinimalData> = (product) => {
        return html`<span class="text-success font-bold whitespace-normal">${product.totalSold}</span>`
    };

    private totalMissingRenderer: GridColumnBodyLitRenderer<ProductMinimalData> = (product) => {
        if (product.totalMissing > 0) {
            return html`<span class="text-error font-bold whitespace-normal">${product.totalMissing}</span>`
        }

        return html`<span class="text-primary font-bold whitespace-normal">${product.totalMissing}</span>`
    };

    private totalDamagedRenderer: GridColumnBodyLitRenderer<ProductMinimalData> = (product) => {
        if (product.totalDamaged > 0) {
            return html`<span class="text-error font-bold whitespace-normal">${product.totalDamaged}</span>`
        }

        return html`<span class="text-primary font-bold whitespace-normal">${product.totalDamaged}</span>`
    };

    lowOnStockDataProvider: GridDataProvider<ProductMinimalData> = async (
        params: GridDataProviderParams<ProductMinimalData>,
        callback: GridDataProviderCallback<ProductMinimalData>
    ) => {
        let page: Pageable = {
            pageNumber: params.page,
            pageSize: params.pageSize,
            sort: {
                orders: [],
            },
        };

        let gridData = await ProductEndpoint.getLowOnStockItems(this.warehouses[this.selectedWarehouseId], page);
        let itemCount = await ProductEndpoint.countLowOnStockItems(this.warehouses[this.selectedWarehouseId]);
        callback(gridData, itemCount);
    };

    filterGrid() {
        if (this.productsGrid && this.warehouses) {
            (this.productsGrid as Grid).clearCache();
        }
    }

    async connectedCallback() {
        super.connectedCallback();
    }
}