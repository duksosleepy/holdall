import {customElement} from "lit/decorators.js";
import {View} from "Frontend/view";
import {html} from "lit";
import '@vaadin/icon';
import '@vaadin/icons';
import ExchangeCartItem from "Frontend/generated/com/xor/holdall/data/model/salesorder/exchange/ExchangeCartItem";
import type {FormLayoutResponsiveStep} from '@vaadin/form-layout';
import '@vaadin/form-layout';

@customElement('admin-new-order-view')
export class AdminNewExchangeOrderView extends View {

    orderCart: Set<ExchangeCartItem> = new Set();

    private responsiveSteps: FormLayoutResponsiveStep[] = [
        // Use one column by default
        {minWidth: 0, columns: 1},
        // Use two columns, if layout's width exceeds 500px
        {minWidth: '300px', columns: 2},
    ];

    render() {
        return html`
            <div class="flex flex-col flex-1 shadow-s bg-base rounded-m">
                <div class="p-l">
                    <vaadin-combo-box
                            class="w-full"
                            placeholder="Search products by name, barcode"
                            clear-button-visible
                    ">
                    <vaadin-icon slot="prefix" icon="vaadin:search"></vaadin-icon>
                    </vaadin-combo-box>
                </div>
                <div class="flex flex-1 order-items">

                </div>
                <div class="order-totals">

                </div>
            </div>
            <div class="flex flex-col w-40 gap-m">
                <div class="customer-information flex flex-col rounded-m bg-base p-l shadow-s overflow-scroll">
                    <vaadin-combo-box
                            class="w-full"
                            placeholder="Search Customer"
                            clear-button-visible
                    ">
                    <vaadin-icon slot="prefix" icon="vaadin:search"></vaadin-icon>
                    </vaadin-combo-box>
                    <h5 class="text-center mt-s">Or Enter Customer Details</h5>

                    <vaadin-form-layout .responsiveSteps="${this.responsiveSteps}" class="">
                        <vaadin-text-field label="First name"></vaadin-text-field>
                        <vaadin-text-field label="Last name"></vaadin-text-field>
                        <vaadin-text-field label="Email"></vaadin-text-field>
                        <vaadin-text-field label="Address Line 1"></vaadin-text-field>
                        <vaadin-text-field label="Address Line 2"></vaadin-text-field>
                        <vaadin-text-field label="Provenance"></vaadin-text-field>
                        <vaadin-text-field label="City"></vaadin-text-field>
                        <vaadin-text-field label="District"></vaadin-text-field>
                    </vaadin-form-layout>
                </div>
                <div class="dispatch-information flex flex-col rounded-m bg-base p-l shadow-s overflow-scroll">
                    <vaadin-combo-box
                            class="w-full"
                            placeholder="Select Dispatch Carrier"
                            clear-button-visible
                    "></vaadin-combo-box>
                </div>
                <div class="dispatch-information flex flex-col rounded-m bg-base p-l shadow-s overflow-scroll">
                    <vaadin-combo-box
                            class="w-full"
                            placeholder="Select Payment Method"
                            clear-button-visible
                    "></vaadin-combo-box>
                    <vaadin-button theme="primary">
                        <vaadin-icon icon="vaadin:plus"></vaadin-icon>
                        Place Order
                    </vaadin-button>
                </div>

            </div>
        `;
    }

    connectedCallback() {
        super.connectedCallback();
        this.classList.add('w-full', 'flex', 'gap-m', 'p-m');
    }

}