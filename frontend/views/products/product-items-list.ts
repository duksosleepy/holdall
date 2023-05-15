import ProductGroupMinimalData
    from 'Frontend/generated/com/xor/holdall/data/model/product/minimaldata/ProductGroupMinimalData';
import {ProductGroupEndpoint} from 'Frontend/generated/endpoints';
import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, property, state} from 'lit/decorators.js';
import './product-item-small';
import {warehouseStore} from "Frontend/stores/warehouse-store";

@customElement('product-item-list')
export class ProductItemList extends AnimationBase {
    NEW_ARRIVAL_TYPE = 'NEW_ARRIVALS';
    FEATURED_TYPE = 'FEATURED_TYPE';

    @property()
    type: string = '';

    @state()
    items: ProductGroupMinimalData[] = [];

    render() {
        if (!this.items || this.items.length <= 0) {
            return html``;
        }

        return html`
            <ul class="list-none">
                ${this.items.map((item) => html`
                    <li>
                        <product-item-small .product=${item}></product-item-small>
                    </li>`)}
            </ul>`;
    }

    async refreshProductsData() {
        if (this.type == this.NEW_ARRIVAL_TYPE) {
            this.items = await ProductGroupEndpoint.getNewArrivals(warehouseStore.warehouseId);
        } else if (this.type == this.FEATURED_TYPE) {
            this.items = await ProductGroupEndpoint.getFeaturedProducts(warehouseStore.warehouseId);
        }
    }

    async connectedCallback() {
        super.connectedCallback();
        await this.refreshProductsData();
    }
}