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
import '@vaadin/checkbox';
import '@vaadin/checkbox-group';
import {CheckboxGroupValueChangedEvent} from "@vaadin/checkbox-group";
import Brand from "Frontend/generated/com/xor/holdall/data/model/product/masters/Brand";
import ProductAttribute from "Frontend/generated/com/xor/holdall/data/model/product/attribute/ProductAttribute";
import '@vaadin/details';
import rangeSlider from 'range-slider-input';
import 'range-slider-input/dist/style.css';
import '../landing/components/bread-crumb-component'
import ProductAttributeItem from "Frontend/generated/com/xor/holdall/data/model/product/attribute/ProductAttributeItem";
import ProductAttributeItemType
    from "Frontend/generated/com/xor/holdall/data/model/product/attribute/ProductAttributeItemType";
import {warehouseStore} from "Frontend/stores/warehouse-store";
import ProductFilters from "Frontend/generated/com/xor/holdall/data/service/product/ProductFilters";
import {ComboBoxSelectedItemChangedEvent} from "@vaadin/combo-box";
import {CommonUIUtils} from "Frontend/utils/common-ui-utils";
import {RadioGroupValueChangedEvent} from "@vaadin/radio-group";
import {translate} from "lit-translate";

@customElement('shop-page')
export class ShopPage extends AnimationBase implements BeforeEnterObserver {
    private static DEFAULT_LIMIT = 15;
    private static MAX_ITEM_LIMIT = 99999;

    @state()
    loadingPage: boolean = false;

    @state()
    categoryId = -1;
    dontShowFilters = false;

    @state()
    category: ProductCategory = {} as ProductCategory;

    @state()
    parentCategory: ProductCategory | undefined = undefined;

    @state()
    loadingProductsData: boolean = false;

    searchTerm = '';
    allCategoryData: ProductCategory[] = [];
    allBrandsData: Brand[] = [];
    allAttributesData: ProductAttribute[] = [];
    allSortData: string[] = ["Newest", "Price: High - Low", "Price: Low - High"];

    @query("price-range-slider")
    priceRangeSlider: any;

    private selectedCategories: string[] = [];
    private selectedBrands: string[] = [];
    private selectedAttributeItems: Map<number, string[]> = new Map<number, string[]>();
    private selectedSort: string | null | undefined = undefined;
    private selectedLimit: number = ShopPage.DEFAULT_LIMIT;

    private selectedRadioValue: string | undefined = undefined;

    filters: ProductFilters | undefined = undefined;

    @state()
    private showFiltersMobile: boolean = false;

    @state()
    items: ProductGroupMinimalData[] = [];

    totalItems: number = 0;

    render() {
        let isXSScreen = false;
        if (window.screen) {
            isXSScreen = window.screen.availWidth < 500;
        }

        if (this.loadingPage) {
            return html`
                <div class="pt-xl"></div>
                <div class="xorapp-page-loading-indicator"></div>`;
        }


        let selectedAttributeItemValues: string[] = [];
        if (!this.isEmptyAttributeItems(this.selectedAttributeItems)) {
            this.selectedAttributeItems.forEach(value => {
                for (let selectedItemId of value) {
                    selectedAttributeItemValues.push(selectedItemId);
                }
            })
        }

        return html`
            <div class="px-xl" id="featured-categories-container-other">
                <img class="object-fit-cover w-full rounded-l main-banner"
                     src="/images/page-headers/shop-page-header.png"
                     alt="Shop">
            </div>

            <bread-crumb-component .crumbText="${translate("global.shop")}"></bread-crumb-component>
            <section class="px-xl pb-xl flex gap-m pt-0-xs">
                <div class="flex flex-col gap-m gap-0-xs w-25 mw-25 product-filters-container ${isXSScreen && this.showFiltersMobile ? 'show-product-filters-container' : ''}">
                    <div class="hidden-m flex justify-end items-center px-m py-s gap-s">
                        <vaadin-button theme="primary outlined" @click="${() => this.showFiltersMobile = false}">
                            ${translate("global.apply")}
                        </vaadin-button>
                        <vaadin-button theme="primary outlined" @click="${() => this.resetFilters()}">
                            ${translate("global.reset")}
                        </vaadin-button>
                        <vaadin-button class="text-l" theme="outlined primary"
                                       @click="${() => this.showFiltersMobile = false}">
                            ${translate("global.close")}
                        </vaadin-button>
                    </div>
                    ${this.allCategoryData && this.allCategoryData.length > 0 ? html`
                        <vaadin-details opened theme="reverse" class="p-s border-b border-contrast-20">
                            <h1 class="uppercase mb-0" slot="summary">
                                ${translate("global.categories")} (${this.allCategoryData.length})
                            </h1>
                            <vaadin-checkbox-group
                                    .value="${this.selectedCategories}"
                                    @value-changed="${(event: CheckboxGroupValueChangedEvent) => {
                                        this.selectedCategories = event.detail.value;
                                        this.applyFilters();
                                    }}"
                                    theme="vertical">
                                ${this.allCategoryData.map(category => {
                                    if (category.category.toLowerCase() === "uncategorized") {
                                        return '';
                                    }

                                    if (this.categoryId && this.categoryId === category.id) {
                                        return html`
                                            <vaadin-checkbox value="${category.id}"
                                                             theme="simple-underline"
                                                             checked>
                                                <div slot="label" class="pt-s">
                                                    <span class="text-l">${CommonUIUtils.getStringSafeCurrentLang(category.category, category.categoryVN)}</span>
                                                </div>
                                            </vaadin-checkbox>`;
                                    }

                                    return html`
                                        <vaadin-checkbox theme="simple-underline"
                                                         value="${category.id}">
                                            <div slot="label" class="pt-s">
                                                <span class="text-l">${CommonUIUtils.getStringSafeCurrentLang(category.category, category.categoryVN)}</span>
                                            </div>
                                        </vaadin-checkbox>`;
                                })}
                            </vaadin-checkbox-group>
                        </vaadin-details>` : html``}

                    <vaadin-details opened theme="reverse" class="p-s border-b border-contrast-20">
                        <h1 class="uppercase mb-0" slot="summary">${translate("global.price")}</h1>
                        <vaadin-radio-group
                                .value="${this.selectedRadioValue}"
                                @value-changed="${(event: RadioGroupValueChangedEvent) => {
                                    this.selectedRadioValue = event.detail.value;
                                    this.applyFilters().then();
                                }}"
                                theme="vertical">
                            <vaadin-radio-button
                                    ?checked="${this.selectedRadioValue === '1'}"
                                    value="${1}" theme="simple-underline">
                                <div slot="label">
                                    <span class="text-l">Under ${CommonUIUtils.formatToCurrencyStandard(100000)}</span>
                                </div>
                            </vaadin-radio-button>
                            <vaadin-radio-button
                                    ?checked="${this.selectedRadioValue === '2'}"
                                    value="${2}" theme="simple-underline">
                                <div slot="label" class="pt-m">
                                    <span class="text-l">${CommonUIUtils.formatToCurrencyStandard(100000) + " - " + CommonUIUtils.formatToCurrencyStandard(5000000)}</span>
                                </div>
                            </vaadin-radio-button>
                            <vaadin-radio-button
                                    ?checked="${this.selectedRadioValue === '3'}"
                                    value="${3}" theme="simple-underline">
                                <div slot="label" class="pt-m">
                                    <span class="text-l">${CommonUIUtils.formatToCurrencyStandard(5000000) + " - " + CommonUIUtils.formatToCurrencyStandard(10000000)}</span>
                                </div>
                            </vaadin-radio-button>
                            <vaadin-radio-button
                                    ?checked="${this.selectedRadioValue === '4'}"
                                    value="${4}" theme="simple-underline">
                                <div slot="label" class="pt-m">
                                    <span class="text-l">Above - ${CommonUIUtils.formatToCurrencyStandard(10000000)}</span>
                                </div>
                            </vaadin-radio-button>
                        </vaadin-radio-group>
                    </vaadin-details>

                    ${this.allBrandsData && this.allBrandsData.length > 0 ? html`
                        <vaadin-details opened theme="reverse" class="p-s border-b border-contrast-20">
                            <h1 class="uppercase mb-0" slot="summary">Brands (${this.allBrandsData.length})</h1>
                            <vaadin-checkbox-group
                                    .value="${this.selectedBrands}"
                                    @value-changed="${(event: CheckboxGroupValueChangedEvent) => {
                                        this.selectedBrands = event.detail.value;
                                        this.applyFilters();
                                    }}"
                                    theme="vertical">
                                ${this.allBrandsData.map(brand => html`
                                    <vaadin-checkbox value="${brand.id}" theme="simple-underline">
                                        <div slot="label">
                                            <span class="text-l">${brand.brandName}</span>
                                        </div>

                                    </vaadin-checkbox>`)}
                            </vaadin-checkbox-group>
                        </vaadin-details>` : html``}
                    ${this.allAttributesData && this.allAttributesData.length > 0 ?
                            this.allAttributesData.map(attribute => {
                                if (attribute.items && attribute.items.length > 0) {
                                    return html`
                                        <vaadin-details opened theme="reverse" class="p-s border-b border-contrast-20">
                                            <h1 class="uppercase mb-0" slot="summary">
                                                ${CommonUIUtils.getStringSafeCurrentLang(attribute.name, attribute.nameVN)}
                                                    (${attribute.items.length})</h1>
                                            <vaadin-checkbox-group
                                                    @value-changed="${(event: CheckboxGroupValueChangedEvent) => {
                                                        this.selectedAttributeItems.set(attribute.id!, event.detail.value);
                                                        this.applyFilters();
                                                    }}"
                                                    theme="${attribute.name.toLowerCase() === "color" ? '' : ''} four-col-grid"
                                                    class=" w-full">
                                                ${attribute.items.map(attrItem => {
                                                    if (!attrItem) {
                                                        return html``;
                                                    }

                                                    if (attrItem.attributeItemType === ProductAttributeItemType.COLOR) {
                                                        return html`
                                                            <vaadin-checkbox
                                                                    ?checked="${selectedAttributeItemValues.includes(attrItem.id!.toString())}"
                                                                    theme="color-check-box"
                                                                    class="mr-m"
                                                                    value="${attrItem!.id}">
                                                                <div slot="label" class="w-full">
                                                                    <svg xmlns="http://www.w3.org/2000/svg"
                                                                         width="33"
                                                                         height="32" viewBox="0 0 33 32"
                                                                         fill="none">
                                                                        <path d="M32.5 16C32.5 24.8366 25.3366 32 16.5 32C7.66344 32 0.5 24.8366 0.5 16C0.5 7.16344 7.66344 0 16.5 0C23.9583 0 32.5 0 32.5 0C32.5 0 32.5 7.45833 32.5 16Z"
                                                                              fill="${attrItem.typeValue}"/>
                                                                    </svg>
                                                                    <span>${attrItem.name}</span>
                                                                </div>
                                                            </vaadin-checkbox>`;

                                                    } else {
                                                        return html`
                                                            <vaadin-checkbox
                                                                    ?checked="${selectedAttributeItemValues.includes(attrItem.id!.toString())}"
                                                                    theme="boxed-check"
                                                                    value="${attrItem!.id}">
                                                                <div slot="label"
                                                                     class="mb-s px-m py-s border border-radius-s border-contrast-30 text-center">
                                                                    <span>${attrItem.name}</span>
                                                                </div>

                                                            </vaadin-checkbox>`
                                                    }
                                                })}
                                            </vaadin-checkbox-group>
                                        </vaadin-details>`
                                } else {
                                    return html``;
                                }
                            }) : html``}

                    <div class="flex justify-center items-center pb-m hidden-s">
                        <vaadin-button theme="primary outlined" @click="${() => this.resetFilters()}">
                            ${translate("global.reset")}
                        </vaadin-button>
                    </div>
                </div>
                <div class="flex flex-1 flex-col gap-l product-list-container">
                    <div class="flex justify-start flex-col flex-col-reverse-xs">
                        <div class="flex justify-between py-s-xs">
                            <div>
                                <vaadin-button theme="outlined primary shop-page small" class="text-m hidden-m"
                                               @click="${() => this.showFiltersMobile = true}">Filters
                                </vaadin-button>
                            </div>
                            ${!isXSScreen ? html`
                                <div class="flex-1 flex items-start">
                                    ${this.totalItems > 0 ? html`<span
                                            class="text-xl">Showing <b>${this.items.length}</b> results from <b>${this.totalItems}</b></span>` : ''}
                                </div>` : ''}

                            <div>
                                <vaadin-combo-box theme="shop-page-combo small" class="text-m" placeholder="Sort By"
                                                  clear-button-visible
                                                  .items="${this.allSortData}"
                                                  @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<string>) => {
                                                      this.selectedSort = evt.detail.value;
                                                      this.applyFilters().then();
                                                  }}"></vaadin-combo-box>
                            </div>
                        </div>

                        ${this.filters ? html`
                            <div class="flex flex-col">
                                ${isXSScreen ? html`
                                    <div class="flex-1 flex items-start">
                                        ${this.totalItems > 0 ? html`<span
                                                class="text-xl">Showing <b>${this.items.length}</b> results from <b>${this.totalItems}</b></span>` : ''}
                                    </div>` : ''}
                                <div class="py-s flex flex-wrap gap-m border-b border-contrast-20">
                                    <span class="text-m text-secondary">Applied Filters:</span>
                                    ${this.filters.nameOrSKU && this.filters.nameOrSKU.length > 0 ?
                                            html`
                                                <span theme="badge contrast" class="cursor-pointer"
                                                      @click="${() => {
                                                          this.searchTerm = '';
                                                          this.applyFilters().then();
                                                      }}">
                                                        ${this.searchTerm}
                                            <vaadin-icon class="pl-s" icon="vaadin:close-small"></vaadin-icon>
                                        </span>`
                                            : ''}

                                    ${this.filters.categories && this.filters.categories.length > 0 ?
                                            this.filters.categories.map(cat => {
                                                return html`
                                                    <span theme="badge contrast" class="cursor-pointer"
                                                          @click="${() => {
                                                              this.selectedCategories = [...this.selectedCategories.filter(category => (category !== cat!.id + ""))];
                                                              this.applyFilters().then();
                                                          }}">
                                                        ${CommonUIUtils.getStringSafeCurrentLang(cat?.category, cat?.categoryVN)}
                                            <vaadin-icon class="pl-s" icon="vaadin:close-small"></vaadin-icon>
                                        </span>`;
                                            }) : ''}

                                    ${this.filters.brands && this.filters.brands.length > 0 ?
                                            this.filters.brands.map(brand => {
                                                return html`
                                                    <span theme="badge contrast" class="cursor-pointer"
                                                          @click="${() => {
                                                              this.selectedBrands = [...this.selectedBrands.filter(brandStr => (brandStr !== brand!.id + ""))];
                                                              this.applyFilters().then();
                                                          }}">
                                            ${brand?.brandName}
                                            <vaadin-icon class="pl-s" icon="vaadin:close-small"></vaadin-icon>
                                        </span>`;
                                            }) : ''}

                                    ${this.filters.attributeItems && Object.keys(this.filters.attributeItems).length > 0 ?
                                            html`${this.createAttributeItemFilterBadges(this.filters.attributeItems)}` : ''}
                                </div>
                            </div>
                        ` : ''}
                    </div>

                    ${this.loadingProductsData ? html`
                        <div class="xorapp-page-loading-indicator"></div>` : this.items && this.items.length > 0
                            ? html`
                                <div class="flex flex-col gap-m">
                                    <product-item-list .items=${this.items}></product-item-list>
                                    ${this.selectedLimit < this.totalItems ? html`
                                        <div class="flex justify-center items-center py-xl">
                                            <vaadin-button theme="outlined primary shop-page shop-page-large"
                                                           class="text-l" @click="${() => {
                                                this.selectedLimit = ShopPage.MAX_ITEM_LIMIT;
                                                this.applyFilters(false).then();
                                                this.scrollToTop();
                                            }}">${translate("global.see-more")} (${this.totalItems})
                                            </vaadin-button>
                                        </div>` : ''}

                                </div>`
                            : html`
                                <div class="m-xl mt-0 p-l bg-error-10">
                                    <h2 class="text-error">No products found for this filters</h2>
                                    <h4>Try searching with different filters</h4>
                                </div>
                            `}
                </div>

            </section>
        `;
    }

    async connectedCallback() {
        super.connectedCallback();
        this.loadingPage = true;
        this.allCategoryData = await ProductCategoryEndpoint.getForShopFilters();
        this.allBrandsData = await BrandEndpoint.getAllForShopFilters("");
        this.allAttributesData = await ProductAttributeEndpoint.findAllUIProductAttributes();
        this.loadingPage = false;
        this.scrollToTop();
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
                this.dontShowFilters = true;
            }
        }
        await this.applyFilters();
    }

    async applyFilters(resetLimit: boolean = true) {
        if (this.loadingProductsData) {
            return;
        }

        this.selectedLimit = resetLimit ? ShopPage.DEFAULT_LIMIT : this.selectedLimit;
        this.loadingProductsData = true;
        this.filters = undefined;

        if ((!this.selectedCategories || this.selectedCategories.length <= 0) &&
            (!this.selectedBrands || this.selectedBrands.length <= 0) &&
            (this.isEmptyAttributeItems(this.selectedAttributeItems)) && !this.selectedSort && !this.selectedRadioValue) {
            let tempFilter = {} as ProductFilters;
            tempFilter.itemsLimit = this.selectedLimit;
            tempFilter.sortBy = this.selectedSort ? this.selectedSort : '';
            this.totalItems = await ProductGroupEndpoint.countProductGroupsByFilter(tempFilter, warehouseStore.warehouseId);
            this.items = await ProductGroupEndpoint.getProductGroupsByFilter(tempFilter, warehouseStore.warehouseId);
        }

        let categories: ProductCategory[] = [];
        let brands: Brand[] = [];
        let attributeItemsFilters: Map<number, ProductAttributeItem[]> = new Map();

        if (this.selectedCategories && this.selectedCategories.length > 0) {
            this.filters = !this.filters ? {} as ProductFilters : this.filters;
            for (let i = this.selectedCategories.length - 1; i >= 0; i--) {
                let id = Number(this.selectedCategories[i]);
                this.allCategoryData.map(cat => {
                    if (cat.id === id) {
                        categories.push(cat);
                    }
                });
            }
        }


        if (this.selectedBrands && this.selectedBrands.length > 0) {
            this.filters = !this.filters ? {} as ProductFilters : this.filters;
            for (let i = this.selectedBrands.length - 1; i >= 0; i--) {
                let id = Number(this.selectedBrands[i]);
                this.allBrandsData.map(brand => {
                    if (brand.id === id) {
                        brands.push(brand);
                    }
                });
            }
        }

        if (this.selectedAttributeItems && this.selectedAttributeItems.size > 0) {
            for (const [key, value] of this.selectedAttributeItems) {
                let filterValue: ProductAttributeItem[] = [];
                for (let i = value.length - 1; i >= 0; i--) {
                    this.filters = !this.filters ? {} as ProductFilters : this.filters;
                    let id = Number(value[i]);
                    this.allAttributesData.map(attribute => {
                        if (attribute.id != key) {
                            return;
                        }
                        let attrItems = attribute.items;
                        attrItems?.map(attrItem => {
                            if (attrItem!.id === id) {
                                filterValue.push(attrItem!);
                            }
                        });
                    });

                    attributeItemsFilters.set(key, filterValue);
                }
            }
        }

        if (this.selectedSort || this.selectedRadioValue || (this.searchTerm && this.searchTerm.length > 0)) {
            this.filters = !this.filters ? {} as ProductFilters : this.filters;
        }

        let minPriceFilter: number | undefined = undefined;
        let maxPriceFilter: number | undefined = undefined;

        if (this.selectedRadioValue && this.selectedRadioValue.length > 0) {
            switch (this.selectedRadioValue) {
                case '1':
                    minPriceFilter = undefined;
                    maxPriceFilter = 100000;
                    break;
                case '2':
                    minPriceFilter = 100000;
                    maxPriceFilter = 5000000;
                    break;
                case '3':
                    minPriceFilter = 5000000;
                    maxPriceFilter = 10000000;
                    break;
                case '4':
                    minPriceFilter = 10000000;
                    maxPriceFilter = undefined;
                    break;
            }
        } else {
            maxPriceFilter = -1;
            minPriceFilter = -1;
        }


        if (this.filters) {
            if (this.searchTerm && this.searchTerm.length > 0) {
                this.filters.nameOrSKU = this.searchTerm;
            }
            this.filters.categories = categories;
            this.filters.brands = brands;
            this.filters.attributeItems = {};
            this.filters.sortBy = this.selectedSort ? this.selectedSort : '';
            this.filters.minPrice = minPriceFilter;
            this.filters.maxPrice = maxPriceFilter;
            this.filters.itemsLimit = this.selectedLimit;
            attributeItemsFilters.forEach((value, key) => {
                this.filters!.attributeItems![key!.toString()] = value!;
            });

            this.totalItems = await ProductGroupEndpoint.countProductGroupsByFilter(this.filters, warehouseStore.warehouseId);
            this.items = await ProductGroupEndpoint.getProductGroupsByFilter(this.filters, warehouseStore.warehouseId);
        }

        this.loadingProductsData = false;
    }

    protected firstUpdated(_changedProperties: PropertyValues) {
        if (this.priceRangeSlider) {
            const rangeSliderElement = rangeSlider(this.priceRangeSlider);
        }
    }

    private resetFilters() {
        this.selectedCategories = [];
        this.selectedBrands = [];
        this.selectedAttributeItems.clear();
        this.selectedRadioValue = undefined;
        this.selectedSort = undefined;
        this.applyFilters().then();
    }

    private isEmptyAttributeItems(selectedAttributeItems: Map<number, string[]>) {
        if (!selectedAttributeItems || selectedAttributeItems.size <= 0) {
            return true;
        }

        for (const [key, value] of selectedAttributeItems) {
            if (value && value.length > 0) {
                return false;
            }
        }
        return true;
    }

    private createAttributeItemFilterBadges = (data: Record<number, Array<ProductAttributeItem>>) => {
        return html`
            <div>
                ${Object.entries(data).map(([key, attributeItems]) => html`
                    ${attributeItems.map(selectedItem => html`
                        <span theme="badge contrast" class="cursor-pointer"
                              @click="${() => {
                                  if (!selectedItem) {
                                      return;
                                  }

                                  let newValues: string[] = []
                                  let foundKey = -1;
                                  for (const [key, value] of this.selectedAttributeItems) {
                                      for (let idStr of value) {
                                          if (idStr === (selectedItem.id + "")) {
                                              foundKey = key;
                                          } else {
                                              newValues.push(idStr);
                                          }
                                      }
                                  }

                                  if (foundKey > 0) {
                                      this.selectedAttributeItems.set(foundKey, newValues);
                                      this.applyFilters().then();
                                  }
                              }}">
                                            ${selectedItem?.name}
                                            <vaadin-icon class="pl-s" icon="vaadin:close-small"></vaadin-icon>
                        </span>
                    `)}

                `)}
            </div>`;
    };
}