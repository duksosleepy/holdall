import {customElement, state} from 'lit/decorators.js';
import {View} from "Frontend/view";
import {html, PropertyValues} from "lit";
import {Binder, field} from "@hilla/form";
import ProductGroup from "Frontend/generated/com/xor/holdall/data/model/product/ProductGroup";
import ProductGroupModel from "Frontend/generated/com/xor/holdall/data/model/product/ProductGroupModel";
import {FormLayoutResponsiveStep} from "@vaadin/form-layout";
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
import AppMedia from "Frontend/generated/com/xor/holdall/data/model/media/AppMedia";
import {MediaGallerySelectorComponent} from "Frontend/views/admin/mediagallery/media-gallery-selector-component";
import WarehouseOpeningStock from "Frontend/generated/com/xor/holdall/data/model/product/WarehouseOpeningStock";
import Warehouse from "Frontend/generated/com/xor/holdall/data/model/warehouse/Warehouse";
import {
    ApplicationSettingsEndpoint,
    BrandEndpoint,
    ProductAttributeEndpoint,
    ProductCategoryEndpoint,
    ProductGroupEndpoint,
    ProductUnitEndpoint,
    TaxClassEndpoint,
    WarehouseEndpoint
} from "Frontend/generated/endpoints";
import ProductCategory from "Frontend/generated/com/xor/holdall/data/model/product/masters/ProductCategory";
import Brand from "Frontend/generated/com/xor/holdall/data/model/product/masters/Brand";
import ProductUnit from "Frontend/generated/com/xor/holdall/data/model/product/masters/ProductUnit";
import TaxClass from "Frontend/generated/com/xor/holdall/data/model/product/masters/TaxClass";
import ApplicationSettings from "Frontend/generated/com/xor/holdall/data/model/ApplicationSettings";
import ProductDescription from "Frontend/generated/com/xor/holdall/data/model/product/ProductDescription";
import {CommonUIUtils} from "Frontend/utils/common-ui-utils";
import {property} from "lit/decorators";
import ProductAttribute from "Frontend/generated/com/xor/holdall/data/model/product/attribute/ProductAttribute";
import ProductGroupAttributeInformation
    from "Frontend/generated/com/xor/holdall/data/model/product/ProductGroupAttributeInformation";
import {DialogOpenedChangedEvent} from "@vaadin/dialog";
import {dialogFooterRenderer, dialogRenderer} from "@vaadin/dialog/lit.js";
import {ComboBoxSelectedItemChangedEvent} from "@vaadin/combo-box";
import ApprovalStatus from "Frontend/generated/com/xor/groundwork/domain/model/entities/ApprovalStatus";
import {AppNotification} from "Frontend/utils/messages/show-notifications";

@customElement('product-editor')
export class ProductEditor extends View {
    warehouses: Warehouse[] = [];

    @property({
        reflect: true,
    })
    editProductId = -1;

    editProduct: ProductGroup | undefined = undefined;

    @state()
    appSettings: ApplicationSettings | undefined = undefined;

    @state()
    productCategories: ProductCategory[] = [];

    @state()
    brands: Brand[] = [];

    @state()
    units: ProductUnit[] = [];

    @state()
    taxClasses: TaxClass[] = [];

    @state()
    componentTopGap: string = '100px';

    @state()
    newOrEditProductTitle = "New Product";

    @state()
    hasVariations = false;

    @state()
    selectedOpening: WarehouseOpeningStock[] = [];

    @state()
    selectedFeatured: AppMedia[] = [];

    @state()
    selectedImageGallery: AppMedia[] = [];

    @state()
    productDescriptions: ProductDescription[] = [];

    @state()
    productAttributes: ProductAttribute[] = [];

    @state()
    selectedAttributes: ProductGroupAttributeInformation[] = [];

    @state()
    showAddAttributeDialog = false;

    private attributeSelectedToAdd: ProductAttribute | null | undefined = undefined;

    private binder = new Binder<ProductGroup, ProductGroupModel>(this, ProductGroupModel);

    private responsiveSteps: FormLayoutResponsiveStep[] = [
        // Use one column by default
        {minWidth: 0, columns: 1},
        // Use two columns, if layout's width exceeds 500px
        {minWidth: '500px', columns: 3},
    ];

    private responsiveSteps2: FormLayoutResponsiveStep[] = [
        // Use one column by default
        {minWidth: 0, columns: 1},
        // Use two columns, if layout's width exceeds 500px
        {minWidth: '500px', columns: 2},
    ];

    @state()
    loadingData = false;

    protected render() {
        if (this.loadingData) {
            return html`
                <div class="pt-xl"></div>
                <div class="xorapp-page-loading-indicator"></div>`;
        }

        let tabHeight = window.screen.availHeight - 500;

        return html`
            <div class="flex flex-col flex-1">
                <div class="shadow-xs bg-base p-m">
                    <vaadin-form-layout .responsiveSteps="${this.responsiveSteps}">
                        <vaadin-text-field ${field(this.binder.model.name)} label="Product name"></vaadin-text-field>
                        <vaadin-text-field ${field(this.binder.model.sku)} label="SKU"></vaadin-text-field>
                        <vaadin-multi-select-combo-box ${field(this.binder.model.productCategory)}
                                                       item-label-path="category"
                                                       .items="${this.productCategories}"
                                                       label="Category"></vaadin-multi-select-combo-box>
                        <vaadin-combo-box ${field(this.binder.model.brand)} item-label-path="brandName"
                                          .items="${this.brands}" label="Brand"></vaadin-combo-box>
                        <vaadin-combo-box ${field(this.binder.model.price.taxClass)} item-label-path="name"
                                          .items="${this.taxClasses}" label="Tax Class"></vaadin-combo-box>
                        <vaadin-combo-box ${field(this.binder.model.productUnit)} item-label-path="unit"
                                          .items="${this.units}" label="Unit"></vaadin-combo-box>
                        <vaadin-checkbox ${field(this.binder.model.featured)} label="Featured" colSpan="3"
                                         class="mt-m"></vaadin-checkbox>
                        <vaadin-checkbox ${field(this.binder.model.nonExchangeable)} label="Is non-exchangeable?"
                                         colSpan="3"></vaadin-checkbox>
                        <vaadin-checkbox ${field(this.binder.model.hasVariations)}
                                         label="Has variations (e.g color, size)?" colSpan="3"
                                         @checked-changed="${(evt: CustomEvent) => {
                                             this.hasVariations = evt.detail.value;
                                         }}"></vaadin-checkbox>
                    </vaadin-form-layout>
                </div>
                <div class="flex-1">
                    <vaadin-tabsheet>
                        <vaadin-button slot="suffix" theme="icon" aria-label="Add tab"
                                       @click="${() => this.addNewDescription()}">
                            <vaadin-icon icon="vaadin:plus"></vaadin-icon>
                            Add Description
                        </vaadin-button>
                        <vaadin-tabs slot="tabs">
                            ${!this.hasVariations ? html`
                                <vaadin-tab id="sales-stock-tab">Sales &amp; Stock</vaadin-tab>` : html``}
                            <vaadin-tab id="images-tab">Images</vaadin-tab>
                            ${this.hasVariations ? html`
                                <vaadin-tab id="attributes-tab">Attributes (e.g Color, Size)</vaadin-tab>` : html``}
                            ${this.productDescriptions.map((description, index) => {
                                return html`
                                    <vaadin-tab id="desctab-${description.tempId}">${description.title}</vaadin-tab>`;
                            })}
                        </vaadin-tabs>

                        <div tab="sales-stock-tab">
                            <vaadin-form-layout .responsiveSteps="${this.responsiveSteps2}">
                                <vaadin-text-field ${field(this.binder.model.barcode)}
                                                   label="Barcode"></vaadin-text-field>
                                <vaadin-text-field ${field(this.binder.model.maxQuantitySingleOrder)}
                                                   label="Maximum quantity can be purchased in single order"></vaadin-text-field>
                                <vaadin-number-field ${field(this.binder.model.price.price)}
                                                     label="Price"></vaadin-number-field>
                                <vaadin-number-field ${field(this.binder.model.price.oldPrice)}
                                                     label="Old Price"></vaadin-number-field>

                                <div class="flex flex-col bg-base p-s border border-contrast-30 shadow-xs my-m">
                                    <label class="text-secondary">Opening Stock</label>
                                    ${this.selectedOpening.map(opening => {
                                        return html`
                                            <div class="flex gap-m items-center mt-s">
                                                <label class="text-secondary">${opening.warehouse?.name}: </label>
                                                <vaadin-number-field class="flex-1" .value="${opening.stock}"
                                                                     @value-changed="${(evt: CustomEvent) => {
                                                                         opening.stock = evt.detail.value;
                                                                     }}"></vaadin-number-field>
                                            </div>`;
                                    })}
                                </div>
                            </vaadin-form-layout>
                        </div>
                        <div tab="images-tab" class=" flex flex-col py-m gap-s">
                            <media-gallery-selector-component .selectedMediaData="${this.selectedFeatured}"
                                                              .labelText="${"Select featured image"}"
                                                              @on-value-changed="${(evt: CustomEvent<AppMedia[]>) => {
                                                                  this.selectedFeatured = evt.detail;
                                                              }}">
                            </media-gallery-selector-component>
                            <media-gallery-selector-component
                                    .selectedMediaData="${this.selectedImageGallery}"
                                    .mode="${MediaGallerySelectorComponent.MODE_MULTI}"
                                    .labelText="${"Image gallery"}"
                                    @on-value-changed="${(evt: CustomEvent<AppMedia[]>) => {
                                        this.selectedImageGallery = evt.detail;
                                    }}">
                            </media-gallery-selector-component>
                        </div>
                        <div tab="attributes-tab"
                             class="bg-base border border-contrast-30 p-m flex flex-col gap-m overflow-auto"
                             style="max-height: ${tabHeight}px">
                            <div class="flex gap-m flex-wrap">
                                ${this.selectedAttributes.map(groupInfo => {
                                    return html`
                                        <div class="flex gap-m items-center">
                                            <label>${groupInfo.attribute?.name}: </label>
                                            <vaadin-multi-select-combo-box item-label-path="name"
                                                                           .placeholder="${`Select values for ${groupInfo.attribute?.name}`}"
                                                                           .items="${groupInfo.attribute?.items}"
                                                                           .selectedItems="${groupInfo.selectedAttributeItems}"
                                                                           @selected-items-changed="${(evt: CustomEvent) => this.selectedProductAttributesItemsChanged(evt, groupInfo)}">
                                                label="Category">
                                            </vaadin-multi-select-combo-box>
                                        </div>

                                    `;
                                })}
                                <div>
                                    <vaadin-button theme="primary" @click="${() => {
                                        this.showAddAttributeDialog = true;
                                    }}">
                                        <vaadin-icon icon="vaadin:plus"></vaadin-icon>
                                        Add Attribute
                                    </vaadin-button>
                                </div>
                            </div>
                        </div>

                        ${this.productDescriptions.map((description, index) => {
                            return html`
                                <div tab="desctab-${description.tempId}"
                                     class="bg-base border border-contrast-30 p-m flex flex-col gap-m overflow-auto"
                                     style="max-height: ${tabHeight}px">
                                    <vaadin-text-field label="Description Title" .value="${description.title}"
                                                       @value-changed="${(evt: CustomEvent) => {
                                                           description.title = evt.detail.value;
                                                           this.reloadDescriptions();
                                                       }}"></vaadin-text-field>
                                    <div class="flex flex-col">
                                        <label class="text-secondary">Description</label>
                                        <tinymce-editor id="content-editor-${description.tempId}" colSpan="4"
                                                        plugins="preview importcss searchreplace autolink autosave save directionality code visualblocks visualchars fullscreen image link media table charmap pagebreak nonbreaking insertdatetime advlist lists wordcount help charmap quickbars emoticons"
                                                        toolbar="bold italic underline strikethrough | blocks | alignleft aligncenter alignright alignjustify | outdent indent |  numlist bullist | forecolor backcolor removeformat | pagebreak | charmap emoticons | fullscreen  preview | insertfile image media link table"
                                                        api-key="m12h9zbat5awntgj90ivib9q29746fyak2fb3b1za0653lfw"
                                                        menubar="false">${description.description}
                                        </tinymce-editor>
                                    </div>
                                </div>`;
                        })}

                    </vaadin-tabsheet>
                </div>
                <div class="flex justify-end gap-m shadow-xs bg-base p-m">
                    <vaadin-button theme="primary">Save</vaadin-button>
                    <vaadin-button theme="primary">Save &amp; Add New</vaadin-button>
                    <vaadin-button theme="error">Cancel</vaadin-button>
                </div>
            </div>


            <vaadin-dialog
                    header-title="Select attribute to add"
                    .opened="${this.showAddAttributeDialog}"
                    @opened-changed="${(event: DialogOpenedChangedEvent) => {
                        this.showAddAttributeDialog = event.detail.value;
                    }}"
                    ${dialogRenderer(this.renderDialog, [])}
                    ${dialogFooterRenderer(this.renderFooter, [])}
            ></vaadin-dialog>`;
    }

    private renderDialog = () => html`
        <vaadin-vertical-layout style="align-items: stretch; width: 18rem; max-width: 100%;">
            <vaadin-combo-box .items="${this.productAttributes}" item-label-path="name"
                              @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<ProductAttribute>) => {
                                  this.attributeSelectedToAdd = evt.detail.value;
                              }}">
        </vaadin-vertical-layout>
    `;

    private renderFooter = () => html`
        <vaadin-button @click="${() => {
            this.showAddAttributeDialog = false;
            this.attributeSelectedToAdd = undefined;
        }}">Cancel
        </vaadin-button>
        <vaadin-button theme="primary" @click="${() => {
            this.addSelectedAttributeToGroup();
        }}">Add
        </vaadin-button>
    `;

    protected async firstUpdated(_changedProperties: PropertyValues) {
        super.firstUpdated(_changedProperties);
        this.appSettings = await ApplicationSettingsEndpoint.getApplicationSettings();
        if (this.editProductId <= 0 && this.appSettings) {
            let group = this.binder.value;
            if (this.appSettings.defaultUnit) {
                group.productUnit = this.appSettings.defaultUnit;
            }
            if (this.appSettings.defaultTaxClass) {
                group.price.taxClass = this.appSettings.defaultTaxClass;
            }

            if (this.appSettings.defaultDescriptionTitle && this.appSettings.defaultDescriptionTitle.length > 0) {
                this.productDescriptions.push({
                    title: this.appSettings.defaultDescriptionTitle,
                    description: '',
                    tempId: CommonUIUtils.generateUniqueID()
                })
            }

            this.binder.read(group);
        }
    }

    private async loadProductForEdit() {
        if (!this.editProductId || this.editProductId <= 0) {
            return;
        }

        this.editProduct = await ProductGroupEndpoint.get(this.editProductId);
        this.binder.read(this.editProduct);

        if (this.editProduct.descriptions) {
            let descriptionsFromProduct = this.editProduct.descriptions;
            let finalDescriptionsToEdit: ProductDescription[] = [];
            descriptionsFromProduct?.map(media => {
                if (media) {
                    finalDescriptionsToEdit.push(media);
                }
            })

            this.productDescriptions = [...finalDescriptionsToEdit];
        } else if (this.appSettings && this.appSettings.defaultDescriptionTitle && this.appSettings.defaultDescriptionTitle.length > 0) {
            this.productDescriptions.push({
                title: this.appSettings.defaultDescriptionTitle,
                description: '',
                tempId: CommonUIUtils.generateUniqueID()
            })
        }

        if (!this.editProduct.hasVariations) {
            let productOpeningStocks = this.editProduct.openingStock;
            let finalOpeningStocksToEdit: WarehouseOpeningStock[] = [];
            productOpeningStocks?.map(stock => {
                if (stock) {
                    finalOpeningStocksToEdit.push(stock);
                }
            })

            this.selectedOpening = [...finalOpeningStocksToEdit];
            if (this.editProduct.featuredImage) {
                this.selectedFeatured = [this.editProduct.featuredImage];
            }
            if (this.editProduct.imgGallery && this.editProduct.imgGallery.length > 0) {
                let imgGalleryFromProduct = this.editProduct.imgGallery;
                let finalGalleryToEdit: AppMedia[] = [];
                imgGalleryFromProduct?.map(media => {
                    if (media) {
                        finalGalleryToEdit.push(media);
                    }
                })

                this.selectedImageGallery = [...finalGalleryToEdit];
            }
        } else {
            let productSelectedGroupInfo = this.editProduct.selectedAttributes;
            let finalGroupInfo: ProductGroupAttributeInformation[] = [];
            productSelectedGroupInfo?.map(groupInfo => {
                if (groupInfo) {
                    finalGroupInfo.push(groupInfo);
                }
            })
            this.selectedAttributes = [...finalGroupInfo];
        }
    }

    async connectedCallback() {
        super.connectedCallback();
        this.classList.add("flex", "flex-1");

        this.loadingData = true;
        this.warehouses = await WarehouseEndpoint.getAllWarehouses();
        this.units = await ProductUnitEndpoint.list("");
        this.productCategories = await ProductCategoryEndpoint.list("");
        this.brands = await BrandEndpoint.list("");
        this.taxClasses = await TaxClassEndpoint.list("");
        this.productAttributes = await ProductAttributeEndpoint.list("");

        this.selectedOpening = [];
        this.warehouses.map(warehouse => {
            let opening = {} as WarehouseOpeningStock;
            opening.warehouse = warehouse;
            opening.stock = 0;
            this.selectedOpening.push(opening);
        });

        await this.loadProductForEdit();
        this.loadingData = false;
    }

    private addNewDescription() {
        console.warn("Here");
        this.productDescriptions = [...this.productDescriptions, {
            title: "New Description",
            description: '',
            tempId: CommonUIUtils.generateUniqueID()
        }]
    }

    private reloadDescriptions() {
        this.productDescriptions = [...this.productDescriptions]
    }

    private selectedProductAttributesItemsChanged(evt: CustomEvent, groupInfo: ProductGroupAttributeInformation) {

    }

    private checkIfAttributeCanBeSelected(value: ProductAttribute | null | undefined) {
        if (!value) {
            return false;
        }

        let canSelectAttr = true;
        for (let attrInfo of this.selectedAttributes) {
            if (attrInfo.attribute?.id === value.id) {
                canSelectAttr = false;
                break
            }
        }

        return canSelectAttr;
    }

    private addSelectedAttributeToGroup() {
        if (!this.attributeSelectedToAdd) {
            return;
        }

        if (this.checkIfAttributeCanBeSelected(this.attributeSelectedToAdd)) {
            let newInfo = {} as ProductGroupAttributeInformation;
            newInfo.approvalStatus = ApprovalStatus.APPROVED;
            newInfo.attribute = this.attributeSelectedToAdd;
            this.selectedAttributes.push(newInfo);
            this.showAddAttributeDialog = false;
            this.attributeSelectedToAdd = undefined;
        } else {
            AppNotification.showError("This attribute is already selected for variations, please select different attribute");
        }
    }
}
