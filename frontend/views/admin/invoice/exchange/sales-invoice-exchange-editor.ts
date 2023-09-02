import {customElement, property, state} from "lit/decorators.js";
import {View} from "Frontend/view";
import {html} from "lit";
import '@vaadin/icon';
import '@vaadin/icons';
import '@vaadin/form-layout';
import {ComboBoxSelectedItemChangedEvent} from "@vaadin/combo-box";
import {
    AdminSalesInvoiceEndpoint,
    PaymentMethodEndpoint,
    ProductEndpoint,
    SalesReturnReasonEndpoint
} from "Frontend/generated/endpoints";
import {CommonUIUtils} from "Frontend/utils/common-ui-utils";
import {Binder, field} from "@hilla/form";
import {AppNotification} from "Frontend/utils/messages/show-notifications";
import {DateFormatter} from "Frontend/utils/date-formatter";
import SalesInvoice from "Frontend/generated/com/xor/holdall/data/model/salesinvoice/SalesInvoice";
import {IntegerFieldValueChangedEvent} from "@vaadin/integer-field";
import PaymentMethod from "Frontend/generated/com/xor/holdall/data/model/settings/PaymentMethod";
import SalesInvoiceExchangeItem
    from "Frontend/generated/com/xor/holdall/data/model/salesinvoice/exchange/SalesInvoiceExchangeItem";
import {DataProviders} from "Frontend/utils/data-providers";
import {ComboBoxLitRenderer} from "@vaadin/combo-box/lit";
import ProductMinimalData from "Frontend/generated/com/xor/holdall/data/model/product/minimaldata/ProductMinimalData";
import {comboBoxRenderer} from "@vaadin/combo-box/lit.js";
import CustomerPayment from "Frontend/generated/com/xor/holdall/data/model/salesorder/payments/CustomerPayment";
import CustomerPaymentModel
    from "Frontend/generated/com/xor/holdall/data/model/salesorder/payments/CustomerPaymentModel";
import SalesReturnReason from "Frontend/generated/com/xor/holdall/data/model/salesreturn/SalesReturnReason";
import {Router} from "@vaadin/router";
import SalesInvoiceMinimalData
    from "Frontend/generated/com/xor/holdall/data/model/salesinvoice/SalesInvoiceMinimalData";
import {appStore} from "Frontend/stores/app-store";
import {translate} from "lit-translate";

@customElement('sales-invoice-exchange-editor')
export class SalesInvoiceExchangeEditor extends View {

    @property({
        reflect: true,
    })
    invoiceId: number = -1;

    @state()
    invoice: SalesInvoice | undefined = undefined;

    originalItemsQuantities: Map<number, number> = new Map<number, number>();
    originalItemsRefundedQuantities: Map<number, number> = new Map<number, number>();
    originalItemsExchangedQuantities: Map<number, number> = new Map<number, number>();
    salesInvoiceExchangeItems: SalesInvoiceExchangeItem[] = [];

    @state()
    updateLayout = false;

    @state()
    loadingData = false;

    @state()
    private paymentMethod: PaymentMethod | null | undefined = undefined;


    @state()
    paymentDetailsAmount: number = -1;

    private processingData = false;

    private paymentDetailsBinder = new Binder<CustomerPayment, CustomerPaymentModel>(this, CustomerPaymentModel);

    private totalAmount = 0;

    private paymentMethods: PaymentMethod[] = [];
    private availableReasons: SalesReturnReason[] = [];
    private selectedReason: SalesReturnReason | null | undefined = undefined;

    constructor() {
        super();

        this.paymentDetailsBinder.addValidator({
            message: 'Please enter valid amount',
            validate: async (value) => {
                if (value && value.paymentMethod && value.paymentMethod.isCash) {
                    if (!value.cashPaidByCustomer) {
                        return [{
                            property: this.paymentDetailsBinder.model.cashPaidByCustomer,
                            message: "Please enter valid amount"
                        }];
                    }

                    let totalAmt = (this.calculateSubtotal() + this.calculateTax()) - this.calculateCredit();
                    if (totalAmt < 0) {
                        totalAmt = (-1 * totalAmt);
                    }
                    let cashPaid = value.cashPaidByCustomer;

                    if (cashPaid < totalAmt) {
                        return [{
                            property: this.paymentDetailsBinder.model.cashPaidByCustomer,
                            message: "Please enter valid amount"
                        }];
                    }
                }
                return [];
            },
            impliesRequired: true,
        });
    }

    render() {
        if (this.updateLayout) {
        }

        if (this.loadingData) {
            return html`
                <div class="xorapp-page-loading-indicator"></div>`;
        }

        if (!this.invoice) {
            return html`
                <div class="flex flex-col bg-base shadow-s p-m px-l">
                    <vaadin-combo-box
                            id="invoice-no"
                            class="w-full"
                            item-label-path="invoiceNo"
                            placeholder="Search invoice no, customer name, customer mobile no, barcode"
                            clear-button-visible
                            .dataProvider="${DataProviders.INVOICE_MINIMAL_DATA_PROVIDER}"
                            ${comboBoxRenderer(this.invoiceMinDataRenderer, [])}
                            @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<SalesInvoiceMinimalData>) => {
                                if (evt.detail.value) {
                                    this.invoiceId = evt.detail.value.id;
                                    this.loadInvoice();

                                    history.pushState(
                                            {invoiceId: evt.detail.value.id},
                                            appStore.currentViewTitle,
                                            '/secured/exchange-invoice/' + evt.detail.value.id
                                    );

                                }
                            }}">
                        <vaadin-icon slot="prefix" icon="vaadin:search"></vaadin-icon>
                    </vaadin-combo-box>
                </div>
                <div class="bg-primary-10 border border-primary-50 rounded-m m-l p-l">
                    <h3 class="text-primary m-0">Please select invoice in above list to process exchange</h3>
                </div>
            `;
        }

        let subTotal: number = this.calculateSubtotal();
        let totalTax: number = this.calculateTax();
        let totalCredits: number = this.calculateCredit();
        this.totalAmount = (subTotal + totalTax) - totalCredits;
        let returnFromCustomer = this.paymentDetailsAmount - (this.totalAmount >= 0 ? this.totalAmount : (-1 * this.totalAmount));
        returnFromCustomer = returnFromCustomer < 0 ? 0 : returnFromCustomer;

        let cashSelected = this.paymentMethod && this.paymentMethod.isCash;

        return html`
            <div class="flex flex-col flex-1 rounded-m bg-base shadow-s m-l">
                <div class="p-l flex flex-col border-contrast-30 border-b">
                    <div class="flex flex-col">
                        <div>
                            <div class="flex flex-col">
                                <div class="flex gap-m">
                                    <span class="text-primary font-bold">${translate('exchangeInvoice.invoice-no')}</span>
                                    <span>${this.invoice.invoiceNo!}</span>
                                </div>
                                <div class="flex gap-m">
                                    <span class="text-primary font-bold">${translate('exchangeInvoice.invoice-date')}</span>
                                    <span>${DateFormatter.formatDateFromStr(this.invoice.creationDate!) + ' @ ' + DateFormatter.formatTimeFromStr(this.invoice.creationDate!)}</span>
                                </div>
                                <div class="flex gap-m">
                                    <span class="text-primary font-bold">${translate('exchangeInvoice.customer')}</span>
                                    <span>${this.invoice.customer?.fullName}</span>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="flex order-items overflow-scroll" style="height: calc(100vh - 520px);">
                    ${this.salesInvoiceExchangeItems && this.salesInvoiceExchangeItems.length > 0 ?
                            html`
                                <ul class="list-none flex-1 m-0 p-0">
                                    ${this.salesInvoiceExchangeItems.map(item => {
                                        let maxRefundQuantity = this.calculateMaxExchangeQuantity(item);
                                        let canExchange = maxRefundQuantity > 0 && !item.salesInvoiceItem?.product.nonExchangeable;
                                        let alreadyRefundedQuantity = this.calculateAlreadyRefundedQuantity(item);
                                        let alreadyExchangedQuantity = this.calculateAlreadyExchangedQuantity(item);
                                        let itemDiscount = item.salesInvoiceItem?.price! * (item.salesInvoiceItem!.discount / 100);

                                        return html`
                                            <li class="flex flex-row gap-s p-m py-l border-b border-contrast-10 items-center">
                                                <div class="flex-1 flex-col flex items-top gap-s">
                                                    <div class="flex gap-s">
                                                        <vaadin-avatar img="${
                                                                (item.product!.featuredImage
                                                                        ? 'app_uploads/media/' + item.product!.featuredImage!.mediaPath!.replace(/^.*[\\\/]/, '')
                                                                        : '/images/no-image.png')}"
                                                                       name="${item.product!.name}"></vaadin-avatar>

                                                        <div class="flex-1 flex flex-col">
                                                            <h5>
                                                                ${item.product!.name}
                                                            </h5>
                                                            <span class="text-primary"> ${item.salesInvoiceItem?.quantity! - alreadyRefundedQuantity - alreadyExchangedQuantity} quantity can be exchanged</span>
                                                            <span class="text-error"> ${alreadyExchangedQuantity} exchanged </span>
                                                            <span class="text-error"> ${alreadyRefundedQuantity} refunded </span>
                                                        </div>
                                                    </div>
                                                </div>
                                                <div class="text-right flex-1">
                                                    ${canExchange ? html`
                                                        <vaadin-integer-field
                                                                label=${translate('exchangeInvoice.exchange-quantity')}
                                                                class="mr-m w-40"
                                                                has-controls
                                                                min="0"
                                                                max="${maxRefundQuantity}"
                                                                @value-changed=${(evt: IntegerFieldValueChangedEvent) => {
                                                                    item.quantityExchanged = +evt.detail.value;
                                                                    if (item.quantityExchanged > maxRefundQuantity) {
                                                                        AppNotification.showError("Please select valid quantity");
                                                                    }
                                                                    this.paymentDetailsBinder.clear();
                                                                    this.updateLayoutC();
                                                                }}
                                                        ></vaadin-integer-field>` : html`<span
                                                            class="text-error">${maxRefundQuantity > 0 ? 'Item not exchangeable' : 'Already Refunded'}</span>`}

                                                </div>
                                                <div class="text-right flex-1">
                                                    ${canExchange ? html`
                                                        <vaadin-combo-box
                                                                label=${translate('exchangeInvoice.exchange-item')}
                                                                class="mr-m w-full"
                                                                item-label-path="sku"
                                                                placeholder="Search products by name, barcode"
                                                                clear-button-visible
                                                                .dataProvider="${DataProviders.PRODUCT_MINIMAL_DATA_PROVIDER}"
                                                                ${comboBoxRenderer(this.productMinDataRenderer, [])}
                                                                @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<ProductMinimalData>) => {
                                                                    if (evt.detail.value) {
                                                                        if (evt.detail.value.availableInventory > 0) {
                                                                            this.exchangeProductSelected(evt.detail.value, item);
                                                                            this.updateLayoutC();
                                                                        } else {
                                                                            AppNotification.showError("Product is out of stock");
                                                                        }
                                                                    }
                                                                }}"></vaadin-combo-box>` : html`<span
                                                            class="text-error">${maxRefundQuantity > 0 ? 'Item not exchangeable' : 'Already Refunded'}</span>`}

                                                </div>
                                                <div class="text-right">
                                                    <vaadin-number-field
                                                            readonly
                                                            label=${translate('exchangeInvoice.price')}
                                                            class="mr-m"
                                                            min="0"
                                                            .value="${item.salesInvoiceItem?.price! - itemDiscount - item.salesInvoiceItem!.loyaltyPointsDiscount}"
                                                    ></vaadin-number-field>
                                                </div>
                                            </li>
                                        `;
                                    })}
                                </ul>` :
                            html`
                                <div class="flex-1 m-l">
                                    <div class="bg-error-50 border border-error-10 p-l rounded-m">
                                        <h4 class="text-error">Please add items to create order</h4>
                                    </div>
                                </div>
                            `}
                </div>

                <div class="flex gap-m border-t border-contrast-30">
                    <div class="order-summary flex-1 flex flex-col justify-start items-end p-l pb-m border-r border-contrast-30">
                        <span class="text-m">${translate('exchangeInvoice.sub-total')} ${CommonUIUtils.formatToCurrencyStandard(subTotal)}</span>
                        <span class="text-m">${translate('exchangeInvoice.total-tax')} ${CommonUIUtils.formatToCurrencyStandard(totalTax)}</span>
                        <span class="text-m text-error">${translate('exchangeInvoice.total-credit')} -${CommonUIUtils.formatToCurrencyStandard(totalCredits)}</span>
                        <span class="text-xl font-bold ${this.totalAmount >= 0 ? 'text-success' : 'text-error'}">${this.totalAmount >= 0 ? translate('exchangeInvoice.payable-amount') : 'Amount to refund'}
                            : ${CommonUIUtils.formatToCurrencyStandard(this.totalAmount)}</span>
                    </div>


                    <div class="payment-information flex-1 flex flex-col rounded-m bg-base p-l py-m gap-m">
                        <vaadin-combo-box
                                class="w-full"
                                item-label-path="reason"
                                label=${translate('exchangeInvoice.select-exchange-reason')}
                                clear-button-visible
                                .items="${this.availableReasons}"
                                @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<SalesReturnReason>) => {
                                    this.selectedReason = evt.detail.value;
                                }}"
                        "></vaadin-combo-box>

                        <div class="flex gap-m">
                            ${this.totalAmount == 0 ?
                                    html`
                                        <div class="flex-1 flex flex-col p-m bg-success-10 border-success-50 rounded-m text-success font-bold">
                                            Payment Details not required amount settled with credits
                                        </div>` :
                                    html`
                                        <div class="flex-1 flex flex-col">
                                            <h4>${this.totalAmount > 0 ? 'Payment Details' : 'Refund Details'}</h4>
                                            <vaadin-combo-box
                                                    class="w-full"
                                                    placeholder="Select Payment Method"
                                                    clear-button-visible
                                                    item-label-path="paymentMethod"
                                                    .items="${this.paymentMethods}"
                                                    @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<PaymentMethod>) => {
                                                        this.paymentMethod = evt.detail.value;
                                                    }}"
                                                    ${field(this.paymentDetailsBinder.model.paymentMethod)}
                                            "></vaadin-combo-box>
                                            <vaadin-number-field
                                                    class="${cashSelected ? '' : 'hidden'}  w-full"
                                                    .autoselect="${'ON'}"
                                                    .min="${this.totalAmount}"
                                                    @value-changed="${(evt: CustomEvent) => {
                                                        this.paymentDetailsAmount = evt.detail.value;
                                                    }}"
                                                    ${field(this.paymentDetailsBinder.model.cashPaidByCustomer)}
                                                    ${field(this.paymentDetailsBinder.model.amount)}
                                                    placeholder="Amount Paid">
                                                <div slot="prefix">
                                                    ${this.totalAmount > 0 ? 'Paid by customer' : 'Paid to customer'}:
                                                </div>
                                                <div slot="suffix">${CommonUIUtils.getCurrencySymbol()}</div>
                                            </vaadin-number-field>

                                            <span class="${cashSelected ? '' : 'hidden'} border border-dashed border-contrast-30 p-s">
                                                            ${this.totalAmount > 0 ? 'Return to customer' : 'Take from customer'}
                                                                : ${CommonUIUtils.formatToCurrencyStandard(returnFromCustomer)}</span>
                                        </div>`}

                        </div>

                        <vaadin-button theme="primary" @click="${() => this.createExchange()}">
                            <vaadin-icon icon="vaadin:plus"></vaadin-icon>
                            ${translate('exchangeInvoice.create-exchange')}
                        </vaadin-button>
                        <vaadin-button theme="error" @click="${() => this.cancelExchange()}">
                            <vaadin-icon icon="lumo:cross"></vaadin-icon>
                            ${translate('global.cancel')}
                        </vaadin-button>
                    </div>
                </div>
            </div>`;
    }

    async exchangeProductSelected(value: ProductMinimalData, item: SalesInvoiceExchangeItem) {
        let product = await ProductEndpoint.getProductInfo(value.id);
        if (!product) {
            return;
        }

        item.exchangeProduct = product;
        this.updateLayoutC();
    }

    async createExchange() {
        if (!this.invoice) {
            return;
        }

        if (this.processingData) {
            return;
        }
        this.processingData = true;

        let exchangeItems: SalesInvoiceExchangeItem[] = [];
        for (let exchangeItem of this.salesInvoiceExchangeItems) {
            let maxExchangeQuantity = this.calculateMaxExchangeQuantity(exchangeItem!);
            maxExchangeQuantity = maxExchangeQuantity < 0 ? 0 : maxExchangeQuantity;
            if (exchangeItem.quantityExchanged! > maxExchangeQuantity) {
                AppNotification.showError("Please add valid exchange quantity for " + (exchangeItem.product!.name + "(" + exchangeItem.product!.sku) + ")");
                this.processingData = false;
                return;
            }

            if (exchangeItem.quantityExchanged! > 0 && !exchangeItem.exchangeProduct) {
                AppNotification.showError("Please select product to exchange with " + (exchangeItem.product!.name + "(" + exchangeItem.product!.sku) + ")");
                this.processingData = false;
                return;
            }

            if (exchangeItem.exchangeProduct && exchangeItem.quantityExchanged! < 0) {
                AppNotification.showError("Please select product to exchange quantity with " + (exchangeItem.product!.name + "(" + exchangeItem.product!.sku) + ")");
                this.processingData = false;
                return;
            }

            if (exchangeItem.quantityExchanged! > 0 && exchangeItem.exchangeProduct) {
                exchangeItems.push(exchangeItem);
            }
        }

        if (!exchangeItems || exchangeItems.length <= 0) {
            AppNotification.showError("Please select items to exchange");
            this.processingData = false;
            return;
        }

        if (!this.selectedReason) {
            AppNotification.showError("Please select refund reason");
            this.processingData = false;
            return;
        }

        if (this.totalAmount != 0) {
            let validPayment = await this.paymentDetailsBinder.validate();
            if (validPayment.length > 0) {
                AppNotification.showError("Please add payment details");
                this.processingData = false;
                return;
            }
        }

        if (!this.paymentMethod) {
            AppNotification.showError("Please select payment method");
            this.processingData = false;
            return;
        }

        let paymentDetails = this.paymentDetailsBinder.value;
        let cashReturned = this.paymentDetailsAmount - (this.totalAmount >= 0 ? this.totalAmount : (-1 * this.totalAmount));
        cashReturned = cashReturned < 0 ? 0 : cashReturned;

        let amountPaid = this.totalAmount > 0 ? this.totalAmount : 0;
        let amountToRefund = this.totalAmount < 0 ? (-1 * this.totalAmount) : 0;
        let cashPaid = this.paymentDetailsAmount;

        let paymentMethod: PaymentMethod | undefined = undefined;
        if (amountPaid > 0 || amountToRefund > 0) {
            paymentMethod = paymentDetails.paymentMethod;
        }

        let result = await AdminSalesInvoiceEndpoint.exchangeInvoice(this.invoice.id!,
            exchangeItems, amountPaid, amountToRefund, paymentMethod, cashPaid,
            cashReturned, this.selectedReason);

        if (result) {
            AppNotification.show("Exchange successfully created!", "top-stretch", "success", 4000);
            this.salesInvoiceExchangeItems = [];
            this.paymentMethod = undefined;
            Router.go("/secured/invoices-view");
        } else {
            AppNotification.showError("Something went wrong, please try again");
        }

        this.processingData = false;
    }

    private calculateSubtotal() {
        let subTotal = 0;
        if (this.salesInvoiceExchangeItems && this.salesInvoiceExchangeItems.length > 0) {
            for (let i = this.salesInvoiceExchangeItems.length - 1; i >= 0; i--) {
                if (!this.salesInvoiceExchangeItems[i].exchangeProduct) {
                    continue;
                }

                let qty = this.salesInvoiceExchangeItems[i].quantityExchanged!;
                let price = this.salesInvoiceExchangeItems[i].exchangeProduct!.price.price;

                subTotal += (qty * (price ? price : 0));
            }
        }
        return subTotal;
    }

    private calculateCredit() {
        let subTotal = 0;
        if (this.salesInvoiceExchangeItems && this.salesInvoiceExchangeItems.length > 0) {
            for (let i = this.salesInvoiceExchangeItems.length - 1; i >= 0; i--) {
                let qty = this.salesInvoiceExchangeItems[i].quantityExchanged!;
                let price = this.salesInvoiceExchangeItems[i].salesInvoiceItem!.price!;
                price = price ? price : 0;
                let tax = this.salesInvoiceExchangeItems[i].salesInvoiceItem!.tax!;
                tax = tax ? tax : 0;
                let itemDiscount = this.salesInvoiceExchangeItems[i].salesInvoiceItem?.price! * (this.salesInvoiceExchangeItems[i].salesInvoiceItem!.discount / 100);
                let loyaltyDiscount = this.salesInvoiceExchangeItems[i].salesInvoiceItem?.loyaltyPointsDiscount;
                loyaltyDiscount = loyaltyDiscount ? loyaltyDiscount : 0;

                subTotal += (qty * ((price - itemDiscount - loyaltyDiscount) + tax));
            }
        }
        return subTotal;
    }

    private calculateTax() {
        let totalTax = 0;
        if (this.salesInvoiceExchangeItems && this.salesInvoiceExchangeItems.length > 0) {
            for (let i = this.salesInvoiceExchangeItems.length - 1; i >= 0; i--) {
                if (!this.salesInvoiceExchangeItems[i].exchangeProduct) {
                    continue;
                }

                let qty = this.salesInvoiceExchangeItems[i].quantityExchanged!;
                let price = this.salesInvoiceExchangeItems[i].exchangeProduct!.price.price;

                let total = (qty * (price ? price : 0));
                totalTax += total * ((this.salesInvoiceExchangeItems[i].exchangeProduct?.price.taxClass.tax ? this.salesInvoiceExchangeItems[i].exchangeProduct?.price.taxClass.tax! : 0) / 100);
            }
        }
        return totalTax;
    }

    private updateLayoutC() {
        this.updateLayout = !this.updateLayout;
    }

    async loadInvoice() {
        if (!this.invoiceId || this.invoiceId < 0) {
            return;
        }

        this.loadingData = true;
        this.invoice = await AdminSalesInvoiceEndpoint.get(this.invoiceId);

        if (!this.invoice.items) {
            return;
        }

        let items = this.invoice.items!;
        let exchangeItems: SalesInvoiceExchangeItem[] = [];
        for (let item of items) {
            if (item) {
                let exchangeItem = {} as SalesInvoiceExchangeItem;
                exchangeItem.product = item.product;
                exchangeItem.salesInvoiceItem = item;
                exchangeItem.quantityExchanged = 0;

                this.originalItemsQuantities.set(item.id!, item.quantity);
                this.originalItemsRefundedQuantities.set(item.id!, item.refundedQuantity);
                this.originalItemsExchangedQuantities.set(item.id!, item.exchangedQuantity);

                exchangeItems.push(exchangeItem);
            }
        }

        this.salesInvoiceExchangeItems = [...exchangeItems];
        this.loadingData = false;
    }

    async connectedCallback() {
        super.connectedCallback();
        this.classList.add('w-full', 'flex', 'flex-col', 'gap-m');
        this.paymentMethods = await PaymentMethodEndpoint.getAllPaymentMethods();
        this.paymentMethods = this.paymentMethods.filter(method => {
            return !method.isCashOnDelivery;
        })
        this.availableReasons = await SalesReturnReasonEndpoint.list("");
        await this.loadInvoice();
    }

    private calculateMaxExchangeQuantity(exchangeItem: SalesInvoiceExchangeItem) {
        let maxExchangeQuantity = 0;
        let originalQuantity = this.originalItemsQuantities.get(exchangeItem.salesInvoiceItem!.id!);
        let originalRefundedQuantity = this.originalItemsRefundedQuantities.get(exchangeItem.salesInvoiceItem!.id!);
        let originalExchangeQuantity = this.originalItemsExchangedQuantities.get(exchangeItem.salesInvoiceItem!.id!);

        if (!originalQuantity) {
            return 0;
        }

        maxExchangeQuantity = originalQuantity - (originalRefundedQuantity ? originalRefundedQuantity : 0) - (originalExchangeQuantity ? originalExchangeQuantity : 0);
        return maxExchangeQuantity;
    }

    private calculateAlreadyRefundedQuantity(exchangeItem: SalesInvoiceExchangeItem) {
        let originalRefundedQuantity = this.originalItemsRefundedQuantities.get(exchangeItem.salesInvoiceItem!.id!);
        return originalRefundedQuantity ? originalRefundedQuantity : 0;
    }

    private calculateAlreadyExchangedQuantity(exchangeItem: SalesInvoiceExchangeItem) {
        let originalExchangedQuantity = this.originalItemsExchangedQuantities.get(exchangeItem.salesInvoiceItem!.id!);
        return originalExchangedQuantity ? originalExchangedQuantity : 0;
    }

    private invoiceMinDataRenderer: ComboBoxLitRenderer<SalesInvoiceMinimalData> = (invoiceMinData) => html`
        <div class="flex flex-col">
            <h4 class="m-0">${invoiceMinData.invoiceNo}</h4>
            <div>
                <div class="text-s text-secondary flex flex-col">
                    <span>Customer name: ${invoiceMinData.customerName ? invoiceMinData.customerName : 'NA'} </span>
                    <span>Customer name: ${DateFormatter.formatDateFromStr(invoiceMinData.invoiceDate)} </span>
                </div>
            </div>
        </div>
    `;
    private productMinDataRenderer: ComboBoxLitRenderer<ProductMinimalData> = (product) => html`
        <div class="flex">
            ${product.featuredImage && product.featuredImage.mediaPath!.length > 0
                    ? html`<img class="h-m mr-s rounded-l"
                                src="${'app_uploads/media/' + product.featuredImage.mediaPath!.replace(/^.*[\\\/]/, '')}"
                                alt="${product.name}"
                    />`
                    : html`<img class="h-m mr-s rounded-l"
                                src="/images/no-image.png" alt="${product.name}"/>`}
            <div>
                ${product.name} ( ${product.sku} )
                <div class="text-s text-secondary">
                    ${product.availableInventory} quantity available
                </div>
                <div class="text-s text-secondary">
                    ${CommonUIUtils.formatToCurrencyStandard(product.price)}
                </div>
            </div>
        </div>
    `;

    private cancelExchange() {
        this.invoice = undefined;
    }
}