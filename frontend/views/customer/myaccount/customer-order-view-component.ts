import {customElement} from "lit/decorators.js";
import {View} from "Frontend/view";
import {html} from "lit";
import SalesOrder from "Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrder";
import SalesOrderPackage from "Frontend/generated/com/xor/holdall/data/model/salespackage/SalesOrderPackage";
import {SalesOrderUtilsEndpoint} from "Frontend/generated/endpoints";
import {DateFormatter} from "Frontend/utils/date-formatter";
import {CommonUIUtils} from "Frontend/utils/common-ui-utils";
import SalesOrderRefundStatus from "Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrderRefundStatus";
import SalesOrderPackageStatus
    from "Frontend/generated/com/xor/holdall/data/model/salespackage/SalesOrderPackageStatus";
import {PdfUtils} from "Frontend/utils/pdf/PdfUtils";
import {format, parseISO} from "date-fns";
import ShipmentStatus from "Frontend/generated/com/xor/holdall/data/model/salesorder/trackingdetails/ShipmentStatus";
import SalesOrderStatus from "Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrderStatus";
import SalesOrderPaymentStatus
    from "Frontend/generated/com/xor/holdall/data/model/salesorder/minimaldata/SalesOrderPaymentStatus";

@customElement('customer-order-view-component')
export class CustomerOrderViewComponent extends View {

    order: SalesOrder | undefined = undefined;
    packages: SalesOrderPackage[] = [];

    render() {
        if (!this.order) {
            return html``;
        }


        return html`
            <div class="flex flex-col shadow-xs rounded-m">
                <div class="header flex gap-l p-m border-b border-contrast-10  bg-contrast-5">
                    <div class="flex flex-col uppercase">
                        <span>Order Placed On</span>
                        <span><strong>${DateFormatter.formatDateFromStr(this.order.orderDate!)}</strong></span>
                    </div>
                    <div class="flex flex-col uppercase">
                        <span>Total Amount</span>
                        <span><strong>₫${Math.round(this.order.totalAmount!)} ${this.order.totalDiscount! > 0 ? html`(You saved: ₫${this.order.totalDiscount})` : ''}</strong></span>
                    </div>
                    <div class="flex-1 flex flex-col uppercase text-right">
                                                        <span>Order <strong><a
                                                                href="${'/secured/single-order-view/' + this.order.id}"
                                                                target="_blank">#${this.order.orderNo}</a></strong></span>
                        <div>
                            <span theme="${CommonUIUtils.getThemeByStatus('badge ', this.order.orderStatus)}">${this.order.orderStatus}</span>
                            ${this.order.refundStatus !== SalesOrderRefundStatus.NO_REFUND
                                    ? html`<span
                                            theme="${CommonUIUtils.getThemeByRefundStatus('badge ', this.order.refundStatus)}"
                                    >${this.order.refundStatus}</span
                                    >`
                                    : html``}
                        </div>
                    </div>
                </div>
                <div class="items p-m flex flex-col">
                    <span class="uppercase">Order Details</span>
                    ${this.order.items!.map((soItem, index) => {
                        var product = soItem?.variation ? soItem?.variation! : soItem?.product!;
                        var featuredImagePath = soItem?.product.featuredImage
                                ? soItem?.product.featuredImage.mediaPath!
                                : '/images/no-image.png';

                        return html`
                            <div
                                    class="flex gap-l ${index < this.order!.items!.length - 1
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
                                                                            href="/product-view/${soItem?.product.seoDetails.permanentLink}">${product.name}</a></span>
                                    <span>₫${product.price.price} * ${soItem?.quantity}</span>
                                    <span>${product.sku}</span>
                                </div>
                                ${soItem!.quantityRefunded > 0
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
                                                    <span class="text-success"> ${soItem!.quantityRefunded} items refunded</span>
                                                </div>
                                            </div>
                                        `
                                        : html``}
                            </div> `;
                    })}
                </div>

                ${this.packages && this.packages.length > 0 ?
                        html`
                            <div class="p-m flex flex-col border-t border-contrast-10">
                                <span class="uppercase mb-m">Dispatch Details</span>
                                ${this.packages.map(orderPackage => {
                                    if (!orderPackage || orderPackage.status === SalesOrderPackageStatus.PACKAGED) {
                                        return '';
                                    }

                                    return html`
                                        <div class="flex gap-l">
                                            <div class="flex flex-col flex-1 uppercase">
                                                <span>Dispatched On</span>
                                                <span
                                                ><strong
                                                >${orderPackage.shippingDetails ? DateFormatter.formatDateFromStr(orderPackage.shippingDetails.shipmentDate!) : 'NA'}</strong
                                                ></span
                                                >
                                            </div>
                                            <div class="flex flex-col flex-1 uppercase">
                                                <span>Carrier Name</span>
                                                <span><strong>${orderPackage.shippingDetails ? orderPackage.shippingDetails.carrier?.name : 'NA'}</strong></span>
                                            </div>

                                            <div class="flex-1 flex flex-col uppercase text-right">
                                                ${orderPackage.shippingDetails && orderPackage.shippingDetails.carrier?.hasTracking ? html`
                                                    <span>
                                                                                  <a href="${orderPackage.shippingDetails.carrier?.trackingPageURL!}">Tracking <strong># ${orderPackage.shippingDetails.trackingNo}</strong></a>
                                                                              </span>` : html``}
                                                <div>
                                                    <vaadin-button theme="primary"
                                                                   @click=${() => this.printInvoice()}>
                                                        Print Invoice
                                                    </vaadin-button>
                                                </div>
                                            </div>
                                        </div>`;

                                })}

                            </div>` :
                        html``}
                ${this.order.orderStatus === SalesOrderStatus.SHIPPED || this.order.orderStatus === SalesOrderStatus.DELIVERED
                        ? html`
                        `
                        : html``}

                <div class="tracking-details flex py-xl">
                    <div class="order-tracking completed flex-1">
                        <span class="is-complete"></span>
                        <p>
                            Ordered Placed<br/><span
                        >${format(parseISO(this.order.creationDate!), 'dd, MMM yyyy')}<br/>${format(
                                parseISO(this.order.creationDate!),
                                'p'
                        )}</span
                        >
                        </p>
                    </div>

                    ${this.order.paymentStatus === SalesOrderPaymentStatus.UNPAID
                            ? html`
                                <div class="order-tracking flex-1 current-status">
                                    <span class="is-complete"></span>
                                    <p>Pending for payment</p>
                                </div>`
                            : this.order.orderStatus === SalesOrderStatus.PAYMENT_FAILED
                                    ? html`
                                        <div class="order-tracking failed flex-1">
                                            <span class="is-complete"></span>
                                            <p>Payment Failed</p>
                                        </div>`
                                    : this.order.orderStatus === SalesOrderStatus.CANCELLED
                                            ? html`
                                                <div class="order-tracking failed flex-1">
                                                    <span class="is-complete"></span>
                                                    <p>Cancelled</p>
                                                </div>`
                                            : this.order.orderStatus === SalesOrderStatus.PROCESSING
                                                    ? html`
                                                        <div class="order-tracking processing flex-1 current-status">
                                                            <span class="is-complete"></span>
                                                            <p>Processing your order</p>
                                                        </div>`
                                                    : this.order.orderStatus === SalesOrderStatus.ON_HOLD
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
                    ${this.order.orderStatus !== SalesOrderStatus.PAYMENT_FAILED
                            ? html`
                                <div
                                        class="order-tracking ${this.order.orderStatus === SalesOrderStatus.SHIPPED ||
                                        this.order.orderStatus === SalesOrderStatus.DELIVERED
                                                ? 'completed'
                                                : ''} flex-1"
                                >
                                    <span class="is-complete"></span>
                                    <p>
                                        ${this.order.orderStatus === SalesOrderStatus.SHIPPED ||
                                        this.order.orderStatus === SalesOrderStatus.DELIVERED
                                                ? 'Shipped'
                                                : 'Shipping Soon'}
                                        ${this.order.orderStatus === SalesOrderStatus.SHIPPED ||
                                        this.order.orderStatus === SalesOrderStatus.DELIVERED
                                                ? html`<br/>
                                                ${this.packages && this.packages.length > 0 ?
                                                        this.packages.map(orderPackage => {
                                                            if (!orderPackage || orderPackage.status === SalesOrderPackageStatus.PACKAGED
                                                            ) {
                                                                return '';
                                                            }

                                                            return html`
                                                                <span>${orderPackage.shippingDetails ? format(
                                                                        parseISO(orderPackage.shippingDetails.shipmentDate!),
                                                                        'dd, MMM yyyy'
                                                                ) : 'NA'}<br/>
                                                                                    ${orderPackage.shippingDetails ? format(parseISO(orderPackage.shippingDetails.shipmentDate!), 'p') : 'NA'}</span>`;

                                                        }) : html``}
                                                `
                                                : ''}
                                    </p>
                                </div>`
                            : html``}

                    ${this.packages && this.packages.length > 0 ?
                            this.packages.map(orderPackage => {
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
            </div>
        `;
    }

    printInvoice() {
        if (!this.order) {
            return;
        }

        PdfUtils.printOrder(this.order);
    }

    async connectedCallback() {
        super.connectedCallback();
        if (this.order) {
            this.packages = await SalesOrderUtilsEndpoint.getOrderPackages(this.order.id!);
        }
    }

}
