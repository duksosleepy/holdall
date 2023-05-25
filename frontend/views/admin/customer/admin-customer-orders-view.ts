import '@vaadin/icon';
import '@vaadin/tabs';
import {format, parseISO} from 'date-fns';
import SalesOrder from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrder';
import SalesOrderRefundStatus from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrderRefundStatus';
import SalesOrderStatus from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrderStatus';
import Customer from 'Frontend/generated/com/xor/holdall/data/model/user/customer/Customer';
import {AdminSalesOrderEndpoint, SalesOrderEndpoint} from 'Frontend/generated/endpoints';
import {CommonUIUtils} from 'Frontend/utils/common-ui-utils';
import {DateFormatter} from 'Frontend/utils/date-formatter';
import {View} from 'Frontend/view';
import {html} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import SalesOrderPackageStatus
    from "Frontend/generated/com/xor/holdall/data/model/salespackage/SalesOrderPackageStatus";
import ShipmentStatus from "Frontend/generated/com/xor/holdall/data/model/salesorder/trackingdetails/ShipmentStatus";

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
                                            <div class="flex flex-col shadow-xs rounded-m">
                                                <div class="header flex gap-l p-m border-b border-contrast-10  bg-contrast-5">
                                                    <div class="flex flex-col uppercase">
                                                        <span>Order Placed On</span>
                                                        <span><strong>${DateFormatter.formatDateFromStr(order.orderDate!)}</strong></span>
                                                    </div>
                                                    <div class="flex flex-col uppercase">
                                                        <span>Total Amount</span>
                                                        <span
                                                        ><strong
                                                        >₫${Math.round(order.totalAmount!)}
                            ${order.totalDiscount! > 0 ? html`(You saved: ₫${order.totalDiscount})` : ''}</strong
                                                        ></span
                                                        >
                                                    </div>
                                                    <div class="flex-1 flex flex-col uppercase text-right">
                        <span
                        >Order
                          <strong
                          ><a href="${'/secured/single-order-view/' + order.id}" target="_blank"
                          >#${order.orderNo}</a
                          ></strong
                          ></span
                        >
                                                        <div>
                          <span theme="${CommonUIUtils.getThemeByStatus('badge ', order.orderStatus)}"
                          >${order.orderStatus}</span
                          >
                                                            ${order.refundStatus !== SalesOrderRefundStatus.NO_REFUND
                                                                    ? html`<span
                                                                            theme="${CommonUIUtils.getThemeByRefundStatus('badge ', order.refundStatus)}"
                                                                    >${order.refundStatus}</span
                                                                    >`
                                                                    : html``}
                                                        </div>
                                                    </div>
                                                </div>
                                                <div class="items p-m flex flex-col">
                                                    <span class="uppercase">Order Details</span>
                                                    ${order.items!.map((soItem, index) => {
                                                        var product = soItem?.variation ? soItem?.variation! : soItem?.product!;
                                                        var featuredImagePath = soItem?.product.featuredImage
                                                                ? soItem?.product.featuredImage.mediaPath!
                                                                : '/images/no-image.png';

                                                        return html`
                                                            <div
                                                                    class="flex gap-l ${index < order.items!.length - 1
                                                                            ? 'border-b border-contrast-10'
                                                                            : ''} pt-m pb-m"
                                                            >
                                                                ${featuredImagePath && featuredImagePath.length > 0
                                                                        ? html`<img
                                                                                class="w-xl"
                                                                                src="${'app_uploads/media/' + featuredImagePath.replace(/^.*[\\\/]/, '')}"
                                                                                alt="${product.name}"
                                                                        />`
                                                                        : html`<img class="w-xl"
                                                                                    src="/images/no-image.png"
                                                                                    alt="${product.name}"/>`}
                                                                <div class="flex-1 flex flex-col">
                                                                    <span><a href="/product-view/${soItem?.product.id}">${product.name}</a></span>
                                                                    <span>₫${product.price.price} * ${soItem?.quantity}</span>
                                                                    <span>${product.sku}</span>
                                                                </div>
                                                                ${soItem!.refundedQuantity > 0
                                                                        ? html`
                                                                            <div>
                                                                                <div class="p-m bg-success-10 border border-success rounded-l">
                                                                                    <vaadin-icon
                                                                                            aria-label="Refunded"
                                                                                            icon="lumo:redo"
                                                                                            style="padding: var(--lumo-space-xs)"
                                                                                            title="Confirmed"
                                                                                            class="text-success"
                                                                                    ></vaadin-icon>
                                                                                    <span class="text-success"> ${soItem!.refundedQuantity} items refunded</span>
                                                                                </div>
                                                                            </div>
                                                                        `
                                                                        : html``}
                                                            </div> `;
                                                    })}
                                                </div>

                                                ${order.packages && order.packages.length > 0 ?
                                                        html`
                                                            <div class="p-m flex flex-col border-t border-contrast-10">
                                                                <span class="uppercase mb-m">Dispatch Details</span>
                                                                ${order.packages.map(orderPackage => {
                                                                    if (!orderPackage || orderPackage.status === SalesOrderPackageStatus.PACKAGED) {
                                                                        return '';
                                                                    }

                                                                    return html`
                                                                        <div class="flex gap-l">
                                                                            <div class="flex flex-col flex-1 uppercase">
                                                                                <span>Dispatched On</span>
                                                                                <span
                                                                                ><strong
                                                                                >${orderPackage!.shippingDetails ?
                                                                                        DateFormatter.formatDateFromStr(orderPackage!.shippingDetails?.shipmentDate!) : 'NA'}</strong
                                                                                ></span
                                                                                >
                                                                            </div>
                                                                            <div class="flex flex-col flex-1 uppercase">
                                                                                <span>Carrier Name</span>
                                                                                <span><strong>${orderPackage!.shippingDetails ? orderPackage.shippingDetails.carrier?.name : 'NA'}</strong></span>
                                                                            </div>

                                                                            <div class="flex-1 flex flex-col uppercase text-right">
                                                                                ${orderPackage!.shippingDetails && orderPackage.shippingDetails.carrier?.hasTracking ? html`
                                                                                    <span>
                                                                                  <a href="${orderPackage.shippingDetails.carrier?.trackingPageURL!}">Tracking <strong># ${orderPackage.shippingDetails.trackingNo}</strong></a>
                                                                              </span>` : html``}
                                                                                <div>
                                                                                    <vaadin-button theme="primary"
                                                                                                   @click=${() => this.printInvoice(order)}>
                                                                                        Print Invoice
                                                                                    </vaadin-button>
                                                                                </div>
                                                                            </div>
                                                                        </div>`;

                                                                })}

                                                            </div>` :
                                                        html``}
                                                ${order.orderStatus === SalesOrderStatus.SHIPPED || order.orderStatus === SalesOrderStatus.DELIVERED
                                                        ? html`
                                                        `
                                                        : html``}

                                                <div class="tracking-details flex py-xl">
                                                    <div class="order-tracking completed flex-1">
                                                        <span class="is-complete"></span>
                                                        <p>
                                                            Ordered Placed<br/><span
                                                        >${format(parseISO(order.creationDate!), 'dd, MMM yyyy')}<br/>${format(
                                                                parseISO(order.creationDate!),
                                                                'p'
                                                        )}</span
                                                        >
                                                        </p>
                                                    </div>

                                                    ${order.orderStatus === SalesOrderStatus.PENDING_PAYMENT
                                                            ? html`
                                                                <div class="order-tracking flex-1 current-status">
                                                                    <span class="is-complete"></span>
                                                                    <p>Pending for payment</p>
                                                                </div>`
                                                            : order.orderStatus === SalesOrderStatus.PAYMENT_FAILED
                                                                    ? html`
                                                                        <div class="order-tracking failed flex-1">
                                                                            <span class="is-complete"></span>
                                                                            <p>Payment Failed</p>
                                                                        </div>`
                                                                    : order.orderStatus === SalesOrderStatus.CANCELLED
                                                                            ? html`
                                                                                <div class="order-tracking failed flex-1">
                                                                                    <span class="is-complete"></span>
                                                                                    <p>Cancelled</p>
                                                                                </div>`
                                                                            : order.orderStatus === SalesOrderStatus.PROCESSING
                                                                                    ? html`
                                                                                        <div class="order-tracking processing flex-1 current-status">
                                                                                            <span class="is-complete"></span>
                                                                                            <p>Processing your order</p>
                                                                                        </div>`
                                                                                    : order.orderStatus === SalesOrderStatus.ON_HOLD
                                                                                            ? html`
                                                                                                <div class="order-tracking flex-1 current-status">
                                                                                                    <span class="is-complete"></span>
                                                                                                    <p>On Hold</p>
                                                                                                </div>`
                                                                                            : html`
                                                                                                <div class="order-tracking completed flex-1">
                                                                                                    <span class="is-complete"></span>
                                                                                                    <p>Processesed</p>
                                                                                                </div>`}
                                                    ${order.orderStatus !== SalesOrderStatus.PAYMENT_FAILED
                                                            ? html`
                                                                <div
                                                                        class="order-tracking ${order.orderStatus === SalesOrderStatus.SHIPPED ||
                                                                        order.orderStatus === SalesOrderStatus.DELIVERED
                                                                                ? 'completed'
                                                                                : ''} flex-1"
                                                                >
                                                                    <span class="is-complete"></span>
                                                                    <p>
                                                                        ${order.orderStatus === SalesOrderStatus.SHIPPED ||
                                                                        order.orderStatus === SalesOrderStatus.DELIVERED
                                                                                ? 'Shipped'
                                                                                : 'Shipping Soon'}
                                                                        ${order.orderStatus === SalesOrderStatus.SHIPPED ||
                                                                        order.orderStatus === SalesOrderStatus.DELIVERED
                                                                                ? html`<br/>
                                                                                ${order.packages && order.packages.length > 0 ?
                                                                                        order.packages.map(orderPackage => {
                                                                                            if (!orderPackage || orderPackage.status === SalesOrderPackageStatus.PACKAGED
                                                                                            ) {
                                                                                                return '';
                                                                                            }

                                                                                            return html`
                                                                                                <span>${orderPackage!.shippingDetails ? format(
                                                                                                        parseISO(orderPackage.shippingDetails.shipmentDate!),
                                                                                                        'dd, MMM yyyy'
                                                                                                ) : 'NA'}<br/>
                                                                                    ${orderPackage!.shippingDetails ? format(parseISO(orderPackage.shippingDetails.shipmentDate!), 'p') : 'NA'}</span>`;
                                                                                        }) : html``}
                                                                                `
                                                                                : ''}
                                                                    </p>
                                                                </div>`
                                                            : html``}

                                                    ${order.packages && order.packages.length > 0 ?
                                                            order.packages.map(orderPackage => {
                                                                if (!orderPackage) {
                                                                    return '';
                                                                }

                                                                if (orderPackage.trackingDetails.length > 0) {
                                                                    return orderPackage.trackingDetails.map((trackDetails,
                                                                                                             index) => {

                                                                        if (!trackDetails) {
                                                                            return '';
                                                                        }

                                                                        let lastItem = index == orderPackage.trackingDetails.length;
                                                                        let expectedDate = '';
                                                                        let isDelivered = false;
                                                                        let isOutForDelivery = false;

                                                                        expectedDate = expectedDate.length <= 0 ? trackDetails?.shipmentExpectedDate! : expectedDate;
                                                                        isDelivered = trackDetails?.shipmentStatus === ShipmentStatus.DELIVERED;
                                                                        isOutForDelivery = trackDetails?.shipmentStatus === ShipmentStatus.OUT_FOR_DELIVERY;


                                                                        if (trackDetails.shipmentStatus === ShipmentStatus.BOOKED) {
                                                                            return html``;
                                                                        }

                                                                        if (trackDetails.shipmentStatus === ShipmentStatus.IN_TRANSIT) {
                                                                            return html`
                                                                                <div
                                                                                        class="order-tracking flex-1 ${!lastItem && !isOutForDelivery && !isDelivered
                                                                                                ? 'processing current-status'
                                                                                                : 'completed'}"
                                                                                >
                                                                                    <span class="is-complete"></span>
                                                                                    <p>
                                                                                        In Transit<br/><span
                                                                                    >${format(
                                                                                            parseISO(trackDetails.shipmentLastUpdatedDate!),
                                                                                            'dd, MMM yyyy'
                                                                                    )}<br/>${format(parseISO(trackDetails.shipmentLastUpdatedDate!), 'p')}</span
                                                                                    >
                                                                                    </p>
                                                                                </div>`;
                                                                        }

                                                                        if (trackDetails.shipmentStatus === ShipmentStatus.OUT_FOR_DELIVERY) {
                                                                            return html`
                                                                                <div
                                                                                        class="order-tracking flex-1 ${!lastItem && !isDelivered
                                                                                                ? 'processing current-status'
                                                                                                : 'completed'}"
                                                                                >
                                                                                    <span class="is-complete"></span>
                                                                                    <p>
                                                                                        Out For Delivery<br/><span
                                                                                    >${format(
                                                                                            parseISO(trackDetails.shipmentLastUpdatedDate!),
                                                                                            'dd, MMM yyyy'
                                                                                    )}<br/>${format(parseISO(trackDetails.shipmentLastUpdatedDate!), 'p')}</span
                                                                                    >
                                                                                    </p>
                                                                                </div>`;
                                                                        }

                                                                        if (trackDetails.shipmentStatus === ShipmentStatus.DELIVERED) {
                                                                            return html`
                                                                                <div class="order-tracking completed flex-1">
                                                                                    <span class="is-complete"></span>
                                                                                    <p>
                                                                                        Delivered<br/><span
                                                                                    >${format(
                                                                                            parseISO(trackDetails.shipmentLastUpdatedDate!),
                                                                                            'dd, MMM yyyy'
                                                                                    )}<br/>${format(parseISO(trackDetails.shipmentLastUpdatedDate!), 'p')}</span
                                                                                    >
                                                                                    </p>
                                                                                </div>`;
                                                                        }

                                                                        return html``;
                                                                    });
                                                                } else {
                                                                    return html`
                                                                        <div class="order-tracking flex-1">
                                                                            <span class="is-complete"></span>
                                                                            <p>
                                                                                Shipped
                                                                            </p>
                                                                        </div>`;
                                                                }
                                                            }) : html``}
                                                </div>
                                            </div>`;
                                    })}
                                </div>`}`}
        `;
    }

    printInvoice(salesOrder: SalesOrder) {
        if (salesOrder.invoicePath && salesOrder.invoicePath.length > 0) {
            var url = '/app_uploads/invoices/' + salesOrder.invoicePath.replace(/^.*[\\\/]/, '');
            window.open(url, '_blank')!.focus();
        } else {
            var path = AdminSalesOrderEndpoint.pullInvoiceForOrder(salesOrder.id);
            path.then((value) => {
                var url = '/app_uploads/invoices/' + value.replace(/^.*[\\\/]/, '');
                window.open(url, '_blank')!.focus();
            });
        }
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