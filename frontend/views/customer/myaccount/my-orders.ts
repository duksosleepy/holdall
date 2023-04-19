import '@vaadin/accordion';
import '@vaadin/icon';
import {Router} from '@vaadin/router';
import '@vaadin/tabs';
import {differenceInDays, format, parseISO} from 'date-fns';
import SalesOrder from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrder';
import SalesOrderRefundStatus from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrderRefundStatus';
import SalesOrderStatus from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrderStatus';
import ShipmentStatus from 'Frontend/generated/com/xor/holdall/data/model/salesorder/trackingdetails/ShipmentStatus';
import {AdminSalesOrderEndpoint, SalesOrderEndpoint} from 'Frontend/generated/endpoints';
import {CommonUIUtils} from 'Frontend/utils/common-ui-utils';
import {DateFormatter} from 'Frontend/utils/date-formatter';
import {View} from 'Frontend/view';
import {html} from 'lit';
import {customElement, state} from 'lit/decorators.js';

@customElement('my-orders-view')
export class UserOrdersView extends View {
    @state()
    orders: SalesOrder[] = [];

    orderStatusFiler: SalesOrderStatus[] = [];

    @state()
    loadingData: boolean = false;

    render() {
        return html`
            <vaadin-tabs @selected-changed="${this.selectedChanged}">
                <vaadin-tab>All</vaadin-tab>
                <vaadin-tab>Processing / Shipped</vaadin-tab>
                <vaadin-tab>Delivered</vaadin-tab>
                <vaadin-tab>Payment Failed</vaadin-tab>
            </vaadin-tabs>

            ${this.loadingData
                    ? html`
                        <div class="xorapp-page-loading-indicator"></div>`
                    : html`${!this.orders || this.orders.length <= 0
                            ? html`
                                <div class="orders-container flex flex-col shadow-xs p-l mt-m">
                                    <h4>No Orders Found</h4>
                                </div>`
                            : html`
                                <div class="flex flex-col gap-l p-xs pt-l overflow-auto">
                                    <vaadin-accordion>
                                        ${this.orders.map((order) => {
                                            var expectedDate = '';
                                            var isDelivered = false;
                                            var isOutForDelivery = false;
                                            var difference = differenceInDays(
                                                    Date.now(),
                                                    DateFormatter.getDateFromStr(order.shippingDetails.shipmentDate!)
                                            );

                                            // var canExchange =
                                            //   (order.orderStatus === SalesOrderStatus.SHIPPED ||
                                            //     order.orderStatus === SalesOrderStatus.DELIVERED) &&
                                            //   difference <= 10;
                                            var canExchange = false;

                                            if (order.trackingDetails.length > 0) {
                                                order.trackingDetails.map((trackDetails) => {
                                                    expectedDate = expectedDate.length <= 0 ? trackDetails?.shipmentExpectedDate! : expectedDate;
                                                    isDelivered = trackDetails?.shipmentStatus === ShipmentStatus.DELIVERED;
                                                    isOutForDelivery = trackDetails?.shipmentStatus === ShipmentStatus.OUT_FOR_DELIVERY;
                                                });
                                            }

                                            return html`
                                                <vaadin-accordion-panel theme="order-panel">
                                                    <div slot="summary" class="border border-contrast-40 rounded-s">
                                                        <div class="header flex flex-row gap-l p-m border-b border-contrast-40  bg-contrast-5">
                                                            <div class="flex flex-col uppercase">
                                                                <span>Order Placed On</span>
                                                                <span><strong>${DateFormatter.formatDateFromStr(order.orderDate!)}</strong></span>
                                                            </div>
                                                            <div class="flex flex-col uppercase">
                                                                <span>Total Amount</span>
                                                                <span
                                                                ><strong
                                                                >₹${Math.round(order.totalAmount!)}
                                  ${order.totalDiscount! > 0 ? html`(You saved: ₹${order.totalDiscount})` : ''}</strong
                                                                ></span
                                                                >
                                                            </div>
                                                            <div class="flex flex-1 justify-end gap-l">
                                                                <div class="flex flex-col uppercase text-right text-left-xs">
                                                                    <span>Order # <strong>${order.orderNo}</strong></span>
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
                                                                        ${order.isExchangeOrder
                                                                                ? html`<span
                                                                                        theme="badge contrast primary mt-xs">EXCHANGE ORDER</span>`
                                                                                : html``}
                                                                    </div>
                                                                </div>
                                                            </div>
                                                        </div>
                                                    </div>

                                                    <div class="border border-contrast-40">
                                                        <div class="items p-m flex flex-col">
                                                            <div class="flex justify-between">
                                                                <span class="uppercase mt-s">Order Details</span>
                                                                ${canExchange
                                                                        ? html`
                                                                            <div class="flex flex-col uppercase">
                                                                                <vaadin-button
                                                                                        theme="primary"
                                                                                        @click="${() => Router.go('/exchange-cart/' + order.id)}"
                                                                                >Request Exchange
                                                                                </vaadin-button
                                                                                >
                                                                            </div>`
                                                                        : html``}
                                                            </div>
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
                                                                            <span><a
                                                                                    href="/product-view/${soItem?.product.id}">${product.name}</a></span>
                                                                            <span>₹${product.price.price} * ${soItem?.quantity}</span>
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

                                                        ${order.orderStatus === SalesOrderStatus.SHIPPED ||
                                                        order.orderStatus === SalesOrderStatus.DELIVERED
                                                                ? html`
                                                                    <div class="p-m flex flex-col border-t border-contrast-10">
                                                                        <span class="uppercase mb-m">Dispatch Details</span>
                                                                        <div class="flex flex-row gap-l">
                                                                            <div class="flex flex-col flex-1 uppercase">
                                                                                <span>Dispatched On</span>
                                                                                <span
                                                                                ><strong
                                                                                >${DateFormatter.formatDateFromStr(order.shippingDetails.shipmentDate!)}</strong
                                                                                ></span
                                                                                >
                                                                            </div>
                                                                            <div class="flex flex-col flex-1 uppercase">
                                                                                <span>Carrier Name</span>
                                                                                <span><strong>${order.shippingDetails.carrier?.name}</strong></span>
                                                                            </div>
                                                                            <div class="flex-1 flex flex-col uppercase text-right text-left-xs">
                                    <span
                                    ><a href="${order.shippingDetails.carrier?.trackingPageURL!}"
                                    >Tracking <strong># ${order.shippingDetails.trackingNo}</strong></a
                                    ></span
                                    >

                                                                                <div>
                                                                                    <vaadin-button theme="primary"
                                                                                                   @click=${() => this.printInvoice(order)}>
                                                                                        Print Invoice
                                                                                    </vaadin-button>
                                                                                </div>
                                                                            </div>
                                                                        </div>
                                                                    </div>`
                                                                : html``}

                                                        <div class="tracking-details flex flex-row py-xl">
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

                                                            ${order.orderStatus === SalesOrderStatus.PENDING_PAYMNET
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
                                                                                                    <p>Processing your
                                                                                                        order</p>
                                                                                                </div>`
                                                                                            : order.orderStatus === SalesOrderStatus.ON_HOLD
                                                                                                    ? html`
                                                                                                        <div class="order-tracking flex-1 current-status">
                                                                                                            <span class="is-complete"></span>
                                                                                                            <p>On
                                                                                                                Hold</p>
                                                                                                        </div>`
                                                                                                    : html`
                                                                                                        <div class="order-tracking completed flex-1">
                                                                                                            <span class="is-complete"></span>
                                                                                                            <p>
                                                                                                                Processesed</p>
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
                                                                                        ? html`<br/><span
                                                                                        >${format(
                                                                                                parseISO(order.shippingDetails.shipmentDate!),
                                                                                                'dd, MMM yyyy'
                                                                                        )}<br/>${format(parseISO(order.shippingDetails.shipmentDate!), 'p')}</span
                                                                                        >`
                                                                                        : ''}
                                                                            </p>
                                                                        </div>`
                                                                    : html``}
                                                            ${order.trackingDetails.length > 0
                                                                    ? order.trackingDetails.map((trackDetails, index) => {
                                                                        if (!trackDetails) {
                                                                            return '';
                                                                        }

                                                                        var lastItem = index == order.trackingDetails.length;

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

                                                                        return '';
                                                                    })
                                                                    : html``}
                                                            ${!isDelivered &&
                                                            order.orderStatus !== SalesOrderStatus.PAYMENT_FAILED &&
                                                            order.trackingDetails.length > 0
                                                                    ? html`
                                                                        <div class="order-tracking flex-1">
                                                                            <span class="is-complete"></span>
                                                                            <p>
                                                                                Estimated Delivery<br/><span
                                                                            >${expectedDate.length > 0
                                                                                    ? format(parseISO(expectedDate), 'dd, MMM yyyy')
                                                                                    : 'NA'}</span
                                                                            >
                                                                            </p>
                                                                        </div>`
                                                                    : html``}
                                                        </div>
                                                    </div>
                                                </vaadin-accordion-panel>`;
                                        })}
                                    </vaadin-accordion>
                                </div>
                            `}`}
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
            this.orderStatusFiler.push(SalesOrderStatus.PAYMNET_CANCELLED);
        } else if (e.detail.value == 2) {
            this.orderStatusFiler.push(SalesOrderStatus.DELIVERED);
        } else if (e.detail.value == 1) {
            this.orderStatusFiler.push(SalesOrderStatus.PROCESSING);
            this.orderStatusFiler.push(SalesOrderStatus.SHIPPED);
        } else {
            this.orderStatusFiler.push(SalesOrderStatus.PROCESSING);
            this.orderStatusFiler.push(SalesOrderStatus.PENDING_PAYMNET);
            this.orderStatusFiler.push(SalesOrderStatus.SHIPPED);
            this.orderStatusFiler.push(SalesOrderStatus.READY_FOR_DISPATCH);
            this.orderStatusFiler.push(SalesOrderStatus.DELIVERED);
            this.orderStatusFiler.push(SalesOrderStatus.PAYMENT_FAILED);
            this.orderStatusFiler.push(SalesOrderStatus.PAYMNET_CANCELLED);
        }

        this.refreshOrdersData();
    }

    async connectedCallback() {
        super.connectedCallback();
    }

    async refreshOrdersData() {
        this.loadingData = true;
        this.orders = await SalesOrderEndpoint.getOrdersForCurrentUser(this.orderStatusFiler);
        this.loadingData = false;
    }
}