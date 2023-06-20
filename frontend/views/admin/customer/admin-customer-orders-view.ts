import '@vaadin/icon';
import '@vaadin/tabs';
import SalesOrder from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrder';
import SalesOrderStatus from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrderStatus';
import Customer from 'Frontend/generated/com/xor/holdall/data/model/user/customer/Customer';
import {SalesOrderEndpoint} from 'Frontend/generated/endpoints';
import {View} from 'Frontend/view';
import {html} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import "../../customer/myaccount/customer-order-view-component"

@customElement('admin-customer-orders-view')
export class AdminCustomerUserOrdersView extends View {
    @state()
    orders: SalesOrder[] = [];

    orderStatusFiler: SalesOrderStatus[] = [];

    @state()
    loadingData: boolean = false;

    @state()
    customer: Customer = {} as Customer;

    render() {
        return html`
            <vaadin-tabs @selected-changed="${this.selectedChanged}">
                <vaadin-tab selected>All</vaadin-tab>
                <vaadin-tab>Processing / Shipped</vaadin-tab>
                <vaadin-tab>Delivered</vaadin-tab>
                <vaadin-tab>Payment Failed</vaadin-tab>
            </vaadin-tabs>

            ${this.loadingData
                    ? html`
                        <div class="xorapp-page-loading-indicator"></div>`
                    : html`${!this.orders || this.orders.length <= 0
                            ? html`
                                <div class="orders-container flex flex-col shadow-xs p-l mt-m"
                                     style="height: calc(100vh - 260px);">
                                    <h4>No Orders Found</h4>
                                </div>`
                            : html`
                                <div class="flex flex-col gap-l p-xs px-l pt-l overflow-auto"
                                     style="height: calc(100vh - 225px);">
                                    ${this.orders.map((order) => {
                                        return html`
                                            <customer-order-view-component
                                                    .order="${order}"></customer-order-view-component>
                                        `;
                                    })}
                                </div>`}`}
        `;
    }

    selectedChanged(e: CustomEvent) {
        this.orderStatusFiler = [];
        if (e.detail.value == 3) {
            this.orderStatusFiler.push(SalesOrderStatus.PAYMENT_FAILED);
            this.orderStatusFiler.push(SalesOrderStatus.PAYMENT_CANCELLED);
        } else if (e.detail.value == 2) {
            this.orderStatusFiler.push(SalesOrderStatus.DELIVERED);
        } else if (e.detail.value == 1) {
            this.orderStatusFiler.push(SalesOrderStatus.PROCESSING);
            this.orderStatusFiler.push(SalesOrderStatus.SHIPPED);
        } else {
            this.orderStatusFiler.push(SalesOrderStatus.PROCESSING);
            this.orderStatusFiler.push(SalesOrderStatus.READY_FOR_DISPATCH);
            this.orderStatusFiler.push(SalesOrderStatus.SHIPPED);
            this.orderStatusFiler.push(SalesOrderStatus.DELIVERED);
            this.orderStatusFiler.push(SalesOrderStatus.PAYMENT_FAILED);
            this.orderStatusFiler.push(SalesOrderStatus.PAYMENT_CANCELLED);
        }

        this.refreshOrdersData();
    }

    async connectedCallback() {
        super.connectedCallback();
        this.refreshOrdersData();
    }

    async refreshOrdersData() {
        if (this.customer && this.customer.id && this.customer.id > 0) {
            this.loadingData = true;
            this.orders = await SalesOrderEndpoint.getOrdersByCustomer(this.orderStatusFiler, this.customer.id!);
            this.loadingData = false;
        }
    }
}