import {BeforeEnterObserver, PreventAndRedirectCommands, Router, RouterLocation} from '@vaadin/router';
import ProductCategory from 'Frontend/generated/com/xor/holdall/data/model/product/masters/ProductCategory';
import ProductGroupMinimalData
  from 'Frontend/generated/com/xor/holdall/data/model/product/minimaldata/ProductGroupMinimalData';
import {ProductCategoryEndpoint, ProductGroupEndpoint} from 'Frontend/generated/endpoints';
import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import '../products/product-items-list';
import {appStore} from "Frontend/stores/app-store";

@customElement('shop-page')
export class ShopPage extends AnimationBase implements BeforeEnterObserver {
    @state()
    categoryId = -1;

    @state()
    category: ProductCategory = {} as ProductCategory;

    @state()
    parentCategory: ProductCategory | undefined = undefined;

    @state()
    items: ProductGroupMinimalData[] = [];

    @state()
    loadingData: boolean = false;

    @state()
    searchTerm = '';

    render() {
        if (this.loadingData) {
            return html`
                <div class="xorapp-page-loading-indicator"></div>`;
        }

        return html`
            <div class="w-full bg-contrast-90 text-primary-contrast">
                <div class="container">
                    <div class="p-l">
                        ${this.category && this.category.id && this.category.id > 0
                                ? html`<h1 class="m-0 text-primary-contrast">
                                    ${this.parentCategory
                                            ? html`<a href="/organization/shop/${this.parentCategory.id}"
                                                      class="text-primary-contrast"
                                            >${this.parentCategory.category}</a
                                            >
                                            > `
                                            : ''}${this.category.category}
                                </h1>`
                                : html`<h1 class="m-0 text-primary-contrast">SHOP</h1>`}
                    </div>
                </div>
            </div>
            <div class="container">
                <div class="flex flex-col mt-xl">
                    ${this.items && this.items.length > 0
                            ? html`
                                <product-item-list .items=${this.items}></product-item-list>`
                            : html`
                                <div class="m-xl mt-0 p-l bg-error-10">
                                    <h2 class="text-error">No products found for this category</h2>
                                    <h4>Try searching different category</h4>
                                </div>`}
                </div>
            </div>`;
    }

    async loadProducts() {
        if (this.loadingData) {
            return;
        }

        this.loadingData = true;
        if (this.searchTerm.length > 0) {
            this.items = await ProductGroupEndpoint.findAllByName(this.searchTerm, appStore.warehouseId);
        } else {
            this.category = await ProductCategoryEndpoint.getById(this.categoryId);
            this.parentCategory = await ProductCategoryEndpoint.getParentCategory(this.categoryId);
            this.items = await ProductGroupEndpoint.getByCategoryId(this.categoryId, appStore.warehouseId);
        }
        this.loadingData = false;
    }

    async connectedCallback() {
        super.connectedCallback();
        this.loadProducts();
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
}
