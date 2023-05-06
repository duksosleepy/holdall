import {BeforeEnterObserver, PreventAndRedirectCommands, Router, RouterLocation} from '@vaadin/router';
import ProductCategory from 'Frontend/generated/com/xor/holdall/data/model/product/masters/ProductCategory';
import ProductGroupMinimalData
    from 'Frontend/generated/com/xor/holdall/data/model/product/minimaldata/ProductGroupMinimalData';
import {
    BrandEndpoint,
    ProductAttributeEndpoint,
    ProductCategoryEndpoint,
    ProductGroupEndpoint
} from 'Frontend/generated/endpoints';
import {AnimationBase} from 'Frontend/view';
import {html, PropertyValues} from 'lit';
import {customElement, query, state} from 'lit/decorators.js';
import '../products/product-items-list';
import {appStore} from "Frontend/stores/app-store";
import '@vaadin/checkbox';
import '@vaadin/checkbox-group';
import {CheckboxGroupValueChangedEvent} from "@vaadin/checkbox-group";
import Brand from "Frontend/generated/com/xor/holdall/data/model/product/masters/Brand";
import ProductAttribute from "Frontend/generated/com/xor/holdall/data/model/product/attribute/ProductAttribute";
import '@vaadin/details';
import ProductFilters from "Frontend/generated/com/xor/holdall/data/service/product/ProductFilters";
import rangeSlider from 'range-slider-input';
import 'range-slider-input/dist/style.css';
import '../landing/components/bread-crumb-component'
import ProductAttributeItem from "Frontend/generated/com/xor/holdall/data/model/product/attribute/ProductAttributeItem";
import ProductAttributeItemType
    from "Frontend/generated/com/xor/holdall/data/model/product/attribute/ProductAttributeItemType";

@customElement('shop-page')
export class ShopPage extends AnimationBase implements BeforeEnterObserver {
    @state()
    loadingPage: boolean = false;

    @state()
    categoryId = -1;

    @state()
    category: ProductCategory = {} as ProductCategory;

    @state()
    parentCategory: ProductCategory | undefined = undefined;

    @state()
    items: ProductGroupMinimalData[] = [];

    @state()
    loadingProductsData: boolean = false;
    @state()
    searchTerm = '';

    @state()
    allCategoryData: ProductCategory[] = [];

    @state()
    allBrandsData: Brand[] = [];

    @state()
    allAttributesData: ProductAttribute[] = [];

    @state()
    private selectedCategories: string[] = [];
    @state()
    private selectedBrands: string[] = [];
    @state()
    private selectedAttributeItems: string[] = [];

    @query("price-range-slider")
    priceRangeSlider: any;

    render() {
        if (this.loadingPage) {
            return html`
                <div class="pt-xl"></div>
                <div class="xorapp-page-loading-indicator"></div>`;
        }

        return html`
            <bread-crumb-component .crumbText="${'Shop'}"></bread-crumb-component>
            <section class="container">
                <section class="flex gap-m pt-l pb-l mt-l">
                    <div class="flex flex-col gap-m w-25">
                        ${this.allCategoryData && this.allCategoryData.length > 0 ? html`
                            <vaadin-details opened theme="filled reverse" class="p-s">
                                <h6 class="uppercase mb-0" slot="summary">
                                    Categories (${this.allCategoryData.length})
                                </h6>
                                <vaadin-checkbox-group
                                        @value-changed="${(event: CheckboxGroupValueChangedEvent) => {
                                            this.selectedCategories = event.detail.value;
                                            this.applyFilters();
                                        }}"
                                        theme="vertical">
                                    ${this.allCategoryData.map(category => {
                                        if (category.category.toLowerCase() === "uncategorized") {
                                            return '';
                                        }
                                        
                                        return html`
                                            <vaadin-checkbox value="${category.id}"
                                                             label="${category.category}"></vaadin-checkbox>`;
                                    })}
                                </vaadin-checkbox-group>
                            </vaadin-details>` : html``}

                        ${this.allBrandsData && this.allBrandsData.length > 0 ? html`
                            <vaadin-details opened theme="filled reverse" class="p-s">
                                <h6 class="uppercase mb-0" slot="summary">Brands (${this.allBrandsData.length})</h6>
                                <vaadin-checkbox-group
                                        @value-changed="${(event: CheckboxGroupValueChangedEvent) => {
                                            this.selectedBrands = event.detail.value;
                                            this.applyFilters();
                                        }}"
                                        theme="vertical">
                                    ${this.allBrandsData.map(brand => html`
                                        <vaadin-checkbox value="${brand.id}"
                                                         label="${brand.brandName}"></vaadin-checkbox>`)}
                                </vaadin-checkbox-group>
                            </vaadin-details>` : html``}
                        ${this.allAttributesData && this.allAttributesData.length > 0 ?
                                this.allAttributesData.map(attribute => {
                                    if (attribute.items && attribute.items.length > 0) {
                                        return html`
                                            <vaadin-details opened theme="filled reverse" class="p-s">
                                                <h6 class="uppercase mb-0" slot="summary">${attribute.name}
                                                        (${attribute.items.length})</h6>
                                                <vaadin-checkbox-group
                                                        @value-changed="${(event: CheckboxGroupValueChangedEvent) => {
                                                            this.selectedAttributeItems = event.detail.value;
                                                            this.applyFilters();
                                                        }}"
                                                        theme="${attribute.name.toLowerCase() === "color" ? '' : 'vertical'}">
                                                    ${attribute.items.map(attrItem => {
                                                        if (!attrItem) {
                                                            return html``;
                                                        }

                                                        if (attrItem.attributeItemType === ProductAttributeItemType.COLOR) {
                                                            return html`
                                                                <vaadin-checkbox theme="color-check-box"
                                                                                 value="${attrItem!.id}">
                                                                    <div slot="label"
                                                                         class="rounded-50 p-m color-display"
                                                                         style="background: ${attrItem.typeValue}">
                                                                    </div>
                                                                </vaadin-checkbox>`
                                                        } else {
                                                            return html`
                                                                <vaadin-checkbox value="${attrItem!.id}"
                                                                                 label="${attrItem!.name}"></vaadin-checkbox>`
                                                        }

                                                    })}

                                                </vaadin-checkbox-group>
                                            </vaadin-details>`
                                    } else {
                                        return html``;
                                    }
                                }) : html``}

                        <vaadin-button theme="primary outlined" @click="${() => this.resetFilters()}">
                            Reset Filters
                        </vaadin-button>
                    </div>
                    ${this.loadingProductsData ? html`
                        <div class="pt-xl"></div>
                        <div class="xorapp-page-loading-indicator"></div>` : this.items && this.items.length > 0
                            ? html`
                                <product-item-list .items=${this.items}></product-item-list>`
                            : html`
                                <div class="m-xl mt-0 p-l bg-error-10">
                                    <h2 class="text-error">No products found for this filters</h2>
                                    <h4>Try searching with different filters</h4>
                                </div>`}
                </section>
            </section>`;
    }

    async loadProducts() {
        if (this.loadingProductsData) {
            return;
        }

        this.loadingProductsData = true;
        if (this.searchTerm.length > 0) {
            this.items = await ProductGroupEndpoint.findAllByName(this.searchTerm, appStore.warehouseId);
        } else {
            this.category = await ProductCategoryEndpoint.getById(this.categoryId);
            this.parentCategory = await ProductCategoryEndpoint.getParentCategory(this.categoryId);
            this.items = await ProductGroupEndpoint.getByCategoryId(this.categoryId, appStore.warehouseId);
        }
        this.loadingProductsData = false;
    }

    async connectedCallback() {
        super.connectedCallback();
        this.loadingPage = true;
        this.allCategoryData = await ProductCategoryEndpoint.list("");
        this.allBrandsData = await BrandEndpoint.list("");
        this.allAttributesData = await ProductAttributeEndpoint.list("");
        await this.loadProducts();
        this.loadingPage = false;
    }

    protected firstUpdated(_changedProperties: PropertyValues) {
        if (this.priceRangeSlider) {
            console.warn("Init");
            const rangeSliderElement = rangeSlider(this.priceRangeSlider);
        }

    }

    async onBeforeEnter(_location: RouterLocation, _commands: PreventAndRedirectCommands, _router: Router) {
        if (!_location.params.categoryId) {
            return;
        }
        if (isNaN(+_location.params.categoryId)) {
            this.searchTerm = _location.params.categoryId.toString();
        } else {
            const catId = Number(_location.params.categoryId);
            if (!catId || catId < 0) {
                this.categoryId = -1;
            } else {
                this.categoryId = catId;
            }
        }
        this.loadProducts();
    }

    async applyFilters() {
        if (this.loadingProductsData) {
            return;
        }
        this.loadingProductsData = true;

        if ((!this.selectedCategories || this.selectedCategories.length <= 0) && (!this.selectedBrands || this.selectedBrands.length <= 0) && (!this.selectedAttributeItems || this.selectedAttributeItems.length <= 0)) {
            this.items = await ProductGroupEndpoint.findAllByName(this.searchTerm, appStore.warehouseId);
        }

        let filters: ProductFilters = {} as ProductFilters;

        let categories: ProductCategory[] = [];
        if (this.selectedCategories && this.selectedCategories.length > 0) {
            for (let i = this.selectedCategories.length - 1; i >= 0; i--) {
                let id = Number(this.selectedCategories[i]);
                this.allCategoryData.map(cat => {
                    if (cat.id === id) {
                        categories.push(cat);
                    }
                });
            }
        }

        let brands: Brand[] = [];
        if (this.selectedBrands && this.selectedBrands.length > 0) {
            for (let i = this.selectedBrands.length - 1; i >= 0; i--) {
                let id = Number(this.selectedBrands[i]);
                this.allBrandsData.map(brand => {
                    if (brand.id === id) {
                        brands.push(brand);
                    }
                });
            }
        }

        let attributeItems: ProductAttributeItem[] = [];
        if (this.selectedAttributeItems && this.selectedAttributeItems.length > 0) {
            for (let i = this.selectedAttributeItems.length - 1; i >= 0; i--) {
                let id = Number(this.selectedAttributeItems[i]);

                this.allAttributesData.map(attribute => {
                    let attrItems = attribute.items;
                    attrItems?.map(attrItem => {
                        if (attrItem!.id === id) {
                            attributeItems.push(attrItem!);
                        }
                    });
                });
            }
        }


        filters.categories = categories;
        filters.brands = brands;
        filters.attributeItems = attributeItems;
        this.loadingProductsData = false;
        this.items = await ProductGroupEndpoint.getProductGroupsByFilter(filters, appStore.warehouseId);

        this.loadingProductsData = false;
    }

    private resetFilters() {
        this.selectedCategories = [];
        this.selectedBrands = [];
        this.selectedAttributeItems = [];
        this.applyFilters();
    }
}
