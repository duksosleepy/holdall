import {customElement, property, state} from 'lit/decorators.js';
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
import ProductDescription from "Frontend/generated/com/xor/holdall/data/model/product/ProductDescription";
import {CommonUIUtils} from "Frontend/utils/common-ui-utils";
import ProductAttribute from "Frontend/generated/com/xor/holdall/data/model/product/attribute/ProductAttribute";
import ProductGroupAttributeInformation
    from "Frontend/generated/com/xor/holdall/data/model/product/ProductGroupAttributeInformation";
import {DialogOpenedChangedEvent} from "@vaadin/dialog";
import {dialogFooterRenderer, dialogRenderer} from "@vaadin/dialog/lit.js";
import {ComboBoxDataProvider, ComboBoxSelectedItemChangedEvent} from "@vaadin/combo-box";
import ApprovalStatus from "Frontend/generated/com/xor/groundwork/domain/model/entities/ApprovalStatus";
import {AppNotification} from "Frontend/utils/messages/show-notifications";
import ProductVariation from "Frontend/generated/com/xor/holdall/data/model/product/ProductVariation";
import {Router} from "@vaadin/router";
import ProductQuestion from "Frontend/generated/com/xor/holdall/data/model/product/ProductQuestion";
import '@vaadin/grid';
import {columnBodyRenderer, GridColumnBodyLitRenderer} from "@vaadin/grid/lit.js";
import ProductQuestionModel from "Frontend/generated/com/xor/holdall/data/model/product/ProductQuestionModel";
import {
    ComboBoxDataProviderCallback,
    ComboBoxDataProviderParams
} from "@vaadin/combo-box/src/vaadin-combo-box-data-provider-mixin";
import Pageable from "Frontend/generated/dev/hilla/mappedtypes/Pageable";
import {warehouseStore} from "Frontend/stores/warehouse-store";
import ProductGroupMinimalData
    from "Frontend/generated/com/xor/holdall/data/model/product/minimaldata/ProductGroupMinimalData";
import {comboBoxRenderer} from "@vaadin/combo-box/lit.js";
import {ComboBoxLitRenderer} from "@vaadin/combo-box/lit";
import ApplicationSettings from "Frontend/generated/com/xor/holdall/data/model/settings/ApplicationSettings";
import '../../../components/chip-field';
import {MultiSelectComboBoxSelectedItemsChangedEvent} from "@vaadin/multi-select-combo-box";
import ProductAttributeItem from "Frontend/generated/com/xor/holdall/data/model/product/attribute/ProductAttributeItem";
import { translate } from 'lit-translate';

@customElement('product-editor')
export class ProductEditor extends View {
    warehouses: Warehouse[] = [];

    @property({
        reflect: true,
    })
    editProductId = -1;

    editProduct: ProductGroup | undefined = undefined;

    enteredKeywords: string[] = [];

    appSettings: ApplicationSettings | undefined = undefined;
    productCategories: ProductCategory[] = [];
    brands: Brand[] = [];
    units: ProductUnit[] = [];
    taxClasses: TaxClass[] = [];
    componentTopGap: string = '100px';
    newOrEditProductTitle = "New Product";
    hasVariations = false;

    selectedOpening: WarehouseOpeningStock[] = [];
    selectedFeatured: AppMedia[] = [];
    selectedImageGallery: AppMedia[] = [];

    @state()
    productDescriptions: ProductDescription[] = [];

    @state()
    productAttributes: ProductAttribute[] = [];

    @state()
    selectedAttributes: ProductGroupAttributeInformation[] = [];

    selectedFAQ: ProductQuestion[] = [];

    @state()
    showAddAttributeDialog = false;

    @state()
    loadingData = false;

    selectedVariations: ProductVariation[] = [];
    selectedRelatedGroupsMin: ProductGroupMinimalData[] = [];

    @state()
    refreshUI = false;

    private attributeSelectedToAdd: ProductAttribute | null | undefined = undefined;
    private binder = new Binder<ProductGroup, ProductGroupModel>(this, ProductGroupModel);
    private responsiveSteps: FormLayoutResponsiveStep[] = [
        // Use one column by default
        {minWidth: 0, columns: 1},
        // Use two columns, if layout's width exceeds 500px
        {minWidth: '500px', columns: 4},
    ];
    private responsiveSteps2: FormLayoutResponsiveStep[] = [
        // Use one column by default
        {minWidth: 0, columns: 1},
        // Use two columns, if layout's width exceeds 500px
        {minWidth: '500px', columns: 2},
    ];

    @state()
    private showQuestionPopUp: boolean = false;

    private questionBinder = new Binder<ProductQuestion, ProductQuestionModel>(this, ProductQuestionModel);

    productDataProvider: ComboBoxDataProvider<ProductGroupMinimalData> = async (
        params: ComboBoxDataProviderParams,
        callback: ComboBoxDataProviderCallback<ProductGroupMinimalData>
    ) => {
        let page: Pageable = {
            pageNumber: params.page,
            pageSize: params.pageSize,
            sort: {
                orders: [],
            },
        };

        let gridData = await ProductGroupEndpoint.getAllMinProductGroupsPaged(params.filter, page);
        let itemCount = await ProductGroupEndpoint.count(params.filter);
        callback(gridData, itemCount);
    };

    private productMinDataRenderer: ComboBoxLitRenderer<ProductGroupMinimalData> = (product) => html`
        <div style="display: flex;">
            ${product.featuredImage && product.featuredImage.mediaPath!.length > 0
                    ? html`<img class="h-m mr-s rounded-l"
                                src="${'app_uploads/media/' + product.featuredImage.mediaPath!.replace(/^.*[\\\/]/, '')}"
                                alt="${product.name}"
                    />`
                    : html`<img class="h-m mr-s rounded-l"
                                src="/images/no-image.png" alt="${product.name}"/>`}
            <div>
                ${product.name}
            </div>
        </div>
    `;

    constructor() {
        super();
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

        this.loadingData = false;
    }

    protected render() {
        if (this.loadingData) {
            return html`
                <div class="pt-xl"></div>
                <div class="xorapp-page-loading-indicator"></div>`;
        }

        return html`
            <div class="flex flex-col flex-1">
                <div class="shadow-xs bg-base p-m">
                    <vaadin-form-layout .responsiveSteps="${this.responsiveSteps}">
                        <vaadin-text-field ${field(this.binder.model.name)} label=${translate('newProduct.product-name')}></vaadin-text-field>
                        <vaadin-text-field ${field(this.binder.model.nameVN)}
                                           label=${translate('newProduct.product-name-vn')}></vaadin-text-field>
                        <vaadin-text-field ${field(this.binder.model.sku)} label=${translate('newProduct.sku')}></vaadin-text-field>
                        <vaadin-multi-select-combo-box ${field(this.binder.model.productCategory)}
                                                       item-label-path="category"
                                                       .items="${this.productCategories}"
                                                       label=${translate('newProduct.category')}></vaadin-multi-select-combo-box>
                        <vaadin-combo-box ${field(this.binder.model.brand)} item-label-path="brandName"
                                          .items="${this.brands}" label=${translate('newProduct.brand')}></vaadin-combo-box>
                        <vaadin-combo-box ${field(this.binder.model.price.taxClass)} item-label-path="name"
                                          .items="${this.taxClasses}" label=${translate('newProduct.tax-class')}></vaadin-combo-box>
                        <vaadin-combo-box ${field(this.binder.model.productUnit)} item-label-path="unit"
                                          .items="${this.units}" label=${translate('newProduct.unit')}></vaadin-combo-box>
                        <div class="mt-m flex gap-m" colSpan="2">
                            <vaadin-checkbox ${field(this.binder.model.featured)} label=${translate('newProduct.featured')}></vaadin-checkbox>
                            <vaadin-checkbox ${field(this.binder.model.nonExchangeable)}
                                             label=${translate('newProduct.non-exchangeable')}></vaadin-checkbox>
                            <vaadin-checkbox ${field(this.binder.model.hasVariations)}
                                             label=${translate('newProduct.has-variation')}
                                             @checked-changed="${(evt: CustomEvent) => {
                                                 this.hasVariations = evt.detail.value;
                                             }}"
                                             ?disabled="${this.editProduct}"
                            ></vaadin-checkbox>
                        </div>

                    </vaadin-form-layout>
                </div>
                <div class="flex-1 overflow-auto">
                    <vaadin-tabsheet>
                        <vaadin-button slot="suffix" theme="icon" aria-label="Add tab"
                                       @click="${() => this.addNewDescription()}">
                            <vaadin-icon icon="vaadin:plus"></vaadin-icon>
                            ${translate('newProduct.add-description')}
                        </vaadin-button>
                        <vaadin-tabs slot="tabs">
                            ${!this.hasVariations ? html`
                                <vaadin-tab id="sales-stock-tab">${translate('newProduct.sales-n-stocks')}</vaadin-tab>
                                <vaadin-tab id="packaging-details-tab">${translate('newProduct.packaging-details')}</vaadin-tab>
                            ` : html``}
                            <vaadin-tab id="images-tab">${translate('newProduct.images')}</vaadin-tab>
                            <vaadin-tab id="seo-details-tab">SEO</vaadin-tab>
                            <vaadin-tab id="faq-tab">FAQ</vaadin-tab>
                            ${this.hasVariations ? html`
                                <vaadin-tab id="attributes-tab">${translate('newProduct.attributes')}</vaadin-tab>` : html``}
                                <vaadin-tab id="related-products-tab">${translate('newProduct.related-products')}</vaadin-tab>

                            ${this.productDescriptions.map((description, index) => {
                                return html`
                                    <vaadin-tab id="desctab-${description.tempId}">${description.title}</vaadin-tab>`;
                            })}
                        </vaadin-tabs>

                        <div tab="sales-stock-tab">
                            <vaadin-form-layout .responsiveSteps="${this.responsiveSteps2}">
                                <vaadin-text-field ${field(this.binder.model.barcode)}
                                                   label=${translate('newProduct.barcode')}></vaadin-text-field>
                                <vaadin-number-field ${field(this.binder.model.maxQuantitySingleOrder)}
                                                     label=${translate('newProduct.maximum-quantity-can')}></vaadin-number-field>
                                <vaadin-number-field ${field(this.binder.model.price.price)}
                                                     label=${translate('newProduct.price')}></vaadin-number-field>
                                <vaadin-number-field ${field(this.binder.model.price.oldPrice)}
                                                     label=${translate('newProduct.old-price')}></vaadin-number-field>

                                <div class="flex flex-col bg-base p-s border border-contrast-30 shadow-xs my-m">
                                    <label class="text-secondary">${translate('newProduct.opening-stock')}</label>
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
                        <div tab="packaging-details-tab">
                            <vaadin-form-layout .responsiveSteps="${this.responsiveSteps2}">
                                <vaadin-number-field ${field(this.binder.model.shippingDetails.width)}
                                                   label="Width (in cm)"></vaadin-number-field>
                                <vaadin-number-field ${field(this.binder.model.shippingDetails.length)}
                                                     label="Length (in cm)"></vaadin-number-field>
                                <vaadin-number-field ${field(this.binder.model.shippingDetails.height)}
                                                     label="Height (in cm)"></vaadin-number-field>
                                <vaadin-number-field ${field(this.binder.model.shippingDetails.weight)}
                                                     label="Weight (in grams)"></vaadin-number-field>
                            </vaadin-form-layout>
                        </div>
                        <div tab="images-tab" class=" flex py-m gap-s">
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
                        <div tab="seo-details-tab" class=" flex py-m gap-s">
                            <div class="shadow-xs bg-base p-m flex flex-col flex-1">
                                ${this.editProduct ? html`
                                    <vaadin-text-field label="Permanent Link"
                                                       ${field(this.binder.model.seoDetails.permanentLink)}></vaadin-text-field>` : ''}
                                <span class="text-secondary text-s mt-s">Meta Keywords</span>
                                <chip-field
                                        .value="${this.editProduct ? this.editProduct.seoDetails.metaKeywords : []}"
                                        @on-changed="${(evt: CustomEvent<string[]>) => {
                                            this.enteredKeywords = evt.detail;
                                        }}"></chip-field>
                                <vaadin-text-area label="Meta Description"
                                                  ${field(this.binder.model.seoDetails.metaDescription)}>
                                </vaadin-text-area>
                            </div>

                        </div>
                        <div tab="faq-tab" class=" flex gap-m">
                            <div class="flex flex-col flex-1">
                                <div class="flex justify-end">
                                    <vaadin-button theme="primary" @click="${() => this.addNewQuestionClicked()}">
                                        ${translate('newProduct.add-faq')}
                                    </vaadin-button>
                                </div>
                                <vaadin-grid .items="${this.selectedFAQ}">
                                    <vaadin-grid-column
                                            header=${translate('newProduct.question')}
                                            flex-grow="0"
                                            auto-width
                                            ${columnBodyRenderer(this.questionRenderer, [])}
                                    ></vaadin-grid-column>
                                    <vaadin-grid-column
                                            header=${translate('newProduct.status')}
                                            auto-width
                                            ${columnBodyRenderer(this.answerRenderer, [])}
                                    ></vaadin-grid-column>
                                    <vaadin-grid-column
                                            auto-width
                                            header=${translate('newProduct.action')}
                                            ${columnBodyRenderer<ProductQuestion>(
                                                    (question) => html`
                                                        <vaadin-button
                                                                theme="tertiary error"
                                                                @click="${() => {
                                                                    this.removeQuestion(question);
                                                                }}"
                                                        >
                                                            ${translate('newProduct.remove')}
                                                        </vaadin-button>
                                                    `,
                                                    []
                                            )}
                                    ></vaadin-grid-column>
                                </vaadin-grid>

                            </div>
                        </div>
                        <div tab="attributes-tab"
                             class="bg-base border border-contrast-30 p-m flex flex-col gap-m overflow-auto">
                            <div class="flex gap-m flex-wrap">
                                ${this.selectedAttributes.map(groupInfo => {
                                    if (!groupInfo.tempId) {
                                        groupInfo.tempId = CommonUIUtils.generateUniqueID();
                                    }
                                    return html`
                                        <div class="flex gap-m items-center">
                                            <label>${groupInfo.attribute?.name}: </label>
                                            <vaadin-multi-select-combo-box
                                                    id="${groupInfo.tempId}"
                                                    item-label-path="name"
                                                    .placeholder="${`Select values for ${groupInfo.attribute?.name}`}"
                                                    .helperText="${(groupInfo.selectedAttributeItems && groupInfo.selectedAttributeItems.length > 0) ? ("Selected: " +
                                                            groupInfo.selectedAttributeItems.map((item) => {
                                                                return item?.name;
                                                            })) : "None"}"
                                                    .items="${groupInfo.attribute?.items}"
                                                    .selectedItems="${groupInfo.attribute && groupInfo.attribute!.items ? groupInfo.attribute!.items.filter(attrItem => {
                                                        for (let selectedItem of groupInfo.selectedAttributeItems!) {
                                                            if ((selectedItem && attrItem) && selectedItem.id == attrItem?.id) {
                                                                return true;
                                                            }
                                                        }
                                                        return false;
                                                    }) : []}"
                                                    @selected-items-changed="${(evt: MultiSelectComboBoxSelectedItemsChangedEvent<ProductAttributeItem>) => this.selectedProductAttributesItemsChanged(evt, groupInfo)}">
                                            </vaadin-multi-select-combo-box>
                                        </div>

                                    `;
                                })}
                                <div>
                                    <vaadin-button theme="primary" @click="${() => {
                                        this.showAttributeDialog().then();
                                    }}">
                                        <vaadin-icon icon="vaadin:plus"></vaadin-icon>
                                        ${translate('newProduct.add-attribute')}
                                    </vaadin-button>
                                    ${this.selectedAttributes.length > 0 ? html`
                                        <vaadin-button theme="" @click="${() => {
                                            this.updateVariations().then();
                                        }}">
                                            ${translate('newProduct.update-product-variation')}
                                        </vaadin-button>
                                    ` : ''}
                                </div>
                            </div>
                            ${this.selectedVariations.length > 0 ?
                                    html`
                                        <div>
                                            <vaadin-tabsheet>
                                                <vaadin-tabs slot="tabs">
                                                    ${this.selectedVariations.map((variation, index) => {
                                                        return html`
                                                            <vaadin-tab
                                                                    id="variation-tab-${variation.id ? variation.id : variation.tempId}">
                                                                ${variation.sku}
                                                            </vaadin-tab>`;
                                                    })}
                                                </vaadin-tabs>
                                                ${this.selectedVariations.map((variation, index) => {
                                                    return html`
                                                        <div tab="variation-tab-${variation.id ? variation.id : variation.tempId}"
                                                             class="p-m flex flex-col">
                                                            <div class="flex justify-end">
                                                                <vaadin-button theme="error" @click="${() => {
                                                                    let updated = this.selectedVariations.filter(vari => {
                                                                        if (!vari.id) {
                                                                            return vari.tempId != variation.tempId;
                                                                        } else {
                                                                            return vari.id != variation.id;
                                                                        }
                                                                    });

                                                                    this.selectedVariations = [...updated];
                                                                    this.forceRefreshUI();
                                                                }}">${translate('newProduct.remove-variation')}
                                                                </vaadin-button>
                                                            </div>
                                                            <vaadin-form-layout>
                                                                <vaadin-text-field .value="${variation.sku}"
                                                                                   @value-changed="${(evt: CustomEvent) => {
                                                                                       variation.sku = evt.detail.value;
                                                                                   }}" label="SKU"></vaadin-text-field>
                                                                <vaadin-text-field .value="${variation.barcode}"
                                                                                   @value-changed="${(evt: CustomEvent) => {
                                                                                       variation.barcode = evt.detail.value;
                                                                                   }}"
                                                                                   label=${translate('newProduct.barcode')}></vaadin-text-field>
                                                                <vaadin-number-field .value="${variation.price.price}"
                                                                                     @value-changed="${(evt: CustomEvent) => {
                                                                                         variation.price.price = evt.detail.value;
                                                                                     }}"
                                                                                     label=${translate('newProduct.price')}></vaadin-number-field>
                                                                <vaadin-number-field
                                                                        .value="${variation.price.oldPrice}"
                                                                        @value-changed="${(evt: CustomEvent) => {
                                                                            variation.price.oldPrice = evt.detail.value;
                                                                        }}" label=${translate('newProduct.old-price')}></vaadin-number-field>
                                                                <vaadin-number-field
                                                                        colSpan="2"
                                                                        .value="${variation.maxQuantitySingleOrder}"
                                                                        @value-changed="${(evt: CustomEvent) => {
                                                                            variation.maxQuantitySingleOrder = evt.detail.value;
                                                                        }}"
                                                                        label="${translate('newProduct.maximum-quantity-customer')}"></vaadin-number-field>
                                                                <vaadin-number-field
                                                                        .value="${variation.shippingDetails?.width}"
                                                                        @value-changed="${(evt: CustomEvent) => {
                                                                            variation.shippingDetails!.width = evt.detail.value;
                                                                        }}"
                                                                        label=${translate('newProduct.width')}></vaadin-number-field>
                                                                <vaadin-number-field
                                                                        .value="${variation.shippingDetails?.length}"
                                                                        @value-changed="${(evt: CustomEvent) => {
                                                                            variation.shippingDetails!.length = evt.detail.value;
                                                                        }}"
                                                                        label=${translate('newProduct.length')}></vaadin-number-field>
                                                                <vaadin-number-field
                                                                        .value="${variation.shippingDetails?.height}"
                                                                        @value-changed="${(evt: CustomEvent) => {
                                                                            variation.shippingDetails!.height = evt.detail.value;
                                                                        }}"
                                                                        label=${translate('newProduct.height')}></vaadin-number-field>
                                                                <vaadin-number-field
                                                                        .value="${variation.shippingDetails?.weight}"
                                                                        @value-changed="${(evt: CustomEvent) => {
                                                                            variation.shippingDetails!.weight = evt.detail.value;
                                                                        }}"
                                                                        label=${translate('newProduct.weight')}></vaadin-number-field>

                                                                <div class="flex py-m gap-s" colSpan="2">
                                                                    <media-gallery-selector-component
                                                                            .selectedMediaData="${variation.featuredImage ? [variation.featuredImage] : []}"
                                                                            .labelText="${"Select featured image"}"
                                                                            @on-value-changed="${(evt: CustomEvent<AppMedia[]>) => {
                                                                                if (evt.detail.length > 0) {
                                                                                    variation.featuredImage = evt.detail[0];
                                                                                } else {
                                                                                    variation.featuredImage = undefined;
                                                                                }
                                                                            }}">
                                                                    </media-gallery-selector-component>
                                                                    <media-gallery-selector-component
                                                                            .selectedMediaData="${variation.imgGallery}"
                                                                            .mode="${MediaGallerySelectorComponent.MODE_MULTI}"
                                                                            .labelText="${"Image gallery"}"
                                                                            @on-value-changed="${(evt: CustomEvent<AppMedia[]>) => {
                                                                                variation.imgGallery = evt.detail;
                                                                            }}">
                                                                    </media-gallery-selector-component>
                                                                </div>

                                                                ${variation.openingStock ? html`
                                                                    <label class="text-secondary mt-m">Opening
                                                                        Stock</label>
                                                                    <div class="flex py-xs gap-m " colSpan="2">
                                                                        ${variation.openingStock.map(opening => {
                                                                            return html`
                                                                                <div class="flex gap-m items-center mt-s p-m bg-base">
                                                                                    <label class="text-secondary">${opening!.warehouse?.name}
                                                                                        : </label>
                                                                                    <vaadin-number-field class="flex-1"
                                                                                                         .value="${opening!.stock}"
                                                                                                         @value-changed="${(evt: CustomEvent) => {
                                                                                                             opening!.stock = evt.detail.value;
                                                                                                         }}"></vaadin-number-field>
                                                                                </div>`;
                                                                        })}
                                                                    </div>
                                                                ` : ''}


                                                            </vaadin-form-layout>
                                                        </div>`;
                                                })}


                                            </vaadin-tabsheet>

                                        </div>` : ''}

                        </div>
                        <div tab="related-products-tab" class="p-m bg-base shadow-xs">
                            <vaadin-multi-select-combo-box class="w-full"
                                                           item-label-path="name"
                                                           ${comboBoxRenderer(this.productMinDataRenderer, [])}
                                                           .placeholder="${translate('newProduct.select-related-product')}"
                                                           .dataProvider="${this.productDataProvider}"
                                                           .selectedItems="${this.selectedRelatedGroupsMin}"
                                                           @selected-items-changed="${(evt: CustomEvent) => this.selectedRelatedGroupsMin = evt.detail.value}"
                            </vaadin-multi-select-combo-box>

                        </div>
                        ${this.productDescriptions.map((description, index) => {
                            return html`
                                <div tab="desctab-${description.tempId}"
                                     class="bg-base border border-contrast-30 p-m flex flex-col gap-m overflow-auto">
                                    <div>
                                        <vaadin-text-field label=${translate('newProduct.description-title')} .value="${description.title}"
                                                           @value-changed="${(evt: CustomEvent) => {
                                                               description.title = evt.detail.value;
                                                               this.reloadDescriptions();
                                                           }}"></vaadin-text-field>
                                        <vaadin-text-field label=${translate('newProduct.description-title-vn')} .value="${description.titleVN}"
                                                           @value-changed="${(evt: CustomEvent) => {
                                                               description.titleVN = evt.detail.value;
                                                           }}"></vaadin-text-field>
                                        <vaadin-button theme="error" @click="${() => {
                                            this.productDescriptions = this.productDescriptions.filter(desc => {
                                                return desc.tempId == description.tempId;
                                            });
                                            this.reloadDescriptions();
                                        }}">
                                            ${translate('newProduct.remove-description')}
                                        </vaadin-button>
                                    </div>

                                    <div class="flex flex-col">
                                        <label class="text-secondary">${translate('newProduct.description')}</label>
                                        <tinymce-editor id="content-editor-${description.tempId}" class="content-editor"
                                                        colSpan="4"
                                                        plugins="preview importcss searchreplace autolink autosave save directionality code visualblocks visualchars image link media table charmap pagebreak nonbreaking insertdatetime advlist lists wordcount help charmap quickbars emoticons"
                                                        toolbar="bold italic underline strikethrough | blocks | alignleft aligncenter alignright alignjustify | outdent indent |  numlist bullist | forecolor backcolor removeformat | pagebreak | charmap emoticons | fullscreen  preview | insertfile image media link table"
                                                        api-key="m12h9zbat5awntgj90ivib9q29746fyak2fb3b1za0653lfw"
                                                        menubar="false">${description.description}
                                        </tinymce-editor>
                                        <label class="text-secondary mt-m">${translate('newProduct.description-vn')}</label>
                                        <tinymce-editor id="vn-content-editor-${description.tempId}"
                                                        class="content-editor"
                                                        colSpan="4"
                                                        plugins="preview importcss searchreplace autolink autosave save directionality code visualblocks visualchars image link media table charmap pagebreak nonbreaking insertdatetime advlist lists wordcount help charmap quickbars emoticons"
                                                        toolbar="bold italic underline strikethrough | blocks | alignleft aligncenter alignright alignjustify | outdent indent |  numlist bullist | forecolor backcolor removeformat | pagebreak | charmap emoticons | fullscreen  preview | insertfile image media link table"
                                                        api-key="m12h9zbat5awntgj90ivib9q29746fyak2fb3b1za0653lfw"
                                                        menubar="false">${description.descriptionVN}
                                        </tinymce-editor>
                                    </div>
                                </div>`;
                        })}
                    </vaadin-tabsheet>
                </div>
                <div class="flex justify-end gap-m shadow-xs bg-base p-m">
                    <vaadin-button theme="primary" @click="${() => this.saveProduct(false)}">${translate('global.save')}</vaadin-button>
                    ${this.editProductId < 0 ? html`
                        <vaadin-button theme="primary" @click="${() => this.saveProduct(true)}">${translate('global.save-new')}
                        </vaadin-button>` : ''}

                    <vaadin-button theme="error" @click="${() => Router.go("/secured/product-management")}">${translate('global.cancel')}
                    </vaadin-button>
                </div>
            </div>


            <vaadin-dialog
                    header-title="Select attribute to add"
                    .opened="${this.showAddAttributeDialog}"
                    @opened-changed="${(event: DialogOpenedChangedEvent) => {
                        this.showAddAttributeDialog = event.detail.value;
                    }}"
                    ${dialogRenderer(this.renderDialog, [this.showAddAttributeDialog])}
                    ${dialogFooterRenderer(this.renderFooter, [])}
            ></vaadin-dialog>

            <vaadin-dialog
                    header-title="New Question & Answer"
                    .opened="${this.showQuestionPopUp}"
                    @opened-changed="${(event: DialogOpenedChangedEvent) => {
                        this.showQuestionPopUp = event.detail.value;
                    }}"
                    ${dialogRenderer(this.renderQuestionDialog, [this.questionBinder])}
                    ${dialogFooterRenderer(this.renderQuestionFooter, [])}
            ></vaadin-dialog>

        `;
    }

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

            group.productCategory = [];
            group.approvalStatus = ApprovalStatus.APPROVED;

            this.binder.read(group);
        }
        await this.loadProductForEdit();
    }

    private renderQuestionDialog = () => html`
        <vaadin-vertical-layout style="align-items: stretch; width: 18rem; max-width: 100%;">
            <vaadin-text-field label="Question" ${field(this.questionBinder.model.question)}
                               @value-changed="${(evt: CustomEvent) => {
                                   // this.enteredQuestion = evt.detail.value;
                               }}"></vaadin-text-field>
            <vaadin-text-area label="Answer" ${field(this.questionBinder.model.answer)}
                              @value-changed="${(evt: CustomEvent) => {
                                  // this.enteredAnswer = evt.detail.value;
                              }}"></vaadin-text-area>

        </vaadin-vertical-layout>
    `;

    private renderQuestionFooter = () => html`
        <vaadin-button @click="${() => {
            this.questionBinder.clear();
            this.showQuestionPopUp = false;
        }}">Cancel
        </vaadin-button>
        <vaadin-button theme="primary" @click="${() => {
            this.addEnteredQuestionToGroup();
        }}">Add
        </vaadin-button>
    `;

    private questionRenderer: GridColumnBodyLitRenderer<ProductQuestion> = ({question}) => html`
        <span>${question}</span>
    `;

    private answerRenderer: GridColumnBodyLitRenderer<ProductQuestion> = ({answer}) => html`
        <span>${answer}</span>
    `;

    private renderDialog = () => html`
        <vaadin-vertical-layout style="align-items: stretch; width: 18rem; max-width: 100%;">
            <vaadin-combo-box .items="${this.productAttributes}" item-label-path="name"
                              @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<ProductAttribute>) => {
                                  this.attributeSelectedToAdd = evt.detail.value;
                              }}"
                              .value="${this.attributeSelectedToAdd}">
        </vaadin-vertical-layout>
    `;

    private renderFooter = () => html`
        <vaadin-button @click="${() => {
            this.attributeSelectedToAdd = undefined;
            this.showAddAttributeDialog = false;
        }}">Cancel
        </vaadin-button>
        <vaadin-button theme="primary" @click="${() => {
            this.addSelectedAttributeToGroup();
        }}">Add
        </vaadin-button>
    `;

    private async loadProductForEdit() {
        if (!this.editProductId || this.editProductId <= 0) {
            return;
        }

        if (this.editProduct) {
            return;
        }

        this.editProduct = await ProductGroupEndpoint.get(this.editProductId);
        if (this.editProduct.descriptions) {
            let descriptionsFromProduct = this.editProduct.descriptions;
            let finalDescriptionsToEdit: ProductDescription[] = [];
            descriptionsFromProduct?.map(desc => {
                if (desc) {
                    desc.tempId = CommonUIUtils.generateUniqueID();
                    finalDescriptionsToEdit.push(desc);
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

            this.warehouses.map(warehouse => {
                let foundWarehouse = false;
                for (let warehouseOpeningStock of finalOpeningStocksToEdit) {
                    if (warehouseOpeningStock.warehouse?.id === warehouse.id) {
                        foundWarehouse = true;
                        break;
                    }
                }

                if (!foundWarehouse) {
                    let opening = {} as WarehouseOpeningStock;
                    opening.warehouse = warehouse;
                    opening.stock = 0;
                    finalOpeningStocksToEdit.push(opening);
                }
            });

            this.selectedOpening = [...finalOpeningStocksToEdit];
        } else {
            this.selectedAttributes = this.getProductGroupAttributeInfoFromEdit();

            this.selectedVariations = this.editProduct.variations;
            this.selectedVariations.map(variation => {
                let finalOpeningStocksToEdit = variation.openingStock!;
                this.warehouses.map(warehouse => {
                    let foundWarehouse = false;
                    for (let warehouseOpeningStock of finalOpeningStocksToEdit) {
                        if (warehouseOpeningStock!.warehouse?.id === warehouse.id) {
                            foundWarehouse = true;
                            break;
                        }
                    }

                    if (!foundWarehouse) {
                        let opening = {} as WarehouseOpeningStock;
                        opening.warehouse = warehouse;
                        opening.stock = 0;
                        finalOpeningStocksToEdit.push(opening);
                    }
                });

                variation.openingStock = finalOpeningStocksToEdit;
            });

        }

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

        if (this.editProduct.productFAQ) {
            let faqFromProduct = this.editProduct.productFAQ;
            let finalFaqToEdit: ProductQuestion[] = [];
            faqFromProduct.map(media => {
                if (media) {
                    finalFaqToEdit.push(media);
                }
            })

            this.selectedFAQ = [...finalFaqToEdit];
        }

        this.selectedRelatedGroupsMin = await ProductGroupEndpoint.getRelatedProductsById(this.editProduct.id, warehouseStore.warehouseId);

        this.binder.read(this.editProduct);
        // this.forceRefreshUI();
    }

    private addNewDescription() {
        this.productDescriptions = [...this.productDescriptions, {
            title: "New Description",
            description: '',
            tempId: CommonUIUtils.generateUniqueID()
        }]
    }

    private reloadDescriptions() {
        this.productDescriptions = [...this.productDescriptions]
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
            newInfo.tempId = CommonUIUtils.generateUniqueID();
            newInfo.selectedAttributeItems = [];
            this.selectedAttributes.push(newInfo);
            this.showAddAttributeDialog = false;
            this.attributeSelectedToAdd = undefined;
        } else {
            AppNotification.showError("This attribute is already selected for variations, please select different attribute");
        }
    }

    private async showAttributeDialog() {
        let valid = await this.binder.validate();
        if (valid.length > 4) {
            AppNotification.showError("Please provide values for product to add attributes.");
            return;
        }
        this.showAddAttributeDialog = true;
    }

    private async selectedProductAttributesItemsChanged(evt: CustomEvent, groupInfo: ProductGroupAttributeInformation) {
        for (let selectedAttribute of this.selectedAttributes) {
            if (selectedAttribute.id && groupInfo.id) {
                if (selectedAttribute.id === groupInfo.id) {
                    selectedAttribute.selectedAttributeItems = evt.detail.value;
                }
            } else {
                if (selectedAttribute.tempId === groupInfo.tempId) {
                    selectedAttribute.selectedAttributeItems = evt.detail.value;
                }

            }
        }

    }

    private async updateVariations() {
        if (!this.selectedAttributes || this.selectedAttributes.length <= 0) {
            this.selectedVariations = [];
            return;
        }

        let pGroup = this.binder.value;
        let generatedVariations = await ProductGroupEndpoint.getVariationsForAttributeItems(pGroup, this.selectedAttributes);

        if (this.selectedVariations.length <= 0) {
            this.selectedVariations = generatedVariations;
        } else {
            let variationsToAdd: ProductVariation[] = [];
            variationsToAdd = generatedVariations.filter(variation => {
                let toCheck = variation.attributeItems;
                let addVariation = true;
                for (let checkWithVariation of this.selectedVariations) {
                    let checkWith = checkWithVariation.attributeItems;
                    let matchesAll = toCheck.every(variationAttrItem => {
                        let includes = false;
                        checkWith.forEach(selected => {
                            if (selected.id == variationAttrItem!.id) {
                                includes = true;
                            }
                        });
                        return includes;
                    });

                    if (matchesAll) {
                        addVariation = false;
                    }
                }

                return addVariation;
            });


            if (variationsToAdd.length > 0) {
                this.selectedVariations = [...this.selectedVariations, ...variationsToAdd]
            }
        }

        this.forceRefreshUI();
    }

    private forceRefreshUI() {
        this.refreshUI = !this.refreshUI;
    }

    private async saveProduct(addNew: boolean) {
        if (this.loadingData) {
            return;
        }

        for (let productDescription of this.productDescriptions) {
            let toFindId = ("#content-editor-" + productDescription.tempId);
            let foundInput: HTMLInputElement = this.renderRoot.querySelector(toFindId) as HTMLInputElement;
            if (foundInput) {
                productDescription.description = foundInput.value;
            }

            let toFindIdVN = ("#vn-content-editor-" + productDescription.tempId);
            let foundInputVN: HTMLInputElement = this.renderRoot.querySelector(toFindIdVN) as HTMLInputElement;
            if (foundInputVN) {
                productDescription.descriptionVN = foundInputVN.value;
            }
        }

        this.loadingData = true;
        let valid = await this.binder.validate();
        let toSaveGroup = this.binder.value;

        if (toSaveGroup.hasVariations) {
            if (valid.length > 3) {
                // AppNotification.showError("Please correct all errors");
                this.loadingData = true;
            }
        } else if (valid.length > 0) {
            // AppNotification.showError("Please correct all errors");
            this.loadingData = true;
        }

        if (!toSaveGroup.hasVariations) {
            toSaveGroup.openingStock = this.selectedOpening;
        } else {
            toSaveGroup.selectedAttributes = this.selectedAttributes;
            toSaveGroup.variations = this.selectedVariations;
        }

        toSaveGroup.featuredImage = (this.selectedFeatured && this.selectedFeatured.length > 0) ?
            this.selectedFeatured[0] : undefined;
        toSaveGroup.imgGallery = this.selectedImageGallery;
        toSaveGroup.descriptions = this.productDescriptions;
        toSaveGroup.productFAQ = this.selectedFAQ;
        toSaveGroup.approvalStatus = ApprovalStatus.APPROVED;
        toSaveGroup.seoDetails.metaKeywords = this.enteredKeywords;

        let saved = await ProductGroupEndpoint.updateGroup(toSaveGroup, this.selectedRelatedGroupsMin);
        if (saved.result) {
            if (this.editProductId > 0) {
                AppNotification.showSuccess("Product Updated!");
            } else {
                AppNotification.showSuccess("Product Created!");
            }
            if (addNew) {
                window.location.reload();
            } else {
                Router.go("/secured/product-management");
            }
        } else {
            AppNotification.showError(saved.message!);
        }
    }

    private addNewQuestionClicked() {
        this.questionBinder.clear();
        this.showQuestionPopUp = true;
    }

    private editQuestionClicked(question: ProductQuestion) {
        this.questionBinder.read(question);
        this.showQuestionPopUp = true;
    }

    private addEnteredQuestionToGroup() {
        let entered = this.questionBinder.value;

        if (!entered.question || entered.question.length <= 0) {
            AppNotification.showError("Please add question.");
            return;
        }

        if (!entered.answer || entered.answer.length <= 0) {
            AppNotification.showError("Please enter answer to the question.");
            return;
        }

        this.selectedFAQ = [entered, ...this.selectedFAQ];
        this.questionBinder.clear();
        this.showQuestionPopUp = false;

    }

    private removeQuestion(question: ProductQuestion) {
        let filtered = this.selectedFAQ.filter(toFilter => {
            return toFilter.question != question.question;
        });

        this.selectedFAQ = [...filtered];
    }

    private getProductGroupAttributeInfoFromEdit() {
        if (!this.editProduct) {
            return [];
        }

        let productSelectedGroupInfo = this.editProduct.selectedAttributes;
        let finalGroupInfo: ProductGroupAttributeInformation[] = [];
        productSelectedGroupInfo?.map(groupInfo => {
            if (groupInfo) {
                finalGroupInfo.push(groupInfo);
            }
        });

        return finalGroupInfo;
    }

}